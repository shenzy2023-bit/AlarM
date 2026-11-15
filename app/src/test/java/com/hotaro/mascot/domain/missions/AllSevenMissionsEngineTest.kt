package com.hotaro.mascot.domain.missions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AllSevenMissionsEngineTest {

    // -------------------------------------------------------------------------
    // 1. MissionModels
    // -------------------------------------------------------------------------

    @Test
    fun missionType_hasExactlySevenAllowedEntries_andNoQrOrCamera() {
        val entries = MissionType.entries
        assertEquals(7, entries.size)
        assertEquals(
            listOf(
                MissionType.MATH,
                MissionType.TYPING,
                MissionType.PATTERN,
                MissionType.MEMORY,
                MissionType.STROOP,
                MissionType.SHAKE,
                MissionType.COMBO
            ),
            entries
        )
        val names = entries.map { it.name }.toSet()
        assertFalse(names.contains("QR_CODE"))
        assertFalse(names.contains("CAMERA"))
        assertFalse(names.contains("QR"))
        assertFalse(names.contains("AI_CAMERA"))
    }

    @Test
    fun missionType_fromStorageKey_mapsCanonicalAndLegacyKeysSafely() {
        // Canonical & case-insensitive
        assertEquals(MissionType.MATH, MissionType.fromStorageKey("MATH"))
        assertEquals(MissionType.TYPING, MissionType.fromStorageKey("typing"))
        assertEquals(MissionType.PATTERN, MissionType.fromStorageKey("Pattern"))
        assertEquals(MissionType.MEMORY, MissionType.fromStorageKey("MEMORY"))
        assertEquals(MissionType.STROOP, MissionType.fromStorageKey("stroop"))
        assertEquals(MissionType.SHAKE, MissionType.fromStorageKey("SHAKE"))
        assertEquals(MissionType.COMBO, MissionType.fromStorageKey("combo"))

        // Legacy mappings
        assertEquals(MissionType.MATH, MissionType.fromStorageKey("QR_CODE"))
        assertEquals(MissionType.MATH, MissionType.fromStorageKey("CAMERA"))
        assertEquals(MissionType.MEMORY, MissionType.fromStorageKey("PUZZLE"))
        assertEquals(MissionType.SHAKE, MissionType.fromStorageKey("Shake"))
        assertEquals(MissionType.MATH, MissionType.fromStorageKey("None"))
        assertEquals(MissionType.MATH, MissionType.fromStorageKey(""))
        assertEquals(MissionType.MATH, MissionType.fromStorageKey(null))
        assertEquals(MissionType.MATH, MissionType.fromStorageKey("UNKNOWN_LEGACY"))
    }

    @Test
    fun missionDifficulty_hasThreeLevels_andParsesSafely() {
        assertEquals(3, MissionDifficulty.entries.size)
        assertEquals("Kolay", MissionDifficulty.EASY.displayTr)
        assertEquals("Orta", MissionDifficulty.MEDIUM.displayTr)
        assertEquals("Zor", MissionDifficulty.HARD.displayTr)

        assertEquals(MissionDifficulty.EASY, MissionDifficulty.fromStorageKey("EASY"))
        assertEquals(MissionDifficulty.EASY, MissionDifficulty.fromStorageKey("Easy"))
        assertEquals(MissionDifficulty.MEDIUM, MissionDifficulty.fromStorageKey("Medium"))
        assertEquals(MissionDifficulty.HARD, MissionDifficulty.fromStorageKey("hard"))
        assertEquals(MissionDifficulty.EASY, MissionDifficulty.fromStorageKey(null))
        assertEquals(MissionDifficulty.EASY, MissionDifficulty.fromStorageKey("invalid"))
    }

    // -------------------------------------------------------------------------
    // 2. MathMissionEngine (PICT: SubMode x Difficulty x Ops)
    // -------------------------------------------------------------------------

    @Test
    fun mathEngine_pictCombinations_generateValidQuestionsAndValidateCorrectly() {
        val subModes = MathSubMode.entries
        val difficulties = MissionDifficulty.entries
        val opSets = listOf("+,-", "+,-,*,/", "Addition,Subtraction", "Multiplication,Division", "")

        for (subMode in subModes) {
            for (difficulty in difficulties) {
                for (ops in opSets) {
                    val q = MathMissionEngine.generateQuestion(
                        difficulty = difficulty,
                        allowedOps = ops,
                        subMode = subMode,
                        random = Random(42 + subMode.ordinal * 10 + difficulty.ordinal)
                    )
                    assertTrue(q.promptText.isNotBlank())
                    assertTrue(q.expectedAnswer.isNotBlank())
                    assertTrue(
                        "Expected answer '${q.expectedAnswer}' should validate for ${q.promptText}",
                        MathMissionEngine.validateAnswer(q, q.expectedAnswer)
                    )
                    assertTrue(
                        "Whitespace-padded answer should validate",
                        MathMissionEngine.validateAnswer(q, "  ${q.expectedAnswer}  ")
                    )
                    assertFalse(
                        "Garbage input must fail",
                        MathMissionEngine.validateAnswer(q, "not_a_number")
                    )
                    assertFalse(
                        "Empty input must fail",
                        MathMissionEngine.validateAnswer(q, "")
                    )

                    if (subMode == MathSubMode.COMPARISON) {
                        assertTrue(q.leftExpr.isNotBlank())
                        assertTrue(q.rightExpr.isNotBlank())
                        assertTrue(q.expectedAnswer in setOf("<", "=", ">"))
                        val expectedOp = when {
                            q.leftValue < q.rightValue -> "<"
                            q.leftValue > q.rightValue -> ">"
                            else -> "="
                        }
                        assertEquals(expectedOp, q.expectedAnswer)
                    } else {
                        val numericExpected = q.expectedAnswer.toInt()
                        assertFalse(
                            "Wrong numeric answer must fail",
                            MathMissionEngine.validateAnswer(q, (numericExpected + 1).toString())
                        )
                    }
                }
            }
        }
    }

    @Test
    fun mathEngine_comparisonCanProduceAllThreeRelations() {
        val relations = mutableSetOf<String>()
        val rng = Random(1234)
        repeat(80) {
            val q = MathMissionEngine.generateQuestion(
                difficulty = MissionDifficulty.MEDIUM,
                allowedOps = "+,-,*,/",
                subMode = MathSubMode.COMPARISON,
                random = rng
            )
            relations.add(q.expectedAnswer)
        }
        assertEquals(setOf("<", "=", ">"), relations)
    }

    @Test
    fun mathEngine_comparisonRespectsAllowedOpsOnly() {
        val rng = Random(4321)
        repeat(30) {
            val q = MathMissionEngine.generateQuestion(
                difficulty = MissionDifficulty.MEDIUM,
                allowedOps = "Multiplication,Division",
                subMode = MathSubMode.COMPARISON,
                random = rng
            )
            assertTrue(
                "Left expr '${q.leftExpr}' must use × or ÷",
                q.leftExpr.contains("×") || q.leftExpr.contains("÷")
            )
            assertTrue(
                "Right expr '${q.rightExpr}' must use × or ÷",
                q.rightExpr.contains("×") || q.rightExpr.contains("÷")
            )
            assertTrue(MathMissionEngine.validateAnswer(q, q.expectedAnswer))
        }
    }

    @Test
    fun mathEngine_isDeterministicWithSeededRandom() {
        val q1 = MathMissionEngine.generateQuestion(
            difficulty = MissionDifficulty.HARD,
            allowedOps = "+,-,*,/",
            subMode = MathSubMode.MISSING,
            random = Random(999)
        )
        val q2 = MathMissionEngine.generateQuestion(
            difficulty = MissionDifficulty.HARD,
            allowedOps = "+,-,*,/",
            subMode = MathSubMode.MISSING,
            random = Random(999)
        )
        assertEquals(q1, q2)
    }

    // -------------------------------------------------------------------------
    // 3. TypingMissionEngine (PICT: SubMode x Difficulty x customPhrase)
    // -------------------------------------------------------------------------

    @Test
    fun typingEngine_pictCombinations_sentencesCaptchaUnscramble() {
        val difficulties = MissionDifficulty.entries
        val ambiguousChars = setOf('0', 'O', '1', 'I', 'l', 'L', 'o', 'i')

        for (difficulty in difficulties) {
            // SENTENCES without customPhrase
            val sentenceQ = TypingMissionEngine.generateQuestion(
                subMode = TypingSubMode.SENTENCES,
                difficulty = difficulty,
                customPhrase = null,
                random = Random(10 + difficulty.ordinal)
            )
            assertTrue(sentenceQ.targetText.length >= 15)
            assertTrue(TypingMissionEngine.isCompleted(sentenceQ.targetText, sentenceQ.targetText))
            assertFalse(TypingMissionEngine.isCompleted(sentenceQ.targetText, sentenceQ.targetText.dropLast(1)))

            // SENTENCES with customPhrase
            val customQ = TypingMissionEngine.generateQuestion(
                subMode = TypingSubMode.SENTENCES,
                difficulty = difficulty,
                customPhrase = "  Sabah enerjim yüksek  ",
                random = Random(20 + difficulty.ordinal)
            )
            assertEquals("Sabah enerjim yüksek", customQ.targetText)

            // CAPTCHA
            val captchaQ = TypingMissionEngine.generateQuestion(
                subMode = TypingSubMode.CAPTCHA,
                difficulty = difficulty,
                random = Random(30 + difficulty.ordinal)
            )
            assertTrue(
                "CAPTCHA length ${captchaQ.targetText.length} must be in 6..8",
                captchaQ.targetText.length in 6..8
            )
            assertTrue(
                "CAPTCHA must avoid ambiguous chars: ${captchaQ.targetText}",
                captchaQ.targetText.none { it in ambiguousChars }
            )
            assertTrue(captchaQ.targetText.all { it in 'A'..'Z' || it in '2'..'9' })

            // UNSCRAMBLE
            val unscrambleQ = TypingMissionEngine.generateQuestion(
                subMode = TypingSubMode.UNSCRAMBLE,
                difficulty = difficulty,
                random = Random(40 + difficulty.ordinal)
            )
            val originalWords = unscrambleQ.targetText.split(" ")
            assertTrue(originalWords.size >= 3)
            assertNotEquals(originalWords, unscrambleQ.scrambledWords)
            assertEquals(originalWords.sorted(), unscrambleQ.scrambledWords.sorted())
        }
    }

    @Test
    fun typingEngine_unscrambleHandlesSingleWordSafelyWithoutLooping() {
        val q = TypingMissionEngine.generateQuestion(
            subMode = TypingSubMode.UNSCRAMBLE,
            difficulty = MissionDifficulty.EASY,
            customPhrase = "Günaydın",
            random = Random(7)
        )
        assertEquals("Günaydın", q.targetText)
        assertEquals(listOf("Günaydın"), q.scrambledWords)
    }

    @Test
    fun typingEngine_evaluateTyping_reportsMatchMismatchPending() {
        val statuses = TypingMissionEngine.evaluateTyping(target = "SABAH", typed = "SAX")
        assertEquals(
            listOf(
                CharStatus.MATCH,
                CharStatus.MATCH,
                CharStatus.MISMATCH,
                CharStatus.PENDING,
                CharStatus.PENDING
            ),
            statuses
        )
        assertFalse(TypingMissionEngine.isCompleted("SABAH", "SAX"))
        assertFalse(TypingMissionEngine.isCompleted("SABAH", "SABAH "))
        assertTrue(TypingMissionEngine.isCompleted("SABAH", "SABAH"))
    }

    // -------------------------------------------------------------------------
    // 4. PatternMissionEngine (PICT: PatternSubMode x Difficulty)
    // -------------------------------------------------------------------------

    @Test
    fun patternEngine_pictCombinations_respectGridCountsAndOrderRules() {
        val expectedCounts = mapOf(
            MissionDifficulty.EASY to 6,
            MissionDifficulty.MEDIUM to 9,
            MissionDifficulty.HARD to 12
        )

        for (subMode in PatternSubMode.entries) {
            for (difficulty in MissionDifficulty.entries) {
                val state = PatternMissionEngine.generateState(
                    subMode = subMode,
                    difficulty = difficulty,
                    random = Random(100 + subMode.ordinal * 10 + difficulty.ordinal)
                )
                assertEquals(expectedCounts[difficulty], state.numbers.size)
                assertEquals(state.numbers.size, state.numbers.distinct().size)
                assertEquals(0, state.nextIndex)
                assertEquals(0, state.wrongAttempts)

                when (subMode) {
                    PatternSubMode.ASCENDING -> {
                        assertEquals(state.numbers.sorted(), state.expectedSequence)
                    }
                    PatternSubMode.DESCENDING -> {
                        assertEquals(state.numbers.sortedDescending(), state.expectedSequence)
                    }
                    PatternSubMode.EVENS -> {
                        assertTrue(state.expectedSequence.isNotEmpty())
                        assertTrue(state.expectedSequence.all { it % 2 == 0 })
                        assertEquals(state.expectedSequence.sorted(), state.expectedSequence)
                        assertEquals(
                            state.numbers.filter { it % 2 == 0 }.sorted(),
                            state.expectedSequence
                        )
                        assertTrue(
                            "EVENS mode should include at least one odd distractor",
                            state.numbers.any { it % 2 != 0 }
                        )
                    }
                }
            }
        }
    }

    @Test
    fun patternEngine_tapNumber_advancesOnCorrect_andReshufflesOnWrong() {
        val initial = PatternMissionEngine.generateState(
            subMode = PatternSubMode.ASCENDING,
            difficulty = MissionDifficulty.EASY,
            random = Random(55)
        )
        val firstExpected = initial.expectedSequence[0]
        val secondExpected = initial.expectedSequence[1]

        // Correct first tap
        val step1 = PatternMissionEngine.tapNumber(initial, firstExpected, Random(1))
        assertTrue(step1.isCorrect)
        assertFalse(step1.isCompleted)
        assertFalse(step1.reshuffled)
        assertEquals(1, step1.newState.nextIndex)
        assertEquals(0, step1.newState.wrongAttempts)

        // Wrong tap on next step (tap wrong number, e.g. last expected instead of second)
        val wrongNumber = initial.expectedSequence.last()
        val wrongRes = PatternMissionEngine.tapNumber(step1.newState, wrongNumber, Random(2))
        assertFalse(wrongRes.isCorrect)
        assertFalse(wrongRes.isCompleted)
        assertTrue(wrongRes.reshuffled)
        assertEquals(1, wrongRes.newState.wrongAttempts)
        assertEquals(1, wrongRes.newState.nextIndex)
        assertEquals(initial.expectedSequence, wrongRes.newState.expectedSequence)
        assertEquals(initial.numbers.sorted(), wrongRes.newState.numbers.sorted())
        assertNotEquals(step1.newState.numbers, wrongRes.newState.numbers)

        // Complete remaining taps cleanly
        var current = wrongRes.newState
        for (idx in 1 until current.expectedSequence.size) {
            val res = PatternMissionEngine.tapNumber(current, current.expectedSequence[idx], Random(3))
            assertTrue(res.isCorrect)
            current = res.newState
            if (idx == current.expectedSequence.lastIndex) {
                assertTrue(res.isCompleted)
            } else {
                assertFalse(res.isCompleted)
            }
        }
        assertEquals(secondExpected, current.expectedSequence[1])
    }

    // -------------------------------------------------------------------------
    // 5. MemoryMissionEngine (PICT: GridSize/Difficulty x Phase)
    // -------------------------------------------------------------------------

    @Test
    fun memoryEngine_gridSizesAndRecallFlow() {
        val easy = MemoryMissionEngine.generateState(MissionDifficulty.EASY, Random(11))
        val med = MemoryMissionEngine.generateState(MissionDifficulty.MEDIUM, Random(12))
        val hard = MemoryMissionEngine.generateState(MissionDifficulty.HARD, Random(13))

        assertEquals(MemoryGridSize.GRID_3X3, easy.gridSize)
        assertEquals(MemoryGridSize.GRID_3X4, med.gridSize)
        assertEquals(MemoryGridSize.GRID_4X4, hard.gridSize)

        listOf(easy, med, hard).forEach { state ->
            assertEquals(MemoryPhase.MEMORIZE, state.phase)
            assertTrue(state.targets.isNotEmpty())
            assertTrue(state.targets.all { it in 0 until state.gridSize.totalCells })
            assertTrue(state.found.isEmpty())

            // Tapping during MEMORIZE is ignored
            val firstTarget = state.targets.first()
            val ignored = MemoryMissionEngine.tapTile(state, firstTarget)
            assertEquals(state, ignored)
        }

        // Transition to RECALL
        var recall = MemoryMissionEngine.startRecall(easy)
        assertEquals(MemoryPhase.RECALL, recall.phase)

        // Tap a wrong tile -> resets found, switches back to MEMORIZE, increments roundResetCount
        val wrongTile = (0 until recall.gridSize.totalCells).first { it !in recall.targets }
        val hitFirst = MemoryMissionEngine.tapTile(recall, recall.targets.first())
        assertEquals(1, hitFirst.found.size)
        assertEquals(MemoryPhase.RECALL, hitFirst.phase)

        val resetState = MemoryMissionEngine.tapTile(hitFirst, wrongTile)
        assertTrue(resetState.found.isEmpty())
        assertEquals(MemoryPhase.MEMORIZE, resetState.phase)
        assertEquals(1, resetState.roundResetCount)

        // Re-enter RECALL and finish all targets
        recall = MemoryMissionEngine.startRecall(resetState)
        for (target in recall.targets) {
            recall = MemoryMissionEngine.tapTile(recall, target)
        }
        assertEquals(MemoryPhase.COMPLETED, recall.phase)
        assertEquals(recall.targets, recall.found)
    }

    // -------------------------------------------------------------------------
    // 6. StroopMissionEngine (PICT: StroopSubMode x Difficulty)
    // -------------------------------------------------------------------------

    @Test
    fun stroopEngine_fiveTurkishColors_conflictInvariant_andValidation() {
        assertEquals(5, StroopColor.entries.size)
        assertEquals(0xFFEF4444, StroopColor.KIRMIZI.hexColor)
        assertEquals(0xFF2563EB, StroopColor.MAVI.hexColor)
        assertEquals(0xFF10B981, StroopColor.YESIL.hexColor)
        assertEquals(0xFF8B5CF6, StroopColor.MOR.hexColor)
        assertEquals(0xFFF97316, StroopColor.TURUNCU.hexColor)

        for (subMode in StroopSubMode.entries) {
            for (difficulty in MissionDifficulty.entries) {
                repeat(20) { i ->
                    val q = StroopMissionEngine.generateQuestion(
                        subMode = subMode,
                        difficulty = difficulty,
                        random = Random(300 + subMode.ordinal * 100 + difficulty.ordinal * 20 + i)
                    )
                    assertNotEquals(
                        "wordColor must always differ from inkColor",
                        q.wordColor,
                        q.inkColor
                    )
                    assertTrue(q.wordColor in q.options)
                    assertTrue(q.inkColor in q.options)

                    if (subMode == StroopSubMode.INK_COLOR) {
                        assertTrue(StroopMissionEngine.validateChoice(q, q.inkColor))
                        assertFalse(StroopMissionEngine.validateChoice(q, q.wordColor))
                    } else {
                        assertTrue(StroopMissionEngine.validateChoice(q, q.wordColor))
                        assertFalse(StroopMissionEngine.validateChoice(q, q.inkColor))
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // 7. ShakeMissionEngine (Energy bar, decay, tap, accelerometer)
    // -------------------------------------------------------------------------

    @Test
    fun shakeEngine_decayTapAndAccelerometer_workAcrossDifficulties() {
        // Decay clamping
        assertEquals(0, ShakeMissionEngine.tickDecay(0, 1))
        assertEquals(0, ShakeMissionEngine.tickDecay(2, 5))
        assertEquals(49, ShakeMissionEngine.tickDecay(50, 1))

        for (difficulty in MissionDifficulty.entries) {
            var state = ShakeState(energy = 0, activeSlot = 0)
            var prevSlot = state.activeSlot
            repeat(3) { step ->
                val next = ShakeMissionEngine.applyTap(state, difficulty, Random(70 + step))
                assertTrue(next.energy > state.energy)
                assertTrue(next.activeSlot in 0..2)
                assertNotEquals("activeSlot must move to a different slot", prevSlot, next.activeSlot)
                prevSlot = next.activeSlot
                state = next
            }

            // Direct signature applyTap(energy, difficulty)
            val direct = ShakeMissionEngine.applyTap(energy = 95, difficulty = difficulty, random = Random(9))
            assertEquals(100, direct.energy)
            assertTrue(direct.isCompleted)
            assertTrue(direct.activeSlot in 0..2)
        }

        // Accelerometer delta below vs above threshold
        val base = ShakeState(energy = 40, activeSlot = 1)
        val ignored = ShakeMissionEngine.applyAccelerometerDelta(base, magnitude = 13.5f, threshold = 13.5f)
        assertEquals(base, ignored)

        val boosted = ShakeMissionEngine.applyAccelerometerDelta(base, magnitude = 16.0f, threshold = 13.5f)
        assertTrue(boosted.energy > base.energy)
        assertFalse(boosted.isCompleted)

        val finished = ShakeMissionEngine.applyAccelerometerDelta(
            ShakeState(energy = 96, activeSlot = 2),
            magnitude = 18.0f
        )
        assertEquals(100, finished.energy)
        assertTrue(finished.isCompleted)
    }

    // -------------------------------------------------------------------------
    // 8. ComboMissionEngine (5-step sequence & 20s inactivity reset)
    // -------------------------------------------------------------------------

    @Test
    fun comboEngine_exactFiveStepSequence_andInactivityReset() {
        assertEquals(
            listOf(
                MissionType.MATH,
                MissionType.STROOP,
                MissionType.MEMORY,
                MissionType.PATTERN,
                MissionType.SHAKE
            ),
            ComboMissionEngine.COMBO_SEQUENCE
        )

        var state = ComboMissionEngine.start(nowMs = 1_000L)
        assertEquals(0, state.currentStepIndex)
        assertEquals(MissionType.MATH, state.currentMission)
        assertEquals(0, state.resetCount)
        assertFalse(state.isCompleted)

        // Advance to step 2 (MEMORY)
        state = ComboMissionEngine.completeCurrentStep(state, nowMs = 5_000L)
        assertEquals(1, state.currentStepIndex)
        assertEquals(MissionType.STROOP, state.currentMission)

        state = ComboMissionEngine.completeCurrentStep(state, nowMs = 10_000L)
        assertEquals(2, state.currentStepIndex)
        assertEquals(MissionType.MEMORY, state.currentMission)

        // Check inactivity just before 20s -> no reset
        val activeCheck = ComboMissionEngine.checkInactivity(state, nowMs = 29_999L)
        assertFalse(activeCheck.volumeBoostRequired)
        assertEquals(2, activeCheck.state.currentStepIndex)
        assertEquals(0, activeCheck.state.resetCount)

        // Check inactivity at exact 20s -> reset to step 0, boost volume
        val timeoutCheck = ComboMissionEngine.checkInactivity(activeCheck.state, nowMs = 30_000L)
        assertTrue(timeoutCheck.volumeBoostRequired)
        assertEquals(0, timeoutCheck.state.currentStepIndex)
        assertEquals(30_000L, timeoutCheck.state.lastInteractionMs)
        assertEquals(1, timeoutCheck.state.resetCount)
        assertEquals(MissionType.MATH, timeoutCheck.state.currentMission)

        // Complete all 5 steps sequentially
        var run = timeoutCheck.state
        val expectedOrder = listOf(
            MissionType.MATH,
            MissionType.STROOP,
            MissionType.MEMORY,
            MissionType.PATTERN,
            MissionType.SHAKE
        )
        for ((index, expectedMission) in expectedOrder.withIndex()) {
            assertEquals(index, run.currentStepIndex)
            assertEquals(expectedMission, run.currentMission)
            assertFalse(run.isCompleted)
            run = ComboMissionEngine.completeCurrentStep(run, nowMs = 31_000L + index * 1_000L)
        }
        assertTrue(run.isCompleted)

        // Inactivity after completion does NOT reset or boost volume
        val postComplete = ComboMissionEngine.checkInactivity(run, nowMs = 100_000L)
        assertFalse(postComplete.volumeBoostRequired)
        assertTrue(postComplete.state.isCompleted)
    }
}
