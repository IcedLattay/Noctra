package com.noctra.app.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noctra.app.data.repository.AppLogRepository
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Provisional sync pass (~9:00 AM daily).
 *
 * Syncs last night's sleep (yesterday's session date) from Health Connect so the
 * morning recap popup has data to show. The wake-up anchor window (today 4:00 AM -
 * 4:00 PM) is still open at this point, so the record is written with
 * is_partial_data = true; the SleepFinalizationWorker overwrites it after 4:00 PM.
 *
 * All aggregation/scoring/upsert logic lives in the shared SleepSyncManager.
 *
 * FR-3.5: after sync completes, persists the SyncResult + date to SharedPreferences
 * so MorningNotificationReceiver can read it with guaranteed ordering (sync ran
 * before the receiver checks). Then delegates to
 * MorningNotificationScheduler.handleSyncResult() — the single shared entry
 * point for every sync outcome.
 */
class MorningSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val sleepSyncManager = SleepSyncManager()

    override suspend fun doWork(): Result {
        // INC-051: re-pin this chain to its 9:00 AM slot before any work runs,
        // so a late previous delivery stops accumulating. No-op for manual
        // one-time "run now" instances (they don't carry the chain's tag).
        PeriodicSchedule.onRunStarted(applicationContext, PeriodicTarget.MORNING_SYNC, tags)

        Log.d("MorningNotif", "MorningSyncWorker.doWork started")
        val userId = UserSession.getUserId(applicationContext) ?: run {
            Log.d("MorningNotif", "MorningSyncWorker: no userId, exiting early")
            return Result.success()
        }
        Log.d("MorningNotif", "MorningSyncWorker: userId=$userId")

        // Admin feed: the 9:00 AM scheduled check. Its side effects (the
        // sleep row below) nest under this id.
        val checkLogId = AppLogRepository.logCheck(userId = userId, trigger = "9:00 am")

        // Last night's sleep belongs to yesterday's session date
        val sessionDate = LocalDate.now().minusDays(1)

        Log.d("MorningNotif", "MorningSyncWorker: calling syncSessionDate for $sessionDate")
        return when (val result = sleepSyncManager.syncSessionDate(
            userId = userId,
            sessionDate = sessionDate,
            logParentId = checkLogId
        )) {
            is SleepSyncManager.SyncResult.Synced -> {
                Log.d("MorningNotif", "MorningSyncWorker: result=Synced, persisting + delegating")
                persistSyncResult(userId, result, sessionDate)
                MorningNotificationScheduler.handleSyncResult(applicationContext, result)
                Result.success()
            }
            is SleepSyncManager.SyncResult.NoData -> {
                Log.d("MorningNotif", "MorningSyncWorker: result=NoData, persisting + delegating")
                persistSyncResult(userId, result, sessionDate)
                MorningNotificationScheduler.handleSyncResult(applicationContext, result)
                Result.success()
            }
            is SleepSyncManager.SyncResult.PermissionDenied -> {
                Log.d("MorningNotif", "MorningSyncWorker: result=PermissionDenied, persisting + delegating")
                persistSyncResult(userId, result, sessionDate)
                MorningNotificationScheduler.handleSyncResult(applicationContext, result)
                Result.success()
            }
            is SleepSyncManager.SyncResult.HealthConnectUnavailable -> {
                Log.d("MorningNotif", "MorningSyncWorker: result=HealthConnectUnavailable, persisting + delegating")
                persistSyncResult(userId, result, sessionDate)
                MorningNotificationScheduler.handleSyncResult(applicationContext, result)
                Result.success()
            }
            is SleepSyncManager.SyncResult.Failed -> {
                Log.d("MorningNotif", "MorningSyncWorker: result=Failed, persisting + delegating")
                persistSyncResult(userId, result, sessionDate)
                MorningNotificationScheduler.handleSyncResult(applicationContext, result)
                Result.success()
            }
        }
    }

    /**
     * Persists the SyncResult + session date to SharedPreferences so
     * MorningNotificationReceiver can read it with guaranteed ordering.
     */
    private suspend fun persistSyncResult(
        userId: String,
        result: SleepSyncManager.SyncResult,
        sessionDate: LocalDate
    ) {
        val resultLabel = when (result) {
            is SleepSyncManager.SyncResult.Synced -> "Synced"
            SleepSyncManager.SyncResult.NoData -> "NoData"
            SleepSyncManager.SyncResult.PermissionDenied -> "PermissionDenied"
            SleepSyncManager.SyncResult.HealthConnectUnavailable -> "HealthConnectUnavailable"
            is SleepSyncManager.SyncResult.Failed -> "Failed"
        }
        val today = LocalDateTime.now().toLocalDate().toString()
        Log.d("MorningNotif", "MorningSyncWorker: persisting result=$resultLabel date=$today")
        NotificationPreferences.setLastMorningSyncResult(
            applicationContext,
            resultLabel,
            today
        )
    }
}
