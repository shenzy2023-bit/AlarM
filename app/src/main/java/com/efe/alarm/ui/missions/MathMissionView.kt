package com.efe.alarm.ui.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MathMissionEngine
import com.efe.alarm.domain.missions.MathQuestion
import com.efe.alarm.domain.missions.MathSubMode
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix

private fun parseMathSubMode(raw: String): MathSubMode = when (raw.trim().lowercase()) {
    "missing", "eksik", "eksik_sayi" -> MathSubMode.MISSING
    "comparison", "compare", "kiyaslama", "karsilastirma" -> MathSubMode.COMPARISON
    else -> MathSubMode.CLASSIC
}

/** Keeps the in-flight question across configuration changes so rotation cannot swap it mid-round. */
private val MathQuestionSaver = listSaver<MathQuestion, Any>(
    save = { question ->
        listOf(
            question.subMode.name,
            question.promptText,
            question.expectedAnswer,
            question.leftExpr,
            question.rightExpr,
            question.leftValue,
            question.rightValue
        )
    },
    restore = { values ->
        MathQuestion(
            subMode = MathSubMode.valueOf(values[0] as String),
            promptText = values[1] as String,
            expectedAnswer = values[2] as String,
            leftExpr = values[3] as String,
            rightExpr = values[4] as String,
            leftValue = values[5] as Int,
            rightValue = values[6] as Int
        )
    }
)

@Composable
fun MathMissionView(
    difficulty: MissionDifficulty,
    rounds: Int,
    subMode: String = "default",
    mathOperations: String = "Addition,Subtraction",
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
    val generateQuestionFor = { mode: MathSubMode ->
        MathMissionEngine.generateQuestion(
            difficulty = difficulty,
            allowedOps = mathOperations,
            subMode = mode
        )
    }
    var activeSubMode by rememberSaveable(subMode) { mutableStateOf(parseMathSubMode(subMode)) }
    var currentRound by rememberSaveable { mutableIntStateOf(1) }
    var question by rememberSaveable(stateSaver = MathQuestionSaver) {
        mutableStateOf(generateQuestionFor(activeSubMode))
    }
    var typedInput by rememberSaveable { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackKind by remember { mutableStateOf(MissionFeedbackKind.ERROR) }
    val mistakeTracker = rememberConsecutiveMistakeState()
    val haptics = rememberMissionHaptics()

    fun submitAnswer(candidate: String) {
        onInteraction()
        if (candidate.isBlank()) {
            feedbackKind = MissionFeedbackKind.ERROR
            feedbackMessage = "Lütfen bir cevap gir."
            haptics.mistake()
            return
        }
        haptics.tick()
        if (MathMissionEngine.validateAnswer(question, candidate)) {
            mistakeTracker.recordSuccess()
            feedbackMessage = null
            if (currentRound >= totalRounds) {
                onCompleted()
            } else {
                currentRound += 1
                question = generateQuestionFor(activeSubMode)
                typedInput = ""
            }
        } else {
            typedInput = ""
            feedbackKind = MissionFeedbackKind.ERROR
            feedbackMessage = "Yanlış cevap, tekrar dene."
            haptics.mistake()
            mistakeTracker.recordMistake(
                onVolumeBoost = onVolumeBoost,
                onOverdriveVolume = onOverdriveVolume
            )
        }
    }

    MissionShellScaffold(
        title = "Matematik",
        currentRound = currentRound,
        totalRounds = totalRounds,
        isTestMode = isTestMode,
        lockedVolumePercent = lockedVolumePercent,
        onExitTest = onExitTest,
        showChrome = showChrome
    ) {
        MissionSubModeTabs(
            items = listOf(
                MathSubMode.CLASSIC to "Klasik",
                MathSubMode.MISSING to "Eksik Sayı",
                MathSubMode.COMPARISON to "Kıyaslama"
            ),
            selected = activeSubMode,
            onSelect = { selected ->
                onInteraction()
                activeSubMode = selected
                question = generateQuestionFor(selected)
                typedInput = ""
                feedbackMessage = null
            }
        )

        val bannerTitle = when (activeSubMode) {
            MathSubMode.CLASSIC -> "Matematik • Klasik"
            MathSubMode.MISSING -> "EKSİK SAYI"
            MathSubMode.COMPARISON -> "KARŞILAŞTIRMA"
        }
        RibbonBanner(
            title = bannerTitle,
            leadingIcon = Icons.Rounded.Calculate
        )

        if (activeSubMode == MathSubMode.COMPARISON) {
            CoquetteCard(
                modifier = Modifier.fillMaxWidth(),
                isActive = true,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "İki işlemin sonucunu karşılaştır",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceTint,
                        border = BorderStroke(1.dp, palette.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Sol Taraf",
                                color = palette.textMuted,
                                style = StitchTextStyles.Caption
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.leftExpr,
                                color = palette.textPrimary,
                                style = StitchTextStyles.H2.copy(
                                    fontSize = 22.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    MiniBowBadge(text = "VS", showBow = false)

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceTint,
                        border = BorderStroke(1.dp, palette.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Sağ Taraf",
                                color = palette.textMuted,
                                style = StitchTextStyles.Caption
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.rightExpr,
                                color = palette.textPrimary,
                                style = StitchTextStyles.H2.copy(
                                    fontSize = 22.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            MissionFeedbackBanner(message = feedbackMessage, kind = feedbackKind)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "<" to "Sol Küçük",
                    "=" to "Eşit",
                    ">" to "Sol Büyük"
                ).forEach { (symbol, caption) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 76.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) {
                                submitAnswer(symbol)
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardSurface,
                        border = BorderStroke(1.5.dp, palette.borderActive)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = symbol,
                                color = palette.primaryDeep,
                                style = StitchTextStyles.H1.copy(
                                    fontSize = 28.sp,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = caption,
                                color = palette.textSecondary,
                                style = StitchTextStyles.Caption.copy(fontSize = 11.sp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        } else {
            CoquetteCard(
                modifier = Modifier.fillMaxWidth(),
                isActive = true,
                contentPadding = PaddingValues(20.dp)
            ) {
                Text(
                    text = if (activeSubMode == MathSubMode.MISSING) {
                        "Soru işaretinin yerine gelecek sayıyı yaz"
                    } else {
                        "İşlemin sonucunu tuş takımından gir"
                    },
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = question.promptText,
                    color = palette.textPrimary,
                    style = StitchTextStyles.ClockMedium.copy(
                        fontSize = 34.sp,
                        lineHeight = 42.sp,
                        letterSpacing = 0.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(2.dp, palette.primary)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = typedInput.ifEmpty { "?" },
                            color = if (typedInput.isEmpty()) palette.textMuted else palette.primaryDeep,
                            style = StitchTextStyles.H1.copy(
                                fontSize = 28.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }

            MissionFeedbackBanner(message = feedbackMessage, kind = feedbackKind)

            CoquetteNumericKeypad(
                onDigit = { digit ->
                    onInteraction()
                    feedbackMessage = null
                    if (typedInput.length < 6) {
                        typedInput += digit
                    }
                },
                onBackspace = {
                    onInteraction()
                    feedbackMessage = null
                    if (typedInput.isNotEmpty()) {
                        typedInput = typedInput.dropLast(1)
                    }
                },
                onSubmit = { submitAnswer(typedInput) }
            )
        }
    }
}

@Composable
private fun CoquetteNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    val haptics = rememberMissionHaptics()
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("Sil", "0", "Onayla" + palette.bowSuffix)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowKeys.forEach { key ->
                    val isSubmit = key.startsWith("Onayla")
                    val isBackspace = key == "Sil"
                    val shape = RoundedCornerShape(16.dp)

                    when {
                        isSubmit -> {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                    .shadow(
                                        elevation = 6.dp,
                                        shape = shape,
                                        ambientColor = palette.primary.copy(alpha = 0.35f),
                                        spotColor = palette.primary.copy(alpha = 0.35f)
                                    )
                                    .clip(shape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(palette.primary, palette.primaryDeep)
                                        )
                                    )
                                    .clickable(role = Role.Button, onClick = onSubmit)
                                    .padding(horizontal = 6.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    color = palette.textInverse,
                                    style = StitchTextStyles.BodyBold.copy(fontSize = 14.sp),
                                    maxLines = 1
                                )
                            }
                        }

                        isBackspace -> {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                    .clip(shape)
                                    .clickable(role = Role.Button) {
                                        haptics.tick()
                                        onBackspace()
                                    },
                                shape = shape,
                                color = palette.surfaceSecondary,
                                border = BorderStroke(1.dp, palette.borderSubtle)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Sil",
                                        color = palette.textSecondary,
                                        style = StitchTextStyles.BodyBold
                                    )
                                }
                            }
                        }

                        else -> {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                    .clip(shape)
                                    .clickable(role = Role.Button) {
                                        haptics.tick()
                                        onDigit(key)
                                    },
                                shape = shape,
                                color = palette.cardSurface,
                                border = BorderStroke(1.dp, palette.borderSubtle)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        color = palette.textPrimary,
                                        style = StitchTextStyles.H2.copy(
                                            fontSize = 22.sp,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
