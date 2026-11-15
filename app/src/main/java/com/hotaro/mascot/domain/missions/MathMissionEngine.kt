package com.hotaro.mascot.domain.missions

import kotlin.random.Random

enum class MathSubMode {
    CLASSIC,
    MISSING,
    COMPARISON
}

enum class MathOperation(val symbol: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("×"),
    DIVIDE("÷")
}

data class MathQuestion(
    val subMode: MathSubMode,
    val promptText: String,
    val expectedAnswer: String,
    val leftExpr: String = "",
    val rightExpr: String = "",
    val leftValue: Int = 0,
    val rightValue: Int = 0
)

private data class GeneratedExpr(
    val a: Int,
    val b: Int,
    val op: MathOperation,
    val result: Int
) {
    val expression: String get() = "$a ${op.symbol} $b"
}

object MathMissionEngine {

    fun parseAllowedOps(allowedOps: String): List<MathOperation> {
        if (allowedOps.isBlank()) return listOf(MathOperation.ADD, MathOperation.SUBTRACT)
        val parsed = allowedOps
            .split(",")
            .mapNotNull { token ->
                when (token.trim().lowercase()) {
                    "+", "add", "addition" -> MathOperation.ADD
                    "-", "sub", "subtract", "subtraction" -> MathOperation.SUBTRACT
                    "*", "×", "x", "mul", "multiply", "multiplication" -> MathOperation.MULTIPLY
                    "/", "÷", "div", "divide", "division" -> MathOperation.DIVIDE
                    else -> null
                }
            }
            .distinct()
        return parsed.ifEmpty { listOf(MathOperation.ADD, MathOperation.SUBTRACT) }
    }

    fun generateQuestion(
        difficulty: MissionDifficulty,
        allowedOps: String = "+,-",
        subMode: MathSubMode = MathSubMode.CLASSIC,
        random: Random = Random.Default
    ): MathQuestion {
        val ops = parseAllowedOps(allowedOps)
        val primaryOp = ops[random.nextInt(ops.size)]

        return when (subMode) {
            MathSubMode.CLASSIC -> {
                val expr = generateExpression(primaryOp, difficulty, random)
                MathQuestion(
                    subMode = MathSubMode.CLASSIC,
                    promptText = "${expr.expression} = ?",
                    expectedAnswer = expr.result.toString(),
                    leftExpr = expr.expression,
                    leftValue = expr.result
                )
            }

            MathSubMode.MISSING -> {
                val expr = generateExpression(primaryOp, difficulty, random)
                val hideLeft = random.nextBoolean()
                val prompt = if (hideLeft) {
                    "? ${expr.op.symbol} ${expr.b} = ${expr.result}"
                } else {
                    "${expr.a} ${expr.op.symbol} ? = ${expr.result}"
                }
                val answer = if (hideLeft) expr.a else expr.b
                MathQuestion(
                    subMode = MathSubMode.MISSING,
                    promptText = prompt,
                    expectedAnswer = answer.toString(),
                    leftValue = expr.result
                )
            }

            MathSubMode.COMPARISON -> {
                val left = generateExpression(primaryOp, difficulty, random)
                val rightOp = ops[random.nextInt(ops.size)]
                // ~20% chance to synthesize an equal-value right expression so "=" is reliably represented.
                val right = if (random.nextInt(5) == 0) {
                    generateEquivalentExpression(left.result, ops, random)
                } else {
                    generateExpression(rightOp, difficulty, random)
                }
                val relation = when {
                    left.result < right.result -> "<"
                    left.result > right.result -> ">"
                    else -> "="
                }
                MathQuestion(
                    subMode = MathSubMode.COMPARISON,
                    promptText = "${left.expression} ? ${right.expression}",
                    expectedAnswer = relation,
                    leftExpr = left.expression,
                    rightExpr = right.expression,
                    leftValue = left.result,
                    rightValue = right.result
                )
            }
        }
    }

    fun validateAnswer(question: MathQuestion, input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return false
        return when (question.subMode) {
            MathSubMode.COMPARISON -> trimmed == question.expectedAnswer
            MathSubMode.CLASSIC, MathSubMode.MISSING -> {
                val userInt = trimmed.toIntOrNull() ?: return false
                val expectedInt = question.expectedAnswer.toIntOrNull() ?: return false
                userInt == expectedInt
            }
        }
    }

    private fun generateExpression(
        op: MathOperation,
        difficulty: MissionDifficulty,
        random: Random
    ): GeneratedExpr {
        return when (op) {
            MathOperation.ADD -> {
                val (min, max) = when (difficulty) {
                    MissionDifficulty.EASY -> 2 to 25
                    MissionDifficulty.MEDIUM -> 12 to 99
                    MissionDifficulty.HARD -> 100 to 500
                }
                val a = random.nextInt(min, max + 1)
                val b = random.nextInt(min, max + 1)
                GeneratedExpr(a, b, op, a + b)
            }

            MathOperation.SUBTRACT -> {
                val (aMin, aMax, bMin) = when (difficulty) {
                    MissionDifficulty.EASY -> Triple(10, 35, 1)
                    MissionDifficulty.MEDIUM -> Triple(35, 199, 10)
                    MissionDifficulty.HARD -> Triple(200, 999, 50)
                }
                val a = random.nextInt(aMin, aMax + 1)
                val b = random.nextInt(bMin, a)
                GeneratedExpr(a, b, op, a - b)
            }

            MathOperation.MULTIPLY -> {
                val (aRange, bRange) = when (difficulty) {
                    MissionDifficulty.EASY -> (2..9) to (2..9)
                    MissionDifficulty.MEDIUM -> (10..29) to (2..9)
                    MissionDifficulty.HARD -> (12..49) to (10..25)
                }
                val a = random.nextInt(aRange.first, aRange.last + 1)
                val b = random.nextInt(bRange.first, bRange.last + 1)
                GeneratedExpr(a, b, op, a * b)
            }

            MathOperation.DIVIDE -> {
                val (bRange, qRange) = when (difficulty) {
                    MissionDifficulty.EASY -> (2..9) to (2..9)
                    MissionDifficulty.MEDIUM -> (2..15) to (5..25)
                    MissionDifficulty.HARD -> (6..25) to (10..40)
                }
                val b = random.nextInt(bRange.first, bRange.last + 1)
                val quotient = random.nextInt(qRange.first, qRange.last + 1)
                val a = b * quotient
                GeneratedExpr(a, b, op, quotient)
            }
        }
    }

    private fun generateEquivalentExpression(
        targetValue: Int,
        ops: List<MathOperation>,
        random: Random
    ): GeneratedExpr {
        if (targetValue >= 2 && MathOperation.ADD in ops) {
            val part = random.nextInt(1, targetValue)
            return GeneratedExpr(part, targetValue - part, MathOperation.ADD, targetValue)
        }
        if (MathOperation.SUBTRACT in ops) {
            val offset = random.nextInt(1, 15)
            return GeneratedExpr(targetValue + offset, offset, MathOperation.SUBTRACT, targetValue)
        }
        if (MathOperation.MULTIPLY in ops) {
            val factor = (2..12).firstOrNull { targetValue % it == 0 && targetValue / it >= 2 }
            if (factor != null) {
                return GeneratedExpr(targetValue / factor, factor, MathOperation.MULTIPLY, targetValue)
            }
        }
        if (MathOperation.DIVIDE in ops) {
            val divisor = random.nextInt(2, 7)
            return GeneratedExpr(targetValue * divisor, divisor, MathOperation.DIVIDE, targetValue)
        }
        return GeneratedExpr(targetValue, 1, MathOperation.MULTIPLY, targetValue)
    }
}
