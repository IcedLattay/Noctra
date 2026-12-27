package com.noctra.app.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noctra.app.data.repository.AppLogRepository
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.utils.UserSession
import java.time.LocalDate

/**
 * Finalization sync pass (~5:00 PM daily, after the 4:00 PM anchor window close).
 *
 * Re-syncs yesterday's session date now that its wake-up anchor window has fully
 * elapsed, so the record reflects complete data. The syncer's upsert overwrites
 * the provisional record written by MorningSyncWorker (same user_id + session_date).
 */
class SleepFinalizationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val sleepSyncManager = SleepSyncManager()

    override suspend fun doWork(): Result {
        // INC-051: re-pin this chain to its 5:00 PM slot before any work runs,
        // so a late previous delivery stops accumulating. No-op for manual
        // one-time instances (they don't carry the chain's tag).
        PeriodicSchedule.onRunStarted(applicationContext, PeriodicTarget.SLEEP_FINALIZATION, tags)

        val userId = UserSession.getUserId(applicationContext) ?: return Result.success()

        // Admin feed: the 5:00 PM scheduled check. Its side effects (the
        // finalized sleep row below) nest under this id.
        val checkLogId = AppLogRepository.logCheck(userId = userId, trigger = "5:00 pm")

        // Yesterday's anchor window closed at 4:00 PM today
        val sessionDate = LocalDate.now().minusDays(1)

        return when (val result = sleepSyncManager.syncSessionDate(
            userId = userId,
            sessionDate = sessionDate,
            logParentId = checkLogId
        )) {
            is SleepSyncManager.SyncResult.Synced -> Result.success()
            is SleepSyncManager.SyncResult.NoData -> Result.success()
            is SleepSyncManager.SyncResult.PermissionDenied -> Result.success()
            is SleepSyncManager.SyncResult.HealthConnectUnavailable -> Result.success()
            is SleepSyncManager.SyncResult.Failed -> {
                // INC-051: drop the next-run pin first — an override would beat
                // WorkManager's backoff and turn this quick retry into a wait
                // until tomorrow's 5:00 PM slot. The next attempt re-pins.
                PeriodicSchedule.onRunRetry(applicationContext, PeriodicTarget.SLEEP_FINALIZATION, tags)
                Result.retry()
            }
        }
    }
}
