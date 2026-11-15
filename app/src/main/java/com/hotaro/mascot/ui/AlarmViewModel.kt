package com.hotaro.mascot.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hotaro.mascot.data.AlarmEntity
import com.hotaro.mascot.data.AlarmRepository
import com.hotaro.mascot.data.UserPreferencesRepository
import com.hotaro.mascot.domain.missions.MissionDifficulty
import com.hotaro.mascot.domain.missions.MissionType
import com.hotaro.mascot.service.AlarmScheduler
import com.hotaro.mascot.service.AlarmService
import com.hotaro.mascot.ui.theme.DockTab
import com.hotaro.mascot.ui.theme.ThemeManager
import com.hotaro.mascot.utils.AlarmUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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

    private val _streakCount = MutableStateFlow(readCurrentStreak(application))
    val streakCount: StateFlow<Int> = _streakCount.asStateFlow()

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
        val normalized = alarm.copy(
            challengeType = sanitizedChallenge,
            rounds = alarm.rounds.coerceIn(1, 5),
            isActive = true,
            snoozeUsed = 0
        )
        if (normalized.id == 0) {
            val insertedId = repository.insert(normalized).toInt()
            scheduler.schedule(normalized.copy(id = insertedId))
        } else {
            repository.update(normalized)
            scheduler.schedule(normalized)
        }
        closeEditModal()
    }

    private fun isAlarmCurrentlySnoozed(alarmId: Int): Boolean =
        pendingSnoozeAlarmId.value == alarmId &&
            pendingSnoozeUntilMs.value > System.currentTimeMillis()

    fun toggleAlarmActive(alarm: AlarmEntity, active: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        if (!active && isAlarmCurrentlySnoozed(alarm.id)) {
            return@launch
        }
        val updated = alarm.copy(isActive = active, snoozeUsed = 0)
        repository.update(updated)
        if (active) {
            scheduler.schedule(updated)
        } else {
            scheduler.cancel(updated)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) = viewModelScope.launch(Dispatchers.IO) {
        if (isAlarmCurrentlySnoozed(alarm.id)) {
            return@launch
        }
        scheduler.cancel(alarm)
        repository.delete(alarm)
    }

    fun startMissionPreview(request: MissionPreviewRequest) {
        _missionPreview.value = request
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
        context.startForegroundService(serviceIntent)
    }

    fun dismissRingingAlarm(context: Context, alarmId: Int, onFinished: () -> Unit = {}) {
        val wasPreview = AlarmService.isPreview
        val serviceAlarmId = AlarmService.currentAlarmId
        val effectiveId = if (alarmId > 0) alarmId else serviceAlarmId
        context.stopService(Intent(context, AlarmService::class.java))

        viewModelScope.launch(Dispatchers.IO) {
            if (wasPreview) {
                launch(Dispatchers.Main) { onFinished() }
                return@launch
            }
            prefsRepository.savePendingSnooze(-1, 0L)
            if (effectiveId > 0) {
                val alarm = repository.getAlarmById(effectiveId)
                if (alarm != null) {
                    val resetSnooze = alarm.copy(snoozeUsed = 0)
                    if (AlarmUtils.isOneTime(resetSnooze.daysOfWeek)) {
                        val prefs = context.getSharedPreferences("strict_clock_prefs", Context.MODE_PRIVATE)
                        if (prefs.getBoolean("auto_delete_one_time", false)) {
                            repository.delete(resetSnooze)
                        } else {
                            repository.update(resetSnooze.copy(isActive = false))
                        }
                    } else {
                        // Bug #2 fix: reschedule repeating alarms for next occurrence
                        repository.update(resetSnooze)
                        scheduler.schedule(resetSnooze)
                    }

                    if (resetSnooze.wakeUpCheckEnabled) {
                        scheduler.scheduleWakeUpCheck(resetSnooze.id)
                        prefsRepository.savePendingWakeUpCheck(resetSnooze.id)
                    }
                }
            }
            recordWakeUpSuccess(context)
            _streakCount.value = readCurrentStreak(context)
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
        val serviceAlarmId = AlarmService.currentAlarmId
        val effectiveId = if (alarmId > 0) alarmId else serviceAlarmId
        context.stopService(Intent(context, AlarmService::class.java))

        viewModelScope.launch(Dispatchers.IO) {
            val alarm = if (effectiveId > 0) repository.getAlarmById(effectiveId) else null
            val targetAlarm = alarm ?: AlarmEntity(
                id = if (effectiveId > 0) effectiveId else 999,
                timeHour = 7,
                timeMinute = 0,
                daysOfWeek = "Tek Seferlik",
                isActive = true,
                challengeType = AlarmService.currentChallengeType,
                difficulty = AlarmService.currentDifficulty,
                rounds = AlarmService.currentRounds,
                soundUri = AlarmService.currentSoundUri,
                vibrationEnabled = AlarmService.currentVibrationEnabled,
                snoozeLimit = AlarmService.currentSnoozeLimit,
                snoozeUsed = AlarmService.currentSnoozeUsed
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
        context.startForegroundService(serviceIntent)
    }

    fun setThemeMode(mode: String) {
        ThemeManager.setThemeMode(mode)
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

    fun verifyEmergencyPin(pin: String): Boolean {
        val now = System.currentTimeMillis()
        if (now < pinLockoutUntilMs.value) return false
        val matched = prefsRepository.verifyEmergencyPin(pin, emergencyPinHash.value)
        viewModelScope.launch(Dispatchers.IO) {
            prefsRepository.recordPinAttemptResult(matched, now)
        }
        return matched
    }

    private fun readCurrentStreak(context: Context): Int {
        val prefs = context.getSharedPreferences("strict_clock_prefs", Context.MODE_PRIVATE)
        return prefs.getInt("wake_up_streak", 0)
    }

    private fun recordWakeUpSuccess(context: Context) {
        val prefs = context.getSharedPreferences("strict_clock_prefs", Context.MODE_PRIVATE)
        val currentStreak = prefs.getInt("wake_up_streak", 0)
        val lastDate = prefs.getString("last_streak_date", "")
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFmt.format(Date())

        val historySet = prefs.getStringSet("wake_up_history", emptySet())?.toMutableSet() ?: mutableSetOf()
        val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        historySet.add(nowStr)

        if (lastDate != today) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            val yesterday = dateFmt.format(cal.time)
            val newStreak = if (lastDate == yesterday) currentStreak + 1 else 1
            prefs.edit()
                .putInt("wake_up_streak", newStreak)
                .putString("last_streak_date", today)
                .putStringSet("wake_up_history", historySet)
                .apply()
        } else {
            prefs.edit()
                .putStringSet("wake_up_history", historySet)
                .apply()
        }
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
