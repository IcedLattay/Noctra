package com.noctra.app.utils

import android.content.Context
import com.noctra.app.NoctraApplication
import com.noctra.app.data.model.SleepRecord
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Debug-only fault injection for the sleep sync pipeline (FR-3.1 testing).
 *
 * Flags persist in SharedPreferences so they survive a force-stop / process
 * restart, letting you test Failed / HC-unavailable / Synced on the companion
 * recap without the toggle resetting to off.
 *
 * When [forceFailure] is true, [com.noctra.app.data.repository.SleepSyncManager]
 * short-circuits to a non-fatal `SyncResult.Failed` so the Failed / Retry UI
 * (mockups 5/6) can be reached on demand without a real I/O fault.
 *
 * When [forceSynced] is true, [syncSessionDate] short-circuits to a synthetic
 * `SyncResult.Synced` so mockups 1/2 can be reached without real Health Connect
 * data.
 *
 * In every normal build and run all flags stay false, so real sync behaviour
 * — including every genuine failure path — is completely unchanged. Toggled
 * only from the debug panel, which is itself gated behind BuildConfig.DEBUG.
 */
object DebugSyncFault {
    private const val PREFS_NAME = "noctra_debug_sync_fault"
    private const val KEY_FORCE_FAILURE = "force_failure"
    private const val KEY_FORCE_HC_UNAVAILABLE = "force_hc_unavailable"
    private const val KEY_FORCE_SYNCED = "force_synced"

    private fun prefs(): android.content.SharedPreferences =
        NoctraApplication.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var forceFailure: Boolean
        get() = prefs().getBoolean(KEY_FORCE_FAILURE, false)
        set(value) = prefs().edit().putBoolean(KEY_FORCE_FAILURE, value).apply()

    var forceHealthConnectUnavailable: Boolean
        get() = prefs().getBoolean(KEY_FORCE_HC_UNAVAILABLE, false)
        set(value) = prefs().edit().putBoolean(KEY_FORCE_HC_UNAVAILABLE, value).apply()

    var forceSynced: Boolean
        get() = prefs().getBoolean(KEY_FORCE_SYNCED, false)
        set(value) = prefs().edit().putBoolean(KEY_FORCE_SYNCED, value).apply()

    /**
     * Builds a synthetic SleepRecord for the force-synced debug path.
     * Composite score 82 ("Good"), 8 hours duration, 65 bpm HR — realistic
     * enough to exercise the Synced UI on both Progress and the recap.
     *
     * If [existingId] is provided (a row already exists for this user+date),
     * it is reused so the upsert doesn't violate the unique constraint.
     */
    fun syncedRecord(
        userId: String,
        sessionDate: LocalDate,
        existingId: String? = null
    ): SleepRecord {
        val wake = Instant.now()
        val onset = wake.minusSeconds(8L * 60 * 60)
        return SleepRecord(
            id = existingId ?: UUID.randomUUID().toString(),
            userId = userId,
            sessionDate = sessionDate.toString(),
            sleepOnsetTime = onset.toString(),
            wakeTime = wake.toString(),
            sleepDurationMinutes = 480,
            avgHeartRateBpm = 65.0,
            movementEventCount = 15,
            compositeScore = 82,
            durationScore = 90,
            heartRateScore = 80,
            movementScore = 85,
            xpAccrued = 100,
        )
    }
}
