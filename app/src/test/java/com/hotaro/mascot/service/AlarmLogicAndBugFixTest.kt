package com.hotaro.mascot.service

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.hotaro.mascot.data.AlarmEntity
import com.hotaro.mascot.utils.AlarmUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AlarmLogicAndBugFixTest {

    @Test
    fun bug1_buildServiceIntent_preservesMathOpsDifficultyAndStitchExtras() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val incoming = Intent().apply {
            putExtra("ALARM_ID", 42)
            putExtra("CHALLENGE_TYPE", "MATH")
            putExtra("MISSION_SUB_MODE", "comparison")
            putExtra("DIFFICULTY", "HARD")
            putExtra("ROUNDS", 4)
            putExtra("MATH_OPERATIONS", "Addition,Multiplication")
            putExtra("MATH_DIFFICULTY", "Hard")
            putExtra("PROGRESSIVE_VOLUME", false)
            putExtra("VOLUME_LOCK_ENABLED", true)
            putExtra("WAKE_UP_CHECK_ENABLED", true)
            putExtra("CUSTOM_PHRASE", "Günaydın")
        }

        val serviceIntent = AlarmReceiver.buildServiceIntent(context, incoming)

        assertEquals(42, serviceIntent.getIntExtra("ALARM_ID", -1))
        assertEquals("MATH", serviceIntent.getStringExtra("CHALLENGE_TYPE"))
        assertEquals("comparison", serviceIntent.getStringExtra("MISSION_SUB_MODE"))
        assertEquals("HARD", serviceIntent.getStringExtra("DIFFICULTY"))
        assertEquals(4, serviceIntent.getIntExtra("ROUNDS", -1))
        assertEquals("Addition,Multiplication", serviceIntent.getStringExtra("MATH_OPERATIONS"))
        assertEquals("Hard", serviceIntent.getStringExtra("MATH_DIFFICULTY"))
        assertFalse(serviceIntent.getBooleanExtra("PROGRESSIVE_VOLUME", true))
        assertTrue(serviceIntent.getBooleanExtra("VOLUME_LOCK_ENABLED", false))
        assertTrue(serviceIntent.getBooleanExtra("WAKE_UP_CHECK_ENABLED", false))
        assertEquals("Günaydın", serviceIntent.getStringExtra("CUSTOM_PHRASE"))
    }

    @Test
    fun alarmUtils_supportsTurkishAndEnglishDaysAndOneTimeDetection() {
        assertTrue(AlarmUtils.isOneTime("Never"))
        assertTrue(AlarmUtils.isOneTime("Tek Seferlik"))
        assertTrue(AlarmUtils.isOneTime(""))
        assertFalse(AlarmUtils.isOneTime("Daily"))
        assertFalse(AlarmUtils.isOneTime("Hafta İçi"))
        assertFalse(AlarmUtils.isOneTime("Pzt, Çar"))

        val trAlarm = AlarmEntity(
            timeHour = 7,
            timeMinute = 30,
            daysOfWeek = "Pzt, Sal, Çar, Per, Cum",
            isActive = true
        )
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 15, 12, 0, 0) // Sunday
            set(Calendar.MILLISECOND, 0)
        }
        val nextMs = AlarmUtils.getNextTriggerTime(trAlarm, nowCal.timeInMillis)
        val resultCal = Calendar.getInstance().apply { timeInMillis = nextMs }
        // Next weekday from Sunday is Monday Nov 16
        assertEquals(Calendar.MONDAY, resultCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(7, resultCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, resultCal.get(Calendar.MINUTE))
    }

    @Test
    fun alarmUtils_formatTimeUntilTr_returnsCleanTurkishDuration() {
        val now = 1_700_000_000_000L
        val target = now + (7 * 60 + 15) * 60_000L + 5_000L
        val text = AlarmUtils.formatTimeUntilTr(target, now)
        assertTrue(text.contains("7 sa"))
        assertTrue(text.contains("15 dk"))
    }
}
