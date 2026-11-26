package com.efe.alarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.efe.alarm.LaunchAlarmIntentState
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.service.AlarmService
import com.efe.alarm.ui.missions.MissionRunnerScreen
import com.efe.alarm.ui.screens.AlarmEditModal
import com.efe.alarm.ui.screens.AlarmRingingScreen
import com.efe.alarm.ui.screens.AlarmsHomeScreen
import com.efe.alarm.ui.screens.MissionsHubScreen
import com.efe.alarm.ui.screens.PermissionGateScreen
import com.efe.alarm.ui.screens.ProfileSettingsScreen
import com.efe.alarm.ui.screens.StreakScreen
import com.efe.alarm.ui.screens.WakeUpCheckModal
import com.efe.alarm.ui.theme.CoquetteDockBar
import com.efe.alarm.ui.theme.DockMetrics
import com.efe.alarm.ui.theme.DockTab
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchTextStyles
import kotlinx.coroutines.launch

private enum class UtilityOverlay {
    NONE,
    STOPWATCH,
    TIMER
}

/**
 * Single blur-capture producer for a tab. The [CoquetteDockBar] samples the same [HazeState] as a
 * sibling overlay, so one capture is shared instead of one per overlay.
 */
@Composable
private fun HazeBackdrop(
    hazeState: HazeState,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .haze(state = hazeState)
    ) {
        content()
    }
}

@Composable
fun StrictClockApp(
    viewModel: AlarmViewModel,
    launchState: LaunchAlarmIntentState = LaunchAlarmIntentState(),
    onClearLaunchFlags: () -> Unit = {}
) {
    val context = LocalContext.current
    val palette = LocalCoquettePalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val selectedTab by viewModel.selectedTab.collectAsState()
    val isEditModalOpen by viewModel.isEditModalOpen.collectAsState()
    val editingAlarm by viewModel.editingAlarm.collectAsState()
    val missionPreview by viewModel.missionPreview.collectAsState()
    val showPermissionGate by viewModel.showPermissionGate.collectAsState()
    val showWakeUpCheckModal by viewModel.showWakeUpCheckModal.collectAsState()
    val activeWakeUpCheckAlarmId by viewModel.activeWakeUpCheckAlarmId.collectAsState()
    val pendingWakeUpCheckAlarmId by viewModel.pendingWakeUpCheckAlarmId.collectAsState()
    val streakCount by viewModel.streakCount.collectAsState()
    val emergencyPinHash by viewModel.emergencyPinHash.collectAsState()
    val pinLockoutUntilMs by viewModel.pinLockoutUntilMs.collectAsState()
    val pinFailedAttempts by viewModel.pinFailedAttempts.collectAsState()

    val isRinging by AlarmService.isRingingFlow.collectAsState()
    val lockedVolumePercent by AlarmService.currentVolumePercentFlow.collectAsState()
    val activeAlarmSnapshot by AlarmService.activeAlarmFlow.collectAsState()

    var activeUtility by remember { mutableStateOf(UtilityOverlay.NONE) }

    LaunchedEffect(Unit) {
        val permStatus = com.efe.alarm.utils.PermissionHelper.checkStatus(context)
        if (!permStatus.notificationsGranted || !permStatus.exactAlarmGranted) {
            viewModel.setPermissionGateVisible(true)
        }
    }

    LaunchedEffect(launchState.isWakeUpCheck, launchState.alarmId) {
        if (launchState.isWakeUpCheck) {
            viewModel.openWakeUpCheckModal(launchState.alarmId)
        }
    }

    val effectiveWakeUpModalOpen = showWakeUpCheckModal || launchState.isWakeUpCheck

    // 1. Active Ringing Lock Screen (highest priority)
    if (isRinging || launchState.isWakeUp) {
        val alarm = activeAlarmSnapshot
        val challenge = MissionType.fromStorageKey(
            alarm?.challengeType ?: AlarmService.currentChallengeType.ifBlank { launchState.challengeType }
        )
        val difficulty = MissionDifficulty.fromStorageKey(alarm?.difficulty ?: AlarmService.currentDifficulty)
        val rounds = (alarm?.rounds ?: AlarmService.currentRounds).coerceIn(1, 5)
        val subMode = alarm?.missionSubMode ?: AlarmService.currentMissionSubMode
        val customPhrase = alarm?.customPhrase ?: AlarmService.currentCustomPhrase
        val mathOps = alarm?.mathOperations ?: AlarmService.currentMathOperations
        val snoozeLimit = alarm?.snoozeLimit ?: AlarmService.currentSnoozeLimit
        val snoozeUsed = alarm?.snoozeUsed ?: AlarmService.currentSnoozeUsed
        val snoozeRemaining = (snoozeLimit - snoozeUsed).coerceAtLeast(0)
        val effectiveAlarmId = alarm?.id ?: launchState.alarmId

        AlarmRingingScreen(
            alarm = alarm,
            activeChallengeType = challenge,
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            customPhrase = customPhrase,
            mathOperations = mathOps,
            lockedVolumePercent = lockedVolumePercent,
            snoozeRemaining = snoozeRemaining,
            hasEmergencyPin = emergencyPinHash.isNotBlank(),
            onVerifyPin = { pin, onResult -> viewModel.verifyEmergencyPin(pin, onResult) },
            onSnooze = {
                viewModel.snoozeRingingAlarm(context, effectiveAlarmId) {
                    onClearLaunchFlags()
                    scope.launch {
                        snackbarHostState.showSnackbar("Alarm 5 dakika ertelendi.")
                    }
                }
            },
            onCompleteMission = {
                viewModel.dismissRingingAlarm(context, effectiveAlarmId) {
                    onClearLaunchFlags()
                    scope.launch {
                        snackbarHostState.showSnackbar("Günaydın! Görev tamamlandı, alarm kapatıldı.")
                    }
                }
            },
            onVolumeBoost = { AlarmService.boostVolume(5) },
            onOverdriveVolume = { AlarmService.overdriveMaxVolume() },
            pinLockoutUntilMs = pinLockoutUntilMs,
            pinFailedAttempts = pinFailedAttempts,
            isPreview = AlarmService.isPreview
        )
        return
    }

    // 2. Wake-Up Check 3-Min Confirmation Modal
    if (effectiveWakeUpModalOpen) {
        val checkAlarmId = if (activeWakeUpCheckAlarmId > 0) {
            activeWakeUpCheckAlarmId
        } else {
            pendingWakeUpCheckAlarmId
        }
        WakeUpCheckModal(
            onConfirmAwake = {
                viewModel.confirmAwake(checkAlarmId)
                onClearLaunchFlags()
                scope.launch {
                    snackbarHostState.showSnackbar("Harika! Uyanıklık teyidi kaydedildi.")
                }
            },
            onRestartMission = {
                viewModel.confirmAwake(checkAlarmId)
                onClearLaunchFlags()
                viewModel.startMissionPreviewForAlarmId(checkAlarmId)
            },
            onTimeoutExpired = {
                viewModel.retriggerEmergencyFromWakeUpCheck(context, checkAlarmId)
            }
        )
        return
    }

    // 3. Permission Gate Full-Screen Overlay
    if (showPermissionGate) {
        PermissionGateScreen(
            onDismiss = { viewModel.setPermissionGateVisible(false) }
        )
        return
    }

    // 4. Quick / Hub Mission Preview Runner (isTestMode = true)
    missionPreview?.let { preview ->
        MissionRunnerScreen(
            missionType = preview.missionType,
            difficulty = preview.difficulty,
            rounds = preview.rounds,
            subMode = preview.subMode,
            customPhrase = preview.customPhrase,
            mathOperations = preview.mathOperations,
            isTestMode = true,
            lockedVolumePercent = 85,
            onCompleted = {
                viewModel.closeMissionPreview()
                scope.launch {
                    snackbarHostState.showSnackbar("${preview.missionType.shortTitleTr} testi başarıyla tamamlandı!")
                }
            },
            onExitTest = {
                viewModel.closeMissionPreview()
            }
        )
        return
    }

    // 5. Alarm Create / Edit Modal
    if (isEditModalOpen && editingAlarm != null) {
        AlarmEditModal(
            initialAlarm = editingAlarm!!,
            onDismiss = { viewModel.closeEditModal() },
            onSave = { saved ->
                viewModel.saveAlarm(saved)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (saved.isActive) {
                            "Alarm kaydedildi ve kuruldu."
                        } else {
                            "Alarm kaydedildi (kapalı)."
                        }
                    )
                }
            }
        )
        return
    }

    // 6. Auxiliary Stopwatch / Timer Fullscreen Drawer
    if (activeUtility != UtilityOverlay.NONE) {
        BackHandler { activeUtility = UtilityOverlay.NONE }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { activeUtility = UtilityOverlay.NONE },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Geri",
                        tint = palette.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (activeUtility == UtilityOverlay.STOPWATCH) "Kronometre" else "Zamanlayıcı",
                    style = StitchTextStyles.H2,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeUtility) {
                    UtilityOverlay.STOPWATCH -> StopwatchTabContent()
                    UtilityOverlay.TIMER -> TimerScreen()
                    UtilityOverlay.NONE -> Unit
                }
            }
        }
        return
    }

    // 7. Primary 4-Tab Liquid Glass Dock Architecture (Alarmlar, Görevler, Seri, Profil)
    val hazeState = remember { HazeState() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        when (selectedTab) {
            DockTab.ALARMS -> AlarmsHomeScreen(
                viewModel = viewModel,
                hazeState = hazeState,
                snackbarHostState = snackbarHostState,
                onOpenPermissionGate = { viewModel.setPermissionGateVisible(true) },
                onPreviewRing = { alarm -> viewModel.ringAlarmNowForPreview(context, alarm) }
            )
            DockTab.MISSIONS -> HazeBackdrop(hazeState) {
                MissionsHubScreen(viewModel = viewModel)
            }
            DockTab.STREAK -> HazeBackdrop(hazeState) {
                StreakScreen(streakCount = streakCount)
            }
            DockTab.PROFILE -> HazeBackdrop(hazeState) {
                ProfileSettingsScreen(
                    viewModel = viewModel,
                    onOpenPermissionGate = { viewModel.setPermissionGateVisible(true) },
                    onOpenStopwatch = { activeUtility = UtilityOverlay.STOPWATCH },
                    onOpenTimer = { activeUtility = UtilityOverlay.TIMER }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = DockMetrics.DockHeight)
        )

        CoquetteDockBar(
            selectedTab = selectedTab,
            onSelectTab = { viewModel.selectTab(it) },
            hazeState = hazeState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
