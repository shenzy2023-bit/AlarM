package com.efe.alarm.ui.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.StroopColor
import com.efe.alarm.domain.missions.StroopMissionEngine
import com.efe.alarm.domain.missions.StroopQuestion
import com.efe.alarm.domain.missions.StroopSubMode
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix

private fun parseStroopSubMode(raw: String): StroopSubMode = when (raw.trim().lowercase()) {
    "word_meaning", "meaning", "kelime", "kelime_anlami" -> StroopSubMode.WORD_MEANING
    else -> StroopSubMode.INK_COLOR
}

/** Keeps the current word/ink pairing across rotation so answers stay meaningful. */
private val StroopQuestionSaver = listSaver<StroopQuestion, Any>(
    save = { question ->
        listOf(
            question.subMode.name,
            question.wordColor.name,
            question.inkColor.name,
            question.options.map { it.name }
        )
    },
    restore = { values ->
        StroopQuestion(
            subMode = StroopSubMode.valueOf(values[0] as String),
            wordColor = StroopColor.valueOf(values[1] as String),
            inkColor = StroopColor.valueOf(values[2] as String),
            options = (values[3] as List<*>).map { StroopColor.valueOf(it as String) }
        )
    }
)

@Composable
fun StroopMissionView(
    difficulty: MissionDifficulty,
    rounds: Int,
    subMode: String = "default",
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
    val generateQuestionFor = { mode: StroopSubMode ->
        StroopMissionEngine.generateQuestion(
            subMode = mode,
            difficulty = difficulty
        )
    }
    var activeSubMode by rememberSaveable(subMode) { mutableStateOf(parseStroopSubMode(subMode)) }
    var currentRound by rememberSaveable { mutableIntStateOf(1) }
    var question by rememberSaveable(stateSaver = StroopQuestionSaver) {
        mutableStateOf(generateQuestionFor(activeSubMode))
    }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    val mistakeTracker = rememberConsecutiveMistakeState()
    val haptics = rememberMissionHaptics()

    MissionShellScaffold(
        title = "Renk Çelişkisi",
        currentRound = currentRound,
        totalRounds = totalRounds,
        isTestMode = isTestMode,
        lockedVolumePercent = lockedVolumePercent,
        onExitTest = onExitTest,
        showChrome = showChrome
    ) {
        MissionSubModeTabs(
            items = listOf(
                StroopSubMode.INK_COLOR to "Harf Rengi Modu" + palette.bowSuffix,
                StroopSubMode.WORD_MEANING to "Kelime Anlamı"
            ),
            selected = activeSubMode,
            onSelect = { selected ->
                onInteraction()
                activeSubMode = selected
                question = generateQuestionFor(selected)
                feedbackMessage = null
            }
        )

        RibbonBanner(
            title = if (activeSubMode == StroopSubMode.INK_COLOR) {
                "HARF RENGİ MODU"
            } else {
                "KELİME ANLAMI MODU"
            },
            leadingIcon = Icons.Rounded.Palette
        )

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = palette.surfaceSecondary,
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = if (activeSubMode == StroopSubMode.INK_COLOR) {
                    "Yazının anlamını değil, HARF RENGİNİ seç"
                } else {
                    "Yazının rengini değil, KELİME ANLAMINI seç"
                },
                color = palette.textPrimary,
                style = StitchTextStyles.BodyBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            isActive = true,
            contentPadding = PaddingValues(vertical = 32.dp, horizontal = 20.dp)
        ) {
            Text(
                text = question.wordColor.displayNameTr,
                color = Color(question.inkColor.colorHexForTheme(palette.isDark)),
                style = StitchTextStyles.ClockMedium.copy(
                    fontSize = 40.sp,
                    lineHeight = 46.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        MissionFeedbackBanner(
            message = feedbackMessage,
            kind = MissionFeedbackKind.ERROR
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            question.options.chunked(2).forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowOptions.forEach { option ->
                        val swatchColor = Color(option.colorHexForTheme(palette.isDark))
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Button) {
                                    onInteraction()
                                    if (StroopMissionEngine.validateChoice(question, option)) {
                                        feedbackMessage = null
                                        mistakeTracker.recordSuccess()
                                        if (currentRound >= totalRounds) {
                                            onCompleted()
                                        } else {
                                            currentRound += 1
                                            question = generateQuestionFor(activeSubMode)
                                        }
                                    } else {
                                        feedbackMessage = "Yanlış seçim! Yeni renk sorusu geldi."
                                        question = generateQuestionFor(activeSubMode)
                                        haptics.mistake()
                                        mistakeTracker.recordMistake(
                                            onVolumeBoost = onVolumeBoost,
                                            onOverdriveVolume = onOverdriveVolume
                                        )
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardSurface,
                            border = BorderStroke(1.5.dp, palette.borderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(1.5.dp, palette.cardSurface, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = option.displayNameTr,
                                    color = palette.textPrimary,
                                    style = StitchTextStyles.BodyBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (rowOptions.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
