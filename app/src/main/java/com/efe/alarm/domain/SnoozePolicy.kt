package com.efe.alarm.domain

/**
 * The single source of truth for the "snooze is a privilege" rule.
 *
 * The ringing screen hides the snooze button once the limit is spent, but the limit must also be
 * enforced by the caller (see `AlarmViewModel.snoozeRingingAlarm`). Keeping the predicate here
 * means the UI and the action path can never disagree.
 */
object SnoozePolicy {

    /** True when [snoozeUsed] is still below [snoozeLimit] and another snooze may be armed. */
    fun canSnooze(snoozeUsed: Int, snoozeLimit: Int): Boolean =
        snoozeLimit.coerceAtLeast(0) > snoozeUsed.coerceAtLeast(0)
}
