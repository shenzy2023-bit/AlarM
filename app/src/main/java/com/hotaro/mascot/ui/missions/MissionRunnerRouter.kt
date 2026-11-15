package com.hotaro.mascot.ui.missions

import androidx.compose.runtime.Composable
import com.hotaro.mascot.domain.missions.MissionDifficulty
import com.hotaro.mascot.domain.missions.MissionType

/**
 * Top-level Compose router dispatching one of the 7 Stitch cognitive/reflex missions.
 */
@Composable
fun MissionRunnerScreen(
    missionType: MissionType,
    difficulty: MissionDifficulty,
    rounds: Int,
    subMode: String = "default",
    customPhrase: String = "",
    mathOperations: String = "Addition,Subtraction",
    isTestMode: Boolean = false,
    lockedVolumePercent: Int = 100,
    onVolumeBoost: () -> Unit = {},
    onOverdriveVolume: () -> Unit = {},
    onCompleted: () -> Unit,
    onExitTest: () -> Unit = {}
) {
    when (missionType) {
        MissionType.MATH -> MathMissionView(
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            mathOperations = mathOperations,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )

        MissionType.TYPING -> TypingMissionView(
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            customPhrase = customPhrase,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )

        MissionType.PATTERN -> PatternMissionView(
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )

        MissionType.MEMORY -> MemoryMissionView(
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )

        MissionType.STROOP -> StroopMissionView(
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )

        MissionType.SHAKE -> ShakeMissionView(
            difficulty = difficulty,
            rounds = rounds,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )

        MissionType.COMBO -> ComboMissionView(
            difficulty = difficulty,
            customPhrase = customPhrase,
            mathOperations = mathOperations,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleted,
            onExitTest = onExitTest
        )
    }
}
