package com.efe.alarm.ui.missions

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.ShakeMissionEngine
import com.efe.alarm.domain.missions.ShakeState
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import kotlinx.coroutines.delay
import kotlin.math.sqrt

/** Preserves the filled energy meter across rotation so the mission does not restart from zero. */
private val ShakeStateSaver = listSaver<ShakeState, Any>(
    save = { state ->
        listOf(
            state.energy,
            state.activeSlot,
            state.tapCount,
            state.shakeCount,
            state.isCompleted
        )
    },
    restore = { values ->
        ShakeState(
            energy = values[0] as Int,
            activeSlot = values[1] as Int,
            tapCount = values[2] as Int,
            shakeCount = values[3] as Int,
            isCompleted = values[4] as Boolean
        )
    }
)

@Composable
fun ShakeMissionView(
    difficulty: MissionDifficulty,
    rounds: Int = 1,
    isTestMode: Boolean = false,
    lockedVolumePercent: Int = 100,
    onCompleted: () -> Unit,
    onExitTest: () -> Unit = {},
    onInteraction: () -> Unit = {},
    showChrome: Boolean = true
) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current
    var state by rememberSaveable(difficulty, rounds, stateSaver = ShakeStateSaver) {
        mutableStateOf(ShakeState())
    }
    var completionDispatched by rememberSaveable(difficulty, rounds) { mutableStateOf(false) }
    val isResumed = rememberIsResumed()

    val latestDifficulty by rememberUpdatedState(difficulty)
    val latestOnInteraction by rememberUpdatedState(onInteraction)
    val latestOnCompleted by rememberUpdatedState(onCompleted)

    // 250ms continuous energy decay loop. It only runs while the mission is RESUMED and while
    // there is energy to decay; once energy hits zero the loop parks (no state writes/recompositions)
    // until the next tap or shake raises it again.
    val hasEnergy = state.energy > 0
    LaunchedEffect(state.isCompleted, isResumed, hasEnergy) {
        while (isResumed && !state.isCompleted && state.energy > 0) {
            delay(250L)
            state = ShakeMissionEngine.tickDecay(state, decayAmount = 1)
        }
    }

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted && !completionDispatched) {
            completionDispatched = true
            latestOnCompleted()
        }
    }

    // Safe accelerometer listener (handles missing sensor gracefully in emulator/preview).
    // Unregistered while backgrounded so the sensor doesn't keep waking the CPU.
    DisposableEffect(context, isResumed) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (!isResumed || sensorManager == null || accelerometer == null) {
            onDispose {}
        } else {
            var lastShakeAppliedMs = 0L
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val values = event?.values ?: return
                    if (values.size < 3 || state.isCompleted) return
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastShakeAppliedMs < 140L) return
                    val magnitude = sqrt(
                        values[0] * values[0] +
                            values[1] * values[1] +
                            values[2] * values[2]
                    )
                    val updated = ShakeMissionEngine.applyAccelerometerDelta(
                        state = state,
                        magnitude = magnitude,
                        threshold = 13.5f,
                        difficulty = latestDifficulty
                    )
                    if (updated.shakeCount > state.shakeCount) {
                        lastShakeAppliedMs = now
                        state = updated
                        latestOnInteraction()
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (state.energy / 100f).coerceIn(0f, 1f),
        label = "shakeEnergyProgress"
    )
    val barFillColor by animateColorAsState(
        targetValue = when {
            state.energy >= 100 -> palette.success
            state.energy >= 80 -> palette.danger
            else -> palette.primary
        },
        label = "shakeEnergyColor"
    )

    MissionShellScaffold(
        title = "Enerji & Refleks",
        currentRound = 1,
        totalRounds = 1,
        isTestMode = isTestMode,
        lockedVolumePercent = lockedVolumePercent,
        onExitTest = onExitTest,
        showChrome = showChrome
    ) {
        RibbonBanner(
            title = "ENERJİ & REFLEKS",
            leadingIcon = Icons.Rounded.Vibration
        )

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = palette.surfaceSecondary,
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = "Enerji sürekli azalır. %100'e ulaşmak için pembe hedefe hızlı dokun veya telefonu salla!",
                color = palette.textPrimary,
                style = StitchTextStyles.BodyBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            isActive = true,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "%${state.energy}",
                    color = barFillColor,
                    style = StitchTextStyles.ClockMedium.copy(
                        fontSize = 38.sp,
                        letterSpacing = 0.sp
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniBowBadge(
                        text = "Dokunma: ${state.tapCount}",
                        showBow = false,
                        containerColor = palette.surfaceTint,
                        contentColor = palette.textSecondary
                    )
                    MiniBowBadge(
                        text = "Sallama: ${state.shakeCount}",
                        showBow = false,
                        containerColor = palette.surfaceTint,
                        contentColor = palette.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .background(palette.surfaceSecondary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9999.dp))
                        .background(barFillColor)
                )
            }
        }

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = "Hareketli Hedef Alanı",
                color = palette.textSecondary,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (slot in 0 until 3) {
                    val isActive = slot == state.activeSlot
                    val shape = RoundedCornerShape(18.dp)
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 72.dp, minHeight = 88.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = shape,
                                    ambientColor = palette.primary.copy(alpha = 0.45f),
                                    spotColor = palette.primary.copy(alpha = 0.45f)
                                )
                                .clip(shape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(palette.primary, palette.primaryDeep)
                                    )
                                )
                                .clickable(
                                    enabled = !state.isCompleted,
                                    role = Role.Button
                                ) {
                                    latestOnInteraction()
                                    state = ShakeMissionEngine.applyTap(state, difficulty)
                                }
                                .padding(horizontal = 6.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = "DOKUN!",
                                    tint = palette.textInverse,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "DOKUN!",
                                    color = palette.textInverse,
                                    style = StitchTextStyles.Caption.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        val dashColor = palette.shadowPink
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 72.dp, minHeight = 88.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val corner = 18.dp.toPx()
                                drawRoundRect(
                                    color = dashColor,
                                    cornerRadius = CornerRadius(corner, corner),
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(14f, 10f),
                                            0f
                                        )
                                    )
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp),
                                shape = RoundedCornerShape(15.dp),
                                color = palette.surfaceTint.copy(alpha = 0.55f),
                                border = BorderStroke(0.dp, palette.surfaceTint.copy(alpha = 0f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "•",
                                        color = palette.textMuted,
                                        style = StitchTextStyles.H2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
