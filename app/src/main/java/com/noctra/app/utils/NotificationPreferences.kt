package com.noctra.app.utils

import android.content.Context

object NotificationPreferences {
    private const val PREFS_NAME = "noctra_notification_prefs"
    private const val KEY_WIND_DOWN = "wind_down_reminders_enabled"
    private const val KEY_MORNING_SCORE = "morning_sleep_score_enabled"
    private const val KEY_CACHED_BEDTIME = "cached_target_bedtime"
    private const val KEY_CACHED_DURATION = "cached_routine_duration"
    private const val KEY_LAST_WIND_DOWN_FIRE = "last_wind_down_fire_app_day"
    private const val KEY_LAST_MORNING_FIRE = "last_morning_fire_app_day"
    private const val KEY_LAST_MORNING_SYNC_RESULT = "last_morning_sync_result"
    private const val KEY_LAST_MORNING_SYNC_DATE = "last_morning_sync_date"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isWindDownEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_WIND_DOWN, true)  // default ON

    fun setWindDownEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_WIND_DOWN, enabled).apply()
    }

    fun isMorningScoreEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MORNING_SCORE, true)  // default ON

    fun setMorningScoreEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_MORNING_SCORE, enabled).apply()
    }

    // ─── Local Caching for Alarm Scheduling ──────────────────────────────────

    fun getCachedBedtime(context: Context): String? =
        prefs(context).getString(KEY_CACHED_BEDTIME, null)

    fun getCachedDuration(context: Context): Int =
        prefs(context).getInt(KEY_CACHED_DURATION, 0)

    /**
     * Updates the local "sticky note" with the latest settings.
     * Pass null for values that haven't changed.
     */
    fun updateCachedSettings(context: Context, bedtime: String? = null, durationMinutes: Int? = null) {
        val editor = prefs(context).edit()
        bedtime?.let { editor.putString(KEY_CACHED_BEDTIME, it) }
        durationMinutes?.let { editor.putInt(KEY_CACHED_DURATION, it) }
        editor.apply()
    }

    // ─── Wind-down fire guard ───────────────────────────────────────────────
    // App-day runs 2 AM → 2 AM: a 1:30 AM pop belongs to yesterday's cycle,
    // which already popped — never a fresh day.

    fun appDayFor(now: java.time.LocalDateTime = java.time.LocalDateTime.now()): String {
        val date = if (now.hour < 2) now.toLocalDate().minusDays(1) else now.toLocalDate()
        return date.toString()
    }

    fun setLastWindDownFireDay(context: Context, appDay: String) {
        prefs(context).edit().putString(KEY_LAST_WIND_DOWN_FIRE, appDay).apply()
    }

    fun getLastWindDownFireDay(context: Context): String? =
        prefs(context).getString(KEY_LAST_WIND_DOWN_FIRE, null)

    // ─── Morning notification fire guard ────────────────────────────────────
    // One morning notification per app-day: once it has fired (or been
    // dismissed), it does not re-fire until the next app-day.
    fun setLastMorningFireDay(context: Context, appDay: String) {
        prefs(context).edit().putString(KEY_LAST_MORNING_FIRE, appDay).apply()
    }

    fun getLastMorningFireDay(context: Context): String? =
        prefs(context).getString(KEY_LAST_MORNING_FIRE, null)

    // ─── Morning sync result persistence (FR-3.5) ───────────────────────────
    // MorningSyncWorker writes the SyncResult + date here after sync completes.
    // MorningNotificationReceiver reads it to guarantee ordering: the receiver
    // only posts if sync already ran today AND the result was NoData.
    fun setLastMorningSyncResult(
        context: Context,
        result: String,
        syncDate: String
    ) {
        prefs(context).edit().apply {
            putString(KEY_LAST_MORNING_SYNC_RESULT, result)
            putString(KEY_LAST_MORNING_SYNC_DATE, syncDate)
        }.apply()
    }

    fun getLastMorningSyncResult(context: Context): String? =
        prefs(context).getString(KEY_LAST_MORNING_SYNC_RESULT, null)

    fun getLastMorningSyncDate(context: Context): String? =
        prefs(context).getString(KEY_LAST_MORNING_SYNC_DATE, null)

    /** Clears the persisted sync result, sync date, and one-per-day fire guard (debug only). */
    fun resetNotificationGuard(context: Context) {
        prefs(context).edit().apply {
            remove(KEY_LAST_MORNING_FIRE)
            remove(KEY_LAST_MORNING_SYNC_RESULT)
            remove(KEY_LAST_MORNING_SYNC_DATE)
        }.apply()

        // Also clear companion morning recap shown state from "noctra_prefs"
        val companionPrefs = context.getSharedPreferences("noctra_prefs", Context.MODE_PRIVATE)
        val editor = companionPrefs.edit()
        editor.remove("last_shown_sleep_date")
        for (key in companionPrefs.all.keys) {
            if (key.startsWith("recap_state_")) {
                editor.remove(key)
            }
        }
        editor.apply()
    }
}