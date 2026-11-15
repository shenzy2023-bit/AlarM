package com.hotaro.mascot.domain.missions

import kotlin.random.Random

data class ShakeState(
    val energy: Int = 0,
    val activeSlot: Int = 0,
    val tapCount: Int = 0,
    val shakeCount: Int = 0,
    val isCompleted: Boolean = energy >= 100
)

object ShakeMissionEngine {

    private const val SLOT_COUNT = 3

    fun tickDecay(energy: Int, decayAmount: Int = 1): Int {
        val safeDecay = decayAmount.coerceAtLeast(0)
        return (energy - safeDecay).coerceIn(0, 100)
    }

    fun tickDecay(state: ShakeState, decayAmount: Int = 1): ShakeState {
        if (state.isCompleted) return state
        val nextEnergy = tickDecay(state.energy, decayAmount)
        return state.copy(
            energy = nextEnergy,
            isCompleted = nextEnergy >= 100
        )
    }

    fun applyTap(
        energy: Int,
        difficulty: MissionDifficulty,
        currentSlot: Int = 0,
        random: Random = Random.Default
    ): ShakeState {
        val gain = when (difficulty) {
            MissionDifficulty.EASY -> 18
            MissionDifficulty.MEDIUM -> 14
            MissionDifficulty.HARD -> 10
        }
        val nextEnergy = (energy.coerceIn(0, 100) + gain).coerceAtMost(100)
        val nextSlot = nextSlot(currentSlot, random)
        return ShakeState(
            energy = nextEnergy,
            activeSlot = nextSlot,
            tapCount = 1,
            isCompleted = nextEnergy >= 100
        )
    }

    fun applyTap(
        state: ShakeState,
        difficulty: MissionDifficulty,
        random: Random = Random.Default
    ): ShakeState {
        val stepped = applyTap(state.energy, difficulty, state.activeSlot, random)
        return state.copy(
            energy = stepped.energy,
            activeSlot = stepped.activeSlot,
            tapCount = state.tapCount + 1,
            isCompleted = stepped.isCompleted
        )
    }

    fun applyAccelerometerDelta(
        state: ShakeState,
        magnitude: Float,
        threshold: Float = 13.5f,
        difficulty: MissionDifficulty = MissionDifficulty.MEDIUM
    ): ShakeState {
        if (magnitude <= threshold) return state
        val gain = when (difficulty) {
            MissionDifficulty.EASY -> 15
            MissionDifficulty.MEDIUM -> 12
            MissionDifficulty.HARD -> 8
        }
        val nextEnergy = (state.energy.coerceIn(0, 100) + gain).coerceAtMost(100)
        return state.copy(
            energy = nextEnergy,
            shakeCount = state.shakeCount + 1,
            isCompleted = nextEnergy >= 100
        )
    }

    private fun nextSlot(currentSlot: Int, random: Random): Int {
        val normalized = currentSlot.coerceIn(0, SLOT_COUNT - 1)
        val candidates = (0 until SLOT_COUNT).filter { it != normalized }
        return candidates[random.nextInt(candidates.size)]
    }
}
