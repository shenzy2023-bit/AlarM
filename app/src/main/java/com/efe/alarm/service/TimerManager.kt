package com.efe.alarm.service

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object TimerManager {
    private val _timeRemaining = MutableStateFlow(0L)
    val timeRemaining: StateFlow<Long> = _timeRemaining

    private val _maxTime = MutableStateFlow(1L)
    val maxTime: StateFlow<Long> = _maxTime

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning

    /**
     * True once a running timer has reached zero. Kept separate from [timeRemaining] so the UI can
     * show an explicit "Süre Doldu!" completion state instead of silently falling back to setup.
     */
    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted

    /**
     * Remaining time derived from an absolute [SystemClock.elapsedRealtime] deadline.
     * Computing from the deadline (instead of decrementing a counter) keeps timers drift-free.
     */
    fun remainingUntil(
        deadlineElapsedMs: Long,
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): Long = (deadlineElapsedMs - nowElapsedMs).coerceAtLeast(0L)

    fun updateTime(remaining: Long) {
        _timeRemaining.value = remaining
    }

    fun setMaxTime(max: Long) {
        _maxTime.value = max
    }

    fun setRunning(running: Boolean) {
        _isRunning.value = running
    }

    fun setCompleted(completed: Boolean) {
        _isCompleted.value = completed
    }

    /** Arms a fresh countdown; always clears a previous completion state. */
    fun start(durationMs: Long) {
        _maxTime.value = durationMs
        _timeRemaining.value = durationMs
        _isRunning.value = true
        _isCompleted.value = false
    }

    /** Returns a paused/completed timer to its configured duration. */
    fun reset() {
        _isRunning.value = false
        _timeRemaining.value = _maxTime.value
        _isCompleted.value = false
    }

    /** Cancels the timer entirely (user tapped close/stop). */
    fun stop() {
        _isRunning.value = false
        _timeRemaining.value = 0L
        _isCompleted.value = false
    }

    /** Marks the timer as elapsed and exposes the completion state to the UI. */
    fun markCompleted() {
        _isRunning.value = false
        _timeRemaining.value = 0L
        _isCompleted.value = true
    }
}
