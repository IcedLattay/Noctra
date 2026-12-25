package com.noctra.app.ui.debug

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.noctra.app.workers.DebugDeliveryProbeWorker
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * One recorded INC-051 probe run.
 *
 * Everything the investigation needs to compare Noctra's one-time job delivery
 * against the reference test app: what was requested (delay + network), when it
 * was enqueued, when the worker actually started, and the last WorkInfo state
 * we saw. Survives an app restart because it lives in SharedPreferences.
 */
data class ProbeRun(
    val runId: String,
    val delayMillis: Long,
    val requireNetwork: Boolean,
    val enqueuedAtMillis: Long,
    val startedAtMillis: Long?,
    val state: String,
)

/**
 * INC-051 — temporary, debug-only diagnostic for one-time WorkManager delivery.
 *
 * Nothing here is scheduled on its own: a probe is only enqueued from the Debug
 * Panel (itself gated behind [com.noctra.app.BuildConfig.DEBUG]), every tap
 * creates a brand-new request with its own id and tag — never
 * `enqueueUniqueWork`/`REPLACE` — so parallel runs cannot cancel or overwrite
 * each other, and the worker it runs ([DebugDeliveryProbeWorker]) touches no
 * Supabase, no Health Connect and no user/account data. It only stamps
 * timestamps.
 *
 * Isolated by design: no production worker, receiver or scheduling path in
 * Noctra references this object.
 */
object WorkerDeliveryDiagnostic {

    /** Key carrying the run id inside the probe's input [Data]. */
    const val KEY_RUN_ID = "run_id"

    /** Tag shared by every probe request so one observer can see all runs. */
    const val SHARED_TAG = "inc051_probe"

    /** Per-run tag prefix; the full tag is `"$TAG_PREFIX:$runId"`. */
    const val TAG_PREFIX = "inc051_probe_run"

    /** State recorded at enqueue time, before WorkManager reports anything. */
    const val STATE_ENQUEUED = "ENQUEUED"

    /** State the worker records for itself when it actually starts. */
    const val STATE_RUNNING = "RUNNING"

    private const val TAG = "Inc051Probe"
    private const val PREFS_NAME = "noctra_inc051_probe"
    private const val KEY_PREFIX = "run_"

    private const val DEFAULT_DELAY_SECONDS = 60L
    private const val MAX_DELAY_SECONDS = 3600L

    private val TERMINAL_STATES = setOf("SUCCEEDED", "FAILED", "CANCELLED")

    private val sequence = AtomicInteger(0)

    private val TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")

    // ─── Request construction ────────────────────────────────────────────────

    /**
     * Distinct id per run: wall-clock milliseconds plus a monotonic counter,
     * so two taps in the same millisecond (or across a process restart at the
     * same instant) still differ.
     */
    fun newRunId(nowMillis: Long = System.currentTimeMillis()): String =
        "r$nowMillis-${sequence.incrementAndGet()}"

    /** Per-run tag. WorkManager tags are exact-match, so this never collides. */
    fun tagFor(runId: String): String = "$TAG_PREFIX:$runId"

    /** Recovers the run id from a [androidx.work.WorkInfo]'s tags. */
    fun runIdFromTags(tags: Collection<String>): String? =
        tags.firstOrNull { it.startsWith("$TAG_PREFIX:") }?.substringAfter(':')

    /**
     * Parses the panel's delay field. Blank/garbage falls back to the default,
     * and the value is clamped to a short, sane range — this is a delivery
     * probe, not a scheduler.
     */
    fun parseDelaySeconds(raw: String?): Long {
        val parsed = raw?.trim()?.toLongOrNull() ?: DEFAULT_DELAY_SECONDS
        return parsed.coerceIn(0L, MAX_DELAY_SECONDS)
    }

    /**
     * The one-time request under test: initial delay exactly as configured,
     * optional CONNECTED constraint (the same one
     * [com.noctra.app.workers.MissedSessionCheckerWorker] is scheduled with),
     * the shared + per-run tags, and the run id as input data.
     */
    fun buildRequest(runId: String, delayMillis: Long, requireNetwork: Boolean): OneTimeWorkRequest {
        val builder = OneTimeWorkRequestBuilder<DebugDeliveryProbeWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(Data.Builder().putString(KEY_RUN_ID, runId).build())
            .addTag(SHARED_TAG)
            .addTag(tagFor(runId))
        if (requireNetwork) {
            builder.setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
        }
        return builder.build()
    }

    /**
     * Enqueues a fresh probe and records it. Deliberately a plain `enqueue`:
     * unique work would let a newer run cancel an older one, which is exactly
     * what this diagnostic must not do.
     */
    fun enqueue(
        context: Context,
        delayMillis: Long,
        requireNetwork: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
    ): ProbeRun {
        val runId = newRunId(nowMillis)
        val request = buildRequest(runId, delayMillis, requireNetwork)
        WorkManager.getInstance(context).enqueue(request)

        val run = ProbeRun(
            runId = runId,
            delayMillis = delayMillis,
            requireNetwork = requireNetwork,
            enqueuedAtMillis = nowMillis,
            startedAtMillis = null,
            state = STATE_ENQUEUED,
        )
        recordEnqueued(context, run)
        Log.d(TAG, "enqueued runId=$runId delay=${delayMillis}ms requireNetwork=$requireNetwork")
        return run
    }

    // ─── Timestamp / state recording ─────────────────────────────────────────

    /** Persists a freshly enqueued run. */
    fun recordEnqueued(context: Context, run: ProbeRun) {
        prefs(context).edit().putString(KEY_PREFIX + run.runId, encode(run)).apply()
    }

    /**
     * Called by the worker when it actually starts. Only updates an existing
     * record — a run we never saw enqueued is reported back as `false` rather
     * than invented, so the panel never displays a fabricated enqueue
     * timestamp. Returns whether a record was updated.
     *
     * No logging here on purpose: this is the one store path the unit tests
     * exercise, and `android.util.Log` is not mocked on the JVM.
     */
    fun recordStart(context: Context, runId: String, startedAtMillis: Long): Boolean {
        val run = loadRun(context, runId) ?: return false
        recordEnqueued(
            context,
            run.copy(startedAtMillis = startedAtMillis, state = STATE_RUNNING)
        )
        return true
    }

    /**
     * Folds the WorkInfo states currently reported by WorkManager into the
     * persisted records and returns the merged, newest-first list.
     *
     * [observed] maps runId → `WorkInfo.state.name`; runs WorkManager no longer
     * knows about are left as they were recorded.
     */
    fun applyObservedStates(context: Context, observed: Map<String, String>): List<ProbeRun> =
        loadRuns(context).map { run ->
            val merged = mergeObserved(run, observed[run.runId])
            if (merged !== run) recordEnqueued(context, merged)
            merged
        }

    /**
     * Merges one observed state into one stored run. A terminal state is final,
     * and a stale earlier state (ENQUEUED arriving after RUNNING) never
     * regresses a record — a diagnostic that misreports ordering is worse than
     * one that stays quiet.
     */
    fun mergeObserved(run: ProbeRun, observedState: String?): ProbeRun {
        if (observedState.isNullOrEmpty() || observedState == run.state) return run
        if (run.state in TERMINAL_STATES) return run
        if (run.state == STATE_RUNNING && observedState == STATE_ENQUEUED) return run
        return run.copy(state = observedState)
    }

    fun loadRun(context: Context, runId: String): ProbeRun? =
        prefs(context).getString(KEY_PREFIX + runId, null)?.let { decode(runId, it) }

    /** Every persisted run, newest first. */
    fun loadRuns(context: Context): List<ProbeRun> =
        prefs(context).all
            .filterKeys { it.startsWith(KEY_PREFIX) }
            .mapNotNull { (key, value) ->
                val runId = key.removePrefix(KEY_PREFIX)
                (value as? String)?.let { decode(runId, it) }
            }
            .sortedByDescending { it.enqueuedAtMillis }

    // ─── Display ─────────────────────────────────────────────────────────────

    /** Human-readable block for the panel: delay, network, both timestamps, state. */
    fun describe(run: ProbeRun): String {
        val network = if (run.requireNetwork) "CONNECTED" else "none"
        val started = run.startedAtMillis?.let { at ->
            val deltaSeconds = (at - run.enqueuedAtMillis) / 1000.0
            "${format(at)}  (+${String.format(Locale.US, "%.1f", deltaSeconds)}s)"
        } ?: "—"
        return buildString {
            append("run ").append(run.runId).append('\n')
            append("  delay    ").append(run.delayMillis / 1000).append("s · network ")
                .append(network).append('\n')
            append("  enqueued ").append(format(run.enqueuedAtMillis)).append('\n')
            append("  started  ").append(started).append('\n')
            append("  state    ").append(run.state)
        }
    }

    private fun format(epochMillis: Long): String =
        TIME_FORMAT.format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))

    // ─── Storage ─────────────────────────────────────────────────────────────

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun encode(run: ProbeRun): String = listOf(
        run.delayMillis.toString(),
        run.requireNetwork.toString(),
        run.enqueuedAtMillis.toString(),
        (run.startedAtMillis ?: -1L).toString(),
        run.state,
    ).joinToString("|")

    private fun decode(runId: String, raw: String): ProbeRun? {
        val parts = raw.split("|")
        if (parts.size != 5) return null
        val delayMillis = parts[0].toLongOrNull() ?: return null
        val enqueuedAt = parts[2].toLongOrNull() ?: return null
        val startedAt = parts[3].toLongOrNull()?.takeIf { it >= 0 }
        return ProbeRun(
            runId = runId,
            delayMillis = delayMillis,
            requireNetwork = parts[1].toBoolean(),
            enqueuedAtMillis = enqueuedAt,
            startedAtMillis = startedAt,
            state = parts[4],
        )
    }
}
