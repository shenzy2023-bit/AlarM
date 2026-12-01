package com.efe.alarm.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.efe.alarm.MainActivity
import com.efe.alarm.StrictClockApplication
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.missions.MissionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var fallbackRingtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var volumeControlJob: Job? = null

    companion object {
        @Volatile
        var isRinging = false

        @Volatile
        var isPreview = false

        private val _isRingingFlow = MutableStateFlow(false)
        val isRingingFlow: StateFlow<Boolean> = _isRingingFlow.asStateFlow()

        private val _currentVolumePercentFlow = MutableStateFlow(100)
        val currentVolumePercentFlow: StateFlow<Int> = _currentVolumePercentFlow.asStateFlow()

        private val _activeAlarmFlow = MutableStateFlow<AlarmEntity?>(null)
        val activeAlarmFlow: StateFlow<AlarmEntity?> = _activeAlarmFlow.asStateFlow()

        @Volatile var currentAlarmId = -1
        @Volatile var currentChallengeType = "MATH"
        @Volatile var currentMissionSubMode = "default"
        @Volatile var currentDifficulty = "MEDIUM"
        @Volatile var currentRounds = 3
        @Volatile var currentCustomPhrase = ""
        @Volatile var currentAlarmLabel = "Tatlı Sabah Uyanışı"
        @Volatile var currentSoundName = "Tatlı Sabah Melodisi"
        @Volatile var currentSoundUri = "melody"
        @Volatile var currentVibrationEnabled = true
        @Volatile var currentProgressiveVolume = true
        @Volatile var currentVolumeLockEnabled = true
        @Volatile var currentWallpaperTheme = "classic_pink"
        @Volatile var currentWallpaperUri = ""
        @Volatile var currentSnoozeLimit = 1
        @Volatile var currentSnoozeUsed = 0
        @Volatile var currentWakeUpCheckEnabled = true
        @Volatile var currentMathOperations = "Addition,Subtraction"
        @Volatile var currentMathDifficulty = "MEDIUM"

        @Volatile private var targetVolumePercent = 85

        fun refreshRingingNotification(context: Context) {
            if (!isRinging) return
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("IS_WAKE_UP", true)
                putExtra("ALARM_ID", currentAlarmId)
                putExtra("CHALLENGE_TYPE", currentChallengeType)
            }
            val pending = PendingIntent.getActivity(context, if (currentAlarmId > 0) currentAlarmId else 999, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val notification = NotificationCompat.Builder(context, "alarm_channel_v2")
                .setContentTitle("AlarM • $currentAlarmLabel").setContentText("Uyan! Zorunlu Görev: ${MissionType.fromStorageKey(currentChallengeType).displayTitleTr}")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM).setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setContentIntent(pending).setOngoing(true).build()
            try {
                context.getSystemService(NotificationManager::class.java)?.notify(NotificationIds.ALARM, notification)
            } catch (_: SecurityException) {
                // Notification permission may have been revoked.
            }
        }

        fun boostVolume(deltaPercent: Int = 5) {
            targetVolumePercent = (targetVolumePercent + deltaPercent).coerceAtMost(100)
            _currentVolumePercentFlow.value = targetVolumePercent
        }

        fun overdriveMaxVolume() {
            targetVolumePercent = 100
            _currentVolumePercentFlow.value = 100
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "alarm_channel_v2",
                "AlarM Sabah Alarmları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Görev kilitli tam zamanlı alarm bildirimleri"
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null && !isRinging) {
            stopSelf()
            return START_NOT_STICKY
        }
        // Never inherit a stale AlarmEntity from a previous ringing session.
        _activeAlarmFlow.value = null
        val alarmId = intent?.getIntExtra("ALARM_ID", -1) ?: -1
        val isPreviewLaunch = intent?.getBooleanExtra("IS_PREVIEW", false) == true
        val isWakeUpCheck = intent?.getBooleanExtra("IS_WAKE_UP_CHECK", false) == true
        isPreview = isPreviewLaunch
        val challengeType = MissionType.fromStorageKey(intent?.getStringExtra("CHALLENGE_TYPE")).storageKey
        val missionSubMode = intent?.getStringExtra("MISSION_SUB_MODE") ?: "default"
        val difficulty = intent?.getStringExtra("DIFFICULTY") ?: "MEDIUM"
        val rounds = intent?.getIntExtra("ROUNDS", 3) ?: 3
        val customPhrase = intent?.getStringExtra("CUSTOM_PHRASE") ?: ""
        val alarmLabel = intent?.getStringExtra("ALARM_LABEL") ?: "Tatlı Sabah Uyanışı"
        val soundName = intent?.getStringExtra("SOUND_NAME") ?: "Tatlı Sabah Melodisi"
        val soundUriStr = intent?.getStringExtra("SOUND_URI") ?: "melody"
        val vibrationEnabled = intent?.getBooleanExtra("VIBRATION_ENABLED", true) ?: true
        val progressiveVolume = intent?.getBooleanExtra("PROGRESSIVE_VOLUME", true) ?: true
        val volumeLockEnabled = intent?.getBooleanExtra("VOLUME_LOCK_ENABLED", true) ?: true
        val wallpaperTheme = intent?.getStringExtra("WALLPAPER_THEME") ?: "classic_pink"
        val wallpaperUri = intent?.getStringExtra("WALLPAPER_URI") ?: ""
        val snoozeLimit = intent?.getIntExtra("SNOOZE_LIMIT", 1) ?: 1
        val snoozeUsed = intent?.getIntExtra("SNOOZE_USED", 0) ?: 0
        val wakeUpCheckEnabled = intent?.getBooleanExtra("WAKE_UP_CHECK_ENABLED", true) ?: true
        val mathOperations = intent?.getStringExtra("MATH_OPERATIONS") ?: "Addition,Subtraction"
        val mathDifficulty = intent?.getStringExtra("MATH_DIFFICULTY") ?: difficulty

        applySnapshot(
            alarmId = alarmId,
            challengeType = challengeType,
            missionSubMode = missionSubMode,
            difficulty = difficulty,
            rounds = rounds,
            customPhrase = customPhrase,
            label = alarmLabel,
            soundName = soundName,
            soundUri = soundUriStr,
            vibrationEnabled = vibrationEnabled,
            progressiveVolume = progressiveVolume,
            volumeLockEnabled = volumeLockEnabled,
            wallpaperTheme = wallpaperTheme,
            wallpaperUri = wallpaperUri,
            snoozeLimit = snoozeLimit,
            snoozeUsed = snoozeUsed,
            wakeUpCheckEnabled = wakeUpCheckEnabled,
            mathOperations = mathOperations,
            mathDifficulty = mathDifficulty
        )

        isRinging = true
        _isRingingFlow.value = true

        val fullScreenIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("IS_WAKE_UP", true)
            putExtra("ALARM_ID", alarmId)
            putExtra("CHALLENGE_TYPE", challengeType)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            if (alarmId > 0) alarmId else 999,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val missionTitle = MissionType.fromStorageKey(challengeType).displayTitleTr
        val notification = NotificationCompat.Builder(this, "alarm_channel_v2")
            .setContentTitle("AlarM • $alarmLabel")
            .setContentText("Uyan! Zorunlu Görev: $missionTitle")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setOngoing(true)
            .build()

        try {
            startForeground(NotificationIds.ALARM, notification)
        } catch (_: Exception) {
            runCatching {
                getSystemService(NotificationManager::class.java)?.notify(NotificationIds.ALARM, notification)
            }
            stopSelf()
            return START_NOT_STICKY
        }
        getSystemService(NotificationManager::class.java)?.cancel(AlarmReceiver.FALLBACK_NOTIFICATION_ID)

        // Hydrate authoritative entity from Room on IO when not an emergency WakeUpCheck override
        if (alarmId > 0 && !isWakeUpCheck) {
            serviceScope.launch {
                val app = applicationContext as? StrictClockApplication
                val entity = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    app?.repository?.getAlarmById(alarmId)
                }
                if (entity != null) {
                    val playbackSettingsChanged = entity.soundUri != soundUriStr ||
                        entity.volumeLockEnabled != volumeLockEnabled ||
                        entity.progressiveVolume != progressiveVolume
                    _activeAlarmFlow.value = entity
                    applySnapshot(
                        alarmId = entity.id,
                        challengeType = MissionType.fromStorageKey(entity.challengeType).storageKey,
                        missionSubMode = entity.missionSubMode,
                        difficulty = entity.difficulty,
                        rounds = entity.rounds,
                        customPhrase = entity.customPhrase,
                        label = entity.label,
                        soundName = entity.soundName,
                        soundUri = entity.soundUri,
                        vibrationEnabled = entity.vibrationEnabled,
                        progressiveVolume = entity.progressiveVolume,
                        volumeLockEnabled = entity.volumeLockEnabled,
                        wallpaperTheme = entity.wallpaperTheme,
                        wallpaperUri = entity.wallpaperUri,
                        snoozeLimit = entity.snoozeLimit,
                        snoozeUsed = entity.snoozeUsed,
                        wakeUpCheckEnabled = entity.wakeUpCheckEnabled,
                        mathOperations = entity.mathOperations,
                        mathDifficulty = entity.mathDifficulty
                    )
                    if (playbackSettingsChanged) {
                        playRingtone(entity.soundUri)
                        startVolumeEnforcementLoop(entity.progressiveVolume, entity.volumeLockEnabled)
                    }
                }
            }
        }

        runCatching { vibrator?.cancel() }
        playRingtone(soundUriStr)
        startVolumeEnforcementLoop(progressiveVolume, volumeLockEnabled)
        if (vibrationEnabled) {
            startVibration()
        }

        return START_REDELIVER_INTENT
    }

    private fun applySnapshot(
        alarmId: Int,
        challengeType: String,
        missionSubMode: String,
        difficulty: String,
        rounds: Int,
        customPhrase: String,
        label: String,
        soundName: String,
        soundUri: String,
        vibrationEnabled: Boolean,
        progressiveVolume: Boolean,
        volumeLockEnabled: Boolean,
        wallpaperTheme: String,
        wallpaperUri: String,
        snoozeLimit: Int,
        snoozeUsed: Int,
        wakeUpCheckEnabled: Boolean,
        mathOperations: String,
        mathDifficulty: String
    ) {
        currentAlarmId = alarmId
        currentChallengeType = challengeType
        currentMissionSubMode = missionSubMode
        currentDifficulty = difficulty
        currentRounds = rounds.coerceIn(1, 5)
        currentCustomPhrase = customPhrase
        currentAlarmLabel = label
        currentSoundName = soundName
        currentSoundUri = soundUri
        currentVibrationEnabled = vibrationEnabled
        currentProgressiveVolume = progressiveVolume
        currentVolumeLockEnabled = volumeLockEnabled
        currentWallpaperTheme = wallpaperTheme
        currentWallpaperUri = wallpaperUri
        currentSnoozeLimit = snoozeLimit
        currentSnoozeUsed = snoozeUsed
        currentWakeUpCheckEnabled = wakeUpCheckEnabled
        currentMathOperations = mathOperations
        currentMathDifficulty = mathDifficulty
    }

    private fun startVolumeEnforcementLoop(progressive: Boolean, lockEnabled: Boolean) {
        volumeControlJob?.cancel()
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val maxSystemVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)

        volumeControlJob = serviceScope.launch {
            val app = applicationContext as? StrictClockApplication
            val maxAllowedPercent = kotlin.runCatching {
                kotlinx.coroutines.withContext(Dispatchers.IO) {
                    app?.userPreferencesRepository?.maxVolumePercentFlow?.first() ?: 100
                }
            }.getOrDefault(100).coerceIn(30, 100)

            targetVolumePercent = if (progressive) 35.coerceAtMost(maxAllowedPercent) else maxAllowedPercent
            _currentVolumePercentFlow.value = targetVolumePercent

            var elapsedMs = 0L
            while (isActive && isRinging) {
                if (progressive && elapsedMs < 30_000L && targetVolumePercent < maxAllowedPercent) {
                    val progress = (elapsedMs.toFloat() / 30_000f).coerceIn(0f, 1f)
                    val ramped = (35 + ((maxAllowedPercent - 35).coerceAtLeast(0) * progress))
                        .toInt()
                        .coerceIn(35.coerceAtMost(maxAllowedPercent), maxAllowedPercent)
                    if (ramped > targetVolumePercent) {
                        targetVolumePercent = ramped
                        _currentVolumePercentFlow.value = targetVolumePercent
                    }
                }
                if (lockEnabled) {
                    val effectivePercent = _currentVolumePercentFlow.value.coerceAtMost(maxAllowedPercent)
                    val desiredIndex = ((maxSystemVol * effectivePercent) / 100f)
                        .toInt()
                        .coerceIn(1, maxSystemVol)
                    val currentIndex = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
                    if (currentIndex < desiredIndex) {
                        try {
                            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, desiredIndex, 0)
                        } catch (_: SecurityException) {
                            // Ignore if DND policy restricts explicit change on edge ROMs
                        }
                    }
                }
                delay(500L)
                elapsedMs += 500L
            }
        }
    }

    private fun resolveAlarmUri(soundUriStr: String): Uri {
        val defaultAlarm = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI

        return when (soundUriStr.lowercase()) {
            "", "default", "melody" -> defaultAlarm
            "classic" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: defaultAlarm
            "bell" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: defaultAlarm
            "siren" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: defaultAlarm
            else -> {
                if (com.efe.alarm.utils.MediaUtils.isSafeAppMediaUri(this, soundUriStr)) {
                    runCatching { Uri.parse(soundUriStr) }.getOrDefault(defaultAlarm)
                } else {
                    defaultAlarm
                }
            }
        }
    }

    private fun playRingtone(soundUriStr: String) {
        if (soundUriStr.equals("Silent", ignoreCase = true)) return
        // Stop any previously playing fallback ringtone before a new attempt.
        runCatching { fallbackRingtone?.stop() }
        fallbackRingtone = null

        val primaryUri = resolveAlarmUri(soundUriStr)
        val fallbackUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

        val candidates = listOfNotNull(primaryUri, fallbackUri).distinct()
        for (uri in candidates) {
            try {
                runCatching { mediaPlayer?.release() }
                mediaPlayer = null
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(this@AlarmService, uri)
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setAudioAttributes(attrs)
                    isLooping = true
                    prepare()
                    start()
                }
                return
            } catch (_: Exception) {
                // Never keep a broken MediaPlayer around; fall back to the next candidate.
                runCatching { mediaPlayer?.release() }
                mediaPlayer = null
            }
        }

        // Every MediaPlayer candidate failed; last resort: platform Ringtone.
        val ringtoneStarted = fallbackUri?.let { uri ->
            runCatching {
                val ringtone = RingtoneManager.getRingtone(this, uri) ?: return@runCatching false
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                ringtone.play()
                fallbackRingtone = ringtone
                ringtone.isPlaying
            }.getOrDefault(false)
        } ?: false

        // Safety net: the alarm must never be completely silent.
        if (!ringtoneStarted) {
            startVibration()
        }
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 800, 450, 800, 600)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    override fun onDestroy() {
        volumeControlJob?.cancel()
        serviceScope.cancel()
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        runCatching { fallbackRingtone?.stop() }
        fallbackRingtone = null
        runCatching { vibrator?.cancel() }
        isRinging = false
        isPreview = false
        currentAlarmId = -1
        currentChallengeType = "MATH"
        currentMissionSubMode = "default"
        currentDifficulty = "MEDIUM"
        currentRounds = 3
        currentCustomPhrase = ""
        currentAlarmLabel = "Tatlı Sabah Uyanışı"
        currentSoundName = "Tatlı Sabah Melodisi"
        currentSoundUri = "melody"
        currentVibrationEnabled = true
        currentProgressiveVolume = true
        currentVolumeLockEnabled = true
        currentWallpaperTheme = "classic_pink"
        currentWallpaperUri = ""
        currentSnoozeLimit = 1
        currentSnoozeUsed = 0
        currentWakeUpCheckEnabled = true
        currentMathOperations = "Addition,Subtraction"
        currentMathDifficulty = "MEDIUM"
        _isRingingFlow.value = false
        _activeAlarmFlow.value = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
