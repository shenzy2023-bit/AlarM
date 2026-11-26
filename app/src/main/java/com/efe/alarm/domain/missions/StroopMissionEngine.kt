package com.efe.alarm.domain.missions

import kotlin.random.Random

enum class StroopSubMode {
    INK_COLOR,
    WORD_MEANING
}

enum class StroopColor(
    val displayNameTr: String,
    val hexColor: Long,
    val lightHexColor: Long,
    val darkHexColor: Long
) {
    KIRMIZI("KIRMIZI", 0xFFEF4444, 0xFFB91C1C, 0xFFF87171),
    MAVI("MAVİ", 0xFF2563EB, 0xFF1D4ED8, 0xFF60A5FA),
    YESIL("YEŞİL", 0xFF10B981, 0xFF047857, 0xFF34D399),
    MOR("MOR", 0xFF8B5CF6, 0xFF6D28D9, 0xFFC084FC),
    TURUNCU("TURUNCU", 0xFFF97316, 0xFFC2410C, 0xFFFB923C);

    /**
     * Returns the WCAG AA compliant variant of this color for the given theme.
     */
    fun colorHexForTheme(isDark: Boolean): Long = if (isDark) darkHexColor else lightHexColor
}

data class StroopQuestion(
    val subMode: StroopSubMode,
    val wordColor: StroopColor,
    val inkColor: StroopColor,
    val options: List<StroopColor>
)

object StroopMissionEngine {

    fun generateQuestion(
        subMode: StroopSubMode,
        difficulty: MissionDifficulty = MissionDifficulty.MEDIUM,
        random: Random = Random.Default
    ): StroopQuestion {
        val colors = StroopColor.entries
        val wordColor = colors[random.nextInt(colors.size)]
        val inkCandidates = colors.filter { it != wordColor }
        val inkColor = inkCandidates[random.nextInt(inkCandidates.size)]

        val optionCount = when (difficulty) {
            MissionDifficulty.EASY -> 3
            MissionDifficulty.MEDIUM -> 4
            MissionDifficulty.HARD -> 5
        }
        val distractors = colors
            .filter { it != wordColor && it != inkColor }
            .shuffled(random)
            .take((optionCount - 2).coerceAtLeast(0))

        val options = (listOf(wordColor, inkColor) + distractors).shuffled(random)

        return StroopQuestion(
            subMode = subMode,
            wordColor = wordColor,
            inkColor = inkColor,
            options = options
        )
    }

    fun validateChoice(question: StroopQuestion, selectedColor: StroopColor): Boolean {
        return when (question.subMode) {
            StroopSubMode.INK_COLOR -> selectedColor == question.inkColor
            StroopSubMode.WORD_MEANING -> selectedColor == question.wordColor
        }
    }
}
