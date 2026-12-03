package com.noctra.app.utils

/**
 * Debug-only fault injection for the sleep sync pipeline (FR-3.1 testing).
 *
 * When [forceFailure] is true, [com.noctra.app.data.repository.SleepSyncManager]
 * short-circuits to a non-fatal `SyncResult.Failed` so the Failed / Retry UI
 * (mockups 5/6) can be reached on demand without a real I/O fault.
 *
 * In every normal build and run the flag stays false, so real sync behaviour
 * — including every genuine failure path — is completely unchanged. Toggled
 * only from the debug panel, which is itself gated behind BuildConfig.DEBUG.
 */
object DebugSyncFault {
    @Volatile
    var forceFailure: Boolean = false
}