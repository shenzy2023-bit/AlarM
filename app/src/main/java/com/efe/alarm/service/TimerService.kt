package com.efe.alarm.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.efe.alarm.MainActivity
import kotlinx.coroutines.*

class TimerService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var notificationManager: NotificationManager? = null
    private val alertHandler = Handler(Looper.getMainLooper())

    /**
     * Absolute deadline on the [SystemClock.elapsedRealtime] timeline. Every remaining-time value
     * is derived from this, so the countdown cannot drift even if the ticker is delayed.
     */
    private var endElapsedRealtimeMs: Long = 0L

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_ADD_MINUTE = "ACTION_ADD_MINUTE"
        const val ACTION_RESET = "ACTION_RESET"
        const val EXTRA_DURATION_MS = "EXTRA_DURATION_MS"

        private const val ONE_MINUTE_MS = 60_000L

        /** Low-importance channel for the live/foreground countdown. */
        private const val TIMER_CHANNEL_ID = "timer_channel_v2"

        /** High-importance channel for the expiry alert so it surfaces as a heads-up card. */
        private const val TIMER_ALERT_CHANNEL_ID = "timer_alert_channel_v1"

        private const val ALERT_TONE_DURATION_MS = 1_500L
        private val ALERT_VIBRATION_PATTERN = longArrayOf(0L, 250L, 150L, 250L)
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timerChannel = NotificationChannel(
                TIMER_CHANNEL_ID,
                "Zamanlayıcı",
                NotificationManager.IMPORTANCE_LOW
            )
            // The expiry alert is delivered on its own high-importance channel. Sound and
            // vibration are disabled at channel level because the service plays a short,
            // explicitly bounded alert tone/pattern below (avoids double alerts).
            val alertChannel = NotificationChannel(
                TIMER_ALERT_CHANNEL_ID,
                "Zamanlayıcı Uyarıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Zamanlayıcı süresi dolduğunda yüksek öncelikli uyarı"
                enableVibration(false)
                setSound(null, null)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            notificationManager?.createNotificationChannel(timerChannel)
            notificationManager?.createNotificationChannel(alertChannel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val durationMs = intent.getLongExtra(EXTRA_DURATION_MS, 0L)
                if (durationMs > 0) {
                    startTimer(durationMs)
                }
            }
            ACTION_STOP -> stopTimer()
            ACTION_PAUSE -> pauseTimer()
            ACTION_RESUME -> resumeTimer()
            ACTION_ADD_MINUTE -> addMinute()
            ACTION_RESET -> resetTimer()
        }
        return START_NOT_STICKY
    }

    private fun remainingMs(): Long = TimerManager.remainingUntil(endElapsedRealtimeMs)

    private fun contentIntent(): PendingIntent = PendingIntent.getActivity(
        this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
    )

    private fun startTimer(durationMs: Long) {
        clearCompletionNotification()
        TimerManager.start(durationMs)
        endElapsedRealtimeMs = SystemClock.elapsedRealtime() + durationMs
        startCounting()
    }

    private fun pauseTimer() {
        if (!TimerManager.isRunning.value) {
            // Nothing to pause: drop a finished zombie service instead of leaving it started.
            if (TimerManager.timeRemaining.value <= 0L) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            return
        }

        TimerManager.updateTime(remainingMs())
        TimerManager.setRunning(false)
        scope.coroutineContext.cancelChildren()

        // Notification is refreshed once on the state change only.
        notifyTimer(
            NotificationIds.TIMER,
            buildNotification(
                TimerManager.timeRemaining.value,
                TimerManager.maxTime.value,
                contentIntent()
            )
        )
    }

    private fun resumeTimer() {
        val remaining = TimerManager.timeRemaining.value
        if (remaining <= 0L) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }
        TimerManager.setRunning(true)
        endElapsedRealtimeMs = SystemClock.elapsedRealtime() + remaining
        startCounting()
    }

    private fun addMinute() {
        val isRunning = TimerManager.isRunning.value
        val base = if (isRunning) remainingMs() else TimerManager.timeRemaining.value
        val newTime = base + ONE_MINUTE_MS

        TimerManager.setCompleted(false)
        TimerManager.updateTime(newTime)
        TimerManager.setMaxTime(TimerManager.maxTime.value + ONE_MINUTE_MS)
        if (isRunning) {
            // Extend the existing deadline instead of restarting, keeping the countdown monotonic.
            endElapsedRealtimeMs += ONE_MINUTE_MS
        }

        notifyTimer(
            NotificationIds.TIMER,
            buildNotification(newTime, TimerManager.maxTime.value, contentIntent())
        )
    }

    private fun resetTimer() {
        TimerManager.reset()
        scope.coroutineContext.cancelChildren()
        notifyTimer(
            NotificationIds.TIMER,
            buildNotification(
                TimerManager.maxTime.value,
                TimerManager.maxTime.value,
                contentIntent()
            )
        )
    }

    private fun startCounting() {
        scope.coroutineContext.cancelChildren()
        val pendingIntent = contentIntent()

        startForeground(
            NotificationIds.TIMER,
            buildNotification(
                TimerManager.timeRemaining.value,
                TimerManager.maxTime.value,
                pendingIntent
            )
        )

        scope.launch {
            while (isActive && TimerManager.isRunning.value) {
                val left = remainingMs()
                TimerManager.updateTime(left)

                if (left <= 0L) {
                    onTimerFinished(pendingIntent)
                    break
                }

                // Wake up exactly on the next whole-second boundary; the notification is not reposted.
                val untilNextSecond = left % 1000L
                delay(if (untilNextSecond == 0L) 1000L else untilNextSecond)
            }
        }
    }

    private fun onTimerFinished(pendingIntent: PendingIntent) {
        TimerManager.markCompleted()

        // High-importance alert card so an expired timer never disappears silently.
        notifyTimer(
            NotificationIds.TIMER_ALERT,
            buildCompletionNotification(pendingIntent)
        )
        playCompletionAlertTone()
        vibrateCompletionPattern()

        // Drop the stale countdown notification; the alert card above stays in the shade because
        // it uses its own notification id.
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopTimer() {
        TimerManager.stop()
        scope.coroutineContext.cancelChildren()
        clearCompletionNotification()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildCompletionNotification(pendingIntent: PendingIntent): android.app.Notification {
        return NotificationCompat.Builder(this, TIMER_ALERT_CHANNEL_ID)
            .setContentTitle("Süre doldu")
            .setContentText("Zamanlayıcı süresi doldu!")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pendingIntent)
            .setOngoing(false)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .build()
    }

    /**
     * Plays a short default alert tone. The tone is stopped by a main-thread handler (not by the
     * service scope) so it terminates even though the service is torn down right after expiry.
     */
    private fun playCompletionAlertTone() {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: return@runCatching
            val ringtone = RingtoneManager.getRingtone(applicationContext, uri)
                ?: return@runCatching
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone.isLooping = false
            }
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
            alertHandler.postDelayed(
                { runCatching { ringtone.stop() } },
                ALERT_TONE_DURATION_MS
            )
        }
    }

    private fun vibrateCompletionPattern() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return@runCatching
            if (!vibrator.hasVibrator()) return@runCatching
            vibrator.vibrate(
                VibrationEffect.createWaveform(ALERT_VIBRATION_PATTERN, -1)
            )
        }
    }

    private fun clearCompletionNotification() {
        runCatching { notificationManager?.cancel(NotificationIds.TIMER_ALERT) }
    }

    private fun buildNotification(
        remainingMs: Long,
        maxMs: Long,
        pendingIntent: PendingIntent
    ): android.app.Notification {
        val seconds = (remainingMs / 1000) % 60
        val minutes = (remainingMs / (1000 * 60)) % 60
        val hours = (remainingMs / (1000 * 60 * 60))

        val timeStr = if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }

        val progress = if (maxMs > 0) (remainingMs.toFloat() / maxMs.toFloat() * 100).toInt() else 0

        val builder = NotificationCompat.Builder(this, TIMER_CHANNEL_ID)
            .setContentTitle("Zamanlayıcı: $timeStr")
            .setContentText("Kalan süre")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setProgress(100, progress, false)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (TimerManager.isRunning.value) {
            // Let the system render the countdown itself: no per-second notify() needed.
            builder.setUsesChronometer(true)
            builder.setChronometerCountDown(true)
            builder.setWhen(System.currentTimeMillis() + remainingMs)
            builder.setShowWhen(true)

            val pauseIntent = Intent(this, TimerService::class.java).setAction(ACTION_PAUSE)
            val pausePending = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            val addIntent = Intent(this, TimerService::class.java).setAction(ACTION_ADD_MINUTE)
            val addPending = PendingIntent.getService(this, 2, addIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            builder.addAction(android.R.drawable.ic_media_pause, "Duraklat", pausePending)
            builder.addAction(android.R.drawable.ic_menu_add, "+1 Dakika", addPending)
        } else {
            builder.setUsesChronometer(false)
            builder.setShowWhen(false)

            val resumeIntent = Intent(this, TimerService::class.java).setAction(ACTION_RESUME)
            val resumePending = PendingIntent.getService(this, 3, resumeIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            val resetIntent = Intent(this, TimerService::class.java).setAction(ACTION_RESET)
            val resetPending = PendingIntent.getService(this, 4, resetIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            builder.addAction(android.R.drawable.ic_media_play, "Sürdür", resumePending)
            builder.addAction(android.R.drawable.ic_menu_revert, "Sıfırla", resetPending)
        }

        val stopIntent = Intent(this, TimerService::class.java).setAction(ACTION_STOP)
        val stopPending = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "İptal", stopPending)

        return builder.build()
    }

    private fun notifyTimer(id: Int, notification: android.app.Notification) {
        try {
            notificationManager?.notify(id, notification)
        } catch (_: SecurityException) { }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
