package com.hotaro.mascot.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.hotaro.mascot.data.AlarmEntity
import com.hotaro.mascot.domain.missions.MissionDifficulty
import com.hotaro.mascot.domain.missions.MissionType
import com.hotaro.mascot.ui.AlarmViewModel
import com.hotaro.mascot.ui.MissionPreviewRequest
import com.hotaro.mascot.ui.theme.CoquetteCard
import com.hotaro.mascot.ui.theme.CoquettePalette
import com.hotaro.mascot.ui.theme.LaceDivider
import com.hotaro.mascot.ui.theme.LocalCoquettePalette
import com.hotaro.mascot.ui.theme.MiniBowBadge
import com.hotaro.mascot.ui.theme.PinkToggleSwitch
import com.hotaro.mascot.ui.theme.PrimaryPinkButton
import com.hotaro.mascot.ui.theme.RibbonBanner
import com.hotaro.mascot.ui.theme.StitchTextStyles
import com.hotaro.mascot.ui.theme.TabularDigitsStyle
import com.hotaro.mascot.ui.theme.VolumeLockBadge
import com.hotaro.mascot.utils.AlarmUtils
import com.hotaro.mascot.utils.PermissionHelper
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val TurkishDayLabels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cts", "Paz")

/**
 * Stitch 1-to-1 Alarmlar ana ekranı (Dashboard).
 */
@Composable
fun AlarmsHomeScreen(
    viewModel: AlarmViewModel,
    onOpenPermissionGate: () -> Unit,
    onPreviewRing: (AlarmEntity) -> Unit
) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val alarms by viewModel.allAlarms.collectAsState()
    val streak by viewModel.streakCount.collectAsState()
    val pendingSnoozeUntilMs by viewModel.pendingSnoozeUntilMs.collectAsState()
    val pendingWakeUpCheckAlarmId by viewModel.pendingWakeUpCheckAlarmId.collectAsState()
    val maxVolumePercent by viewModel.maxVolumePercent.collectAsState()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var permissionStatus by remember { mutableStateOf(PermissionHelper.checkStatus(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = PermissionHelper.checkStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val nextAlarmWithTrigger = remember(alarms, nowMs) {
        alarms
            .filter { it.isActive }
            .map { it to AlarmUtils.getNextTriggerTime(it, nowMs) }
            .minByOrNull { it.second }
    }

    val liveClockText = remember(nowMs) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(nowMs))
    }

    val currentHour = remember(nowMs) {
        Calendar.getInstance().apply { timeInMillis = nowMs }.get(Calendar.HOUR_OF_DAY)
    }
    val greetingText = if (currentHour in 5..17) "Günaydın ✨" else "İyi Geceler ✨"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HomeTopHeader(
            palette = palette,
            liveClockText = liveClockText,
            showPermissionBadge = !permissionStatus.allGranted,
            grantedPermissionsCount = permissionStatus.grantedCount,
            onOpenPermissionGate = onOpenPermissionGate
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "greeting_streak") {
                GreetingAndStreakRow(
                    palette = palette,
                    greetingText = greetingText,
                    streak = streak
                )
            }

            item(key = "next_alarm_hero") {
                NextAlarmHeroCard(
                    palette = palette,
                    nextAlarm = nextAlarmWithTrigger?.first,
                    nextTriggerMs = nextAlarmWithTrigger?.second,
                    nowMs = nowMs,
                    maxVolumePercent = maxVolumePercent,
                    onPreviewRing = onPreviewRing,
                    onToggleActive = { alarm, active ->
                        viewModel.toggleAlarmActive(alarm, active)
                    },
                    onCreateNewAlarm = { viewModel.openNewAlarmModal() }
                )
            }

            if (pendingSnoozeUntilMs > nowMs) {
                item(key = "snooze_banner") {
                    SnoozeCountdownBanner(
                        palette = palette,
                        remainingMs = pendingSnoozeUntilMs - nowMs,
                        onCancelSnooze = { viewModel.cancelPendingSnooze() }
                    )
                }
            }

            item(key = "wakeup_check_card") {
                WakeUpCheckQuickCard(
                    palette = palette,
                    isPending = pendingWakeUpCheckAlarmId > 0,
                    onTestWakeUpCheck = {
                        val targetId = if (pendingWakeUpCheckAlarmId > 0) pendingWakeUpCheckAlarmId else -1
                        viewModel.openWakeUpCheckModal(targetId)
                    }
                )
            }

            item(key = "mission_quick_tray") {
                QuickMissionTestTray(
                    palette = palette,
                    onLaunchMissionPreview = { mission ->
                        viewModel.startMissionPreview(
                            MissionPreviewRequest(
                                missionType = mission,
                                difficulty = MissionDifficulty.MEDIUM,
                                rounds = 3
                            )
                        )
                    }
                )
            }

            item(key = "alarms_section_header") {
                ScheduledAlarmsHeader(
                    palette = palette,
                    alarmCount = alarms.size,
                    onNewAlarmClick = { viewModel.openNewAlarmModal() }
                )
            }

            if (alarms.isEmpty()) {
                item(key = "alarms_empty_state") {
                    EmptyAlarmsCoquetteCard(
                        palette = palette,
                        onNewAlarmClick = { viewModel.openNewAlarmModal() }
                    )
                }
            } else {
                items(
                    items = alarms,
                    key = { it.id }
                ) { alarm ->
                    AlarmListCard(
                        palette = palette,
                        alarm = alarm,
                        maxVolumePercent = maxVolumePercent,
                        onToggleActive = { active -> viewModel.toggleAlarmActive(alarm, active) },
                        onTestMission = { viewModel.startMissionPreviewForAlarm(alarm) },
                        onEdit = { viewModel.openEditAlarmModal(alarm) },
                        onDelete = { viewModel.deleteAlarm(alarm) }
                    )
                }
            }

            item(key = "bottom_cta") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardSurface.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, palette.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🌷", fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Yarın sabah için görevlerin hazır. Rahat bir uyku dileriz.",
                                color = palette.textSecondary,
                                style = StitchTextStyles.Caption,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    PrimaryPinkButton(
                        text = "Yeni Görevli Alarm Kur 🎀",
                        leadingIcon = Icons.Rounded.AddCircle,
                        onClick = { viewModel.openNewAlarmModal() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    palette: CoquettePalette,
    liveClockText: String,
    showPermissionBadge: Boolean,
    grantedPermissionsCount: Int,
    onOpenPermissionGate: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.background.copy(alpha = 0.94f),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "AlarM",
                            color = palette.primaryDeep,
                            style = StitchTextStyles.H2.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        )
                        MiniBowBadge(
                            text = "🎀",
                            showBow = false
                        )
                    }
                    Text(
                        text = "Görev kilitli sabah alarmı",
                        color = palette.textMuted,
                        style = StitchTextStyles.Caption.copy(fontSize = 11.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showPermissionBadge) {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .clickable(role = Role.Button, onClick = onOpenPermissionGate),
                        shape = RoundedCornerShape(9999.dp),
                        color = palette.danger.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Eksik izinleri tamamla",
                                tint = palette.danger,
                                modifier = Modifier.size(16.dp)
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
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = liveClockText,
                            color = palette.textSecondary,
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
    }
}

@Composable
private fun GreetingAndStreakRow(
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
private fun NextAlarmHeroCard(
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
    Box(modifier = Modifier.size(80.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.surfaceSecondary, palette.cardSurface)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(52.dp)) {
                val w = size.width
                val h = size.height
                val moonPath = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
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

@Composable
private fun SnoozeCountdownBanner(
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
private fun WakeUpCheckQuickCard(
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
private fun QuickMissionTestTray(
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
private fun ScheduledAlarmsHeader(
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
private fun EmptyAlarmsCoquetteCard(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlarmListCard(
    palette: CoquettePalette,
    alarm: AlarmEntity,
    maxVolumePercent: Int,
    onToggleActive: (Boolean) -> Unit,
    onTestMission: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val mission = MissionType.fromStorageKey(alarm.challengeType)
    val difficulty = MissionDifficulty.fromStorageKey(alarm.difficulty)
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", alarm.timeHour, alarm.timeMinute)
    val isOneTime = AlarmUtils.isOneTime(alarm.daysOfWeek)

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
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

private fun missionIcon(mission: MissionType): ImageVector = when (mission) {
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
