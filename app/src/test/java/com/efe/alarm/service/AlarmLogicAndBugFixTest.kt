package com.efe.alarm.service

import android.content.Context
import android.content.Intent
import android.app.AlarmManager
import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.efe.alarm.StrictClockApplication
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.SnoozePolicy
import com.efe.alarm.service.WakeUpCheckReceiver
import com.efe.alarm.ui.AlarmViewModel
import com.efe.alarm.utils.AlarmUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AlarmLogicAndBugFixTest {

    @Test
    fun deactivatingAlarmClearsMatchingPendingWakeUpCheck() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 10,
                daysOfWeek = "Tek Seferlik",
                isActive = true,
                wakeUpCheckEnabled = true
            )
        ).toInt()
        val alarm = app.repository.getAlarmById(alarmId)!!
        val viewModel = AlarmViewModel(app, app.repository, app.scheduler, app.userPreferencesRepository)

        app.userPreferencesRepository.savePendingWakeUpCheck(alarmId)
        viewModel.toggleAlarmActive(alarm, false).join()

        assertEquals(-1, app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first())
        assertFalse(app.repository.getAlarmById(alarmId)!!.isActive)
    }

    @Test
    fun deletingAlarmClearsMatchingPendingWakeUpCheck() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 20,
                daysOfWeek = "Tek Seferlik",
                isActive = true,
                wakeUpCheckEnabled = true
            )
        ).toInt()
        val alarm = app.repository.getAlarmById(alarmId)!!
        val viewModel = AlarmViewModel(app, app.repository, app.scheduler, app.userPreferencesRepository)

        app.userPreferencesRepository.savePendingWakeUpCheck(alarmId)
        viewModel.deleteAlarm(alarm).join()

        assertEquals(-1, app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first())
        assertNull(app.repository.getAlarmById(alarmId))
    }

    @Test
    fun wakeUpTimeoutForInvalidAlarmDoesNotStartEmergencyAlarm() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        app.userPreferencesRepository.savePendingWakeUpCheck(987654)
        val context: Context = ApplicationProvider.getApplicationContext()
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_WAKE_UP_TIMEOUT
            putExtra("ALARM_ID", 987654)
        }

        WakeUpCheckReceiver().onReceive(context, intent)
        repeat(20) {
            kotlinx.coroutines.delay(25)
        }

        assertEquals(-1, app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first())
        assertNull(Shadows.shadowOf(app).nextStartedService)
    }

    @Test
    fun wakeUpTimeoutForInactiveAlarmDoesNotStartEmergencyAlarm() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 30,
                daysOfWeek = "Tek Seferlik",
                isActive = false,
                wakeUpCheckEnabled = true
            )
        ).toInt()
        app.userPreferencesRepository.savePendingWakeUpCheck(alarmId)
        val context: Context = ApplicationProvider.getApplicationContext()
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_WAKE_UP_TIMEOUT
            putExtra("ALARM_ID", alarmId)
        }

        WakeUpCheckReceiver().onReceive(context, intent)
        repeat(20) {
            kotlinx.coroutines.delay(25)
        }

        assertEquals(-1, app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first())
        assertNull(Shadows.shadowOf(app).nextStartedService)
    }

    @Test
    fun wakeUpTimeoutForActiveAlarmStillStartsEmergencyAlarm() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 40,
                daysOfWeek = "Hafta İçi",
                isActive = true,
                wakeUpCheckEnabled = true
            )
        ).toInt()
        app.userPreferencesRepository.savePendingWakeUpCheck(alarmId)
        val context: Context = ApplicationProvider.getApplicationContext()
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_WAKE_UP_TIMEOUT
            putExtra("ALARM_ID", alarmId)
        }

        WakeUpCheckReceiver().onReceive(context, intent)
        repeat(20) {
            kotlinx.coroutines.delay(25)
        }

        assertEquals(alarmId, app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first())
        assertTrue(Shadows.shadowOf(app).nextStartedService != null)
    }

    @Test
    fun unknownWakeUpActionDoesNotScheduleCheckOrPendingState() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 7,
                timeMinute = 0,
                daysOfWeek = "Hafta İçi",
                isActive = true,
                wakeUpCheckEnabled = true
            )
        ).toInt()
        app.userPreferencesRepository.savePendingWakeUpCheck(-1)
        val context: Context = ApplicationProvider.getApplicationContext()
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = "com.efe.alarm.ACTION_UNKNOWN_WAKE_UP"
            putExtra("ALARM_ID", alarmId)
        }

        WakeUpCheckReceiver().onReceive(context, intent)
        repeat(20) {
            kotlinx.coroutines.delay(25)
        }

        assertEquals(-1, app.userPreferencesRepository.pendingWakeUpCheckAlarmIdFlow.first())
        assertNull(Shadows.shadowOf(app).nextStartedService)
    }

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

    @Test
    fun snoozePolicy_blocksSnoozeOnceLimitIsSpent() {
        // Remaining snoozes: the button and the action path both allow exactly this many.
        assertTrue(SnoozePolicy.canSnooze(snoozeUsed = 0, snoozeLimit = 1))
        assertTrue(SnoozePolicy.canSnooze(snoozeUsed = 1, snoozeLimit = 2))
        assertTrue(!SnoozePolicy.canSnooze(snoozeUsed = 2, snoozeLimit = 2))

        // Zero and negative limits never allow a snooze, and negative counters cannot grant one.
        assertTrue(!SnoozePolicy.canSnooze(snoozeUsed = 0, snoozeLimit = 0))
        assertTrue(!SnoozePolicy.canSnooze(snoozeUsed = 0, snoozeLimit = -1))
        assertTrue(!SnoozePolicy.canSnooze(snoozeUsed = -3, snoozeLimit = -1))
    }

    @Suppress("DEPRECATION")
    @Test
    fun scheduleSnoozeAt_withoutIncrementPreservesSnoozeUsedAndSchedulesExactTime() {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val triggerTime = System.currentTimeMillis() + 5 * 60_000L
        val alarm = AlarmEntity(
            id = 7001,
            timeHour = 7,
            timeMinute = 15,
            daysOfWeek = "Hafta İçi",
            isActive = true,
            snoozeLimit = 3,
            snoozeUsed = 2
        )

        val returned = app.scheduler.scheduleSnoozeAt(alarm, triggerTime, incrementSnoozeUsed = false)

        assertEquals(triggerTime, returned)
        assertEquals(2, alarm.snoozeUsed)

        val restored = scheduledAlarms(app).firstOrNull { it.triggerAtTime == triggerTime }
        assertNotNull(restored)
        val restoredIntent = Shadows.shadowOf(restored!!.operation).savedIntent
        assertEquals(7001, restoredIntent.getIntExtra("ALARM_ID", -1))
        assertEquals(2, restoredIntent.getIntExtra("SNOOZE_USED", -1))

        // Control: the default increment path arms the next snooze with snoozeUsed + 1.
        val incrementingAlarm = alarm.copy(id = 7002, snoozeUsed = 4)
        val nextTriggerTime = triggerTime + 1_000L
        app.scheduler.scheduleSnoozeAt(incrementingAlarm, nextTriggerTime)

        val incremented = scheduledAlarms(app).firstOrNull { it.triggerAtTime == nextTriggerTime }
        assertNotNull(incremented)
        val incrementedIntent = Shadows.shadowOf(incremented!!.operation).savedIntent
        assertEquals(7002, incrementedIntent.getIntExtra("ALARM_ID", -1))
        assertEquals(5, incrementedIntent.getIntExtra("SNOOZE_USED", -1))
    }

    @Suppress("DEPRECATION")
    @Test
    fun bootReceiver_onPackageReplacedRestoresPendingSnoozeWithoutDoubleIncrement() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 45,
                daysOfWeek = "Hafta İçi",
                isActive = true,
                snoozeUsed = 1
            )
        ).toInt()
        val snoozeUntil = System.currentTimeMillis() + 2 * 60_000L
        app.userPreferencesRepository.savePendingSnooze(alarmId, snoozeUntil)

        val context: Context = ApplicationProvider.getApplicationContext()
        val intent = Intent(context, BootReceiver::class.java).apply {
            action = Intent.ACTION_MY_PACKAGE_REPLACED
        }
        BootReceiver().onReceive(context, intent)

        val deadline = System.currentTimeMillis() + 8_000L
        var restored = scheduledAlarms(app).firstOrNull { it.triggerAtTime == snoozeUntil }
        while (restored == null && System.currentTimeMillis() < deadline) {
            kotlinx.coroutines.delay(25)
            restored = scheduledAlarms(app).firstOrNull { it.triggerAtTime == snoozeUntil }
        }

        assertNotNull(restored)
        val restoredIntent = Shadows.shadowOf(restored!!.operation).savedIntent
        assertEquals(alarmId, restoredIntent.getIntExtra("ALARM_ID", -1))
        assertEquals(1, restoredIntent.getIntExtra("SNOOZE_USED", -1))
        // Pending snooze state survives the package replacement untouched.
        assertEquals(alarmId, app.userPreferencesRepository.pendingSnoozeAlarmIdFlow.first())
        assertEquals(snoozeUntil, app.userPreferencesRepository.pendingSnoozeUntilMsFlow.first())
        // The persisted alarm must not be incremented a second time on restore.
        assertEquals(1, app.repository.getAlarmById(alarmId)!!.snoozeUsed)
    }

    @Suppress("DEPRECATION")
    @Test
    fun alarmService_clearsPreviousActiveAlarmWhenWakeUpCheckStartArrives() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 55,
                daysOfWeek = "Hafta İçi",
                isActive = true
            )
        ).toInt()
        val context: Context = ApplicationProvider.getApplicationContext()

        val ringingIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
            putExtra("CHALLENGE_TYPE", "MATH")
        }
        val controller = Robolectric.buildService(AlarmService::class.java, ringingIntent).create()
        controller.startCommand(0, 1)

        // The service hydrates the authoritative AlarmEntity from Room on IO.
        val hydrateDeadline = System.currentTimeMillis() + 5_000L
        while (AlarmService.activeAlarmFlow.value == null && System.currentTimeMillis() < hydrateDeadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            kotlinx.coroutines.delay(10)
        }
        assertEquals(alarmId, AlarmService.activeAlarmFlow.value?.id)

        val wakeUpIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
            putExtra("IS_WAKE_UP_CHECK", true)
            putExtra("ALARM_LABEL", "Acil Uyanma Teyidi")
        }
        controller.withIntent(wakeUpIntent).startCommand(0, 2)

        assertNull(AlarmService.activeAlarmFlow.value)

        controller.destroy()
        assertNull(AlarmService.activeAlarmFlow.value)
    }

    @Test
    fun saveAlarm_preservesInactiveStateAndCancelsScheduleWhenEditingExistingAlarm() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 10,
                daysOfWeek = "Hafta İçi",
                isActive = true,
                label = "Düzenleme Testi"
            )
        ).toInt()
        val existing = app.repository.getAlarmById(alarmId)!!
        app.scheduler.schedule(existing)
        assertNotNull(scheduledAlarmFor(app, alarmId))

        val viewModel = AlarmViewModel(app, app.repository, app.scheduler, app.userPreferencesRepository)
        viewModel.saveAlarm(existing.copy(timeMinute = 45, isActive = false)).join()

        val reloaded = app.repository.getAlarmById(alarmId)!!
        assertFalse(reloaded.isActive)
        assertEquals(45, reloaded.timeMinute)
        // An edited alarm that is inactive must not stay armed.
        assertNull(scheduledAlarmFor(app, alarmId))
    }

    @Test
    fun saveAlarm_activatesAndSchedulesBrandNewAlarm() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val viewModel = AlarmViewModel(app, app.repository, app.scheduler, app.userPreferencesRepository)

        viewModel.saveAlarm(
            AlarmEntity(
                id = 0,
                timeHour = 9,
                timeMinute = 41,
                daysOfWeek = "Hafta İçi",
                isActive = false,
                label = "Yeni Alarm Testi"
            )
        ).join()

        val saved = app.repository.allAlarms.first().firstOrNull { it.label == "Yeni Alarm Testi" }
        assertNotNull(saved)
        assertTrue(saved!!.isActive)
        assertNotNull(scheduledAlarmFor(app, saved.id))
    }

    @Test
    fun restoreAlarm_reinsertsDeletedAlarmAndReschedulesWhenActive() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val alarmId = app.repository.insert(
            AlarmEntity(
                timeHour = 7,
                timeMinute = 5,
                daysOfWeek = "Hafta İçi",
                isActive = true,
                label = "Geri Al Testi",
                snoozeUsed = 1
            )
        ).toInt()
        val alarm = app.repository.getAlarmById(alarmId)!!
        val viewModel = AlarmViewModel(app, app.repository, app.scheduler, app.userPreferencesRepository)

        viewModel.deleteAlarm(alarm).join()
        assertNull(app.repository.getAlarmById(alarmId))
        assertNull(scheduledAlarmFor(app, alarmId))

        viewModel.restoreAlarm(alarm).join()

        val restored = app.repository.getAlarmById(alarmId)
        assertNotNull(restored)
        assertTrue(restored!!.isActive)
        assertEquals(0, restored.snoozeUsed)
        assertNotNull(scheduledAlarmFor(app, alarmId))
    }

    @Test
    fun timerManager_completionStateAndDeadlineTrackingAreAccurate() {
        TimerManager.stop()
        assertFalse(TimerManager.isCompleted.value)
        assertEquals(0L, TimerManager.timeRemaining.value)

        val now = 1_000_000L
        val deadline = now + 90_000L
        assertEquals(90_000L, TimerManager.remainingUntil(deadline, now))
        assertEquals(30_000L, TimerManager.remainingUntil(deadline, now + 60_000L))
        assertEquals(0L, TimerManager.remainingUntil(deadline, now + 120_000L))

        TimerManager.start(5 * 60_000L)
        assertTrue(TimerManager.isRunning.value)
        assertEquals(300_000L, TimerManager.timeRemaining.value)
        assertFalse(TimerManager.isCompleted.value)

        TimerManager.markCompleted()
        assertTrue(TimerManager.isCompleted.value)
        assertFalse(TimerManager.isRunning.value)
        assertEquals(0L, TimerManager.timeRemaining.value)
        assertEquals(300_000L, TimerManager.maxTime.value)

        TimerManager.setCompleted(true)
        TimerManager.reset()
        assertFalse(TimerManager.isCompleted.value)
        assertEquals(300_000L, TimerManager.timeRemaining.value)
        assertFalse(TimerManager.isRunning.value)

        TimerManager.setCompleted(true)
        TimerManager.stop()
        assertFalse(TimerManager.isCompleted.value)
        assertEquals(0L, TimerManager.timeRemaining.value)
    }

    @Suppress("DEPRECATION")
    private fun scheduledAlarmFor(
        app: Application,
        alarmId: Int
    ): ShadowAlarmManager.ScheduledAlarm? =
        scheduledAlarms(app).firstOrNull {
            Shadows.shadowOf(it.operation).savedIntent.getIntExtra("ALARM_ID", -1) == alarmId
        }

    @Suppress("DEPRECATION")
    private fun scheduledAlarms(app: Application): List<ShadowAlarmManager.ScheduledAlarm> {
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Shadows.shadowOf(alarmManager).scheduledAlarms
    }
}
