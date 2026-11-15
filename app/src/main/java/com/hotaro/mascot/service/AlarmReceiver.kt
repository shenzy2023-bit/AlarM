package com.hotaro.mascot.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.hotaro.mascot.MainActivity
import com.hotaro.mascot.domain.missions.MissionType

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = buildServiceIntent(context, intent)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (_: Exception) {
            // Fallback for Android 12+ background FGS restrictions when exact alarm permission is missing
            showFallbackAlarmNotification(context, serviceIntent)
        }
    }

    private fun showFallbackAlarmNotification(context: Context, serviceIntent: Intent) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "alarm_channel_v2",
                "AlarM Sabah Alarmları",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
        val alarmId = serviceIntent.getIntExtra("ALARM_ID", -1)
        val label = serviceIntent.getStringExtra("ALARM_LABEL") ?: "Sabah Alarmı"
        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            serviceIntent.extras?.let { putExtras(it) }
            putExtra("IS_WAKE_UP", true)
        }
        val pi = PendingIntent.getActivity(
            context,
            if (alarmId > 0) alarmId else 998,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, "alarm_channel_v2")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("AlarM • $label")
            .setContentText("Alarm zamanı! Görevi tamamlamak için dokunun.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        manager.notify(1002, notification)
    }

    companion object {
        fun buildServiceIntent(context: Context, incoming: Intent): Intent {
            return Intent(context, AlarmService::class.java).apply {
                incoming.extras?.let { putExtras(it) }
                putExtra("ALARM_ID", incoming.getIntExtra("ALARM_ID", -1))
                putExtra(
                    "CHALLENGE_TYPE",
                    MissionType.fromStorageKey(incoming.getStringExtra("CHALLENGE_TYPE")).storageKey
                )
                putExtra("MISSION_SUB_MODE", incoming.getStringExtra("MISSION_SUB_MODE") ?: "default")
                putExtra("DIFFICULTY", incoming.getStringExtra("DIFFICULTY") ?: "MEDIUM")
                putExtra("ROUNDS", incoming.getIntExtra("ROUNDS", 3))
                putExtra("CUSTOM_PHRASE", incoming.getStringExtra("CUSTOM_PHRASE") ?: "")
                putExtra("ALARM_LABEL", incoming.getStringExtra("ALARM_LABEL") ?: "Tatlı Sabah Uyanışı")
                putExtra("SOUND_NAME", incoming.getStringExtra("SOUND_NAME") ?: "Tatlı Sabah Melodisi")
                putExtra("SOUND_URI", incoming.getStringExtra("SOUND_URI") ?: "melody")
                putExtra("VIBRATION_ENABLED", incoming.getBooleanExtra("VIBRATION_ENABLED", true))
                putExtra("PROGRESSIVE_VOLUME", incoming.getBooleanExtra("PROGRESSIVE_VOLUME", true))
                putExtra("VOLUME_LOCK_ENABLED", incoming.getBooleanExtra("VOLUME_LOCK_ENABLED", true))
                putExtra("WALLPAPER_THEME", incoming.getStringExtra("WALLPAPER_THEME") ?: "classic_pink")
                putExtra("WALLPAPER_URI", incoming.getStringExtra("WALLPAPER_URI") ?: "")
                putExtra("SNOOZE_LIMIT", incoming.getIntExtra("SNOOZE_LIMIT", 1))
                putExtra("SNOOZE_USED", incoming.getIntExtra("SNOOZE_USED", 0))
                putExtra("WAKE_UP_CHECK_ENABLED", incoming.getBooleanExtra("WAKE_UP_CHECK_ENABLED", true))
                putExtra("MATH_OPERATIONS", incoming.getStringExtra("MATH_OPERATIONS") ?: "Addition,Subtraction")
                putExtra("MATH_DIFFICULTY", incoming.getStringExtra("MATH_DIFFICULTY") ?: "MEDIUM")
            }
        }
    }
}
