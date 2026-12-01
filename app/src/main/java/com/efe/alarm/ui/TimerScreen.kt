package com.efe.alarm.ui

import android.content.Intent
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.StrictClockApplication
import com.efe.alarm.service.TimerManager
import com.efe.alarm.service.TimerService
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TimerScreen() {
    val context = LocalContext.current
    val palette = LocalCoquettePalette.current

    val timeRemaining by TimerManager.timeRemaining.collectAsState()
    val isRunning by TimerManager.isRunning.collectAsState()
    val isCompleted by TimerManager.isCompleted.collectAsState()
    val maxTime by TimerManager.maxTime.collectAsState()
    // When true, the running-timer UI is hidden instantly (no animation).
    var hideTimerBox by rememberSaveable { mutableStateOf(false) }

    val prefsRepo = remember(context) {
        (context.applicationContext as? StrictClockApplication)?.userPreferencesRepository
    }
    LaunchedEffect(prefsRepo) {
        prefsRepo?.let { repo ->
            withContext(Dispatchers.IO) {
                repo.migrateLegacyStrictClockPrefsIfNeeded()
            }
        }
    }
    val useKeyboardTimeInput by (prefsRepo?.useKeyboardTimeInputFlow ?: flowOf(false))
        .collectAsState(initial = false)
    val initialHour by (prefsRepo?.timerHourFlow ?: flowOf(0)).collectAsState(initial = 0)
    val initialMinute by (prefsRepo?.timerMinuteFlow ?: flowOf(15)).collectAsState(initial = 15)

    // Precomputed unit-circle lookup tables: the ring Canvas would otherwise run cos()/sin()
    // for ~360 points on every animation frame.
    val cosTable = remember { FloatArray(361) { degree -> cos(Math.toRadians(degree.toDouble())).toFloat() } }
    val sinTable = remember { FloatArray(361) { degree -> sin(Math.toRadians(degree.toDouble())).toFloat() } }
    val radiansTable = remember { FloatArray(361) { degree -> Math.toRadians(degree.toDouble()).toFloat() } }

    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )

    var showTimePickerDialog by remember { mutableStateOf(false) }

    if (showTimePickerDialog) {
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = {
                Text(
                    text = "Zamanlayıcıyı Ayarla",
                    style = StitchTextStyles.H2,
                    color = palette.textPrimary
                )
            },
            text = {
                val colors = TimePickerDefaults.colors(
                    clockDialColor = palette.surfaceSecondary,
                    selectorColor = palette.primary,
                    containerColor = palette.background,
                    periodSelectorBorderColor = palette.borderSubtle,
                    periodSelectorSelectedContainerColor = palette.surfaceSecondary,
                    periodSelectorSelectedContentColor = palette.primaryDeep,
                    timeSelectorSelectedContainerColor = palette.surfaceSecondary,
                    timeSelectorSelectedContentColor = palette.primaryDeep,
                    timeSelectorUnselectedContainerColor = palette.surfaceTint,
                    timeSelectorUnselectedContentColor = palette.textPrimary
                )
                if (useKeyboardTimeInput) {
                    TimeInput(state = timePickerState, colors = colors)
                } else {
                    TimePicker(state = timePickerState, colors = colors)
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text(
                        text = "Tamam",
                        style = StitchTextStyles.BodyBold,
                        color = palette.primary
                    )
                }
            },
            containerColor = palette.cardSurface
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        val pagerState = rememberPagerState(pageCount = { 2 })
        val coroutineScope = rememberCoroutineScope()

        fun startTimerWithDuration(totalMs: Long) {
            if (totalMs <= 0L) return
            hideTimerBox = false
            val intent = Intent(context, TimerService::class.java).apply {
                action = TimerService.ACTION_START
                putExtra(TimerService.EXTRA_DURATION_MS, totalMs)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        Surface(
            shape = CircleShape,
            color = palette.surfaceSecondary,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(48.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val halfWidth = maxWidth / 2
                val offset by animateDpAsState(
                    targetValue = if (pagerState.currentPage == 0) 0.dp else halfWidth,
                    label = "capsule_offset"
                )

                Box(
                    modifier = Modifier
                        .offset(x = offset)
                        .width(halfWidth)
                        .fillMaxHeight()
                        .padding(4.dp)
                        .background(palette.primary, CircleShape)
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { coroutineScope.launch { pagerState.animateScrollToPage(0) } },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Zamanlayıcı",
                            style = StitchTextStyles.BodyBold.copy(fontSize = 14.sp),
                            color = if (pagerState.currentPage == 0) palette.textInverse else palette.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { coroutineScope.launch { pagerState.animateScrollToPage(1) } },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Kronometre",
                            style = StitchTextStyles.BodyBold.copy(fontSize = 14.sp),
                            color = if (pagerState.currentPage == 1) palette.textInverse else palette.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            if (page == 0) {
                AnimatedContent(
                    targetState = (!isRunning && timeRemaining == 0L) || hideTimerBox,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        val morphicAlpha = spring<Float>(stiffness = Spring.StiffnessLow)
                        val morphicScale = spring<Float>(
                            dampingRatio = 0.75f,
                            stiffness = Spring.StiffnessLow
                        )

                        (fadeIn(morphicAlpha) + scaleIn(morphicScale, initialScale = 0.85f)) togetherWith
                            (fadeOut(morphicAlpha) + scaleOut(morphicScale, targetScale = 0.85f)) using SizeTransform { _, _ ->
                            spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow)
                        }
                    },
                    label = "timer_state"
                ) { isSetupState ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isSetupState) {
                            Spacer(modifier = Modifier.weight(1f))

                            if (isCompleted) {
                                TimerCompletionBanner(
                                    onRestart = {
                                        startTimerWithDuration(
                                            if (maxTime > 0L) maxTime else 15 * 60_000L
                                        )
                                    },
                                    onDismiss = { TimerManager.setCompleted(false) }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }

                            val h = timePickerState.hour
                            val m = timePickerState.minute
                            val timeStr = if (h > 0) String.format("%02d:%02d:00", h, m) else String.format("%02d:00", m)

                            Text(
                                text = timeStr,
                                style = StitchTextStyles.ClockHero.copy(
                                    fontSize = 72.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = palette.textPrimary
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // Pill FAB for start and setup
                            val startInteractionSource = remember { MutableInteractionSource() }
                            val setupInteractionSource = remember { MutableInteractionSource() }
                            val isStartPressed by startInteractionSource.collectIsPressedAsState()
                            val isSetupPressed by setupInteractionSource.collectIsPressedAsState()
                            val isPressed = isStartPressed || isSetupPressed
                            val cornerRadius by animateDpAsState(
                                targetValue = if (isPressed) 16.dp else 50.dp,
                                label = "pill_shape"
                            )

                            Surface(
                                shape = RoundedCornerShape(cornerRadius),
                                color = palette.primary,
                                modifier = Modifier
                                    .padding(bottom = 64.dp)
                                    .height(88.dp)
                                    .width(200.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            val totalMs = (h * 60 * 60 + m * 60) * 1000L
                                            if (totalMs > 0) {
                                                prefsRepo?.let { repo ->
                                                    coroutineScope.launch(Dispatchers.IO) {
                                                        repo.saveTimerTime(h, m)
                                                    }
                                                }
                                                startTimerWithDuration(totalMs)
                                            }
                                        },
                                        interactionSource = startInteractionSource,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        Icon(
                                            Icons.Default.PlayArrow,
                                            contentDescription = "Başlat",
                                            tint = palette.textInverse,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight(0.5f)
                                            .width(2.dp)
                                            .background(palette.textInverse.copy(alpha = 0.5f))
                                    )

                                    IconButton(
                                        onClick = { showTimePickerDialog = true },
                                        interactionSource = setupInteractionSource,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        Icon(
                                            Icons.Default.Alarm,
                                            contentDescription = "Süre Ayarla",
                                            tint = palette.textInverse,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                shape = RoundedCornerShape(32.dp),
                                color = palette.cardSurface
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val maxMins = maxTime / 60000
                                        Text(
                                            text = "${maxMins} dk zamanlayıcı",
                                            style = StitchTextStyles.H2.copy(fontSize = 22.sp),
                                            color = palette.textPrimary
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = palette.surfaceSecondary,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            IconButton(onClick = {
                                                val intent = Intent(context, TimerService::class.java)
                                                intent.action = TimerService.ACTION_STOP
                                                context.startService(intent)
                                                hideTimerBox = true
                                            }) {
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = "Kapat",
                                                    tint = palette.textSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(32.dp))

                                    Box(
                                        modifier = Modifier.size(280.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val progress = if (maxTime > 0) timeRemaining.toFloat() / maxTime.toFloat() else 0f
                                        val trackColor = palette.primarySoft
                                        val progressColor = palette.primary

                                        val infiniteTransition = rememberInfiniteTransition(label = "wave")
                                        val wavePhase by infiniteTransition.animateFloat(
                                            initialValue = 0f,
                                            targetValue = 2f * PI.toFloat(),
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(4000, easing = LinearEasing),
                                                repeatMode = RepeatMode.Restart
                                            ),
                                            label = "wave_phase"
                                        )

                                        val bgPath = remember { Path() }
                                        val progressPath = remember { Path() }

                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val centerX = size.width / 2f
                                            val centerY = size.height / 2f
                                            val strokeWidth = 16.dp.toPx()
                                            val radius = size.minDimension / 2f - strokeWidth
                                            val waveAmplitude = 8.dp.toPx()
                                            val waveFrequency = 6f

                                            bgPath.reset()
                                            for (i in 0..360) {
                                                val unitIndex = i % 360
                                                val angle = radiansTable[unitIndex]
                                                val wave = sin(waveFrequency * angle + wavePhase) * waveAmplitude
                                                val r = radius + wave
                                                val x = centerX + r * cosTable[unitIndex]
                                                val y = centerY + r * sinTable[unitIndex]
                                                if (i == 0) bgPath.moveTo(x, y) else bgPath.lineTo(x, y)
                                            }
                                            bgPath.close()
                                            drawPath(
                                                bgPath,
                                                color = trackColor.copy(alpha = 0.5f),
                                                style = Stroke(
                                                    width = strokeWidth,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round
                                                )
                                            )

                                            if (progress > 0f) {
                                                progressPath.reset()
                                                val sweepDegrees = (360f * progress).toInt()
                                                for (i in 0..sweepDegrees) {
                                                    // Angle is -90 + i degrees; the table is indexed from 0°.
                                                    val unitIndex = (i + 270) % 360
                                                    val angle = radiansTable[unitIndex]
                                                    val wave = sin(waveFrequency * angle + wavePhase) * waveAmplitude
                                                    val r = radius + wave
                                                    val x = centerX + r * cosTable[unitIndex]
                                                    val y = centerY + r * sinTable[unitIndex]
                                                    if (i == 0) progressPath.moveTo(x, y) else progressPath.lineTo(x, y)
                                                }
                                                drawPath(
                                                    progressPath,
                                                    color = progressColor,
                                                    style = Stroke(
                                                        width = strokeWidth,
                                                        cap = StrokeCap.Round,
                                                        join = StrokeJoin.Round
                                                    )
                                                )
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            val seconds = (timeRemaining / 1000) % 60
                                            val minutes = (timeRemaining / (1000 * 60)) % 60
                                            val hours = (timeRemaining / (1000 * 60 * 60))

                                            val timeStr = if (hours > 0) {
                                                String.format("%02d:%02d:%02d", hours, minutes, seconds)
                                            } else {
                                                String.format("%d:%02d", minutes, seconds)
                                            }
                                            Text(
                                                text = timeStr,
                                                style = StitchTextStyles.ClockHero.copy(
                                                    fontSize = 72.sp,
                                                    fontWeight = FontWeight.Normal
                                                ),
                                                color = palette.textPrimary
                                            )

                                            IconButton(onClick = {
                                                val intent = Intent(context, TimerService::class.java)
                                                intent.action = TimerService.ACTION_RESET
                                                context.startService(intent)
                                            }) {
                                                Icon(
                                                    Icons.Default.Refresh,
                                                    contentDescription = "Sıfırla",
                                                    tint = palette.textSecondary,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(48.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val playPauseColor = if (isRunning) palette.surfaceSecondary else palette.primary
                                        val playPauseIconColor = if (isRunning) palette.primaryDeep else palette.textInverse

                                        Button(
                                            onClick = {
                                                val intent = Intent(context, TimerService::class.java)
                                                intent.action = if (isRunning) TimerService.ACTION_PAUSE else TimerService.ACTION_RESUME
                                                context.startService(intent)
                                            },
                                            modifier = Modifier
                                                .width(160.dp)
                                                .height(80.dp),
                                            shape = RoundedCornerShape(32.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = playPauseColor,
                                                contentColor = playPauseIconColor
                                            )
                                        ) {
                                            Icon(
                                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (isRunning) "Duraklat" else "Devam Et",
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(32.dp))
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                StopwatchTabContent()
            }
        }
    }
}

/**
 * Completion banner shown after the countdown reaches zero. Keeps the expired timer visible so the
 * user can restart it or dismiss it deliberately instead of having it vanish silently.
 */
@Composable
private fun TimerCompletionBanner(
    onRestart: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceSecondary,
        border = BorderStroke(1.5.dp, palette.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Süre Doldu!" + palette.bowSuffix,
                style = StitchTextStyles.H2.copy(fontSize = 22.sp),
                color = palette.primaryDeep
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Zamanlayıcı tamamlandı. Yeniden başlatabilir veya kapatabilirsin.",
                style = StitchTextStyles.Caption,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRestart,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.textInverse
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yeniden Başlat",
                        style = StitchTextStyles.BodyBold,
                        color = palette.textInverse
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Kapat",
                        style = StitchTextStyles.BodyBold,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}
