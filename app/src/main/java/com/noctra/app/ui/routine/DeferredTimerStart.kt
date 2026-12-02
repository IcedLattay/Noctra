package com.noctra.app.ui.routine

/**
 * FR-2.3 — an activity's main timer must never start while the user is away.
 *
 * RoutineViewModel.startCurrentActivityTimer asks [deferIfAway] first: while away,
 * the requested duration is kept here instead of stamping step-start and starting
 * the ticker. RoutineViewModel.onAppReturned then [take]s it and starts the timer
 * once the user is back, so step-start is never written after away-since.
 *
 * Pure Kotlin so it is JVM-unit-testable.
 */
class DeferredTimerStart {

    private var pendingSeconds: Int? = null

    /** True when the start must wait because the user is away; [durationSeconds] is kept. */
    fun deferIfAway(isAway: Boolean, durationSeconds: Int): Boolean {
        if (!isAway) return false
        pendingSeconds = durationSeconds
        return true
    }

    /** The deferred duration, or null when no start is waiting. Clears it. */
    fun take(): Int? {
        val pending = pendingSeconds
        pendingSeconds = null
        return pending
    }

    /** Drops any waiting start (new session, reset, expiry, logout). */
    fun clear() {
        pendingSeconds = null
    }
}
