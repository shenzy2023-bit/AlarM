package com.hotaro.mascot.domain.missions

data class ComboState(
    val steps: List<MissionType> = ComboMissionEngine.COMBO_SEQUENCE,
    val currentStepIndex: Int = 0,
    val lastInteractionMs: Long = 0L,
    val resetCount: Int = 0,
    val isCompleted: Boolean = false
) {
    val currentMission: MissionType
        get() = steps[currentStepIndex.coerceIn(0, steps.lastIndex)]

    val totalSteps: Int
        get() = steps.size
}

data class ComboInactivityResult(
    val state: ComboState,
    val volumeBoostRequired: Boolean
)

object ComboMissionEngine {

    const val DEFAULT_INACTIVITY_TIMEOUT_MS: Long = 20_000L

    val COMBO_SEQUENCE: List<MissionType> = listOf(
        MissionType.MATH,
        MissionType.STROOP,
        MissionType.MEMORY,
        MissionType.PATTERN,
        MissionType.SHAKE
    )

    fun start(nowMs: Long = 0L): ComboState {
        return ComboState(
            steps = COMBO_SEQUENCE,
            currentStepIndex = 0,
            lastInteractionMs = nowMs,
            resetCount = 0,
            isCompleted = false
        )
    }

    fun recordInteraction(state: ComboState, nowMs: Long): ComboState {
        return state.copy(lastInteractionMs = nowMs)
    }

    fun completeCurrentStep(state: ComboState, nowMs: Long): ComboState {
        if (state.isCompleted) return state
        return if (state.currentStepIndex >= state.steps.lastIndex) {
            state.copy(
                lastInteractionMs = nowMs,
                isCompleted = true
            )
        } else {
            state.copy(
                currentStepIndex = state.currentStepIndex + 1,
                lastInteractionMs = nowMs
            )
        }
    }

    fun checkInactivity(
        state: ComboState,
        nowMs: Long,
        timeoutMs: Long = DEFAULT_INACTIVITY_TIMEOUT_MS
    ): ComboInactivityResult {
        if (state.isCompleted) {
            return ComboInactivityResult(state = state, volumeBoostRequired = false)
        }
        return if (nowMs - state.lastInteractionMs >= timeoutMs) {
            val resetState = state.copy(
                currentStepIndex = 0,
                lastInteractionMs = nowMs,
                resetCount = state.resetCount + 1
            )
            ComboInactivityResult(state = resetState, volumeBoostRequired = true)
        } else {
            ComboInactivityResult(state = state, volumeBoostRequired = false)
        }
    }
}
