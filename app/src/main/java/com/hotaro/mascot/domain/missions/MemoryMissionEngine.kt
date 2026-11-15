package com.hotaro.mascot.domain.missions

import kotlin.random.Random

enum class MemoryGridSize(val rows: Int, val cols: Int) {
    GRID_3X3(3, 3),
    GRID_3X4(3, 4),
    GRID_4X4(4, 4);

    val totalCells: Int get() = rows * cols
}

enum class MemoryPhase {
    MEMORIZE,
    RECALL,
    COMPLETED
}

data class MemoryState(
    val gridSize: MemoryGridSize,
    val targets: Set<Int>,
    val found: Set<Int> = emptySet(),
    val phase: MemoryPhase = MemoryPhase.MEMORIZE,
    val roundResetCount: Int = 0
)

object MemoryMissionEngine {

    fun generateState(
        difficulty: MissionDifficulty,
        random: Random = Random.Default
    ): MemoryState {
        val (gridSize, targetCount) = when (difficulty) {
            MissionDifficulty.EASY -> MemoryGridSize.GRID_3X3 to 3
            MissionDifficulty.MEDIUM -> MemoryGridSize.GRID_3X4 to 5
            MissionDifficulty.HARD -> MemoryGridSize.GRID_4X4 to 6
        }
        val targets = (0 until gridSize.totalCells)
            .shuffled(random)
            .take(targetCount)
            .toSet()

        return MemoryState(
            gridSize = gridSize,
            targets = targets,
            found = emptySet(),
            phase = MemoryPhase.MEMORIZE,
            roundResetCount = 0
        )
    }

    fun startRecall(state: MemoryState): MemoryState {
        if (state.phase != MemoryPhase.MEMORIZE) return state
        return state.copy(phase = MemoryPhase.RECALL)
    }

    fun tapTile(state: MemoryState, index: Int): MemoryState {
        if (state.phase != MemoryPhase.RECALL) return state
        if (index !in 0 until state.gridSize.totalCells) return state

        return if (index in state.targets) {
            val updatedFound = state.found + index
            val nextPhase = if (updatedFound == state.targets) {
                MemoryPhase.COMPLETED
            } else {
                MemoryPhase.RECALL
            }
            state.copy(found = updatedFound, phase = nextPhase)
        } else {
            state.copy(
                found = emptySet(),
                phase = MemoryPhase.MEMORIZE,
                roundResetCount = state.roundResetCount + 1
            )
        }
    }
}
