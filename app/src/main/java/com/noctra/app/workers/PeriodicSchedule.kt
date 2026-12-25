package com.noctra.app.workers

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * INC-051 — the one place Noctra tells WorkManager *when* its four periodic
 * workers should run.
 *
 * Before this, `NoctraApplication` computed an initial delay once (first
 * install) and enqueued with [ExistingPeriodicWorkPolicy.KEEP], so every later
 * launch was a no-op: WorkManager kept anchoring each run to the previous
 * run's finish + 24h and late deliveries accumulated forever (9:30 → 10:55 →
 * 11:13 on the incident account).
 *
 * Now each chain is re-stated explicitly with
 * `PeriodicWorkRequest.Builder.setNextScheduleTimeOverride`:
 *
 *  - **at app start** — [reanchorAll] fixes accumulated drift, a timezone
 *    change or a DST shift, but only when it can see the chain's reported next
 *    run and that run is *not* due/overdue (see [DailySchedule.shouldReanchor]);
 *  - **on every run** — [onRunStarted] pins the next slot before doing any
 *    work, so the anchor is refreshed even if the app is never opened again
 *    and even if the run later crashes.
 *
 * Both paths use [ExistingPeriodicWorkPolicy.UPDATE], which in WorkManager
 * 2.11.2 (`WorkerUpdater.kt`) copies the new specification onto the *existing*
 * work id, preserving state (including RUNNING), run attempt count, enqueue
 * time and period count — so an existing chain is migrated in place, a running
 * worker is never cancelled, and no duplicate work can appear.
 *
 * Nothing here changes a worker's logic, its constraints, or its target time.
 */
object PeriodicSchedule {

    private const val TAG = "PeriodicSchedule"
    private const val INTERVAL_HOURS = 24L
    private const val QUERY_TIMEOUT_SECONDS = 10L
    private val updates = Mutex()

    private const val PREFS_NAME = "noctra_periodic_schedule"
    private const val KEY_START = "start:"
    private const val KEY_PIN = "pin:"
    private const val KEY_PIN_SOURCE = "pin_src:"
    private const val KEY_PIN_AT = "pin_at:"

    /** Telemetry marker: who asked for the recorded next run. */
    const val SOURCE_APP_START = "app-start"
    const val SOURCE_WORKER = "worker"

    // ─── App start: migrate / re-pin ────────────────────────────────────────

    /**
     * Re-evaluates all four chains and re-pins the ones that have drifted.
     *
     * **Call this off the main thread** — it reads WorkManager (a Room query
     * behind a blocking future). Safe to call on every launch: chains that are
     * already correct, or whose next run is due/overdue, are left untouched.
     */
    suspend fun reanchorAll(context: Context) {
        PeriodicTarget.ALL.forEach { target ->
            try {
                reanchor(context, target)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "${target.uniqueName}: re-anchor failed", e)
            }
        }
    }

    private suspend fun reanchor(context: Context, target: PeriodicTarget): Unit = updates.withLock {
        val now = System.currentTimeMillis()
        val intended = DailySchedule.nextOccurrence(target.localTime, ZoneId.systemDefault(), now)
        val reported = reportedNext(context, target.uniqueName)

        if (!DailySchedule.shouldReanchor(reported, now, intended)) {
            Log.d(TAG, "${target.uniqueName}: already correct (${describe(reported)}) — untouched")
            return@withLock
        }

        Log.i(
            TAG,
            "${target.uniqueName}: re-pinning ${describe(reported)} -> ${describeIntended(intended)}",
        )
        updateAndAwait(context, target, intended)
        recordPin(context, target.uniqueName, intended, SOURCE_APP_START, now)
        Log.d(TAG, "${target.uniqueName}: update completed")
        Unit
    }

    // ─── Worker run: pin the next slot ──────────────────────────────────────

    /**
     * Called at the top of every periodic worker's `doWork()`.
     *
     * Pins the *next* occurrence (never the slot currently being served) and
     * records the actual start for the inspector. Runs before any work so the
     * pin survives a crash or a `Result.failure()` mid-run.
     *
     * @param workerTags the running request's tags. The pin only happens when
     *   this instance **is** the unique periodic chain (the chain's requests
     *   carry their unique name as a tag); a manual one-time "run now" must
     *   never re-pin — and therefore never postpone — the scheduled chain.
     */
    suspend fun onRunStarted(context: Context, target: PeriodicTarget, workerTags: Set<String>) {
        if (target.uniqueName !in workerTags) {
            Log.d(TAG, "${target.uniqueName}: one-time run — periodic chain untouched")
            return
        }

        val now = System.currentTimeMillis()
        // Strictly future and at least one minimum periodic interval away, so a
        // run can never book the slot it is currently serving (repeat guard).
        val next = DailySchedule.nextOccurrence(
            target.localTime,
            ZoneId.systemDefault(),
            now,
            DailySchedule.MIN_SPACING_MILLIS,
        )

        recordStart(context, target.uniqueName, now)
        try {
            updates.withLock {
                updateAndAwait(context, target, next)
                recordPin(context, target.uniqueName, next, SOURCE_WORKER, now)
            }
            Log.i(TAG, "${target.uniqueName}: run started; next run pinned to $next")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "${target.uniqueName}: could not pin next run $next", e)
        }
    }

    /**
     * Called immediately before a periodic worker returns `Result.retry()`.
     *
     * The pin made by [onRunStarted] would beat WorkManager's backoff
     * (`WorkSpec.calculateNextRunTime` checks the override *before* the
     * backed-off branch), which would turn a quick retry into a wait until the
     * next daily slot. Dropping the override restores normal backoff; the next
     * attempt pins again when it starts.
     *
     * Same one-time-run guard as [onRunStarted].
     */
    suspend fun onRunRetry(context: Context, target: PeriodicTarget, workerTags: Set<String>) {
        if (target.uniqueName !in workerTags) return

        try {
            updates.withLock {
                updateAndAwait(context, target, null)
                prefs(context).edit()
                    .remove(KEY_PIN + target.uniqueName)
                    .remove(KEY_PIN_SOURCE + target.uniqueName)
                    .remove(KEY_PIN_AT + target.uniqueName)
                    .apply()
            }
            Log.i(TAG, "${target.uniqueName}: retry — next-run override cleared for backoff")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "${target.uniqueName}: could not clear pin for retry", e)
        }
    }

    // Wait for WorkManager to persist the update, not merely accept the call.
    // A timeout leaves the outcome unknown, so do not record a confirmed pin.
    private suspend fun updateAndAwait(context: Context, target: PeriodicTarget, next: Long?) {
        withContext(Dispatchers.IO) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                target.uniqueName,
                ExistingPeriodicWorkPolicy.UPDATE,
                requestFor(target, next),
            ).result.get(QUERY_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        }
    }

    // ─── Requests ───────────────────────────────────────────────────────────

    /**
     * The request Noctra has always asked for — same 24h interval, same
     * constraints, same tag, same initial delay — plus the explicit next run.
     *
     * The initial delay is kept because it still drives the very first run of a
     * brand-new chain if the override is ever cleared; from the second run on,
     * `WorkSpec.calculateNextRunTime()` ignores it in favour of the override.
     */
    private fun requestFor(target: PeriodicTarget, nextRunMillis: Long?): PeriodicWorkRequest {
        val builder = builderFor(target)
            .addTag(target.uniqueName)
            .setInitialDelay(initialDelayMillis(target.localTime), TimeUnit.MILLISECONDS)
        if (nextRunMillis == null) {
            builder.clearNextScheduleTimeOverride()
        } else {
            builder.setNextScheduleTimeOverride(nextRunMillis)
        }
        return builder.build()
    }

    /** Interval, worker class and constraints exactly as before INC-051. */
    private fun builderFor(target: PeriodicTarget): PeriodicWorkRequest.Builder =
        when (target) {
            PeriodicTarget.MORNING_SYNC ->
                PeriodicWorkRequestBuilder<MorningSyncWorker>(INTERVAL_HOURS, TimeUnit.HOURS)

            PeriodicTarget.MISSED_SESSION_CHECKER ->
                PeriodicWorkRequestBuilder<MissedSessionCheckerWorker>(INTERVAL_HOURS, TimeUnit.HOURS)
                    .setConstraints(networkRequired())

            PeriodicTarget.SLEEP_FINALIZATION ->
                PeriodicWorkRequestBuilder<SleepFinalizationWorker>(INTERVAL_HOURS, TimeUnit.HOURS)

            PeriodicTarget.AUDIT_BACKFILL ->
                PeriodicWorkRequestBuilder<AuditBackfillWorker>(INTERVAL_HOURS, TimeUnit.HOURS)
                    .setConstraints(networkRequired())
        }

    private fun networkRequired(): Constraints =
        Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /**
     * Milliseconds until the next wall-clock occurrence, as the original
     * `NoctraApplication.calculateDelayUntil()` computed it (kept verbatim so
     * a first-ever enqueue still lands on the target even without an override).
     */
    private fun initialDelayMillis(target: LocalTime): Long {
        var delay = Duration.between(LocalTime.now(), target).toMillis()
        if (delay < 0) delay += Duration.ofDays(1).toMillis()
        return delay
    }

    // ─── Reading WorkManager ────────────────────────────────────────────────

    private fun reportedNext(context: Context, uniqueName: String): ReportedNext = try {
        val infos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(uniqueName)
            .get(QUERY_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        when {
            infos.isNullOrEmpty() -> ReportedNext.NoChain
            infos.size > 1 -> {
                // UPDATE refuses chains; the caller's runCatching reports it.
                Log.w(TAG, "$uniqueName: ${infos.size} entries under one unique name")
                ReportedNext.At(infos.maxOf { it.nextScheduleTimeMillis })
            }
            else -> ReportedNext.At(infos[0].nextScheduleTimeMillis)
        }
    } catch (e: Exception) {
        Log.w(TAG, "$uniqueName: cannot read WorkManager state — leaving it untouched", e)
        ReportedNext.QueryFailed
    }

    private fun describe(reported: ReportedNext): String = when (reported) {
        ReportedNext.NoChain -> "no chain yet"
        ReportedNext.QueryFailed -> "query failed"
        is ReportedNext.At ->
            if (reported.millis == Long.MAX_VALUE) "not scheduled right now"
            else "next run ${reported.millis}"
    }

    private fun describeIntended(millis: Long): String = "next run $millis"

    // ─── Telemetry (read by PeriodicWorkInspector) ──────────────────────────

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun recordStart(context: Context, uniqueName: String, atMillis: Long) {
        prefs(context).edit().putLong(KEY_START + uniqueName, atMillis).apply()
    }

    private fun recordPin(
        context: Context,
        uniqueName: String,
        nextMillis: Long,
        source: String,
        atMillis: Long,
    ) {
        prefs(context).edit()
            .putLong(KEY_PIN + uniqueName, nextMillis)
            .putString(KEY_PIN_SOURCE + uniqueName, source)
            .putLong(KEY_PIN_AT + uniqueName, atMillis)
            .apply()
    }

    /** Everything the app knows about its own scheduling, keyed by unique name. */
    fun loadTelemetry(context: Context): Map<String, ScheduleTelemetry> {
        val stored = prefs(context)
        return PeriodicTarget.ALL.mapNotNull { target ->
            val name = target.uniqueName
            val start = longOrNull(stored, KEY_START + name)
            val pin = longOrNull(stored, KEY_PIN + name)
            if (start == null && pin == null) return@mapNotNull null
            name to ScheduleTelemetry(
                lastStartMillis = start,
                pinnedNextMillis = pin,
                pinSource = stored.getString(KEY_PIN_SOURCE + name, null),
                pinnedAtMillis = longOrNull(stored, KEY_PIN_AT + name),
            )
        }.toMap()
    }

    private fun longOrNull(store: SharedPreferences, key: String): Long? =
        if (store.contains(key)) store.getLong(key, 0L) else null
}
