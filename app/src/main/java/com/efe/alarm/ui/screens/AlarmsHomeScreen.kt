package com.efe.alarm.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.ui.AlarmViewModel
import com.efe.alarm.ui.MissionPreviewRequest
import com.efe.alarm.ui.theme.DockMetrics
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.utils.AlarmUtils
import com.efe.alarm.utils.PermissionHelper
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Stitch 1-to-1 Alarmlar ana ekranı (Dashboard).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AlarmsHomeScreen(
    viewModel: AlarmViewModel,
    onOpenPermissionGate: () -> Unit,
    onPreviewRing: (AlarmEntity) -> Unit,
    hazeState: HazeState? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarScope = rememberCoroutineScope()

    fun showBlockedFeedback(message: String) {
        snackbarScope.launch { snackbarHostState.showSnackbar(message) }
    }

    val alarms by viewModel.allAlarms.collectAsState()
    val streak by viewModel.streakCount.collectAsState()
    val pendingSnoozeUntilMs by viewModel.pendingSnoozeUntilMs.collectAsState()
    val pendingWakeUpCheckAlarmId by viewModel.pendingWakeUpCheckAlarmId.collectAsState()
    val maxVolumePercent by viewModel.maxVolumePercent.collectAsState()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var permissionStatus by remember { mutableStateOf(PermissionHelper.checkStatus(context)) }

    // Hoisted out of recomposition: formatter instances are expensive to allocate every second.
    val clockFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val liveClockText = remember { derivedStateOf { clockFormatter.format(Date(nowMs)) } }

    // Lifecycle-aware ticker: no wake-ups while the screen is stopped/backgrounded.
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1_000L)
            }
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

    // Minute-granularity tick: downstream alarm cards only invalidate once per minute.
    val minuteNowMs by remember { derivedStateOf { nowMs - (nowMs % 60_000L) } }

    val nextAlarmWithTrigger by remember(alarms) {
        derivedStateOf {
            alarms
                .filter { it.isActive }
                .map { it to AlarmUtils.getNextTriggerTime(it, minuteNowMs) }
                .minByOrNull { it.second }
        }
    }

    val currentHour by remember {
        derivedStateOf {
            Calendar.getInstance().apply { timeInMillis = nowMs }.get(Calendar.HOUR_OF_DAY)
        }
    }
    val greetingText = if (currentHour in 5..17) "Günaydın ✨" else "İyi Geceler ✨"

    val showSnoozeBanner by remember(pendingSnoozeUntilMs) {
        derivedStateOf { pendingSnoozeUntilMs > nowMs }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 15
        }
    }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // The blur backdrop is captured once per tab (see LazyColumn below); the header and the
        // dock bar are siblings of that capture, so they only sample it (hazeChild).
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(if (hazeState != null) Modifier.haze(state = hazeState) else Modifier),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = statusBarTop + 78.dp,
                bottom = DockMetrics.BottomContentPadding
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
                    nowMs = minuteNowMs,
                    maxVolumePercent = maxVolumePercent,
                    onPreviewRing = onPreviewRing,
                    onToggleActive = { alarm, active ->
                        viewModel.toggleAlarmActive(
                            alarm = alarm,
                            active = active,
                            onBlocked = { message -> showBlockedFeedback(message) }
                        )
                    },
                    onCreateNewAlarm = { viewModel.openNewAlarmModal() }
                )
            }

            if (showSnoozeBanner) {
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
                        // Cards glide instead of jumping when one is deleted or reordered.
                        modifier = Modifier.animateItemPlacement(),
                        palette = palette,
                        alarm = alarm,
                        maxVolumePercent = maxVolumePercent,
                        onToggleActive = { active ->
                            viewModel.toggleAlarmActive(
                                alarm = alarm,
                                active = active,
                                onBlocked = { message -> showBlockedFeedback(message) }
                            )
                        },
                        onTestMission = { viewModel.startMissionPreviewForAlarm(alarm) },
                        onEdit = { viewModel.openEditAlarmModal(alarm) },
                        onDelete = {
                            viewModel.deleteAlarm(alarm) { deleted ->
                                if (!deleted) {
                                    showBlockedFeedback(
                                        AlarmViewModel.SNOOZED_CANNOT_DELETE_MESSAGE
                                    )
                                } else {
                                    snackbarScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Alarm silindi",
                                            actionLabel = "Geri Al",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreAlarm(alarm)
                                        }
                                    }
                                }
                            }
                        }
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
                        text = "Yeni Görevli Alarm Kur" + palette.bowSuffix,
                        leadingIcon = Icons.Rounded.AddCircle,
                        onClick = { viewModel.openNewAlarmModal() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        HomeTopHeader(
            palette = palette,
            liveClockText = { liveClockText.value },
            showPermissionBadge = !permissionStatus.allGranted,
            grantedPermissionsCount = permissionStatus.grantedCount,
            isScrolled = isScrolled,
            hazeState = hazeState,
            onOpenPermissionGate = onOpenPermissionGate,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
