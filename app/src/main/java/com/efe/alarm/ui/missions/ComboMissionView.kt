package com.efe.alarm.ui.missions

import android.os.SystemClock
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.ComboMissionEngine
import com.efe.alarm.domain.missions.ComboState
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchTextStyles
import kotlinx.coroutines.delay
import kotlin.math.ceil

private fun MissionType.comboStepLabel(index: Int): String = when (this) {
    MissionType.MATH -> "${index + 1}. Matematik"
    MissionType.STROOP -> "${index + 1}. Renk"
    MissionType.MEMORY -> "${index + 1}. Hafıza"
    MissionType.PATTERN -> "${index + 1}. Sıralama"
    MissionType.SHAKE -> "${index + 1}. Enerji"
    MissionType.TYPING -> "${index + 1}. Yazı"
    MissionType.COMBO -> "${index + 1}. Zincir"
}

/**
 * Preserves the 5-step chain (current step + reset counter) across configuration changes so a
 * rotation never restarts the COMBO mission from step 1.
 */
private val ComboStateSaver = listSaver<ComboState, Any>(
    save = { state ->
        listOf(
            state.steps.map { it.name },
            state.currentStepIndex,
            state.lastInteractionMs,
            state.resetCount,
            state.isCompleted
        )
    },
    restore = { values ->
        ComboState(
            steps = (values[0] as List<*>).map { MissionType.valueOf(it as String) },
            currentStepIndex = values[1] as Int,
            lastInteractionMs = values[2] as Long,
            resetCount = values[3] as Int,
            isCompleted = values[4] as Boolean
        )
    }
)

@Composable
fun ComboMissionView(
    difficulty: MissionDifficulty,
    customPhrase: String = "",
    mathOperations: String = "Addition,Subtraction",
    isTestMode: Boolean = false,
    lockedVolumePercent: Int = 100,
    onVolumeBoost: () -> Unit = {},
    onOverdriveVolume: () -> Unit = {},
    onCompleted: () -> Unit,
    onExitTest: () -> Unit = {}
) {
    val palette = LocalCoquettePalette.current
    var state by rememberSaveable(stateSaver = ComboStateSaver) {
        mutableStateOf(ComboMissionEngine.start(SystemClock.elapsedRealtime()))
    }
    var nowTickMs by remember { mutableLongStateOf(state.lastInteractionMs) }
    var resetWarning by remember { mutableStateOf<String?>(null) }
    val isResumed = rememberIsResumed()

    val latestOnOverdrive by rememberUpdatedState(onOverdriveVolume)
    val latestOnCompleted by rememberUpdatedState(onCompleted)

    // Rebase the inactivity anchor when coming back to RESUMED so time spent in background does
    // not count as user inactivity (and cannot instantly reset the chain).
    LaunchedEffect(isResumed) {
        if (isResumed) {
            val now = SystemClock.elapsedRealtime()
            nowTickMs = now
            state = state.copy(lastInteractionMs = now)
        }
    }

    // 20s inactivity watchdog: paused entirely while the mission is not RESUMED.
    LaunchedEffect(state.isCompleted, isResumed) {
        while (isResumed && !state.isCompleted) {
            delay(200L)
            val now = SystemClock.elapsedRealtime()
            nowTickMs = now
            val check = ComboMissionEngine.checkInactivity(
                state = state,
                nowMs = now,
                timeoutMs = ComboMissionEngine.DEFAULT_INACTIVITY_TIMEOUT_MS
            )
            if (check.volumeBoostRequired) {
                state = check.state
                resetWarning = "20 sn hareketsizlik: Zincir sıfırlandı!"
                latestOnOverdrive()
            }
        }
    }

    val elapsedMs = (nowTickMs - state.lastInteractionMs).coerceAtLeast(0L)
    val remainingMs = (ComboMissionEngine.DEFAULT_INACTIVITY_TIMEOUT_MS - elapsedMs)
        .coerceIn(0L, ComboMissionEngine.DEFAULT_INACTIVITY_TIMEOUT_MS)
    val remainingSec = ceil(remainingMs / 1000.0).toInt().coerceIn(0, 20)
    val countdownFraction by animateFloatAsState(
        targetValue = (remainingMs.toFloat() / ComboMissionEngine.DEFAULT_INACTIVITY_TIMEOUT_MS.toFloat())
            .coerceIn(0f, 1f),
        label = "comboInactivityBar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        MissionChromeTopBar(
            title = "Karışık Zincir",
            currentRound = state.currentStepIndex + 1,
            totalRounds = state.totalSteps,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onExitTest = onExitTest,
            stepLabelOverride = "Zincir ${state.currentStepIndex + 1}/${state.totalSteps}"
        )

        LaceDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 5-step stepper header
            CoquetteCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AllInclusive,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Zincir Adımları",
                            color = palette.textPrimary,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "${state.currentStepIndex + 1} / ${state.totalSteps}",
                        color = palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.steps.forEachIndexed { idx, stepType ->
                        val isDone = idx < state.currentStepIndex || state.isCompleted
                        val isCurrent = idx == state.currentStepIndex && !state.isCompleted
                        val pillBg = when {
                            isDone -> palette.success.copy(alpha = if (palette.isDark) 0.24f else 0.14f)
                            isCurrent -> palette.surfaceSecondary
                            else -> palette.surfaceTint
                        }
                        val pillBorder = when {
                            isDone -> palette.success
                            isCurrent -> palette.borderActive
                            else -> palette.borderSubtle
                        }
                        val labelColor = when {
                            isDone -> palette.success
                            isCurrent -> palette.primaryDeep
                            else -> palette.textMuted
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = pillBg,
                            border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, pillBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isDone -> palette.success
                                                isCurrent -> palette.primary
                                                else -> palette.borderSubtle
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = palette.textInverse,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${idx + 1}",
                                            color = if (isCurrent) palette.textInverse else palette.textPrimary,
                                            style = StitchTextStyles.Caption.copy(
                                                fontSize = 9.sp,
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = stepType.comboStepLabel(idx).substringAfter(". "),
                                    color = labelColor,
                                    style = StitchTextStyles.Caption.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 20 sn inactivity countdown bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (remainingSec <= 5) palette.danger else palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "20 sn hareketsizlikte başa döner",
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(fontSize = 11.sp)
                        )
                    }
                    Text(
                        text = "$remainingSec sn",
                        color = if (remainingSec <= 5) palette.danger else palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(9999.dp))
                        .background(palette.surfaceSecondary)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(countdownFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(9999.dp))
                            .background(if (remainingSec <= 5) palette.danger else palette.primary)
                    )
                }
            }

            MissionFeedbackBanner(
                message = resetWarning,
                kind = MissionFeedbackKind.ERROR
            )

            // Embedded single-round step stage
            key(state.currentStepIndex, state.resetCount) {
                val handleInteraction: () -> Unit = {
                    val now = SystemClock.elapsedRealtime()
                    nowTickMs = now
                    resetWarning = null
                    state = ComboMissionEngine.recordInteraction(state, now)
                }
                val handleStepCompleted: () -> Unit = {
                    val now = SystemClock.elapsedRealtime()
                    nowTickMs = now
                    val next = ComboMissionEngine.completeCurrentStep(state, now)
                    state = next
                    if (next.isCompleted) {
                        latestOnCompleted()
                    }
                }

                when (state.currentMission) {
                    MissionType.MATH -> MathMissionView(
                        difficulty = difficulty,
                        rounds = 1,
                        mathOperations = mathOperations,
                        isTestMode = isTestMode,
                        lockedVolumePercent = lockedVolumePercent,
                        onVolumeBoost = onVolumeBoost,
                        onOverdriveVolume = onOverdriveVolume,
                        onCompleted = handleStepCompleted,
                        onExitTest = onExitTest,
                        onInteraction = handleInteraction,
                        showChrome = false
                    )

                    MissionType.STROOP -> StroopMissionView(
                        difficulty = difficulty,
                        rounds = 1,
                        isTestMode = isTestMode,
                        lockedVolumePercent = lockedVolumePercent,
                        onVolumeBoost = onVolumeBoost,
                        onOverdriveVolume = onOverdriveVolume,
                        onCompleted = handleStepCompleted,
                        onExitTest = onExitTest,
                        onInteraction = handleInteraction,
                        showChrome = false
                    )

                    MissionType.MEMORY -> MemoryMissionView(
                        difficulty = difficulty,
                        rounds = 1,
                        isTestMode = isTestMode,
                        lockedVolumePercent = lockedVolumePercent,
                        onVolumeBoost = onVolumeBoost,
                        onOverdriveVolume = onOverdriveVolume,
                        onCompleted = handleStepCompleted,
                        onExitTest = onExitTest,
                        onInteraction = handleInteraction,
                        showChrome = false
                    )

                    MissionType.PATTERN -> PatternMissionView(
                        difficulty = difficulty,
                        rounds = 1,
                        isTestMode = isTestMode,
                        lockedVolumePercent = lockedVolumePercent,
                        onVolumeBoost = onVolumeBoost,
                        onOverdriveVolume = onOverdriveVolume,
                        onCompleted = handleStepCompleted,
                        onExitTest = onExitTest,
                        onInteraction = handleInteraction,
                        showChrome = false
                    )

                    MissionType.SHAKE -> ShakeMissionView(
                        difficulty = difficulty,
                        rounds = 1,
                        isTestMode = isTestMode,
                        lockedVolumePercent = lockedVolumePercent,
                        onCompleted = handleStepCompleted,
                        onExitTest = onExitTest,
                        onInteraction = handleInteraction,
                        showChrome = false
                    )

                    MissionType.TYPING -> TypingMissionView(
                        difficulty = difficulty,
                        rounds = 1,
                        customPhrase = customPhrase,
                        isTestMode = isTestMode,
                        lockedVolumePercent = lockedVolumePercent,
                        onVolumeBoost = onVolumeBoost,
                        onOverdriveVolume = onOverdriveVolume,
                        onCompleted = handleStepCompleted,
                        onExitTest = onExitTest,
                        onInteraction = handleInteraction,
                        showChrome = false
                    )

                    MissionType.COMBO -> Unit
                }
            }
        }
    }
}
