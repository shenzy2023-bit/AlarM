package com.efe.alarm.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.efe.alarm.MainActivity
import com.efe.alarm.StrictClockApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first

class WakeUpCheckReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("ALARM_ID", -1)
        if (intent.action != ACTION_TRIGGER_CHECK && intent.action != ACTION_WAKE_UP_TIMEOUT) {
            return
        }
        val app = context.applicationContext as? StrictClockApplication ?: return
        val pending = goAsync()

        when (intent.action) {
            ACTION_WAKE_UP_TIMEOUT -> {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        withTimeout(8_000L) {
                            val alarm = if (alarmId > 0) app.repository.getAlarmById(alarmId) else null
                            if (alarm == null || !alarm.isActive) {
                                clearPendingWakeUpCheckIfMatching(app, alarmId)
                                app.scheduler.cancelWakeUpTimeout(alarmId)
                                return@withTimeout
                            }
                            val serviceIntent = Intent(context, AlarmService::class.java).apply {
                                putExtra("ALARM_ID", alarmId)
                                putExtra("IS_WAKE_UP_CHECK", true)
                                putExtra("CHALLENGE_TYPE", alarm.challengeType)
                                putExtra("MISSION_SUB_MODE", alarm.missionSubMode)
                                putExtra("DIFFICULTY", "HARD")
                                putExtra("ROUNDS", alarm.rounds)
                                putExtra("CUSTOM_PHRASE", alarm.customPhrase)
                                putExtra("MATH_OPERATIONS", alarm.mathOperations)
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
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(serviceIntent)
                                } else {
                                    context.startService(serviceIntent)
                                }
                            } catch (_: Exception) {
                                showWakeUpCheckNotification(context, alarmId, urgent = true)
                            }
                        }
                    } catch (_: Exception) {
                        showWakeUpCheckNotification(context, alarmId, urgent = true)
                    } finally {
                        pending.finish()
                    }
                }
            }
            ACTION_TRIGGER_CHECK -> {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        withTimeout(8_000L) {
                            val alarm = if (alarmId > 0) app.repository.getAlarmById(alarmId) else null
                            if (alarm == null || !alarm.isActive) {
                                clearPendingWakeUpCheckIfMatching(app, alarmId)
                                app.scheduler.cancelWakeUpCheck(alarmId)
                                return@withTimeout
                            }
                            app.userPreferencesRepository.savePendingWakeUpCheck(alarmId)
                            app.scheduler.scheduleWakeUpTimeout(alarmId, 35_000L)
                            showWakeUpCheckNotification(context, alarmId, urgent = false)
                        }
                    } catch (_: TimeoutCancellationException) {
                        clearPendingWakeUpCheckIfMatching(app, alarmId)
                    } catch (_: Exception) {
                        clearPendingWakeUpCheckIfMatching(app, alarmId)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    private suspend fun clearPendingWakeUpCheckIfMatching(
        app: StrictClockApplication,
        alarmId: Int
    ) {
        if (app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first() == alarmId) {
            app.userPreferencesRepository.savePendingWakeUpCheck(-1)
        }
    }

    private fun showWakeUpCheckNotification(context: Context, alarmId: Int, urgent: Boolean) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Uyanma Kontrolü",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarm kapandıktan 3 dakika sonra uyanıklık doğrulaması"
            }
            manager.createNotificationChannel(channel)
        }

        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("IS_WAKE_UP_CHECK", true)
            putExtra("ALARM_ID", alarmId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            400_000 + alarmId,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (urgent) "Acil Uyanma Teyidi!" else "Hâlâ Uyanık mısın?")
            .setContentText(
                if (urgent) {
                    "Süre doldu! Tekrar uyanıklık görevini açmak için dokunun."
                } else {
                    "30 saniye içinde dokunarak uyanıklığını doğrula, yoksa acil alarm çalar."
                }
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setFullScreenIntent(pendingIntent, true)
            .build()

        try {
            manager.notify(NotificationIds.WAKE_UP_CHECK, notification)
        } catch (_: SecurityException) {
            // Notifications may be disabled by the user.
        }
    }

    companion object {
        const val ACTION_TRIGGER_CHECK = "com.efe.alarm.ACTION_TRIGGER_WAKE_UP_CHECK"
        const val ACTION_WAKE_UP_TIMEOUT = "com.efe.alarm.ACTION_WAKE_UP_TIMEOUT"
        const val CHANNEL_ID = "wakeup_check_channel"
    }
}
