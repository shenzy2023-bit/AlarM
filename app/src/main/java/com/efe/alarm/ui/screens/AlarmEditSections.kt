package com.efe.alarm.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.Motion
import com.efe.alarm.ui.theme.PinkToggleSwitch
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.TabularDigitsStyle
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.ui.theme.showsRibbons
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.utils.AlarmUtils
import java.util.Locale

private val EditDayOrder = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cts", "Paz")
private val TimePresets = listOf(6 to 30, 7 to 0, 7 to 30, 8 to 0, 9 to 0)

internal data class MathOpOption(
    val key: String,
    val symbol: String,
    val labelTr: String
)

internal val MathOperationOptions = listOf(
    MathOpOption("Addition", "+", "Toplama"),
    MathOpOption("Subtraction", "-", "Çıkarma"),
    MathOpOption("Multiplication", "×", "Çarpma"),
    MathOpOption("Division", "÷", "Bölme")
)

@Composable
internal fun TimePickerSectionCard(
    palette: CoquettePalette,
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitleRow(
                palette = palette,
                icon = Icons.Rounded.Schedule,
                title = "Uyanış Saati"
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = when (hour) {
                        in 5..11 -> "Sabah Vakti ☀️"
                        in 12..16 -> "Öğle Vakti 🌤️"
                        in 17..21 -> "Akşam Vakti 🌇"
                        else -> "Gece Vakti 🌙"
                    },
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            TimeStepperColumn(
                palette = palette,
                valueText = String.format(Locale.getDefault(), "%02d", hour),
                unitLabel = "SAAT",
                onIncrement = { onHourChange((hour + 1) % 24) },
                onDecrement = { onHourChange((hour + 23) % 24) }
            )

            Text(
                text = ":",
                color = palette.primary,
                style = TabularDigitsStyle.copy(
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)
            )

            TimeStepperColumn(
                palette = palette,
                valueText = String.format(Locale.getDefault(), "%02d", minute),
                unitLabel = "DAKİKA",
                onIncrement = { onMinuteChange((minute + 1) % 60) },
                onDecrement = { onMinuteChange((minute + 59) % 60) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimePresets.forEach { (presetH, presetM) ->
                val isSelected = hour == presetH && minute == presetM
                val presetText = String.format(Locale.getDefault(), "%02d:%02d", presetH, presetM)
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 58.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) {
                            onHourChange(presetH)
                            onMinuteChange(presetM)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = presetText,
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = TabularDigitsStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeStepperColumn(
    palette: CoquettePalette,
    valueText: String,
    unitLabel: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(width = 72.dp, height = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onIncrement),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "$unitLabel artır",
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(width = 86.dp, height = 82.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surfaceSecondary)
                .border(1.5.dp, palette.borderSubtle, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = valueText,
                color = palette.textPrimary,
                style = TabularDigitsStyle.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }

        Surface(
            modifier = Modifier
                .size(width = 72.dp, height = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onDecrement),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "$unitLabel azalt",
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Text(
            text = unitLabel,
            color = palette.textMuted,
            style = StitchTextStyles.Caption.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        )
    }
}

@Composable
internal fun AlarmLabelSectionCard(
    palette: CoquettePalette,
    label: String,
    onLabelChange: (String) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        SectionTitleRow(
            palette = palette,
            icon = Icons.Rounded.Bookmark,
            title = "Alarm Etiketi"
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = label,
            onValueChange = onLabelChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(
                    text = "Örn. Sabah Rutini 🌸",
                    color = palette.textMuted,
                    style = StitchTextStyles.Body
                )
            },
            trailingIcon = {
                if (LocalCoquettePalette.current.showsRibbons) {
                    Text(text = "🎀", fontSize = 16.sp)
                }
            },
            textStyle = StitchTextStyles.Body.copy(
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.surfaceTint,
                unfocusedContainerColor = palette.surfaceTint,
                focusedBorderColor = palette.borderActive,
                unfocusedBorderColor = palette.borderSubtle,
                cursorColor = palette.primary
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RepeatDaysSectionCard(
    palette: CoquettePalette,
    selectedDays: Set<String>,
    onSelectedDaysChange: (Set<String>) -> Unit
) {
    val weekdays = setOf("Pzt", "Sal", "Çar", "Per", "Cum")
    val weekend = setOf("Cts", "Paz")
    val allDays = EditDayOrder.toSet()

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        SectionTitleRow(
            palette = palette,
            icon = Icons.Rounded.CalendarToday,
            title = "Tekrarlama Günleri"
        )
        Spacer(modifier = Modifier.height(10.dp))

        // FlowRow instead of a horizontally clipped Row: the "Tek Seferlik" preset used to be
        // sliced by the card's rounded clip on 1080px screens and at larger font scales.
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf(
                "Hafta İçi" to weekdays,
                "Hafta Sonu" to weekend,
                "Her Gün" to allDays,
                "Tek Seferlik" to emptySet()
            )
            presets.forEach { (title, targetSet) ->
                val isSelected = selectedDays == targetSet
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) palette.primary else palette.surfaceSecondary,
                    animationSpec = tween(Motion.Fast),
                    label = "presetContainer_$title"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) palette.textInverse else palette.primaryDeep,
                    animationSpec = tween(Motion.Fast),
                    label = "presetContent_$title"
                )
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) { onSelectedDaysChange(targetSet) },
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = contentColor,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EditDayOrder.forEach { day ->
                val active = selectedDays.contains(day)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Checkbox) {
                            val next = selectedDays.toMutableSet()
                            if (active) next.remove(day) else next.add(day)
                            onSelectedDaysChange(next)
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (active) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = day,
                            color = if (active) palette.textInverse else palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MissionTypeSectionCard(
    palette: CoquettePalette,
    selectedMission: MissionType,
    customPhrase: String,
    selectedMathOps: Set<String>,
    onSelectMission: (MissionType) -> Unit,
    onCustomPhraseChange: (String) -> Unit,
    onToggleMathOp: (String) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitleRow(
                palette = palette,
                icon = Icons.Rounded.Psychology,
                title = "Sabah Görevi Türü"
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary
            ) {
                Text(
                    text = "Kilitli Uyanış",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MissionType.entries.forEachIndexed { index, mission ->
                val isSelected = mission == selectedMission
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.RadioButton) { onSelectMission(mission) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) palette.surfaceSecondary else palette.surfaceTint,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) palette.borderActive else palette.borderSubtle
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) palette.primary else palette.cardSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = editMissionIcon(mission),
                                    contentDescription = null,
                                    tint = if (isSelected) palette.textInverse else palette.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${index + 1}. ${mission.displayTitleTr}",
                                    color = palette.textPrimary,
                                    style = StitchTextStyles.Body.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = mission.subtitleTr,
                                    color = if (isSelected) palette.primaryDeep else palette.textMuted,
                                    style = StitchTextStyles.Caption.copy(fontSize = 12.sp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) palette.primary else palette.textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        if (selectedMission == MissionType.TYPING) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🌸 Sabah Niyeti & Doğrulama Cümlesi",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = customPhrase,
                        onValueChange = onCustomPhraseChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Bugün harika şeyler başaracağım!",
                                color = palette.textMuted,
                                style = StitchTextStyles.Caption
                            )
                        },
                        textStyle = StitchTextStyles.Caption.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.cardSurface,
                            unfocusedContainerColor = palette.cardSurface,
                            focusedBorderColor = palette.borderActive,
                            unfocusedBorderColor = palette.borderSubtle,
                            cursorColor = palette.primary
                        )
                    )
                }
            }
        }

        if (selectedMission == MissionType.MATH) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Matematik İşlemleri (En az 1 işlem seç)",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MathOperationOptions.forEach { op ->
                            val isSelected = selectedMathOps.contains(op.key)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Checkbox) { onToggleMathOp(op.key) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) palette.primary else palette.cardSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) palette.primaryDeep else palette.borderSubtle
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = op.symbol,
                                        color = if (isSelected) palette.textInverse else palette.textPrimary,
                                        style = StitchTextStyles.H2.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                    Text(
                                        text = op.labelTr,
                                        color = if (isSelected) palette.textInverse else palette.textMuted,
                                        style = StitchTextStyles.Caption.copy(fontSize = 10.sp)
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

@Composable
internal fun DifficultyAndRoundsSectionCard(
    palette: CoquettePalette,
    selectedDifficulty: MissionDifficulty,
    rounds: Int,
    onSelectDifficulty: (MissionDifficulty) -> Unit,
    onSelectRounds: (Int) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitleRow(
                palette = palette,
                icon = Icons.Rounded.Speed,
                title = "Zorluk Seviyesi"
            )
            Text(
                text = "${selectedDifficulty.displayTr} Zorluk",
                color = palette.primaryDeep,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = listOf(
                MissionDifficulty.EASY to "Kolay",
                MissionDifficulty.MEDIUM to "Orta" + LocalCoquettePalette.current.bowSuffix,
                MissionDifficulty.HARD to "Zor 🔥"
            )
            options.forEach { (difficulty, text) ->
                val isSelected = selectedDifficulty == difficulty
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.RadioButton) { onSelectDifficulty(difficulty) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = text,
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tur / Soru Sayısı",
                color = palette.textPrimary,
                style = StitchTextStyles.BodyBold
            )
            Text(
                text = "$rounds Tur Tamamlama",
                color = palette.textMuted,
                style = TabularDigitsStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..5).forEach { count ->
                val isSelected = rounds == count
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.RadioButton) { onSelectRounds(count) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$count Tur",
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = TabularDigitsStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SnoozeLimitSectionCard(
    palette: CoquettePalette,
    snoozeLimit: Int,
    onSelectSnoozeLimit: (Int) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitleRow(
                palette = palette,
                icon = Icons.Rounded.Snooze,
                title = "Erteleme İzni"
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary
            ) {
                Text(
                    text = "Disiplin Modu",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = listOf(
                0 to "Kapalı (0)",
                1 to "1 Kez (5 dk)",
                2 to "2 Kez (10 dk)"
            )
            options.forEach { (limitValue, labelText) ->
                val isSelected = snoozeLimit == limitValue
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.RadioButton) { onSelectSnoozeLimit(limitValue) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelText,
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Erteleme hakkın bittiğinde görev tamamlanana kadar alarm susmaz.",
            color = palette.textMuted,
            style = StitchTextStyles.Caption
        )
    }
}

@Composable
internal fun WakeUpCheckSectionCard(
    palette: CoquettePalette,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                SectionTitleRow(
                    palette = palette,
                    icon = Icons.Rounded.VerifiedUser,
                    title = "3 Dk Sonra Uyanıklık Kontrolü"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alarm kapandıktan 3 dakika sonra uyanık olduğunu doğrulamanı ister.",
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption
                )
            }
            PinkToggleSwitch(
                checked = enabled,
                onCheckedChange = onEnabledChange
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🛡️", fontSize = 16.sp)
                Text(
                    text = "Geri uyuma riskini azaltır. Yanıt vermezsen alarm yeniden başlar.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption
                )
            }
        }
    }
}

@Composable
internal fun SectionTitleRow(
    palette: CoquettePalette,
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            color = palette.textPrimary,
            style = StitchTextStyles.BodyBold
        )
    }
}

private fun editMissionIcon(mission: MissionType): ImageVector = when (mission) {
    MissionType.MATH -> Icons.Rounded.Calculate
    MissionType.TYPING -> Icons.Rounded.EditNote
    MissionType.PATTERN -> Icons.Rounded.TouchApp
    MissionType.MEMORY -> Icons.Rounded.GridView
    MissionType.STROOP -> Icons.Rounded.Palette
    MissionType.SHAKE -> Icons.Rounded.Vibration
    MissionType.COMBO -> Icons.Rounded.AutoAwesome
}

internal fun parseDaysToTurkishSet(daysOfWeek: String): Set<String> {
    val normalized = daysOfWeek.trim()
    if (AlarmUtils.isOneTime(normalized)) return emptySet()
    if (normalized.equals("Daily", ignoreCase = true) ||
        normalized.equals("Her Gün", ignoreCase = true)
    ) {
        return EditDayOrder.toSet()
    }
    if (normalized.equals("Mon-Fri", ignoreCase = true) ||
        normalized.equals("Hafta İçi", ignoreCase = true)
    ) {
        return setOf("Pzt", "Sal", "Çar", "Per", "Cum")
    }
    if (normalized.equals("Sat-Sun", ignoreCase = true) ||
        normalized.equals("Hafta Sonu", ignoreCase = true)
    ) {
        return setOf("Cts", "Paz")
    }
    val map = mapOf(
        "pzt" to "Pzt", "mon" to "Pzt",
        "sal" to "Sal", "tue" to "Sal",
        "çar" to "Çar", "wed" to "Çar",
        "per" to "Per", "thu" to "Per",
        "cum" to "Cum", "fri" to "Cum",
        "cts" to "Cts", "sat" to "Cts",
        "paz" to "Paz", "sun" to "Paz"
    )
    return normalized
        .split(",")
        .mapNotNull { map[it.trim().lowercase()] }
        .toSet()
}

internal fun serializeTurkishDays(selected: Set<String>): String {
    if (selected.isEmpty()) return "Tek Seferlik"
    if (selected.size == 7) return "Her Gün"
    if (selected == setOf("Pzt", "Sal", "Çar", "Per", "Cum")) return "Hafta İçi"
    if (selected == setOf("Cts", "Paz")) return "Hafta Sonu"
    return EditDayOrder.filter { selected.contains(it) }.joinToString(",")
}

internal fun parseMathOperationsSet(raw: String): Set<String> {
    val result = mutableSetOf<String>()
    raw.split(",").forEach { token ->
        when (token.trim().lowercase()) {
            "+", "add", "addition" -> result.add("Addition")
            "-", "sub", "subtract", "subtraction" -> result.add("Subtraction")
            "*", "×", "x", "mul", "multiply", "multiplication" -> result.add("Multiplication")
            "/", "÷", "div", "divide", "division" -> result.add("Division")
        }
    }
    return result.ifEmpty { setOf("Addition", "Subtraction") }
}
