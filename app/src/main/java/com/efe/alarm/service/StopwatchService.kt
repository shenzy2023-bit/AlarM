package com.efe.alarm.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import com.efe.alarm.MainActivity
import kotlinx.coroutines.*

class StopwatchService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var notificationManager: NotificationManager? = null

    /**
     * Monotonic baseline ([SystemClock.elapsedRealtime]) so the stopwatch keeps running correctly
     * across wall-clock changes (timezone/network time updates) and device sleep.
     */
    private var startElapsedRealtimeMs: Long = 0L

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESET = "ACTION_RESET"
        const val ACTION_LAP = "ACTION_LAP"

        /** ~30 fps is enough for the centiseconds UI and far cheaper than the legacy 100 Hz loop. */
        private const val FRAME_INTERVAL_MS = 33L
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "stopwatch_channel",
                "Kronometre",
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager?.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startStopwatch()
            ACTION_PAUSE -> pauseStopwatch()
            ACTION_RESET -> resetStopwatch()
            ACTION_LAP -> lapStopwatch()
        }
        return START_NOT_STICKY
    }

    private fun currentElapsedMs(): Long =
        (SystemClock.elapsedRealtime() - startElapsedRealtimeMs).coerceAtLeast(0L)

    private fun contentIntent(): PendingIntent = PendingIntent.getActivity(
        this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
    )

    private fun startStopwatch() {
        if (StopwatchManager.isRunning.value) {
            // Already counting: just make sure the foreground contract is satisfied.
            startForeground(NotificationIds.STOPWATCH, buildNotification(currentElapsedMs(), contentIntent()))
            return
        }

        startElapsedRealtimeMs = SystemClock.elapsedRealtime() - StopwatchManager.elapsedMillis.value
        StopwatchManager.setRunning(true)

        startForeground(NotificationIds.STOPWATCH, buildNotification(StopwatchManager.elapsedMillis.value, contentIntent()))

        scope.launch {
            while (isActive && StopwatchManager.isRunning.value) {
                // Only publish while the UI is actually collecting; the notification already
                // shows a live chronometer, so nobody needs 30 fps state writes in background.
                if (StopwatchManager.hasActiveCollectors) {
                    StopwatchManager.updateElapsed(currentElapsedMs())
                }
                delay(FRAME_INTERVAL_MS)
            }
            // Flush the exact value once when the loop ends so elapsedMillis never lags.
            if (StopwatchManager.isRunning.value) {
                StopwatchManager.updateElapsed(currentElapsedMs())
            }
        }
    }

    private fun pauseStopwatch() {
        if (!StopwatchManager.isRunning.value) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }

        // Freeze the exact elapsed value before tearing the loop down.
        StopwatchManager.updateElapsed(currentElapsedMs())
        StopwatchManager.setRunning(false)
        scope.coroutineContext.cancelChildren()

        // No need to keep a foreground service (or its notification) for a paused stopwatch.
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun resetStopwatch() {
        StopwatchManager.setRunning(false)
        StopwatchManager.reset()
        scope.coroutineContext.cancelChildren()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun lapStopwatch() {
        if (!StopwatchManager.isRunning.value) {
            stopSelf()
            return
        }
        // Mark the lap against the exact current elapsed value.
        val elapsed = currentElapsedMs()
        StopwatchManager.updateElapsed(elapsed)
        StopwatchManager.addLap(elapsed)
    }

    private fun buildNotification(elapsedMs: Long, pendingIntent: PendingIntent): android.app.Notification {
        val builder = NotificationCompat.Builder(this, "stopwatch_channel")
            .setContentTitle("Kronometre")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        val stopIntent = Intent(this, StopwatchService::class.java).setAction(ACTION_RESET)
        val stopPending = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        if (StopwatchManager.isRunning.value) {
            builder.setUsesChronometer(true)
            builder.setWhen(System.currentTimeMillis() - elapsedMs)
            builder.setShowWhen(true)

            val pauseIntent = Intent(this, StopwatchService::class.java).setAction(ACTION_PAUSE)
            val pausePending = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            val lapIntent = Intent(this, StopwatchService::class.java).setAction(ACTION_LAP)
            val lapPending = PendingIntent.getService(this, 2, lapIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            builder.addAction(android.R.drawable.ic_media_pause, "Duraklat", pausePending)
            builder.addAction(android.R.drawable.ic_menu_add, "Tur", lapPending)
        } else {
            builder.setUsesChronometer(false)
            val seconds = (elapsedMs / 1000) % 60
            val minutes = (elapsedMs / (1000 * 60)) % 60
            val hours = (elapsedMs / (1000 * 60 * 60))
            val timeStr = if (hours > 0) String.format("%02d:%02d:%02d", hours, minutes, seconds) else String.format("%02d:%02d", minutes, seconds)
            builder.setContentText(timeStr)

            val resumeIntent = Intent(this, StopwatchService::class.java).setAction(ACTION_START)
            val resumePending = PendingIntent.getService(this, 3, resumeIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            builder.addAction(android.R.drawable.ic_media_play, "Sürdür", resumePending)
        }

        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Sıfırla", stopPending)

        return builder.build()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
