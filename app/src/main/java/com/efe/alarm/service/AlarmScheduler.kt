package com.efe.alarm.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.utils.AlarmUtils

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(alarm: AlarmEntity) {
        if (!alarm.isActive) {
            cancel(alarm)
            return
        }

        val intent = buildAlarmIntent(alarm)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = AlarmUtils.getNextTriggerTime(alarm)
        scheduleExactAlarmClock(triggerTime, pendingIntent)
    }

    fun scheduleSnooze(alarm: AlarmEntity, snoozeMinutes: Int = 5): Long {
        return scheduleSnoozeAt(
            alarm,
            System.currentTimeMillis() + snoozeMinutes * 60_000L,
            incrementSnoozeUsed = true
        )
    }

    fun scheduleSnoozeAt(
        alarm: AlarmEntity,
        triggerTime: Long,
        incrementSnoozeUsed: Boolean = true
    ): Long {
        val scheduledAlarm = if (incrementSnoozeUsed) {
            alarm.copy(snoozeUsed = alarm.snoozeUsed + 1)
        } else {
            alarm
        }
        val intent = buildAlarmIntent(scheduledAlarm)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            SNOOZE_REQUEST_OFFSET + alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactAlarmClock(triggerTime, pendingIntent)
        return triggerTime
    }

    fun cancelSnooze(alarmId: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            SNOOZE_REQUEST_OFFSET + alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleWakeUpCheck(alarmId: Int, delayMs: Long = 3 * 60_000L): Long {
        val triggerTime = System.currentTimeMillis() + delayMs
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_TRIGGER_CHECK
            putExtra("ALARM_ID", alarmId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            WAKEUP_CHECK_REQUEST_OFFSET + alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
        return triggerTime
    }

    fun cancelWakeUpCheck(alarmId: Int) {
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_TRIGGER_CHECK
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            WAKEUP_CHECK_REQUEST_OFFSET + alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        cancelWakeUpTimeout(alarmId)
    }

    fun scheduleWakeUpTimeout(alarmId: Int, delayMs: Long = 35_000L) {
        val triggerTime = System.currentTimeMillis() + delayMs
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_WAKE_UP_TIMEOUT
            putExtra("ALARM_ID", alarmId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            WAKEUP_TIMEOUT_REQUEST_OFFSET + alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    fun cancelWakeUpTimeout(alarmId: Int) {
        val intent = Intent(context, WakeUpCheckReceiver::class.java).apply {
            action = WakeUpCheckReceiver.ACTION_WAKE_UP_TIMEOUT
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            WAKEUP_TIMEOUT_REQUEST_OFFSET + alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancel(alarm: AlarmEntity) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        cancelSnooze(alarm.id)
        cancelWakeUpCheck(alarm.id)
    }

    private fun buildAlarmIntent(alarm: AlarmEntity): Intent {
        return Intent(context, AlarmReceiver::class.java).apply {
            putExtra("ALARM_ID", alarm.id)
            putExtra("CHALLENGE_TYPE", alarm.challengeType)
            putExtra("MISSION_SUB_MODE", alarm.missionSubMode)
            putExtra("DIFFICULTY", alarm.difficulty)
            putExtra("ROUNDS", alarm.rounds)
            putExtra("CUSTOM_PHRASE", alarm.customPhrase)
            putExtra("ALARM_LABEL", alarm.label)
            putExtra("SOUND_NAME", alarm.soundName)
            putExtra("SOUND_URI", alarm.soundUri)
            putExtra("VIBRATION_ENABLED", alarm.vibrationEnabled)
            putExtra("PROGRESSIVE_VOLUME", alarm.progressiveVolume)
            putExtra("VOLUME_LOCK_ENABLED", alarm.volumeLockEnabled)
            putExtra("WALLPAPER_THEME", alarm.wallpaperTheme)
            putExtra("WALLPAPER_URI", alarm.wallpaperUri)
            putExtra("SNOOZE_LIMIT", alarm.snoozeLimit)
            putExtra("SNOOZE_USED", alarm.snoozeUsed)
            putExtra("WAKE_UP_CHECK_ENABLED", alarm.wakeUpCheckEnabled)
            putExtra("MATH_OPERATIONS", alarm.mathOperations)
            putExtra("MATH_DIFFICULTY", alarm.mathDifficulty)
        }
    }

    private fun scheduleExactAlarmClock(triggerTime: Long, pendingIntent: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            // Safe fallback if exact permission not yet granted
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            return
        }
        val showIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, com.efe.alarm.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showIntent)
        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
    }

    companion object {
        private const val SNOOZE_REQUEST_OFFSET = 100_000
        private const val WAKEUP_CHECK_REQUEST_OFFSET = 200_000
        private const val WAKEUP_TIMEOUT_REQUEST_OFFSET = 300_000
    }
}
