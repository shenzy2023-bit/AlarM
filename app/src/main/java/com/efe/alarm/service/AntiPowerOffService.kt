package com.efe.alarm.service

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.efe.alarm.BuildConfig

class AntiPowerOffService : AccessibilityService() {

    private var lastBackTriggerMs = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!AlarmService.isRinging) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString().orEmpty()
        val className = event.className?.toString().orEmpty()

        // Never intercept dialogs belonging to our own app (e.g., EmergencyPinDialog)
        if (packageName == this.packageName) return

        val textHints = (event.text ?: emptyList()).joinToString(" ") { it.toString() }
        val hints = listOf("GlobalActions", "MiuiGlobalActions", "OplusGlobalActions", "PowerMenu", "Shutdown", "PowerOff")
        val knownPackage = packageName in setOf("com.android.systemui", "com.samsung.android.globalactions", "com.miui.powerkeeper", "com.oplus.systemui")
        val isDedicatedPowerPackage = packageName == "com.samsung.android.globalactions"
        val isPowerMenu = isDedicatedPowerPackage || (knownPackage && hints.any { className.contains(it, true) || textHints.contains(it, true) })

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
