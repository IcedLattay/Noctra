package com.noctra.app.data.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * RoutinePersistenceHelper
 *
 * Lightweight local cache (SharedPreferences) for routine resume state.
 * This is separate from RoutineSession in Supabase — that's the source of
 * truth for completed/abandoned sessions, while this is purely local,
 * fast-access state used to answer "was the user mid-routine, and where,
 * the last time the app was open?" without a network round-trip.
 *
 * Values are cleared via clear() once a session is completed, abandoned
 * (Safety Net expiry), or cleaned up by the Morning After check.
 *
 * Usage: call RoutinePersistenceHelper.init(context) once, e.g. in
 * NoctraApplication.onCreate(), before any get/set calls.
 */
object RoutinePersistenceHelper {

    private const val PREFS_NAME = "routine_persistence_prefs"

    private const val KEY_ACTIVE_SESSION_ID = "active_session_id"
    private const val KEY_CURRENT_STEP_INDEX = "current_step_index"
    private const val KEY_LAST_ACTIVITY_TIMESTAMP = "last_activity_timestamp"
    private const val KEY_TOTAL_STEPS = "total_steps"

    // FR-2.1 — session timing state (so a kill/relaunch doesn't lose the clock)
    private const val KEY_IN_SESSION_ELAPSED_MS = "in_session_elapsed_ms"
    private const val KEY_AWAY_SINCE = "away_since"
    private const val KEY_STEP_START = "step_start"

    // FR-2.3 — fourth timing field. Without it the in-session clock (which keeps
    // counting through a screen lock) would depend on in-memory state if the
    // process were killed while locked — FR-2.1 AC: no outcome-deciding field
    // may exist only in memory.
    private const val KEY_IN_SESSION_ANCHOR = "in_session_anchor"

    // FR-1.4 — ninth field: the session was started with Quick Routine, so a
    // resume (after a kill, a 5–60 minute return, or the Resume button) runs the
    // shortest options again instead of the saved durations.
    private const val KEY_QUICK_MODE = "quick_mode"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ─── Active Session ID ────────────────────────────────────────────────

    fun setActiveSessionId(sessionId: String?) {
        prefs.edit().putString(KEY_ACTIVE_SESSION_ID, sessionId).apply()
    }

    fun getActiveSessionId(): String? {
        return prefs.getString(KEY_ACTIVE_SESSION_ID, null)
    }

    // ─── Current Step Index ───────────────────────────────────────────────

    fun setCurrentStepIndex(index: Int) {
        prefs.edit().putInt(KEY_CURRENT_STEP_INDEX, index).apply()
    }

    fun getCurrentStepIndex(): Int {
        return prefs.getInt(KEY_CURRENT_STEP_INDEX, 0)
    }

    // ─── Total Steps (FR-1.1: routine length is 1..3, not fixed at 3) ─────

    fun setTotalSteps(totalSteps: Int) {
        prefs.edit().putInt(KEY_TOTAL_STEPS, totalSteps).apply()
    }

    /** 0 = not recorded (e.g. cache written before this field existed). */
    fun getTotalSteps(): Int {
        return prefs.getInt(KEY_TOTAL_STEPS, 0)
    }

    // ─── Last Activity Timestamp ──────────────────────────────────────────

    fun setLastActivityTimestamp(timestampMillis: Long) {
        prefs.edit().putLong(KEY_LAST_ACTIVITY_TIMESTAMP, timestampMillis).apply()
    }

    fun getLastActivityTimestamp(): Long {
        // 0L default means "no timestamp recorded" — callers should treat
        // this as "no resumable session" rather than a real elapsed-time gap.
        return prefs.getLong(KEY_LAST_ACTIVITY_TIMESTAMP, 0L)
    }

    // ─── In-session Elapsed (FR-2.1a) ─────────────────────────────────────

    /** Accumulated time the user has actively spent in the session (excludes time away). */
    fun setInSessionElapsedMillis(elapsedMillis: Long) {
        prefs.edit().putLong(KEY_IN_SESSION_ELAPSED_MS, elapsedMillis).apply()
    }

    fun getInSessionElapsedMillis(): Long {
        return prefs.getLong(KEY_IN_SESSION_ELAPSED_MS, 0L)
    }

    // ─── Away-since (FR-2.1b) ─────────────────────────────────────────────

    /** Wall-clock instant the user left Noctra. 0L means "not away". */
    fun setAwaySince(timestampMillis: Long) {
        prefs.edit().putLong(KEY_AWAY_SINCE, timestampMillis).apply()
    }

    fun getAwaySince(): Long {
        return prefs.getLong(KEY_AWAY_SINCE, 0L)
    }

    fun clearAwaySince() {
        prefs.edit().remove(KEY_AWAY_SINCE).apply()
    }

    // ─── Current Step Start (FR-2.1c) ─────────────────────────────────────

    /** Wall-clock instant the current step began (written on advance and resume). 0L = unset. */
    fun setStepStart(timestampMillis: Long) {
        prefs.edit().putLong(KEY_STEP_START, timestampMillis).apply()
    }

    fun getStepStart(): Long {
        return prefs.getLong(KEY_STEP_START, 0L)
    }

    // ─── In-session Anchor (FR-2.3) ───────────────────────────────────────

    /**
     * Wall-clock instant the in-session clock last started counting. Together with
     * in-session elapsed it gives the elapsed at any moment while not away — including
     * after the process is killed during a screen lock. 0L = unset.
     */
    fun setInSessionAnchor(timestampMillis: Long) {
        prefs.edit().putLong(KEY_IN_SESSION_ANCHOR, timestampMillis).apply()
    }

    fun getInSessionAnchor(): Long {
        return prefs.getLong(KEY_IN_SESSION_ANCHOR, 0L)
    }

    // ─── Quick Routine (FR-1.4) ───────────────────────────────────────────

    /** True when the cached session is a Quick Routine. Written by startSession. */
    fun setQuickMode(quick: Boolean) {
        prefs.edit().putBoolean(KEY_QUICK_MODE, quick).apply()
    }

    /** False when not recorded (a normal session, or a cache from before Quick existed). */
    fun isQuickMode(): Boolean {
        return prefs.getBoolean(KEY_QUICK_MODE, false)
    }

    // ─── Convenience ──────────────────────────────────────────────────────

    /**
     * True if there's a resumable session tracked locally — a routine was
     * started and not yet cleared.
     *
     * FIXED (bug found via on-device testing): this used to check
     * getActiveSessionId() != null. That broke whenever the original
     * Supabase insert in startSession() failed (network issue, or the
     * session_status deserialization crash) — activeSessionId stays null,
     * gets written to the cache as null, and hasActiveSession() would then
     * report false even though the user WAS mid-routine locally. Now checks
     * the timestamp instead, since that's always set when a session starts
     * locally, regardless of whether the remote insert succeeded — matching
     * Flag 1's intent (resumability shouldn't depend on a remote ID).
     */
    fun hasActiveSession(): Boolean {
        return getLastActivityTimestamp() != 0L
    }

    /**
     * Clears all cached resume state. Call this once a session is
     * completed, marked abandoned, or cleaned up by the Morning After check.
     */
    fun clear() {
        prefs.edit()
            .remove(KEY_ACTIVE_SESSION_ID)
            .remove(KEY_CURRENT_STEP_INDEX)
            .remove(KEY_LAST_ACTIVITY_TIMESTAMP)
            .remove(KEY_TOTAL_STEPS)
            .remove(KEY_IN_SESSION_ELAPSED_MS)
            .remove(KEY_AWAY_SINCE)
            .remove(KEY_STEP_START)
            .remove(KEY_IN_SESSION_ANCHOR)
            .remove(KEY_QUICK_MODE)
            .apply()
    }
}