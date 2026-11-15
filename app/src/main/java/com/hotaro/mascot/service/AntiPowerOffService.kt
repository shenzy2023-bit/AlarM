package com.hotaro.mascot.service

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.hotaro.mascot.BuildConfig

class AntiPowerOffService : AccessibilityService() {

    private var lastBackTriggerMs = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!AlarmService.isRinging) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString().orEmpty()
        val className = event.className?.toString().orEmpty()

        // Never intercept dialogs belonging to our own app (e.g., EmergencyPinDialog)
        if (packageName == this.packageName) return

        val isPowerMenu = packageName == "com.android.systemui" && (
            className.contains("GlobalActions", ignoreCase = true) ||
                className.contains("PowerMenu", ignoreCase = true) ||
                className.contains("Shutdown", ignoreCase = true) ||
                className.contains("PowerOff", ignoreCase = true)
            )

        if (isPowerMenu) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBackTriggerMs >= 500L) {
                lastBackTriggerMs = now
                performGlobalAction(GLOBAL_ACTION_BACK)
                if (BuildConfig.DEBUG) {
                    Log.d("AntiPowerOffService", "Blocked power menu during active alarm: $className")
                }
            }
        }
    }

    override fun onInterrupt() {
        // Not used
    }
}
