package com.noctra.app.ui.routine

import com.noctra.app.data.utils.RoutinePersistenceHelper

/**
 * FR-2.3 — session, away and activity time derived from persisted clock instants.
 *
 * Holds NO timing state of its own: every value is computed from the four
 * RoutinePersistenceHelper timing fields and [now], so a fresh instance after
 * process death yields exactly what the surviving instance would have.
 *
 *  - In-session elapsed = stored elapsed + (now − anchor) while not away.
 *    Pauses while away (DC-06). A screen lock is NOT away (Leader Decision 1),
 *    so it keeps counting through a lock — the anchor is what lets that survive
 *    a kill during the lock.
 *  - Away elapsed = now − away-since, 0 when not away. Resets on return.
 *  - Activity elapsed = now − step-start. On return the step-start is shifted
 *    forward by the time away, so the activity resumes where it paused
 *    (Leader Decision 2).
 *
 * The session is expired when EITHER in-session or away reaches 60 minutes.
 *
 * FR-2.2 Warm Shower exception (Leader Decision 3): leaving Noctra while the Warm
 * Shower timer runs does NOT count as away until that timer ends. This is stored as
 * an away-since in the FUTURE (the instant the shower timer ends): until then away
 * elapsed is 0 and the in-session and activity clocks keep running; from then on the
 * normal rules apply. No extra persisted field — a relaunch derives the same values.
 * Hence the in-session and activity clocks count up to min(now, away-since).
 */
class SessionClock(private val now: () -> Long = System::currentTimeMillis) {

    companion object {
        const val LIMIT_MS = 60L * 60 * 1000
    }

    private val p = RoutinePersistenceHelper

    // ─── Reads ────────────────────────────────────────────────────────────

    /** An away-since is recorded (it may still be in the future — Warm Shower exception). */
    fun isAway(): Boolean = p.getAwaySince() != 0L

    /** The away clock is actually running now (away-since recorded and reached). */
    fun isAwayNow(): Boolean {
        val awaySince = p.getAwaySince()
        return awaySince != 0L && now() >= awaySince
    }

    /** Where the in-session and activity clocks stop: away-since if reached, else now. */
    private fun countingEnd(): Long {
        val t = now()
        val awaySince = p.getAwaySince()
        return if (awaySince != 0L) minOf(t, awaySince) else t
    }

    fun inSessionElapsed(): Long {
        val stored = p.getInSessionElapsedMillis()
        val anchor = p.getInSessionAnchor()
        if (anchor == 0L) return stored
        return stored + (countingEnd() - anchor).coerceAtLeast(0L)
    }

    fun awayElapsed(): Long {
        val awaySince = p.getAwaySince()
        return if (awaySince == 0L) 0L else (now() - awaySince).coerceAtLeast(0L)
    }

    fun isExpired(): Boolean = inSessionElapsed() >= LIMIT_MS || awayElapsed() >= LIMIT_MS

    fun sessionRemainingSeconds(): Int =
        ((LIMIT_MS - inSessionElapsed()).coerceAtLeast(0L) / 1000L).toInt()

    /** Remaining seconds of an activity of [durationSeconds] measured from step-start. */
    fun activityRemainingSeconds(durationSeconds: Int): Int {
        val stepStart = p.getStepStart()
        if (stepStart == 0L) return durationSeconds
        val elapsedSec = ((now() - stepStart).coerceAtLeast(0L) / 1000L)
        return (durationSeconds - elapsedSec).coerceAtLeast(0L).toInt()
    }

    /**
     * How far the current activity had got when the user stopped being in the session.
     * Away → frozen at away-since (activity paused). Not away (e.g. killed while the
     * screen was locked) → up to now, since the activity kept running through the lock.
     */
    fun activityElapsedAtLeave(): Long {
        val stepStart = p.getStepStart()
        if (stepStart == 0L) return 0L
        return (countingEnd() - stepStart).coerceAtLeast(0L)
    }

    // ─── Writes ───────────────────────────────────────────────────────────

    /** Fresh session: zero elapsed, counting from now, not away, step 0 starts now. */
    fun start() {
        val t = now()
        p.setInSessionElapsedMillis(0L)
        p.setInSessionAnchor(t)
        p.clearAwaySince()
        p.setStepStart(t)
    }

    /** User left Noctra (Home / another app): freeze in-session, start the away clock. */
    fun onLeft() {
        if (isAway()) return
        fold()
        p.setAwaySince(now())
    }

    /**
     * FR-2.2 Warm Shower exception: user left Noctra while an exempt activity's timer
     * runs. Not away until [awayStartsAt] (the instant that timer ends); in-session and
     * activity time keep counting until then, after which the away clock runs.
     */
    fun onLeftDuringExemptActivity(awayStartsAt: Long) {
        if (isAway()) return
        fold()
        p.setAwaySince(maxOf(awayStartsAt, now()))
    }

    /**
     * Screen locked inside the session: NOT away. Checkpoints the elapsed and moves
     * the anchor — a no-op for the derived value, keeps stored state fresh.
     */
    fun onLocked() {
        if (isAway()) return
        fold()
    }

    /** User came back within the limit: away resets, in-session and activity resume. */
    fun onReturned() {
        val awaySince = p.getAwaySince()
        if (awaySince == 0L) return
        val t = now()
        // Bank in-session time up to away-since (non-zero only for the Warm Shower
        // exception, where time before away-since was still in-session).
        p.setInSessionElapsedMillis(inSessionElapsed())
        val stepStart = p.getStepStart()
        if (stepStart != 0L) p.setStepStart(stepStart + (t - awaySince).coerceAtLeast(0L))
        p.setInSessionAnchor(t)
        p.clearAwaySince()
    }

    /** Step advance: checkpoint elapsed and stamp the new step's start (FR-2.1 AC). */
    fun onStepAdvanced() {
        fold()
        p.setStepStart(now())
    }

    /**
     * The activity's main timer actually started (after transition + pre-countdown).
     * Re-stamps step-start so activity elapsed is measured from here, minus any
     * [carriedMs] already used before a cold start.
     */
    fun onActivityTimerStarted(carriedMs: Long = 0L) {
        p.setStepStart(now() - carriedMs.coerceAtLeast(0L))
    }

    /**
     * Resume after a cold start (resume dialog accepted). Ends the away period,
     * restarts the in-session clock from the stored elapsed, and writes step-start
     * (FR-2.1 AC). Returns the activity time already used, to be carried into the
     * next [onActivityTimerStarted] — 0 when restarting at another step.
     * Call [isExpired] BEFORE this: it clears away-since.
     */
    fun resumeAt(exactStep: Boolean): Long {
        val carried = if (exactStep) activityElapsedAtLeave() else 0L
        val t = now()
        p.setInSessionElapsedMillis(inSessionElapsed())
        p.setInSessionAnchor(t)
        p.clearAwaySince()
        p.setStepStart(t - carried)
        return carried
    }

    /**
     * Cold start with a cached session but no away-since (process killed while the
     * screen was locked, or crashed in foreground). The user is not in the session
     * until they accept the resume dialog, so from here the time counts as away.
     */
    fun onColdStartPendingDialog() {
        if (isAway()) return
        fold()
        p.setAwaySince(now())
    }

    private fun fold() {
        p.setInSessionElapsedMillis(inSessionElapsed())
        p.setInSessionAnchor(now())
    }
}
