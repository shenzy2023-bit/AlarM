package com.efe.alarm.ui.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.PatternMissionEngine
import com.efe.alarm.domain.missions.PatternState
import com.efe.alarm.domain.missions.PatternSubMode
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles

private fun parsePatternSubMode(raw: String): PatternSubMode = when (raw.trim().lowercase()) {
    "descending", "desc", "buyukten_kucuge" -> PatternSubMode.DESCENDING
    "evens", "even", "cift", "cift_sayilar" -> PatternSubMode.EVENS
    else -> PatternSubMode.ASCENDING
}

/** Preserves grid ordering + tap progress across configuration changes. */
private val PatternStateSaver = listSaver<PatternState, Any>(
    save = { state ->
        listOf(
            state.numbers,
            state.expectedSequence,
            state.nextIndex,
            state.wrongAttempts
        )
    },
    restore = { values ->
        PatternState(
            numbers = (values[0] as List<*>).map { it as Int },
            expectedSequence = (values[1] as List<*>).map { it as Int },
            nextIndex = values[2] as Int,
            wrongAttempts = values[3] as Int
        )
    }
)

@Composable
fun PatternMissionView(
    difficulty: MissionDifficulty,
    rounds: Int,
    subMode: String = "default",
    isTestMode: Boolean = false,
    lockedVolumePercent: Int = 100,
    onVolumeBoost: () -> Unit = {},
    onOverdriveVolume: () -> Unit = {},
    onCompleted: () -> Unit,
    onExitTest: () -> Unit = {},
    onInteraction: () -> Unit = {},
    showChrome: Boolean = true
) {
    val palette = LocalCoquettePalette.current
    val totalRounds = rounds.coerceAtLeast(1)
    val generateStateFor = { mode: PatternSubMode ->
        PatternMissionEngine.generateState(
            subMode = mode,
            difficulty = difficulty
        )
    }
    var activeSubMode by rememberSaveable(subMode) { mutableStateOf(parsePatternSubMode(subMode)) }
    var currentRound by rememberSaveable { mutableIntStateOf(1) }
    var state by rememberSaveable(stateSaver = PatternStateSaver) {
        mutableStateOf(generateStateFor(activeSubMode))
    }
    var warningMessage by remember { mutableStateOf<String?>(null) }
    val mistakeTracker = rememberConsecutiveMistakeState()
    val haptics = rememberMissionHaptics()

    val completedSet = remember(state.expectedSequence, state.nextIndex) {
        state.expectedSequence.take(state.nextIndex).toSet()
    }

    MissionShellScaffold(
        title = "Sıralı Dokunuş",
        currentRound = currentRound,
        totalRounds = totalRounds,
        isTestMode = isTestMode,
        lockedVolumePercent = lockedVolumePercent,
        onExitTest = onExitTest,
        showChrome = showChrome
    ) {
        MissionSubModeTabs(
            items = listOf(
                PatternSubMode.ASCENDING to "Küçükten Büyüğe",
                PatternSubMode.DESCENDING to "Büyükten Küçüğe",
                PatternSubMode.EVENS to "Çift Sayılar"
            ),
            selected = activeSubMode,
            onSelect = { selected ->
                onInteraction()
                activeSubMode = selected
                state = generateStateFor(selected)
                warningMessage = null
            }
        )

        val modeLabel = when (activeSubMode) {
            PatternSubMode.ASCENDING -> "Sıralı Dokunuş • Küçükten Büyüğe"
            PatternSubMode.DESCENDING -> "Sıralı Dokunuş • Büyükten Küçüğe"
            PatternSubMode.EVENS -> "ÇİFT SAYILARI SEÇ"
        }
        RibbonBanner(title = modeLabel, leadingIcon = Icons.Rounded.GridView)

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = palette.surfaceSecondary,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (activeSubMode) {
                            PatternSubMode.ASCENDING -> "Sayıları küçükten büyüğe sırayla seç"
                            PatternSubMode.DESCENDING -> "Sayıları büyükten küçüğe sırayla seç"
                            PatternSubMode.EVENS -> "Yalnızca çift sayıları küçükten büyüğe seç"
                        },
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val targetCue = when (activeSubMode) {
                        PatternSubMode.ASCENDING -> "Sıradaki hedef: Kalan en küçük sayı"
                        PatternSubMode.DESCENDING -> "Sıradaki hedef: Kalan en büyük sayı"
                        PatternSubMode.EVENS -> "Sıradaki hedef: Kalan en küçük çift sayı"
                    }
                    Text(
                        text = targetCue,
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                MiniBowBadge(
                    text = "${state.nextIndex} / ${state.expectedSequence.size}",
                    showBow = false,
                    containerColor = palette.cardSurface,
                    contentColor = palette.primaryDeep
                )
            }
        }

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            val rows = state.numbers.chunked(3)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { rowNumbers ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowNumbers.forEach { number ->
                            val isDone = number in completedSet
                            val shape = RoundedCornerShape(16.dp)
                            val tileColor = if (isDone) {
                                palette.success.copy(alpha = if (palette.isDark) 0.24f else 0.14f)
                            } else {
                                palette.surfaceTint
                            }
                            val tileBorder = if (isDone) {
                                palette.success.copy(alpha = 0.6f)
                            } else {
                                palette.borderSubtle
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 68.dp)
                                    .clip(shape)
                                    .clickable(
                                        enabled = !isDone,
                                        role = Role.Button
                                    ) {
                                        onInteraction()
                                        val result = PatternMissionEngine.tapNumber(state, number)
                                        state = result.newState
                                        if (result.isCorrect) {
                                            warningMessage = null
                                            mistakeTracker.recordSuccess()
                                            if (result.isCompleted) {
                                                if (currentRound >= totalRounds) {
                                                    onCompleted()
                                                } else {
                                                    currentRound += 1
                                                    state = generateStateFor(activeSubMode)
                                                }
                                            }
                                        } else {
                                            warningMessage = "Hatalı Dokunuş! Izgara yeniden karıştırıldı."
                                            haptics.mistake()
                                            mistakeTracker.recordMistake(
                                                onVolumeBoost = onVolumeBoost,
                                                onOverdriveVolume = onOverdriveVolume
                                            )
                                        }
                                    },
                                shape = shape,
                                color = tileColor,
                                border = BorderStroke(if (isDone) 1.5.dp else 1.dp, tileBorder)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Tamamlandı",
                                                tint = palette.success,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = number.toString(),
                                                color = palette.success,
                                                style = StitchTextStyles.H2.copy(
                                                    fontFeatureSettings = "tnum",
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = number.toString(),
                                            color = palette.textPrimary,
                                            style = StitchTextStyles.H2.copy(
                                                fontSize = 22.sp,
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - rowNumbers.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        MissionFeedbackBanner(
            message = warningMessage,
            kind = MissionFeedbackKind.ERROR
        )
    }
}
