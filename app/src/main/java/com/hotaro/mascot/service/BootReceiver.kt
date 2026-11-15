package com.hotaro.mascot.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hotaro.mascot.StrictClockApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? StrictClockApplication ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(8_000L) {
                    val activeAlarms = app.repository.getActiveAlarmsSync()
                    activeAlarms.forEach { alarm ->
                        app.scheduler.schedule(alarm)
                    }
                }
            } catch (_: Exception) {
                // Prevent BroadcastReceiver ANR on delayed boot I/O
            } finally {
                pendingResult.finish()
            }
        }
    }
}
