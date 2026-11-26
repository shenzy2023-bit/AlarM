package com.efe.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.efe.alarm.service.AlarmService
import com.efe.alarm.ui.AlarmViewModel
import com.efe.alarm.ui.AlarmViewModelFactory
import com.efe.alarm.ui.StrictClockApp
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StrictClockTheme

data class LaunchAlarmIntentState(
    val isWakeUp: Boolean = false,
    val isWakeUpCheck: Boolean = false,
    val alarmId: Int = -1,
    val challengeType: String = "MATH"
)

class MainActivity : ComponentActivity() {

    override fun onStop() {
        super.onStop()
        if (AlarmService.isRinging) AlarmService.refreshRingingNotification(this)
    }

    private var launchState by mutableStateOf(LaunchAlarmIntentState())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        updateLaunchStateFromIntent(intent)

        val app = application as StrictClockApplication
        val factory = AlarmViewModelFactory(
            application = app,
            repository = app.repository,
            scheduler = app.scheduler,
            prefsRepository = app.userPreferencesRepository
        )
        val alarmViewModel = ViewModelProvider(this, factory)[AlarmViewModel::class.java]

        setContent {
            StrictClockTheme {
                val palette = LocalCoquettePalette.current
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = palette.background
                ) {
                    StrictClockApp(
                        viewModel = alarmViewModel,
                        launchState = launchState,
                        onClearLaunchFlags = {
                            launchState = LaunchAlarmIntentState()
                            applyLockScreenFlags(false)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateLaunchStateFromIntent(intent)
    }

    private fun updateLaunchStateFromIntent(incoming: Intent?) {
        val isWakeUp = (incoming?.getBooleanExtra("IS_WAKE_UP", false) == true) || AlarmService.isRinging
        val isWakeUpCheck = incoming?.getBooleanExtra("IS_WAKE_UP_CHECK", false) == true
        val alarmId = incoming?.getIntExtra("ALARM_ID", -1)?.takeIf { it > 0 }
            ?: if (AlarmService.isRinging) AlarmService.currentAlarmId else -1
        val challengeType = incoming?.getStringExtra("CHALLENGE_TYPE")
            ?.takeIf { it.isNotBlank() && it != "None" }
            ?: AlarmService.currentChallengeType

        launchState = LaunchAlarmIntentState(
            isWakeUp = isWakeUp,
            isWakeUpCheck = isWakeUpCheck,
            alarmId = alarmId,
            challengeType = challengeType
        )

        if (isWakeUp || isWakeUpCheck) {
            applyLockScreenFlags(true)
        }
    }

    private fun applyLockScreenFlags(enable: Boolean) {
        if (enable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            } else {
                @Suppress("DEPRECATION")
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                )
            }
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(false)
                setTurnScreenOn(false)
            } else {
                @Suppress("DEPRECATION")
                window.clearFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                )
            }
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
