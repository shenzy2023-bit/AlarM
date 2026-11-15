package com.hotaro.mascot.domain.missions

import kotlin.random.Random

enum class PatternSubMode {
    ASCENDING,
    DESCENDING,
    EVENS
}

data class PatternState(
    val numbers: List<Int>,
    val expectedSequence: List<Int>,
    val nextIndex: Int = 0,
    val wrongAttempts: Int = 0
)

data class PatternTapResult(
    val newState: PatternState,
    val isCorrect: Boolean,
    val isCompleted: Boolean,
    val reshuffled: Boolean
)

object PatternMissionEngine {

    fun gridCountFor(difficulty: MissionDifficulty): Int = when (difficulty) {
        MissionDifficulty.EASY -> 6
        MissionDifficulty.MEDIUM -> 9
        MissionDifficulty.HARD -> 12
    }

    fun generateState(
        subMode: PatternSubMode,
        difficulty: MissionDifficulty = MissionDifficulty.EASY,
        random: Random = Random.Default
    ): PatternState {
        val count = gridCountFor(difficulty)
        val maxVal = when (difficulty) {
            MissionDifficulty.EASY -> 30
            MissionDifficulty.MEDIUM -> 60
            MissionDifficulty.HARD -> 99
        }

        val numbers = when (subMode) {
            PatternSubMode.ASCENDING, PatternSubMode.DESCENDING -> {
                (1..maxVal).shuffled(random).take(count)
            }

            PatternSubMode.EVENS -> {
                val evenTargetCount = count / 2
                val oddTargetCount = count - evenTargetCount
                val evens = (2..maxVal step 2).toList().shuffled(random).take(evenTargetCount)
                val odds = (1..maxVal step 2).toList().shuffled(random).take(oddTargetCount)
                (evens + odds).shuffled(random)
            }
        }

        val expected = when (subMode) {
            PatternSubMode.ASCENDING -> numbers.sorted()
            PatternSubMode.DESCENDING -> numbers.sortedDescending()
            PatternSubMode.EVENS -> numbers.filter { it % 2 == 0 }.sorted()
        }

        return PatternState(
            numbers = numbers,
            expectedSequence = expected,
            nextIndex = 0,
            wrongAttempts = 0
        )
    }

    fun tapNumber(
        state: PatternState,
        tapped: Int,
        random: Random = Random.Default
    ): PatternTapResult {
        if (state.nextIndex >= state.expectedSequence.size) {
            return PatternTapResult(
                newState = state,
                isCorrect = false,
                isCompleted = true,
                reshuffled = false
            )
        }

        val expected = state.expectedSequence[state.nextIndex]
        if (tapped == expected) {
            val nextIdx = state.nextIndex + 1
            val completed = nextIdx >= state.expectedSequence.size
            return PatternTapResult(
                newState = state.copy(nextIndex = nextIdx),
                isCorrect = true,
                isCompleted = completed,
                reshuffled = false
            )
        }

        val reshuffledNumbers = reshuffleDifferent(state.numbers, random)
        val newState = state.copy(
            numbers = reshuffledNumbers,
            wrongAttempts = state.wrongAttempts + 1
        )
        return PatternTapResult(
            newState = newState,
            isCorrect = false,
            isCompleted = false,
            reshuffled = true
        )
    }

    private fun reshuffleDifferent(numbers: List<Int>, random: Random): List<Int> {
        if (numbers.distinct().size < 2) return numbers
        var candidate = numbers.shuffled(random)
        var attempts = 0
        while (candidate == numbers && attempts < 10) {
            candidate = numbers.shuffled(random)
            attempts++
        }
        if (candidate == numbers) {
            candidate = numbers.drop(1) + numbers.first()
        }
        return candidate
    }
}
