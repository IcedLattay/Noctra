package com.noctra.app.ui.debug

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.utils.DebugSyncFault
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import com.noctra.app.workers.MorningNotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Debug-only trigger for the FR-3.5 morning notification.
 *
 * Runs a real [SleepSyncManager.syncSessionDate] (so it respects [DebugSyncFault.forceSynced]),
 * persists the outcome + today's date exactly like [com.noctra.app.workers.MorningSyncWorker]
 * does after sync, then calls [com.noctra.app.workers.MorningNotificationScheduler.handleSyncResult]
 * — the single shared entry point for every sync outcome.
 *
 * All logging uses tag "MorningNotif" so it can be filtered with:
 *   adb logcat | Select-String -Pattern "MorningNotif"
 *
 * Owned by the debug panel — not production code.
 */
object DebugMorningNotificationTrigger {

    fun trigger(context: Context, scope: CoroutineScope, toast: (String) -> Unit) {
        scope.launch {
            Log.d("MorningNotif", "Debug trigger: starting real syncSessionDate")

            val userId = UserSession.getUserId(context) ?: run {
                Log.d("MorningNotif", "Debug trigger: no userId, exiting early")
                toast("No user logged in")
                return@launch
            }
            Log.d("MorningNotif", "Debug trigger: userId=$userId")

            val sessionDate = LocalDate.now().minusDays(1)
            Log.d("MorningNotif", "Debug trigger: calling syncSessionDate for $sessionDate")

            val result = SleepSyncManager().syncSessionDate(userId, sessionDate)
            Log.d("MorningNotif", "Debug trigger: syncSessionDate returned $result")

            // Persist result + today (same as MorningSyncWorker does after sync)
            val today = LocalDateTime.now().toLocalDate().toString()
            val resultLabel = when (result) {
                is SleepSyncManager.SyncResult.Synced -> "Synced"
                SleepSyncManager.SyncResult.NoData -> "NoData"
                SleepSyncManager.SyncResult.PermissionDenied -> "PermissionDenied"
                SleepSyncManager.SyncResult.HealthConnectUnavailable -> "HealthConnectUnavailable"
                is SleepSyncManager.SyncResult.Failed -> "Failed"
            }
            Log.d("MorningNotif", "Debug trigger: persisting result=$resultLabel date=$today")
            NotificationPreferences.setLastMorningSyncResult(context, resultLabel, today)

            Log.d("MorningNotif", "Debug trigger: calling handleSyncResult")
            com.noctra.app.workers.MorningNotificationScheduler.handleSyncResult(context, result)
            Log.d("MorningNotif", "Debug trigger: handleSyncResult returned")
        }
        toast("Morning notification trigger ran (real sync, check logcat)")
    }
}
