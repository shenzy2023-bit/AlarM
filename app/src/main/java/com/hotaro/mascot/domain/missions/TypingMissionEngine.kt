package com.hotaro.mascot.domain.missions

import kotlin.random.Random

enum class TypingSubMode {
    SENTENCES,
    CAPTCHA,
    UNSCRAMBLE
}

enum class CharStatus {
    MATCH,
    MISMATCH,
    PENDING
}

data class TypingQuestion(
    val subMode: TypingSubMode,
    val targetText: String,
    val scrambledWords: List<String> = emptyList()
)

object TypingMissionEngine {

    private const val CAPTCHA_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    private val easyAffirmations = listOf(
        "Güne zinde ve hazır başlıyorum.",
        "Sabahın ilk ışığıyla uyanıyorum.",
        "Bugün odaklanmak çok kolay.",
        "Küçük adımlar büyük fark yaratır.",
        "Derin bir nefes alıp kalkıyorum."
    )

    private val mediumAffirmations = listOf(
        "Zihnim açık ve bugünkü hedeflerime hazırım.",
        "Erken kalkmak bana sakin bir sabah kazandırır.",
        "Ertelemeyi bırakıp hemen harekete geçiyorum.",
        "Düzenli alışkanlıklar günümü daha verimli kılar.",
        "Sabah sessizliğinde kendime zaman ayırıyorum."
    )

    private val hardAffirmations = listOf(
        "Bugün planladığım işleri sakin ve kararlı biçimde tamamlayacağım.",
        "Her yeni sabah taze bir başlangıç ve yeni bir fırsattır.",
        "Disiplinli davranmak kendime verdiğim en değerli sözlerden biridir.",
        "Yataktan kararlılıkla kalktım ve günümün kontrolü tamamen bende.",
        "Sabahın erken saatlerinde kurduğum düzen tüm günüme huzur getirir."
    )

    private val easyUnscramblePhrases = listOf(
        "Güne zinde ve hazır başlıyorum",
        "Bugün odaklanmak benim için kolay",
        "Erken kalkıp hemen harekete geçiyorum"
    )

    private val mediumUnscramblePhrases = listOf(
        "Sabahın sessizliğinde kendime güzel vakit ayırıyorum",
        "Düzenli alışkanlıklar günümü her zaman güzelleştirir",
        "Zihnim açık ve bugünkü hedeflerime tamamen hazırım"
    )

    private val hardUnscramblePhrases = listOf(
        "Bugün planladığım işleri sakin ve kararlı biçimde tamamlayacağım",
        "Her yeni sabah taze bir başlangıç ve güzel bir fırsattır",
        "Yataktan kararlılıkla kalktım ve günümün kontrolü tamamen bende"
    )

    fun generateQuestion(
        subMode: TypingSubMode,
        difficulty: MissionDifficulty = MissionDifficulty.EASY,
        customPhrase: String? = null,
        random: Random = Random.Default
    ): TypingQuestion {
        val trimmedCustom = customPhrase?.trim()?.takeIf { it.isNotEmpty() }
        return when (subMode) {
            TypingSubMode.SENTENCES -> {
                val target = trimmedCustom ?: pickAffirmation(difficulty, random)
                TypingQuestion(subMode = subMode, targetText = target)
            }

            TypingSubMode.CAPTCHA -> {
                val length = when (difficulty) {
                    MissionDifficulty.EASY -> 6
                    MissionDifficulty.MEDIUM -> 7
                    MissionDifficulty.HARD -> 8
                }
                val code = buildString(length) {
                    repeat(length) {
                        append(CAPTCHA_ALPHABET[random.nextInt(CAPTCHA_ALPHABET.length)])
                    }
                }
                TypingQuestion(subMode = subMode, targetText = code)
            }

            TypingSubMode.UNSCRAMBLE -> {
                val rawTarget = trimmedCustom ?: pickUnscramblePhrase(difficulty, random)
                val words = rawTarget.split(Regex("\\s+")).filter { it.isNotEmpty() }
                val normalizedTarget = words.joinToString(" ")
                val scrambled = scrambleWords(words, random)
                TypingQuestion(
                    subMode = subMode,
                    targetText = normalizedTarget,
                    scrambledWords = scrambled
                )
            }
        }
    }

    fun evaluateTyping(target: String, typed: String): List<CharStatus> {
        return target.indices.map { idx ->
            when {
                idx >= typed.length -> CharStatus.PENDING
                typed[idx] == target[idx] -> CharStatus.MATCH
                else -> CharStatus.MISMATCH
            }
        }
    }

    fun isCompleted(target: String, typed: String): Boolean {
        return target.isNotEmpty() && typed == target
    }

    private fun pickAffirmation(difficulty: MissionDifficulty, random: Random): String {
        val pool = when (difficulty) {
            MissionDifficulty.EASY -> easyAffirmations
            MissionDifficulty.MEDIUM -> mediumAffirmations
            MissionDifficulty.HARD -> hardAffirmations
        }
        return pool[random.nextInt(pool.size)]
    }

    private fun pickUnscramblePhrase(difficulty: MissionDifficulty, random: Random): String {
        val pool = when (difficulty) {
            MissionDifficulty.EASY -> easyUnscramblePhrases
            MissionDifficulty.MEDIUM -> mediumUnscramblePhrases
            MissionDifficulty.HARD -> hardUnscramblePhrases
        }
        return pool[random.nextInt(pool.size)]
    }

    private fun scrambleWords(words: List<String>, random: Random): List<String> {
        if (words.distinct().size < 2) return words
        var candidate = words.shuffled(random)
        var attempts = 0
        while (candidate == words && attempts < 10) {
            candidate = words.shuffled(random)
            attempts++
        }
        // Deterministic fallback rotation guarantees scrambled order != original when distinct >= 2.
        if (candidate == words) {
            candidate = words.drop(1) + words.first()
        }
        return candidate
    }
}
