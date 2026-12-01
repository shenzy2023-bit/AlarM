package com.efe.alarm.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.efe.alarm.StrictClockApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        // Only system-protected boot/update broadcasts are accepted. Vendor "quickboot" actions
        // are omitted on purpose: they are not protected and any app could spoof one to make the
        // receiver re-arm alarms.
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        val app = context.applicationContext as? StrictClockApplication ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(8_000L) {
                    val activeAlarms = app.repository.getActiveAlarmsSync()
                    activeAlarms.forEach { alarm ->
                        app.scheduler.schedule(alarm)
                    }
                    val prefs = app.userPreferencesRepository
                    val snoozeId = prefs.pendingSnoozeAlarmIdFlow.first()
                    val snoozeUntil = prefs.pendingSnoozeUntilMsFlow.first()
                    if (snoozeId > 0 && snoozeUntil > 0L) {
                        if (snoozeUntil > System.currentTimeMillis()) {
                            app.repository.getAlarmById(snoozeId)?.let { alarm ->
                                app.scheduler.scheduleSnoozeAt(alarm, snoozeUntil, incrementSnoozeUsed = false)
                            }
                        } else prefs.savePendingSnooze(-1, 0L)
                    }
                    val wakeId = prefs.pendingWakeUpCheckAlarmIdFlow.first()
                    if (wakeId > 0) app.scheduler.scheduleWakeUpTimeout(wakeId)
                }
            } catch (_: Exception) {
                // Prevent BroadcastReceiver ANR on delayed boot I/O
            } finally {
                pendingResult.finish()
            }
        }
    }
}
