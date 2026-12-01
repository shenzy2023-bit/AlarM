package com.efe.alarm.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.data.AlarmRepository
import com.efe.alarm.data.UserPreferencesRepository
import com.efe.alarm.domain.SnoozePolicy
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.service.AlarmScheduler
import com.efe.alarm.service.AlarmService
import com.efe.alarm.ui.theme.DockTab
import com.efe.alarm.ui.theme.ThemeManager
import com.efe.alarm.ui.theme.ThemePreset
import com.efe.alarm.utils.AlarmUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class MissionPreviewRequest(
    val missionType: MissionType,
    val difficulty: MissionDifficulty = MissionDifficulty.MEDIUM,
    val rounds: Int = 3,
    val subMode: String = "default",
    val customPhrase: String = "",
    val mathOperations: String = "Addition,Subtraction"
)

class AlarmViewModel(
    application: Application,
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler,
    private val prefsRepository: UserPreferencesRepository
) : AndroidViewModel(application) {

    val allAlarms: StateFlow<List<AlarmEntity>> = repository.allAlarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode: StateFlow<String> = prefsRepository.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "light_pink")

    /**
     * AMOLED pure-black mode. [ThemeManager] mirrors
     * [UserPreferencesRepository.isAmoledFlow] into a single app-wide [StateFlow] and persists
     * toggles through `saveIsAmoled`, so the ViewModel re-exposes that flow instead of keeping a
     * second source of truth that could drift from the theme.
     */
    val isAmoled: StateFlow<Boolean> = ThemeManager.isAmoled

    val defaultVolumeLock: StateFlow<Boolean> = prefsRepository.defaultVolumeLockFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val maxVolumePercent: StateFlow<Int> = prefsRepository.maxVolumePercentFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    val emergencyPinHash: StateFlow<String> = prefsRepository.emergencyPinHashFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val pendingWakeUpCheckAlarmId: StateFlow<Int> = prefsRepository.pendingWakeUpCheckAlarmIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1)

    val pendingSnoozeUntilMs: StateFlow<Long> = prefsRepository.pendingSnoozeUntilMsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val pendingSnoozeAlarmId: StateFlow<Int> = prefsRepository.pendingSnoozeAlarmIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1)

    val pinFailedAttempts: StateFlow<Int> = prefsRepository.pinFailedAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pinLockoutUntilMs: StateFlow<Long> = prefsRepository.pinLockoutUntilMsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    private val _selectedTab = MutableStateFlow(DockTab.ALARMS)
    val selectedTab: StateFlow<DockTab> = _selectedTab.asStateFlow()

    private val _isEditModalOpen = MutableStateFlow(false)
    val isEditModalOpen: StateFlow<Boolean> = _isEditModalOpen.asStateFlow()

    private val _editingAlarm = MutableStateFlow<AlarmEntity?>(null)
    val editingAlarm: StateFlow<AlarmEntity?> = _editingAlarm.asStateFlow()

    private val _missionPreview = MutableStateFlow<MissionPreviewRequest?>(null)
    val missionPreview: StateFlow<MissionPreviewRequest?> = _missionPreview.asStateFlow()

    private val _showPermissionGate = MutableStateFlow(false)
    val showPermissionGate: StateFlow<Boolean> = _showPermissionGate.asStateFlow()

    private val _showWakeUpCheckModal = MutableStateFlow(false)
    val showWakeUpCheckModal: StateFlow<Boolean> = _showWakeUpCheckModal.asStateFlow()

    private val _activeWakeUpCheckAlarmId = MutableStateFlow(-1)
    val activeWakeUpCheckAlarmId: StateFlow<Int> = _activeWakeUpCheckAlarmId.asStateFlow()

    private val _streakCount = MutableStateFlow(0)
    val streakCount: StateFlow<Int> = _streakCount.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            prefsRepository.migrateLegacyStrictClockPrefsIfNeeded()
            _streakCount.value = prefsRepository.getWakeUpStreak()
        }
    }

    fun selectTab(tab: DockTab) {
        _selectedTab.value = tab
    }

    fun openNewAlarmModal() {
        _editingAlarm.value = AlarmEntity(
            timeHour = 7,
            timeMinute = 0,
            daysOfWeek = "Hafta İçi",
            label = "Sabah Rutini 🌸",
            isActive = true,
            challengeType = MissionType.MATH.storageKey,
            difficulty = MissionDifficulty.MEDIUM.storageKey,
            rounds = 3,
            soundName = "Tatlı Sabah Melodisi",
            soundUri = "melody",
            vibrationEnabled = true,
            progressiveVolume = true,
            volumeLockEnabled = defaultVolumeLock.value,
            wallpaperTheme = "classic_pink",
            snoozeLimit = 1,
            wakeUpCheckEnabled = true
        )
        _isEditModalOpen.value = true
    }

    fun openEditAlarmModal(alarm: AlarmEntity) {
        _editingAlarm.value = alarm
        _isEditModalOpen.value = true
    }

    fun closeEditModal() {
        _isEditModalOpen.value = false
        _editingAlarm.value = null
    }

    fun saveAlarm(alarm: AlarmEntity) = viewModelScope.launch(Dispatchers.IO) {
        val sanitizedChallenge = MissionType.fromStorageKey(alarm.challengeType).storageKey
        val isNewAlarm = alarm.id == 0
        val normalized = alarm.copy(
            challengeType = sanitizedChallenge,
            rounds = alarm.rounds.coerceIn(1, 5),
            // Editing an existing alarm must not silently re-arm it; only brand-new alarms
            // default to active.
            isActive = if (isNewAlarm) true else alarm.isActive,
            snoozeUsed = 0
        )
        if (isNewAlarm) {
            val insertedId = repository.insert(normalized).toInt()
            scheduler.schedule(normalized.copy(id = insertedId))
        } else {
            repository.update(normalized)
            if (normalized.isActive) {
                scheduler.schedule(normalized)
            } else {
                scheduler.cancel(normalized)
            }
        }
        closeEditModal()
    }

    private fun isAlarmCurrentlySnoozed(alarmId: Int): Boolean =
        pendingSnoozeAlarmId.value == alarmId &&
            pendingSnoozeUntilMs.value > System.currentTimeMillis()

    /**
     * Enables/disables an alarm. A snoozed alarm cannot be switched off, so the reason is handed
     * back to the caller (on the main thread) instead of failing silently.
     *
     * The callback is dispatched with a detached main-scope launch rather than
     * `withContext(Dispatchers.Main)`: awaiting the main dispatcher from the returned IO job
     * deadlocks Robolectric tests that call `.join()` from `runBlocking` on the main thread.
     */
    fun toggleAlarmActive(
        alarm: AlarmEntity,
        active: Boolean,
        onBlocked: ((String) -> Unit)? = null
    ) = viewModelScope.launch(Dispatchers.IO) {
        if (!active && isAlarmCurrentlySnoozed(alarm.id)) {
            if (onBlocked != null) {
                viewModelScope.launch(Dispatchers.Main) { onBlocked(SNOOZED_CANNOT_DISABLE_MESSAGE) }
            }
            return@launch
        }
        val updated = alarm.copy(isActive = active, snoozeUsed = 0)
        repository.update(updated)
        if (active) {
            scheduler.schedule(updated)
        } else {
            scheduler.cancel(updated)
            scheduler.cancelWakeUpCheck(updated.id)
            if (prefsRepository.pendingWakeUpCheckAlarmIdFlow.first() == updated.id) {
                prefsRepository.savePendingWakeUpCheck(-1)
            }
        }
    }

    /**
     * Deletes an alarm. [onResult] reports whether the deletion actually happened so the UI can
     * offer Undo or explain that a snoozed alarm cannot be removed.
     */
    fun deleteAlarm(
        alarm: AlarmEntity,
        onResult: ((Boolean) -> Unit)? = null
    ) = viewModelScope.launch(Dispatchers.IO) {
        if (isAlarmCurrentlySnoozed(alarm.id)) {
            if (onResult != null) {
                viewModelScope.launch(Dispatchers.Main) { onResult(false) }
            }
            return@launch
        }
        scheduler.cancel(alarm)
        scheduler.cancelWakeUpCheck(alarm.id)
        if (prefsRepository.pendingWakeUpCheckAlarmIdFlow.first() == alarm.id) {
            prefsRepository.savePendingWakeUpCheck(-1)
        }
        repository.delete(alarm)
        if (onResult != null) {
            viewModelScope.launch(Dispatchers.Main) { onResult(true) }
        }
    }

    /**
     * Re-inserts a previously deleted alarm (Undo) and re-arms it when it was active. The original
     * row id is preserved so list keys and wake-up-check references stay stable.
     */
    fun restoreAlarm(alarm: AlarmEntity) = viewModelScope.launch(Dispatchers.IO) {
        val restored = alarm.copy(snoozeUsed = 0)
        val persisted = if (restored.id == 0) {
            restored.copy(id = repository.insert(restored).toInt())
        } else {
            repository.insert(restored)
            restored
        }
        if (persisted.isActive) {
            scheduler.schedule(persisted)
        }
    }

    fun startMissionPreview(request: MissionPreviewRequest) {
        _missionPreview.value = request
    }

    fun startMissionPreviewForAlarmId(alarmId: Int) = viewModelScope.launch {
        val alarm = if (alarmId > 0) {
            withContext(Dispatchers.IO) { repository.getAlarmById(alarmId) }
        } else {
            null
        }
        if (alarm != null) {
            startMissionPreviewForAlarm(alarm)
        } else {
            startMissionPreview(
                MissionPreviewRequest(
                    missionType = MissionType.MATH,
                    difficulty = MissionDifficulty.MEDIUM,
                    rounds = 3
                )
            )
        }
    }

    fun startMissionPreviewForAlarm(alarm: AlarmEntity) {
        _missionPreview.value = MissionPreviewRequest(
            missionType = MissionType.fromStorageKey(alarm.challengeType),
            difficulty = MissionDifficulty.fromStorageKey(alarm.difficulty),
            rounds = alarm.rounds.coerceIn(1, 5),
            subMode = alarm.missionSubMode,
            customPhrase = alarm.customPhrase,
            mathOperations = alarm.mathOperations
        )
    }

    fun closeMissionPreview() {
        _missionPreview.value = null
    }

    fun setPermissionGateVisible(visible: Boolean) {
        _showPermissionGate.value = visible
    }

    fun openWakeUpCheckModal(alarmId: Int = -1) {
        _activeWakeUpCheckAlarmId.value = alarmId
        _showWakeUpCheckModal.value = true
    }

    fun confirmAwake(alarmId: Int) = viewModelScope.launch(Dispatchers.IO) {
        scheduler.cancelWakeUpTimeout(alarmId)
        scheduler.cancelWakeUpCheck(alarmId)
        prefsRepository.savePendingWakeUpCheck(-1)
        _showWakeUpCheckModal.value = false
    }

    fun retriggerEmergencyFromWakeUpCheck(context: Context, alarmId: Int) = viewModelScope.launch(Dispatchers.IO) {
        scheduler.cancelWakeUpTimeout(alarmId)
        prefsRepository.savePendingWakeUpCheck(-1)
        _showWakeUpCheckModal.value = false
        val alarm = if (alarmId > 0) repository.getAlarmById(alarmId) else null
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
            putExtra("IS_WAKE_UP_CHECK", true)
            putExtra("CHALLENGE_TYPE", alarm?.challengeType ?: MissionType.MATH.storageKey)
            putExtra("MISSION_SUB_MODE", alarm?.missionSubMode ?: "default")
            putExtra("DIFFICULTY", "HARD")
            putExtra("ROUNDS", alarm?.rounds ?: 3)
            putExtra("CUSTOM_PHRASE", alarm?.customPhrase ?: "")
            putExtra("MATH_OPERATIONS", alarm?.mathOperations ?: "Addition,Subtraction")
            putExtra("ALARM_LABEL", "Acil Uyanma Teyidi")
            putExtra("SOUND_NAME", "Acil Durum Sireni")
            putExtra("SOUND_URI", "siren")
            putExtra("PROGRESSIVE_VOLUME", false)
            putExtra("VOLUME_LOCK_ENABLED", true)
            putExtra("VIBRATION_ENABLED", true)
            putExtra("SNOOZE_LIMIT", 0)
            putExtra("WAKE_UP_CHECK_ENABLED", false)
        }
        try {
            context.startForegroundService(serviceIntent)
        } catch (_: Exception) {
            // Background FGS restrictions must never crash the ViewModel scope;
            // the wake-up check state is already cleared above, so fail cleanly.
        }
    }

    fun dismissRingingAlarm(context: Context, alarmId: Int, onFinished: () -> Unit = {}) {
        val wasPreview = AlarmService.isPreview
        val serviceAlarmId = AlarmService.currentAlarmId
        val effectiveId = if (alarmId > 0) alarmId else serviceAlarmId

        viewModelScope.launch(Dispatchers.IO) {
            if (wasPreview) {
                context.stopService(Intent(context, AlarmService::class.java))
                launch(Dispatchers.Main) { onFinished() }
                return@launch
            }
            prefsRepository.savePendingSnooze(-1, 0L)
            if (effectiveId > 0) {
                val alarm = repository.getAlarmById(effectiveId)
                if (alarm != null) {
                    val resetSnooze = alarm.copy(snoozeUsed = 0)
                    if (AlarmUtils.isOneTime(resetSnooze.daysOfWeek)) {
                        if (prefsRepository.getAutoDeleteOneTime()) {
                            repository.delete(resetSnooze)
                        } else {
                            repository.update(resetSnooze.copy(isActive = false))
                        }
                        scheduler.cancelWakeUpCheck(resetSnooze.id)
                        if (prefsRepository.pendingWakeUpCheckAlarmIdFlow.first() == resetSnooze.id) {
                            prefsRepository.savePendingWakeUpCheck(-1)
                        }
                    } else {
                        // Persist and re-arm the next occurrence *before* the ringing service is
                        // stopped, so a process death right after dismissal cannot leave a
                        // repeating alarm unarmed.
                        repository.update(resetSnooze)
                        scheduler.schedule(resetSnooze)
                        if (resetSnooze.wakeUpCheckEnabled) {
                            scheduler.scheduleWakeUpCheck(resetSnooze.id)
                            prefsRepository.savePendingWakeUpCheck(resetSnooze.id)
                        }
                    }
                }
            }
            // Durable state is now committed; it is safe to tear the ringing service down.
            context.stopService(Intent(context, AlarmService::class.java))
            _streakCount.value = recordWakeUpSuccess()
            launch(Dispatchers.Main) {
                onFinished()
            }
        }
    }

    fun snoozeRingingAlarm(
        context: Context,
        alarmId: Int,
        snoozeMinutes: Int = 5,
        onFinished: () -> Unit = {}
    ) {
        // Defence in depth: the ringing screen hides the snooze button once the limit is spent,
        // but the limit itself is enforced here, before the alarm service is stopped. Without this
        // guard any other caller could dismiss an alarm "for free" by snoozing past the limit.
        if (!SnoozePolicy.canSnooze(AlarmService.currentSnoozeUsed, AlarmService.currentSnoozeLimit)) {
            onFinished()
            return
        }
        val serviceAlarmId = AlarmService.currentAlarmId
        val effectiveId = if (alarmId > 0) alarmId else serviceAlarmId
        // Snapshot the companion state before stopService(), because
        // AlarmService.onDestroy() synchronously resets every current* value.
        val snapshotChallengeType = AlarmService.currentChallengeType
        val snapshotDifficulty = AlarmService.currentDifficulty
        val snapshotRounds = AlarmService.currentRounds
        val snapshotSoundUri = AlarmService.currentSoundUri
        val snapshotVibrationEnabled = AlarmService.currentVibrationEnabled
        val snapshotSnoozeLimit = AlarmService.currentSnoozeLimit
        val snapshotSnoozeUsed = AlarmService.currentSnoozeUsed
        context.stopService(Intent(context, AlarmService::class.java))

        viewModelScope.launch(Dispatchers.IO) {
            val alarm = if (effectiveId > 0) repository.getAlarmById(effectiveId) else null
            val targetAlarm = alarm ?: AlarmEntity(
                id = if (effectiveId > 0) effectiveId else 999,
                timeHour = 7,
                timeMinute = 0,
                daysOfWeek = "Tek Seferlik",
                isActive = true,
                challengeType = snapshotChallengeType,
                difficulty = snapshotDifficulty,
                rounds = snapshotRounds,
                soundUri = snapshotSoundUri,
                vibrationEnabled = snapshotVibrationEnabled,
                snoozeLimit = snapshotSnoozeLimit,
                snoozeUsed = snapshotSnoozeUsed
            )
            if (alarm != null) {
                repository.update(alarm.copy(snoozeUsed = alarm.snoozeUsed + 1))
            }
            val triggerAt = scheduler.scheduleSnooze(targetAlarm, snoozeMinutes)
            prefsRepository.savePendingSnooze(targetAlarm.id, triggerAt)
            launch(Dispatchers.Main) {
                onFinished()
            }
        }
    }

    fun cancelPendingSnooze(alarmId: Int = -1) = viewModelScope.launch(Dispatchers.IO) {
        val effectiveId = if (alarmId > 0) alarmId else pendingSnoozeAlarmId.value
        if (effectiveId > 0) scheduler.cancelSnooze(effectiveId)
        prefsRepository.savePendingSnooze(-1, 0L)
    }

    fun ringAlarmNowForPreview(context: Context, alarm: AlarmEntity) {
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarm.id)
            putExtra("IS_PREVIEW", true)
            putExtra("CHALLENGE_TYPE", MissionType.fromStorageKey(alarm.challengeType).storageKey)
            putExtra("MISSION_SUB_MODE", alarm.missionSubMode)
            putExtra("DIFFICULTY", alarm.difficulty)
            putExtra("ROUNDS", alarm.rounds)
            putExtra("CUSTOM_PHRASE", alarm.customPhrase)
            putExtra("ALARM_LABEL", alarm.label)
            putExtra("SOUND_NAME", alarm.soundName)
            putExtra("SOUND_URI", alarm.soundUri)
            putExtra("VIBRATION_ENABLED", alarm.vibrationEnabled)
            putExtra("PROGRESSIVE_VOLUME", alarm.progressiveVolume)
            putExtra("VOLUME_LOCK_ENABLED", alarm.volumeLockEnabled)
            putExtra("WALLPAPER_THEME", alarm.wallpaperTheme)
            putExtra("WALLPAPER_URI", alarm.wallpaperUri)
            putExtra("SNOOZE_LIMIT", alarm.snoozeLimit)
            putExtra("SNOOZE_USED", alarm.snoozeUsed)
            putExtra("WAKE_UP_CHECK_ENABLED", alarm.wakeUpCheckEnabled)
            putExtra("MATH_OPERATIONS", alarm.mathOperations)
        }
        try {
            context.startForegroundService(serviceIntent)
        } catch (_: Exception) {
            // Ignore background FGS restrictions during preview ringing.
        }
    }

    fun setThemeMode(mode: String) {
        ThemeManager.setThemeMode(mode)
    }

    /**
     * Applies one of the four theme presets (Açık Pembe / Koyu Neon / AMOLED / Kort Gecesi).
     * Persistence and app-wide state live in [ThemeManager].
     */
    fun setThemePreset(preset: ThemePreset) {
        ThemeManager.setPreset(preset)
    }

    /**
     * Enables or disables AMOLED pure-black surfaces while staying on the Dark Neon palette.
     * Persistence and app-wide state live in [ThemeManager].
     */
    fun setAmoledMode(enabled: Boolean) {
        ThemeManager.setAmoledMode(enabled)
    }

    fun saveDefaultVolumeLock(enabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        prefsRepository.saveDefaultVolumeLock(enabled)
    }

    fun saveMaxVolumePercent(percent: Int) = viewModelScope.launch(Dispatchers.IO) {
        prefsRepository.saveMaxVolumePercent(percent)
    }

    fun saveEmergencyPin(pin: String) = viewModelScope.launch(Dispatchers.IO) {
        prefsRepository.saveEmergencyPin(pin)
    }

    fun verifyEmergencyPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (now < pinLockoutUntilMs.value) {
                onResult(false)
                return@launch
            }
            val matched = prefsRepository.verifyEmergencyPin(pin, emergencyPinHash.value)
            withContext(Dispatchers.IO) {
                prefsRepository.recordPinAttemptResult(matched, now)
            }
            onResult(matched)
        }
    }

    private suspend fun recordWakeUpSuccess(): Int {
        prefsRepository.migrateLegacyStrictClockPrefsIfNeeded()
        val currentStreak = prefsRepository.getWakeUpStreak()
        val lastDate = prefsRepository.getLastStreakDate()
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFmt.format(Date())

        val historyRaw = prefsRepository.getWakeUpHistory()
        val historySet = historyRaw.split("\n").filter { it.isNotBlank() }.toMutableSet()
        val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        historySet.add(nowStr)
        val newHistory = historySet.joinToString("\n")

        return if (lastDate != today) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            val yesterday = dateFmt.format(cal.time)
            val newStreak = if (lastDate == yesterday) currentStreak + 1 else 1
            prefsRepository.saveWakeUpStreak(newStreak)
            prefsRepository.saveLastStreakDate(today)
            prefsRepository.saveWakeUpHistory(newHistory)
            newStreak
        } else {
            prefsRepository.saveWakeUpHistory(newHistory)
            currentStreak
        }
    }

    companion object {
        const val SNOOZED_CANNOT_DISABLE_MESSAGE = "Ertelenmiş alarm kapatılamaz."
        const val SNOOZED_CANNOT_DELETE_MESSAGE = "Ertelenmiş alarm silinemez."
    }
}

class AlarmViewModelFactory(
    private val application: Application,
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler,
    private val prefsRepository: UserPreferencesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AlarmViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AlarmViewModel(application, repository, scheduler, prefsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
