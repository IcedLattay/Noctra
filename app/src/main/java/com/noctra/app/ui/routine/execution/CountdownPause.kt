package com.noctra.app.ui.routine.execution

/**
 * FR-2.3 — pause rule for the countdowns a screen runs itself: the 15-second
 * pre-countdown in each activity screen and the 5-second transition countdown.
 *
 * Same rule as the activity timer: leaving Noctra (Home / another app, i.e.
 * RoutineViewModel.isAway) pauses the countdown, and a screen lock does not.
 * Without this, a countdown left running in the background would finish while
 * the user is away and start the activity (audio, step-start, timer) behind them.
 *
 * Holds only the countdown's remaining time; the screen owns the actual timer.
 * Pure Kotlin so it is JVM-unit-testable.
 */
class CountdownPause {

    private var remainingMs = 0L
    private var running = false
    private var paused = false

    /** The countdown (re)started with [totalMs] left. */
    fun onStarted(totalMs: Long) {
        remainingMs = totalMs.coerceAtLeast(0L)
        running = true
        paused = false
    }

    /** Records the latest remaining time; call on every tick. */
    fun onTick(msLeft: Long) {
        if (running) remainingMs = msLeft.coerceAtLeast(0L)
    }

    /** The countdown reached zero. */
    fun onFinished() {
        running = false
        paused = false
        remainingMs = 0L
    }

    /**
     * Screen onStop. Returns true when the running countdown must be cancelled now
     * because the user left Noctra. A screen lock ([isAway] false) keeps it running.
     */
    fun shouldPauseOnStop(isAway: Boolean): Boolean {
        if (!running || !isAway) return false
        running = false
        paused = true
        return true
    }

    /**
     * Screen onResume. Returns the time to restart the countdown from, or null when
     * nothing was paused. A session that ended while the user was away
     * ([sessionLive] false) is not restarted.
     */
    fun takeResume(sessionLive: Boolean): Long? {
        if (!paused) return null
        paused = false
        return if (sessionLive) remainingMs else null
    }
}
