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
 */
class SessionClock(private val now: () -> Long = System::currentTimeMillis) {

    companion object {
        const val LIMIT_MS = 60L * 60 * 1000
    }

    private val p = RoutinePersistenceHelper

    // ─── Reads ────────────────────────────────────────────────────────────

    fun isAway(): Boolean = p.getAwaySince() != 0L

    fun inSessionElapsed(): Long {
        val stored = p.getInSessionElapsedMillis()
        val anchor = p.getInSessionAnchor()
        if (isAway() || anchor == 0L) return stored
        return stored + (now() - anchor).coerceAtLeast(0L)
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
        val awaySince = p.getAwaySince()
        val end = if (awaySince != 0L) awaySince else now()
        return (end - stepStart).coerceAtLeast(0L)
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
        p.setInSessionElapsedMillis(inSessionElapsed())
        p.setAwaySince(now())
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
        p.setInSessionElapsedMillis(inSessionElapsed())
        p.setAwaySince(now())
    }

    private fun fold() {
        p.setInSessionElapsedMillis(inSessionElapsed())
        p.setInSessionAnchor(now())
    }
}
