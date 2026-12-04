package com.noctra.app.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noctra.app.data.repository.AppLogRepository
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import com.noctra.app.ui.common.SyncStateUi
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
 * before the receiver checks). If the result is NoData, triggers the morning
 * "missing sleep data" notification directly — this is the authoritative path,
 * so the notification is posted even if the alarm fires before the worker.
 */
class MorningSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val sleepSyncManager = SleepSyncManager()

    override suspend fun doWork(): Result {
        val userId = UserSession.getUserId(applicationContext) ?: return Result.success()

        // Admin feed: the 9:00 AM scheduled check. Its side effects (the
        // sleep row below) nest under this id.
        val checkLogId = AppLogRepository.logCheck(userId = userId, trigger = "9:00 am")

        // Last night's sleep belongs to yesterday's session date
        val sessionDate = LocalDate.now().minusDays(1)

        return when (val result = sleepSyncManager.syncSessionDate(
            userId = userId,
            sessionDate = sessionDate,
            logParentId = checkLogId
        )) {
            is SleepSyncManager.SyncResult.Synced -> {
                persistSyncResult(userId, result, sessionDate)
                Result.success()
            }
            is SleepSyncManager.SyncResult.NoData -> {
                persistSyncResult(userId, result, sessionDate)
                // Authoritative notification path: runs after sync completes,
                // so ordering is guaranteed (no race with the alarm receiver).
                MorningNotificationScheduler.triggerIfNoData(
                    applicationContext,
                    result
                )
                Result.success()
            }
            is SleepSyncManager.SyncResult.PermissionDenied -> {
                persistSyncResult(userId, result, sessionDate)
                Result.success()
            }
            is SleepSyncManager.SyncResult.HealthConnectUnavailable -> {
                persistSyncResult(userId, result, sessionDate)
                Result.success()
            }
            is SleepSyncManager.SyncResult.Failed -> Result.retry()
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
        NotificationPreferences.setLastMorningSyncResult(
            applicationContext,
            resultLabel,
            today
        )
    }
}
