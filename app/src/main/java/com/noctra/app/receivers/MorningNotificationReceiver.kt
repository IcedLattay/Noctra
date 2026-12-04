package com.noctra.app.receivers

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.workers.MorningNotificationScheduler
import com.noctra.app.data.repository.SleepSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * MorningNotificationReceiver
 *
 * Triggered by AlarmManager at 9:00 AM. Reads the persisted SyncResult from
 * SharedPreferences (written by MorningSyncWorker after sync completes) and
 * delegates to MorningNotificationScheduler.triggerIfNoData() only if:
 *   1. Sync already ran today (date matches), AND
 *   2. The result is SyncResult.NoData
 *
 * Ordering guarantee: if the alarm fires before MorningSyncWorker completes,
 * the persisted sync date won't be today, so the receiver does nothing and
 * lets MorningSyncWorker handle the notification. If the alarm fires after
 * sync completes, the receiver reads the correct result and posts (or the
 * one-per-day guard prevents a duplicate if the worker already posted).
 */
class MorningNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("MorningNotif", "MorningNotificationReceiver.onReceive started")
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val syncDate = NotificationPreferences.getLastMorningSyncDate(context)
                val today = LocalDate.now().toString()
                Log.d("MorningNotif", "Receiver: persisted syncDate=$syncDate, today=$today")

                // Only post if sync already ran today — guarantees the
                // receiver never posts before sync completes.
                if (syncDate != today) {
                    Log.d("MorningNotif", "Receiver: sync date doesn't match today, withholding (sync may not have run yet)")
                    return@launch
                }

                val resultLabel = NotificationPreferences.getLastMorningSyncResult(context)
                Log.d("MorningNotif", "Receiver: persisted resultLabel=$resultLabel")

                // Only NoData triggers the notification. Any other result
                // (Synced, PermissionDenied, HealthConnectUnavailable, Failed)
                // is ignored by triggerIfNoData — we reconstruct a minimal
                // value just for the type check.
                val result = when (resultLabel) {
                    "NoData" -> SleepSyncManager.SyncResult.NoData
                    else -> SleepSyncManager.SyncResult.Failed(
                        IllegalStateException("Persisted non-NoData result: $resultLabel")
                    )
                }

                Log.d("MorningNotif", "Receiver: calling triggerIfNoData with result=$result")
                MorningNotificationScheduler.triggerIfNoData(context, result)
                Log.d("MorningNotif", "Receiver: triggerIfNoData returned (posted if NoData + guard passed)")
            } catch (e: Exception) {
                Log.e("MorningNotif", "Receiver failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val NOTIFICATION_ID = 2001
    }
}
