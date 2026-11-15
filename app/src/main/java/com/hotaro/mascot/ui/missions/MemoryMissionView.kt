package com.hotaro.mascot.ui.missions

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hotaro.mascot.domain.missions.MemoryMissionEngine
import com.hotaro.mascot.domain.missions.MemoryPhase
import com.hotaro.mascot.domain.missions.MissionDifficulty
import com.hotaro.mascot.ui.theme.CoquetteCard
import com.hotaro.mascot.ui.theme.LocalCoquettePalette
import com.hotaro.mascot.ui.theme.MiniBowBadge
import com.hotaro.mascot.ui.theme.RibbonBanner
import com.hotaro.mascot.ui.theme.StitchTextStyles
import kotlinx.coroutines.delay

private fun parseMemoryDifficulty(subMode: String, fallback: MissionDifficulty): MissionDifficulty {
    return when (subMode.trim().lowercase()) {
        "3x3", "easy" -> MissionDifficulty.EASY
        "3x4", "medium" -> MissionDifficulty.MEDIUM
        "4x4", "hard" -> MissionDifficulty.HARD
        else -> fallback
    }
}

@Composable
fun MemoryMissionView(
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
    var selectedGridDifficulty by remember(difficulty, subMode) {
        mutableStateOf(parseMemoryDifficulty(subMode, difficulty))
    }
    var currentRound by remember { mutableIntStateOf(1) }
    var state by remember(selectedGridDifficulty, currentRound) {
        mutableStateOf(MemoryMissionEngine.generateState(selectedGridDifficulty))
    }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    val mistakeTracker = rememberConsecutiveMistakeState()

    LaunchedEffect(state.phase, state.roundResetCount, currentRound, selectedGridDifficulty) {
        if (state.phase == MemoryPhase.MEMORIZE) {
            delay(2000L)
            state = MemoryMissionEngine.startRecall(state)
        }
    }

    MissionShellScaffold(
        title = "Hafıza Matrisi",
        currentRound = currentRound,
        totalRounds = totalRounds,
        isTestMode = isTestMode,
        lockedVolumePercent = lockedVolumePercent,
        onExitTest = onExitTest,
        showChrome = showChrome
    ) {
        MissionSubModeTabs(
            items = listOf(
                MissionDifficulty.EASY to "3x3 Matris",
                MissionDifficulty.MEDIUM to "Orta 3x4",
                MissionDifficulty.HARD to "Usta 4x4"
            ),
            selected = selectedGridDifficulty,
            onSelect = { chosen ->
                onInteraction()
                selectedGridDifficulty = chosen
                feedbackMessage = null
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val phaseTitle = when (state.phase) {
                MemoryPhase.MEMORIZE -> "İZLEME FAZI"
                MemoryPhase.RECALL -> "SEÇİM FAZI"
                MemoryPhase.COMPLETED -> "TAMAMLANDI"
            }
            RibbonBanner(
                title = phaseTitle,
                leadingIcon = Icons.Rounded.Visibility,
                containerColor = if (state.phase == MemoryPhase.MEMORIZE) {
                    palette.primary.copy(alpha = 0.16f)
                } else {
                    palette.surfaceSecondary
                },
                borderColor = if (state.phase == MemoryPhase.MEMORIZE) {
                    palette.primary
                } else {
                    palette.borderSubtle
                }
            )
            MiniBowBadge(
                text = "${state.found.size} / ${state.targets.size}",
                showBow = false,
                containerColor = palette.cardSurface,
                contentColor = palette.primaryDeep
            )
        }

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = palette.surfaceSecondary,
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = when (state.phase) {
                    MemoryPhase.MEMORIZE -> "Parlayan pembe kutuları aklında tut!"
                    MemoryPhase.RECALL -> "Az önce parlayan kutuları seç."
                    MemoryPhase.COMPLETED -> "Tüm kutular doğru bulundu!"
                },
                color = palette.textPrimary,
                style = StitchTextStyles.BodyBold
            )
        }

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0 until state.gridSize.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until state.gridSize.cols) {
                            val index = row * state.gridSize.cols + col
                            val isTarget = index in state.targets
                            val isFound = index in state.found
                            val showGlow = state.phase == MemoryPhase.MEMORIZE && isTarget
                            val showMatched = isFound && state.phase != MemoryPhase.MEMORIZE
                            val shape = RoundedCornerShape(16.dp)

                            val tileColor by animateColorAsState(
                                targetValue = when {
                                    showGlow -> palette.primary
                                    showMatched -> palette.success
                                    else -> palette.surfaceTint
                                },
                                label = "memoryTileBg"
                            )
                            val borderColor = when {
                                showGlow -> palette.primaryDeep
                                showMatched -> palette.success
                                else -> palette.borderSubtle
                            }

                            val tileModifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .then(
                                    if (showGlow) {
                                        Modifier.shadow(
                                            elevation = 10.dp,
                                            shape = shape,
                                            ambientColor = palette.accentCoral,
                                            spotColor = palette.accentCoral
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(shape)
                                .clickable(
                                    enabled = state.phase == MemoryPhase.RECALL && !isFound,
                                    role = Role.Button
                                ) {
                                    onInteraction()
                                    val nextState = MemoryMissionEngine.tapTile(state, index)
                                    if (nextState.roundResetCount > state.roundResetCount) {
                                        state = nextState
                                        feedbackMessage = "Yanlış kutu! Hedef kutular tekrar gösteriliyor."
                                        mistakeTracker.recordMistake(
                                            onVolumeBoost = onVolumeBoost,
                                            onOverdriveVolume = onOverdriveVolume
                                        )
                                    } else if (nextState.phase == MemoryPhase.COMPLETED) {
                                        state = nextState
                                        feedbackMessage = null
                                        mistakeTracker.recordSuccess()
                                        if (currentRound >= totalRounds) {
                                            onCompleted()
                                        } else {
                                            currentRound += 1
                                        }
                                    } else {
                                        state = nextState
                                        feedbackMessage = null
                                    }
                                }

                            Surface(
                                modifier = tileModifier,
                                shape = shape,
                                color = tileColor,
                                border = BorderStroke(
                                    width = if (showGlow || showMatched) 2.dp else 1.dp,
                                    color = borderColor
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        showGlow -> Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Hedef",
                                            tint = palette.textInverse,
                                            modifier = Modifier.size(22.dp)
                                        )

                                        showMatched -> Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Bulundu",
                                            tint = palette.textInverse,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        MissionFeedbackBanner(
            message = feedbackMessage,
            kind = MissionFeedbackKind.ERROR
        )
    }
}
