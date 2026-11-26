package com.efe.alarm.ui.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.CharStatus
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.TypingMissionEngine
import com.efe.alarm.domain.missions.TypingQuestion
import com.efe.alarm.domain.missions.TypingSubMode
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles

private fun parseTypingSubMode(raw: String): TypingSubMode = when (raw.trim().lowercase()) {
    "captcha", "code", "dikkat_kodu" -> TypingSubMode.CAPTCHA
    "unscramble", "words", "kelime_diz", "kelime_siralama" -> TypingSubMode.UNSCRAMBLE
    else -> TypingSubMode.SENTENCES
}

/** Preserves the current prompt across rotation so the typed answer still targets the same text. */
private val TypingQuestionSaver = listSaver<TypingQuestion, Any>(
    save = { question ->
        listOf(
            question.subMode.name,
            question.targetText,
            question.scrambledWords
        )
    },
    restore = { values ->
        TypingQuestion(
            subMode = TypingSubMode.valueOf(values[0] as String),
            targetText = values[1] as String,
            scrambledWords = (values[2] as List<*>).map { it as String }
        )
    }
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypingMissionView(
    difficulty: MissionDifficulty,
    rounds: Int,
    subMode: String = "default",
    customPhrase: String = "",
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
    val generateQuestionFor = { mode: TypingSubMode ->
        TypingMissionEngine.generateQuestion(
            subMode = mode,
            difficulty = difficulty,
            customPhrase = customPhrase.takeIf { it.isNotBlank() }
        )
    }
    var activeSubMode by rememberSaveable(subMode) { mutableStateOf(parseTypingSubMode(subMode)) }
    var currentRound by rememberSaveable { mutableIntStateOf(1) }
    var question by rememberSaveable(stateSaver = TypingQuestionSaver) {
        mutableStateOf(generateQuestionFor(activeSubMode))
    }

    var typedText by rememberSaveable { mutableStateOf("") }
    var selectedWordIndices by rememberSaveable { mutableStateOf<List<Int>>(emptyList()) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackKind by remember { mutableStateOf(MissionFeedbackKind.ERROR) }
    val mistakeTracker = rememberConsecutiveMistakeState()
    val haptics = rememberMissionHaptics()

    val isUnscramble = activeSubMode == TypingSubMode.UNSCRAMBLE
    val currentCandidate = if (isUnscramble) {
        selectedWordIndices.joinToString(" ") { idx -> question.scrambledWords[idx] }
    } else {
        typedText
    }

    val charStatuses = remember(question.targetText, currentCandidate) {
        TypingMissionEngine.evaluateTyping(question.targetText, currentCandidate)
    }

    val annotatedTarget = remember(question.targetText, charStatuses, palette) {
        buildAnnotatedString {
            question.targetText.forEachIndexed { index, ch ->
                val status = charStatuses.getOrElse(index) { CharStatus.PENDING }
                val color = when (status) {
                    CharStatus.MATCH -> palette.success
                    CharStatus.MISMATCH -> palette.danger
                    CharStatus.PENDING -> palette.textMuted
                }
                withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
                    append(ch)
                }
            }
        }
    }

    fun submitTyping() {
        onInteraction()
        if (TypingMissionEngine.isCompleted(question.targetText, currentCandidate)) {
            mistakeTracker.recordSuccess()
            feedbackMessage = null
            if (currentRound >= totalRounds) {
                onCompleted()
            } else {
                currentRound += 1
                question = generateQuestionFor(activeSubMode)
                typedText = ""
                selectedWordIndices = emptyList()
            }
        } else {
            feedbackKind = MissionFeedbackKind.ERROR
            feedbackMessage = if (isUnscramble) {
                "Kelime sırası hedef cümleyle eşleşmiyor."
            } else {
                "Yazılan metin hedefle tam eşleşmiyor."
            }
            haptics.mistake()
            mistakeTracker.recordMistake(
                onVolumeBoost = onVolumeBoost,
                onOverdriveVolume = onOverdriveVolume
            )
        }
    }

    MissionShellScaffold(
        title = "Yazı & Kod",
        currentRound = currentRound,
        totalRounds = totalRounds,
        isTestMode = isTestMode,
        lockedVolumePercent = lockedVolumePercent,
        onExitTest = onExitTest,
        showChrome = showChrome
    ) {
        MissionSubModeTabs(
            items = listOf(
                TypingSubMode.SENTENCES to "Cümle Yazma",
                TypingSubMode.CAPTCHA to "Dikkat Kodu",
                TypingSubMode.UNSCRAMBLE to "Kelime Diz"
            ),
            selected = activeSubMode,
            onSelect = { selected ->
                onInteraction()
                activeSubMode = selected
                question = generateQuestionFor(selected)
                typedText = ""
                selectedWordIndices = emptyList()
                feedbackMessage = null
            }
        )

        val modeTitle = when (activeSubMode) {
            TypingSubMode.SENTENCES -> "Cümle & Kod Yazma"
            TypingSubMode.CAPTCHA -> "DİKKAT KODU"
            TypingSubMode.UNSCRAMBLE -> "KELİME SIRALAMA"
        }
        RibbonBanner(title = modeTitle, leadingIcon = Icons.Rounded.Keyboard)

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = palette.surfaceTint,
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                text = when (activeSubMode) {
                    TypingSubMode.SENTENCES -> "Aşağıdaki cümleyi noktalama dahil eksiksiz yaz:"
                    TypingSubMode.CAPTCHA -> "Dikkat kodunu büyük harf ve rakamlarla tek tek yaz:"
                    TypingSubMode.UNSCRAMBLE -> "Aşağıdaki kelimelere sırayla dokunarak cümleyi kur:"
                },
                color = palette.textSecondary,
                style = StitchTextStyles.Caption
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isUnscramble) {
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = palette.textMuted)) {
                            append("Aşağıdaki kelimeleri anlamlı cümle olacak şekilde sırayla seç (${question.scrambledWords.size} kelime)")
                        }
                    }
                } else {
                    annotatedTarget
                },
                style = if (activeSubMode == TypingSubMode.CAPTCHA) {
                    StitchTextStyles.H1.copy(
                        fontSize = 26.sp,
                        letterSpacing = 3.sp,
                        fontFeatureSettings = "tnum"
                    )
                } else {
                    StitchTextStyles.H2.copy(lineHeight = 28.sp)
                }
            )
        }

        if (isUnscramble) {
            CoquetteCard(
                modifier = Modifier.fillMaxWidth(),
                isActive = selectedWordIndices.isNotEmpty(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Seçilen Kelimeler",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                    if (selectedWordIndices.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) {
                                    onInteraction()
                                    selectedWordIndices = emptyList()
                                    feedbackMessage = null
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.danger.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                            border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Temizle",
                                    tint = palette.danger,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Temizle",
                                    color = palette.danger,
                                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = currentCandidate.ifEmpty { "Kelimelere dokunmaya başla..." },
                    color = if (currentCandidate.isEmpty()) palette.textMuted else palette.textPrimary,
                    style = StitchTextStyles.BodyBold
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                question.scrambledWords.forEachIndexed { index, word ->
                    val isUsed = index in selectedWordIndices
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                enabled = !isUsed,
                                role = Role.Button
                            ) {
                                onInteraction()
                                feedbackMessage = null
                                selectedWordIndices = selectedWordIndices + index
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUsed) palette.surfaceTint else palette.surfaceSecondary,
                        border = BorderStroke(
                            1.dp,
                            if (isUsed) palette.borderSubtle.copy(alpha = 0.45f) else palette.borderSubtle
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = word,
                                color = if (isUsed) palette.textMuted else palette.textPrimary,
                                style = StitchTextStyles.BodyBold
                            )
                        }
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = typedText,
                onValueChange = { incoming ->
                    onInteraction()
                    val addedCount = incoming.length - typedText.length
                    val insertedSlice = if (addedCount > 0) {
                        incoming.substring(typedText.length.coerceAtMost(incoming.length))
                    } else {
                        ""
                    }
                    val isMultiWordPaste = insertedSlice.trim().contains(' ')
                    val isLargePaste = addedCount >= 18
                    if (!isUnscramble && (isLargePaste || (addedCount > 4 && isMultiWordPaste))) {
                        feedbackKind = MissionFeedbackKind.ERROR
                        feedbackMessage = "Yapıştırma Korumalı"
                        return@OutlinedTextField
                    }
                    feedbackMessage = null
                    typedText = if (activeSubMode == TypingSubMode.CAPTCHA) {
                        incoming.uppercase()
                    } else {
                        incoming
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        text = if (activeSubMode == TypingSubMode.CAPTCHA) "Dikkat kodunu yaz" else "Metni buraya yaz",
                        style = StitchTextStyles.Caption
                    )
                },
                singleLine = activeSubMode == TypingSubMode.CAPTCHA,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.borderActive,
                    unfocusedBorderColor = palette.borderSubtle,
                    focusedContainerColor = palette.cardSurface,
                    unfocusedContainerColor = palette.cardSurface,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    cursorColor = palette.primary
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = if (activeSubMode == TypingSubMode.CAPTCHA) {
                        KeyboardCapitalization.Characters
                    } else {
                        KeyboardCapitalization.Sentences
                    },
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submitTyping() })
            )
        }

        MissionFeedbackBanner(message = feedbackMessage, kind = feedbackKind)

        PrimaryPinkButton(
            text = "Doğrula",
            onClick = { submitTyping() },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
