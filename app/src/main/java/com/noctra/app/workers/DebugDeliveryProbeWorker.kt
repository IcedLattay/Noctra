package com.noctra.app.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noctra.app.BuildConfig
import com.noctra.app.ui.debug.WorkerDeliveryDiagnostic

/**
 * INC-051 delivery probe (temporary, debug-only).
 *
 * Deliberately inert: no Supabase, no Health Connect, no notifications and no
 * user/account writes. Its whole job is to stamp "I started at <time>" into the
 * debug record kept by [WorkerDeliveryDiagnostic] so the Debug Panel can show
 * enqueue time vs. actual start time for a one-time request — the measurement
 * the incident is about.
 *
 * Enqueued only from the Debug Panel, never by any production scheduler.
 */
class DebugDeliveryProbeWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Belt and braces: even if a probe request somehow survived into a
        // release build, the worker does nothing there.
        if (!BuildConfig.DEBUG) {
            Log.d(TAG, "release build — probe suppressed")
            return Result.success()
        }

        val runId = inputData.getString(WorkerDeliveryDiagnostic.KEY_RUN_ID) ?: run {
            Log.w(TAG, "probe started without a run id; nothing recorded")
            return Result.success()
        }

        val startedAt = System.currentTimeMillis()
        val recorded = WorkerDeliveryDiagnostic.recordStart(applicationContext, runId, startedAt)
        if (!recorded) {
            Log.w(TAG, "probe $runId started but no enqueue record was found")
        }
        Log.d(TAG, "probe started runId=$runId at=$startedAt recorded=$recorded")
        return Result.success()
    }

    companion object {
        private const val TAG = "Inc051Probe"
    }
}
