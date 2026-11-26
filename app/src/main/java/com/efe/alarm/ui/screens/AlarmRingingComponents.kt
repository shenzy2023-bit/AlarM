package com.efe.alarm.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.StitchDarkNeonTokens
import com.efe.alarm.ui.theme.StitchLightTokens
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.VolumeLockBadge

@Composable
internal fun TopVolumeLockBanner() {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(9999.dp),
        color = palette.surfaceSecondary.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, palette.borderSubtle),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.textInverse,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🔒 Ses ve Geri Tuşları Kilitli! Alarm görevi bekliyor.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = "ZORUNLU",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
internal fun RingingStatusHeader(
    timeText: String,
    alarmLabel: String,
    dateText: String,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    isDarkBackdrop: Boolean = false
) {
    val palette = LocalCoquettePalette.current
    val pulseTransition = rememberInfiniteTransition(label = "ringingPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringingPulseAlpha"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(9999.dp),
            color = palette.surfaceSecondary.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, palette.borderActive.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier
                        .size(17.dp)
                        .alpha(pulseAlpha)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ALARM ÇALIYOR",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.ExtraBold)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(palette.danger)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = if (isDarkBackdrop) {
                StitchDarkNeonTokens.CardSurface.copy(alpha = 0.72f)
            } else {
                StitchLightTokens.CardSurface.copy(alpha = 0.78f)
            },
            border = BorderStroke(
                1.dp,
                if (isDarkBackdrop) {
                    StitchDarkNeonTokens.BorderSubtle.copy(alpha = 0.75f)
                } else {
                    StitchLightTokens.BorderSubtle.copy(alpha = 0.85f)
                }
            ),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeText,
                    color = primaryTextColor,
                    style = StitchTextStyles.ClockHero,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$alarmLabel • $dateText",
                    color = secondaryTextColor,
                    style = StitchTextStyles.Body,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun VolumeControlRow(
    lockedVolumePercent: Int,
    vibrationEnabled: Boolean,
    showDebugVolumeControls: Boolean,
    onVolumeBoost: () -> Unit,
    onOverdriveVolume: () -> Unit
) {
    val palette = LocalCoquettePalette.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badgeModifier = if (showDebugVolumeControls) {
                Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .clickable(role = Role.Button, onClick = onOverdriveVolume)
            } else {
                Modifier.defaultMinSize(minHeight = 48.dp)
            }
            Box(
                modifier = badgeModifier,
                contentAlignment = Alignment.Center
            ) {
                VolumeLockBadge(volumePercent = lockedVolumePercent)
            }

            if (showDebugVolumeControls) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(9999.dp))
                        .clickable(role = Role.Button, onClick = onVolumeBoost),
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    shadowElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+%5 Artış Test",
                            color = palette.primaryDeep,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        if (vibrationEnabled) {
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceTint.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yoğun Titreşim Açık",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MissionSummaryCard(
    missionType: MissionType,
    difficulty: MissionDifficulty,
    rounds: Int,
    wallpaperTitle: String,
    wakeUpCheckEnabled: Boolean
) {
    val palette = LocalCoquettePalette.current

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kilitli Sabah Görevi",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MiniBowBadge(text = "Zorunlu")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = missionTypeIcon(missionType),
                            contentDescription = null,
                            tint = palette.textInverse,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = missionType.displayTitleTr,
                            color = palette.textPrimary,
                            style = StitchTextStyles.H2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = missionType.subtitleTr,
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                LaceDivider()
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SummaryChip(
                        text = "${difficulty.displayTr} Zorluk",
                        textColor = palette.primaryDeep
                    )
                    SummaryChip(
                        text = "$rounds Tur Çözüm",
                        textColor = palette.textSecondary
                    )
                    SummaryChip(
                        text = wallpaperTitle,
                        textColor = palette.textSecondary
                    )
                    if (wakeUpCheckEnabled) {
                        SummaryChip(
                            text = "Uyanıklık Kontrolü",
                            textColor = palette.success,
                            leadingIcon = Icons.Rounded.Security
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceSecondary
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$rounds adımı doğru tamamlamadan alarm susturulamaz veya ses kısılamaz.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption
                )
            }
        }
    }
}

@Composable
private fun SummaryChip(
    text: String,
    textColor: Color,
    leadingIcon: ImageVector? = null
) {
    val palette = LocalCoquettePalette.current
    Surface(
        shape = RoundedCornerShape(9999.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = textColor,
                style = StitchTextStyles.Caption.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun SnoozeActionButton(
    snoozeRemaining: Int,
    onClick: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.borderSubtle),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Snooze,
                contentDescription = null,
                tint = palette.primaryDeep,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ertele (Son $snoozeRemaining Hak • 5 Dakika)",
                color = palette.textSecondary,
                style = StitchTextStyles.BodyBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun LockedSnoozeBadge() {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceTint.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Erteleme hakkı kalmadı",
                color = palette.textMuted,
                style = StitchTextStyles.Caption
            )
        }
    }
}

internal fun missionTypeIcon(type: MissionType): ImageVector = when (type) {
    MissionType.MATH -> Icons.Rounded.Calculate
    MissionType.TYPING -> Icons.Rounded.Keyboard
    MissionType.PATTERN -> Icons.Rounded.TouchApp
    MissionType.MEMORY -> Icons.Rounded.GridView
    MissionType.STROOP -> Icons.Rounded.Palette
    MissionType.SHAKE -> Icons.Rounded.Bolt
    MissionType.COMBO -> Icons.Rounded.Layers
}
