package com.efe.alarm.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.PinkToggleSwitch
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.TabularDigitsStyle
import com.efe.alarm.ui.theme.VolumeLockBadge
import com.efe.alarm.utils.AlarmUtils
import java.util.Locale

private val TurkishDayLabels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cts", "Paz")

@Composable
internal fun NextAlarmHeroCard(
    palette: CoquettePalette,
    nextAlarm: AlarmEntity?,
    nextTriggerMs: Long?,
    nowMs: Long,
    maxVolumePercent: Int,
    onPreviewRing: (AlarmEntity) -> Unit,
    onToggleActive: (AlarmEntity, Boolean) -> Unit,
    onCreateNewAlarm: () -> Unit
) {
    if (nextAlarm == null || nextTriggerMs == null) {
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            isActive = false,
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RibbonBanner(title = "Sıradaki Alarm")
                    Text(
                        text = "Açık alarm yok",
                        color = palette.textPrimary,
                        style = StitchTextStyles.H1.copy(fontSize = 22.sp)
                    )
                    Text(
                        text = "Sabah rutinin için görev kilitli ilk alarmını şimdi kur.",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption
                    )
                }
                CrescentMoonBadge(palette = palette, badgeText = "Hazır")
            }
            Spacer(modifier = Modifier.height(14.dp))
            PrimaryPinkButton(
                text = "Yeni Alarm",
                leadingIcon = Icons.Rounded.Add,
                onClick = onCreateNewAlarm,
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    val mission = MissionType.fromStorageKey(nextAlarm.challengeType)
    val timeFormatted = String.format(
        Locale.getDefault(),
        "%02d:%02d",
        nextAlarm.timeHour,
        nextAlarm.timeMinute
    )
    val periodLabel = periodLabelTr(nextAlarm.timeHour)
    val countdownText = AlarmUtils.formatTimeUntilTr(nextTriggerMs, nowMs)

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = true,
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(palette.success)
                    )
                    Text(
                        text = "Sıradaki Alarm",
                        color = palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = countdownText,
                        color = palette.textSecondary,
                        style = TabularDigitsStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = timeFormatted,
                        color = palette.textPrimary,
                        style = TabularDigitsStyle.copy(
                            fontSize = 40.sp,
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.2).sp
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surfaceSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    ) {
                        Text(
                            text = periodLabel,
                            color = palette.primaryDeep,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = nextAlarm.label.ifBlank { "Sabah Alarmı" },
                    color = palette.textSecondary,
                    style = StitchTextStyles.BodyBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            CrescentMoonBadge(palette = palette, badgeText = "Görevli")
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeroInfoTile(
                modifier = Modifier.weight(1f),
                palette = palette,
                icon = missionIcon(mission),
                caption = "SABAH GÖREVİ",
                value = "${nextAlarm.rounds} Tur ${mission.shortTitleTr}"
            )
            HeroInfoTile(
                modifier = Modifier.weight(1f),
                palette = palette,
                icon = Icons.Rounded.MusicNote,
                caption = "MELODİ & SES",
                value = "${nextAlarm.soundName} %$maxVolumePercent"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { onPreviewRing(nextAlarm) },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Uyanışı Önizle",
                            color = palette.primaryDeep,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }

                if (nextAlarm.volumeLockEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = palette.success,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Kilitli Mod",
                            color = palette.success,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            PinkToggleSwitch(
                checked = nextAlarm.isActive,
                onCheckedChange = { onToggleActive(nextAlarm, it) }
            )
        }
    }
}

@Composable
private fun HeroInfoTile(
    palette: CoquettePalette,
    icon: ImageVector,
    caption: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceTint,
        border = BorderStroke(1.dp, palette.borderSubtle.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.cardSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = caption,
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    ),
                    maxLines = 1
                )
                Text(
                    text = value,
                    color = palette.textPrimary,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CrescentMoonBadge(
    palette: CoquettePalette,
    badgeText: String
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .offset(y = rememberGentleFloat())
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (palette.isOled) {
                        Brush.radialGradient(
                            listOf(
                                palette.primary.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(palette.surfaceSecondary, palette.cardSurface)
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(52.dp)) {
                val w = size.width
                val h = size.height
                val moonPath = Path().apply {
                    addOval(
                        Rect(
                            left = w * 0.12f,
                            top = h * 0.10f,
                            right = w * 0.88f,
                            bottom = h * 0.88f
                        )
                    )
                }
                drawPath(
                    path = moonPath,
                    brush = Brush.linearGradient(
                        listOf(palette.accentCoral, palette.primarySoft)
                    )
                )
                drawCircle(
                    color = palette.surfaceSecondary,
                    radius = w * 0.30f,
                    center = Offset(w * 0.64f, h * 0.38f)
                )
                drawCircle(
                    color = palette.primary,
                    radius = w * 0.05f,
                    center = Offset(w * 0.82f, h * 0.22f)
                )
                drawCircle(
                    color = palette.primarySoft,
                    radius = w * 0.04f,
                    center = Offset(w * 0.74f, h * 0.72f)
                )
            }
        }
        Surface(
            modifier = Modifier.align(Alignment.TopEnd),
            shape = RoundedCornerShape(9999.dp),
            color = palette.primary
        ) {
            Text(
                text = badgeText,
                color = palette.textInverse,
                style = StitchTextStyles.Caption.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AlarmListCard(
    palette: CoquettePalette,
    alarm: AlarmEntity,
    maxVolumePercent: Int,
    onToggleActive: (Boolean) -> Unit,
    onTestMission: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mission = MissionType.fromStorageKey(alarm.challengeType)
    val difficulty = MissionDifficulty.fromStorageKey(alarm.difficulty)
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", alarm.timeHour, alarm.timeMinute)
    val isOneTime = AlarmUtils.isOneTime(alarm.daysOfWeek)

    CoquetteCard(
        modifier = modifier.fillMaxWidth(),
        isActive = alarm.isActive,
        containerColor = if (alarm.isActive) palette.cardSurface else palette.cardSurface.copy(alpha = 0.78f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = timeFormatted,
                        color = if (alarm.isActive) palette.textPrimary else palette.textMuted,
                        style = TabularDigitsStyle.copy(
                            fontSize = 34.sp,
                            lineHeight = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.0).sp
                        )
                    )
                    Text(
                        text = periodLabelTr(alarm.timeHour),
                        color = if (alarm.isActive) palette.textSecondary else palette.textMuted,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alarm.label.ifBlank { "Sabah Alarmı" },
                    color = if (alarm.isActive) palette.textPrimary else palette.textSecondary,
                    style = StitchTextStyles.BodyBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            PinkToggleSwitch(
                checked = alarm.isActive,
                onCheckedChange = onToggleActive
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (isOneTime) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = if (alarm.isActive) "Tek Seferlik" else "Tek Seferlik (Kapalı)",
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TurkishDayLabels.forEach { day ->
                    val selected = isDayActiveForAlarm(alarm.daysOfWeek, day)
                    val chipBg = when {
                        selected && alarm.isActive -> palette.primary
                        selected -> palette.primarySoft
                        else -> palette.surfaceTint
                    }
                    val chipText = if (selected) palette.textInverse else palette.textMuted
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(chipBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            color = chipText,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LaceDivider()
        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = missionIcon(mission),
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${mission.displayTitleTr} • ${alarm.rounds} Tur • ${difficulty.displayTr}",
                        color = palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            if (alarm.volumeLockEnabled) {
                VolumeLockBadge(
                    volumePercent = maxVolumePercent,
                    label = "${alarm.soundName} • %$maxVolumePercent Kilitli"
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.surfaceTint,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = alarm.soundName,
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            if (alarm.wakeUpCheckEnabled) {
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.surfaceTint,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "3 dk Teyit",
                            color = palette.primaryDeep,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceTint
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onTestMission)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Görevi Dene",
                        color = palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, onClick = onEdit)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Düzenle",
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Alarmı Sil",
                            tint = palette.danger,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun periodLabelTr(hour: Int): String = when (hour) {
    in 5..11 -> "Sabah"
    in 12..16 -> "Öğle"
    in 17..21 -> "Akşam"
    else -> "Gece"
}

internal fun missionIcon(mission: MissionType): ImageVector = when (mission) {
    MissionType.MATH -> Icons.Rounded.Calculate
    MissionType.TYPING -> Icons.Rounded.EditNote
    MissionType.PATTERN -> Icons.Rounded.TouchApp
    MissionType.MEMORY -> Icons.Rounded.GridView
    MissionType.STROOP -> Icons.Rounded.Palette
    MissionType.SHAKE -> Icons.Rounded.Vibration
    MissionType.COMBO -> Icons.Rounded.AutoAwesome
}

private fun isDayActiveForAlarm(daysOfWeek: String, trDay: String): Boolean {
    val normalized = daysOfWeek.trim()
    if (AlarmUtils.isOneTime(normalized)) return false
    if (normalized.equals("Daily", ignoreCase = true) ||
        normalized.equals("Her Gün", ignoreCase = true)
    ) {
        return true
    }
    if (normalized.equals("Mon-Fri", ignoreCase = true) ||
        normalized.equals("Hafta İçi", ignoreCase = true)
    ) {
        return trDay in listOf("Pzt", "Sal", "Çar", "Per", "Cum")
    }
    if (normalized.equals("Sat-Sun", ignoreCase = true) ||
        normalized.equals("Hafta Sonu", ignoreCase = true)
    ) {
        return trDay in listOf("Cts", "Paz")
    }
    val aliases = when (trDay) {
        "Pzt" -> setOf("Pzt", "Mon")
        "Sal" -> setOf("Sal", "Tue")
        "Çar" -> setOf("Çar", "Wed")
        "Per" -> setOf("Per", "Thu")
        "Cum" -> setOf("Cum", "Fri")
        "Cts" -> setOf("Cts", "Sat")
        "Paz" -> setOf("Paz", "Sun")
        else -> setOf(trDay)
    }
    return normalized
        .split(",")
        .map { it.trim() }
        .any { token -> aliases.any { alias -> token.equals(alias, ignoreCase = true) } }
}
