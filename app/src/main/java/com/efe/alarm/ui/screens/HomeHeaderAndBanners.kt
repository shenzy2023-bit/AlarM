package com.efe.alarm.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.TabularDigitsStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild
import java.util.Locale

@Composable
internal fun HomeTopHeader(
    palette: CoquettePalette,
    liveClockText: () -> String,
    showPermissionBadge: Boolean,
    grantedPermissionsCount: Int,
    isScrolled: Boolean,
    hazeState: HazeState,
    onOpenPermissionGate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val headerInnerHeight by animateDpAsState(
        targetValue = if (isScrolled) 52.dp else 60.dp,
        animationSpec = tween(durationMillis = 300),
        label = "headerInnerHeight"
    )
    val glassTintAlpha by animateFloatAsState(
        targetValue = if (isScrolled) {
            if (palette.isDark) 0.58f else 0.68f
        } else {
            if (palette.isDark) 0.42f else 0.52f
        },
        animationSpec = tween(durationMillis = 350),
        label = "headerGlassAlpha"
    )
    val headerElevation by animateDpAsState(
        targetValue = if (isScrolled) 16.dp else 10.dp,
        animationSpec = tween(durationMillis = 350),
        label = "headerElevation"
    )

    val pingTransition = rememberInfiniteTransition(label = "liveClockPing")
    val pingScale by pingTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "pingScale"
    )
    val pingAlpha by pingTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "pingAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(headerInnerHeight)
                .shadow(
                    elevation = headerElevation,
                    shape = CircleShape,
                    ambientColor = palette.primary.copy(alpha = 0.28f),
                    spotColor = palette.primaryDeep.copy(alpha = 0.28f)
                )
                .hazeChild(
                    state = hazeState,
                    shape = CircleShape,
                    style = HazeStyle(
                        tint = palette.cardSurface.copy(alpha = glassTintAlpha),
                        blurRadius = 24.dp,
                        noiseFactor = 0.04f
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = if (palette.isDark) {
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.06f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.92f),
                                palette.borderSubtle.copy(alpha = 0.45f)
                            )
                        }
                    ),
                    shape = CircleShape
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(38.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        palette.surfaceSecondary,
                                        palette.cardSurface
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = palette.borderSubtle.copy(alpha = 0.65f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        text = "🎀",
                        fontSize = 11.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                    )
                }

                Text(
                    text = "AlarM",
                    style = StitchTextStyles.H2.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                palette.primaryDeep,
                                palette.primary
                            )
                        )
                    )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showPermissionBadge) {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onOpenPermissionGate),
                        shape = CircleShape,
                        color = palette.danger.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Eksik izinleri tamamla",
                                tint = palette.danger,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "$grantedPermissionsCount/4",
                                color = palette.danger,
                                style = TabularDigitsStyle.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = palette.cardSurface.copy(alpha = if (palette.isDark) 0.65f else 0.72f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (palette.isDark) {
                            palette.borderSubtle.copy(alpha = 0.6f)
                        } else {
                            Color.White.copy(alpha = 0.90f)
                        }
                    ),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .graphicsLayer {
                                        scaleX = pingScale
                                        scaleY = pingScale
                                        alpha = pingAlpha
                                    }
                                    .clip(CircleShape)
                                    .background(palette.primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.primaryDeep)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = liveClockText(),
                            color = palette.textSecondary,
                            style = TabularDigitsStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GreetingAndStreakRow(
    palette: CoquettePalette,
    greetingText: String,
    streak: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = greetingText,
                color = palette.textPrimary,
                style = StitchTextStyles.H2.copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Sıradaki alarmla tatlı bir sabaha hazırsın.",
                color = palette.textSecondary,
                style = StitchTextStyles.Caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            shape = RoundedCornerShape(9999.dp),
            color = palette.surfaceSecondary,
            border = BorderStroke(1.dp, palette.borderSubtle),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "🔥 $streak Gün Seri",
                    color = palette.primaryDeep,
                    style = TabularDigitsStyle.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
internal fun SnoozeCountdownBanner(
    palette: CoquettePalette,
    remainingMs: Long,
    onCancelSnooze: () -> Unit
) {
    val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val countdownFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = true,
        cornerRadius = 18.dp,
        containerColor = palette.surfaceSecondary,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.cardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Alarm Ertelendi",
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                    Text(
                        text = "$countdownFormatted içinde yeniden çalacak",
                        color = palette.textSecondary,
                        style = TabularDigitsStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClick = onCancelSnooze),
                shape = RoundedCornerShape(14.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = palette.danger,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "İptal",
                        color = palette.danger,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
internal fun WakeUpCheckQuickCard(
    palette: CoquettePalette,
    isPending: Boolean,
    onTestWakeUpCheck: () -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = isPending,
        cornerRadius = 18.dp,
        containerColor = palette.surfaceSecondary,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        .clip(CircleShape)
                        .background(palette.cardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Uyanma Teyidi",
                            color = palette.textPrimary,
                            style = StitchTextStyles.BodyBold,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isPending) palette.danger else palette.primary)
                        )
                    }
                    Text(
                        text = "Alarmdan 3 dk sonra uyanıklık testi",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minWidth = 68.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .clickable(role = Role.Button, onClick = onTestWakeUpCheck),
                shape = RoundedCornerShape(9999.dp),
                color = palette.primary,
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Dene",
                        color = palette.textInverse,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
internal fun QuickMissionTestTray(
    palette: CoquettePalette,
    onLaunchMissionPreview: (MissionType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tatlı Görev Testi 🎀",
                color = palette.textPrimary,
                style = StitchTextStyles.H2
            )
            Text(
                text = "Önden dene",
                color = palette.textMuted,
                style = StitchTextStyles.Caption
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(
                items = MissionType.entries,
                key = { it.storageKey }
            ) { mission ->
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button) { onLaunchMissionPreview(mission) },
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(palette.surfaceSecondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = missionIcon(mission),
                                contentDescription = null,
                                tint = palette.primaryDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = mission.displayTitleTr,
                                color = palette.textPrimary,
                                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = mission.shortTitleTr,
                                color = palette.textMuted,
                                style = StitchTextStyles.Caption.copy(fontSize = 11.sp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScheduledAlarmsHeader(
    palette: CoquettePalette,
    alarmCount: Int,
    onNewAlarmClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Kurulu Alarmlar",
                color = palette.textPrimary,
                style = StitchTextStyles.H2
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = "$alarmCount",
                    color = palette.primaryDeep,
                    style = TabularDigitsStyle.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(9999.dp))
                .clickable(role = Role.Button, onClick = onNewAlarmClick),
            shape = RoundedCornerShape(9999.dp),
            color = palette.primary,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = palette.textInverse,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "Yeni Alarm",
                    color = palette.textInverse,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
internal fun EmptyAlarmsCoquetteCard(
    palette: CoquettePalette,
    onNewAlarmClick: () -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceSecondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Henüz kurulu alarm yok",
                color = palette.textPrimary,
                style = StitchTextStyles.H2
            )
            Text(
                text = "Güne enerjik başlamak için görev kilitli ilk alarmını oluştur.",
                color = palette.textSecondary,
                style = StitchTextStyles.Caption
            )
            Spacer(modifier = Modifier.height(4.dp))
            PrimaryPinkButton(
                text = "Yeni Alarm",
                leadingIcon = Icons.Rounded.Add,
                onClick = onNewAlarmClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
