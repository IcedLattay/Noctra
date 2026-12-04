package com.noctra.app.utils

import android.content.Context
import com.noctra.app.NoctraApplication

/**
 * Debug-only fault injection for the sleep sync pipeline (FR-3.1 testing).
 *
 * Flags persist in SharedPreferences so they survive a force-stop / process
 * restart, letting you test Failed / HC-unavailable on the companion recap
 * without the toggle resetting to off.
 *
 * When [forceFailure] is true, [com.noctra.app.data.repository.SleepSyncManager]
 * short-circuits to a non-fatal `SyncResult.Failed` so the Failed / Retry UI
 * (mockups 5/6) can be reached on demand without a real I/O fault.
 *
 * In every normal build and run both flags stay false, so real sync behaviour
 * — including every genuine failure path — is completely unchanged. Toggled
 * only from the debug panel, which is itself gated behind BuildConfig.DEBUG.
 */
object DebugSyncFault {
    private const val PREFS_NAME = "noctra_debug_sync_fault"
    private const val KEY_FORCE_FAILURE = "force_failure"
    private const val KEY_FORCE_HC_UNAVAILABLE = "force_hc_unavailable"

    private fun prefs(): android.content.SharedPreferences =
        NoctraApplication.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var forceFailure: Boolean
        get() = prefs().getBoolean(KEY_FORCE_FAILURE, false)
        set(value) = prefs().edit().putBoolean(KEY_FORCE_FAILURE, value).apply()

    /**
     * When true, [SleepSyncManager.isHealthConnectAvailable] reports Health
     * Connect as unavailable, so mockup 8 ("isn't installed" + Install) can be
     * reached without uninstalling HC from the emulator.
     */
    var forceHealthConnectUnavailable: Boolean
        get() = prefs().getBoolean(KEY_FORCE_HC_UNAVAILABLE, false)
        set(value) = prefs().edit().putBoolean(KEY_FORCE_HC_UNAVAILABLE, value).apply()
}
