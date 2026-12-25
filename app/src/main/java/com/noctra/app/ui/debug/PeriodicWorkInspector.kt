package com.noctra.app.ui.debug

import android.content.Context
import androidx.work.Constraints
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.noctra.app.workers.DailySchedule
import com.noctra.app.workers.PeriodicSchedule
import com.noctra.app.workers.PeriodicTarget
import com.noctra.app.workers.ScheduleTelemetry
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * INC-051 — read-only inspector for Noctra's scheduled periodic workers.
 *
 * Strictly observational: it only *queries* WorkManager
 * ([WorkManager.getWorkInfosForUniqueWork]) and renders what comes back. It
 * never enqueues, cancels, replaces or updates anything, and it does not read
 * or write app data. The four names it reports are the unique work names
 * [com.noctra.app.workers.PeriodicSchedule] manages — this object does not
 * touch that scheduling.
 *
 * Besides WorkManager's own view, it renders what the app *intended* so the
 * three can be compared at a glance:
 *
 * ```
 * intended target: 09:30 local (Europe/Paris)      ← PeriodicTarget
 * next run: 2026-12-26 09:30:00 (in 22h 17m)       ← WorkManager's report
 * pinned next run: 2026-12-26 09:30:00 (worker …)  ← what we asked for
 * last actual start: 2026-12-24 11:13:20 (slot …)  ← when the run began
 * ```
 *
 * Everything except the WorkManager query and the SharedPreferences read is
 * pure Kotlin over plain data classes, so the mapping and formatting are
 * unit-testable without Robolectric.
 */
object PeriodicWorkInspector {

    /**
     * Unique work names created by production scheduling — single source of
     * truth is [PeriodicTarget], which also carries each chain's clock target.
     */
    val UNIQUE_WORK_NAMES: List<String> = PeriodicTarget.ALL.map { it.uniqueName }

    /**
     * The one requested field WorkManager's public API does not give us:
     * [WorkInfo] carries no enqueue timestamp (WorkManager's internal
     * `WorkSpec.lastEnqueueTime` is not part of the public surface), so it is
     * declared as unavailable instead of being guessed at.
     */
    const val ENQUEUE_TIME_UNAVAILABLE =
        "enqueue time: unavailable — WorkManager's public WorkInfo exposes no " +
            "enqueue timestamp (lastEnqueueTime lives on the internal WorkSpec)"

    private const val QUERY_TIMEOUT_SECONDS = 10L

    private val TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    private val CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm")

    private val STOP_REASONS: Map<Int, String> = mapOf(
        WorkInfo.STOP_REASON_NOT_STOPPED to "not stopped",
        WorkInfo.STOP_REASON_UNKNOWN to "unknown",
        WorkInfo.STOP_REASON_CANCELLED_BY_APP to "cancelled by app",
        WorkInfo.STOP_REASON_PREEMPT to "preempted",
        WorkInfo.STOP_REASON_TIMEOUT to "timeout",
        WorkInfo.STOP_REASON_DEVICE_STATE to "device state",
        WorkInfo.STOP_REASON_CONSTRAINT_CHARGING to "constraint: charging",
        WorkInfo.STOP_REASON_CONSTRAINT_CONNECTIVITY to "constraint: connectivity",
        WorkInfo.STOP_REASON_CONSTRAINT_DEVICE_IDLE to "constraint: device idle",
        WorkInfo.STOP_REASON_CONSTRAINT_BATTERY_NOT_LOW to "constraint: battery not low",
        WorkInfo.STOP_REASON_CONSTRAINT_STORAGE_NOT_LOW to "constraint: storage not low",
        WorkInfo.STOP_REASON_QUOTA to "quota exceeded",
        WorkInfo.STOP_REASON_BACKGROUND_RESTRICTION to "background restriction",
        WorkInfo.STOP_REASON_APP_STANDBY to "app standby",
        WorkInfo.STOP_REASON_USER to "user",
        WorkInfo.STOP_REASON_SYSTEM_PROCESSING to "system processing",
        WorkInfo.STOP_REASON_ESTIMATED_APP_LAUNCH_TIME_CHANGED to "estimated launch time changed",
        WorkInfo.STOP_REASON_FOREGROUND_SERVICE_TIMEOUT to "foreground service timeout",
    )

    /**
     * One [WorkInfo], flattened into plain values. Nothing here is an Android
     * or WorkManager type, which is what makes the mapping testable.
     */
    data class Entry(
        val id: String,
        val state: String,
        val finished: Boolean,
        val runAttemptCount: Int,
        val generation: Int,
        val tags: List<String>,
        val repeatIntervalMillis: Long?,
        val flexIntervalMillis: Long?,
        val constraints: String,
        val initialDelayMillis: Long,
        val nextScheduleTimeMillis: Long,
        val stopReason: Int,
    )

    /**
     * The result for one unique work name. [entries] may legitimately hold
     * zero, one or several WorkInfos — a unique-work query does not guarantee
     * exactly one, so callers must branch on [entryCount] rather than assume.
     *
     * @property target the local clock time this chain is *meant* to run at
     *   ([PeriodicTarget]), null when the name has no registered target.
     * @property telemetry what the app recorded about its own scheduling —
     *   actual start and the last next-run it asked WorkManager for.
     */
    data class UniqueWorkReport(
        val uniqueName: String,
        val entries: List<Entry>,
        val error: String? = null,
        val target: LocalTime? = null,
        val telemetry: ScheduleTelemetry? = null,
    ) {
        val entryCount: Int get() = entries.size
        val found: Boolean get() = entries.isNotEmpty()
        val hasExactlyOneEntry: Boolean get() = entries.size == 1
    }

    // ─── Query (the only part that touches WorkManager) ──────────────────────

    /**
     * Snapshots every name in [UNIQUE_WORK_NAMES] plus the app's own scheduling
     * telemetry (intended target, last actual start, last pinned next run).
     * Blocking — call it off the main thread. A failed query for one name is
     * reported inline instead of aborting the other three.
     */
    fun loadAll(context: Context): List<UniqueWorkReport> {
        val workManager = WorkManager.getInstance(context)
        val telemetry = try {
            PeriodicSchedule.loadTelemetry(context)
        } catch (e: Exception) {
            emptyMap<String, ScheduleTelemetry>()
        }
        return UNIQUE_WORK_NAMES.map { uniqueName ->
            val target = PeriodicTarget.fromUniqueName(uniqueName)?.localTime
            val own = telemetry[uniqueName]
            val infos = try {
                workManager.getWorkInfosForUniqueWork(uniqueName)
                    .get(QUERY_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            } catch (e: Exception) {
                return@map UniqueWorkReport(
                    uniqueName,
                    emptyList(),
                    error = e.toString(),
                    target = target,
                    telemetry = own,
                )
            }
            reportOf(uniqueName, infos ?: emptyList(), target = target, telemetry = own)
        }
    }

    // ─── Mapping ─────────────────────────────────────────────────────────────

    fun reportOf(
        uniqueName: String,
        infos: List<WorkInfo>,
        target: LocalTime? = PeriodicTarget.fromUniqueName(uniqueName)?.localTime,
        telemetry: ScheduleTelemetry? = null,
    ): UniqueWorkReport =
        UniqueWorkReport(
            uniqueName = uniqueName,
            entries = infos.map { entryOf(it) },
            target = target,
            telemetry = telemetry,
        )

    fun entryOf(info: WorkInfo): Entry {
        val periodicity: WorkInfo.PeriodicityInfo? = info.periodicityInfo
        return Entry(
            id = info.id.toString(),
            state = info.state.name,
            finished = info.state.isFinished,
            runAttemptCount = info.runAttemptCount,
            generation = info.generation,
            tags = info.tags.sorted(),
            repeatIntervalMillis = periodicity?.repeatIntervalMillis,
            flexIntervalMillis = periodicity?.flexIntervalMillis,
            constraints = describeConstraints(info.constraints),
            initialDelayMillis = info.initialDelayMillis,
            nextScheduleTimeMillis = info.nextScheduleTimeMillis,
            stopReason = info.stopReason,
        )
    }

    /**
     * `network=X` plus only the extra constraint flags that are actually on.
     *
     * Reads [Constraints.contentUriTriggers] rather than
     * [Constraints.hasContentUriTriggers]: that method branches on
     * `Build.VERSION.SDK_INT`, which is 0 in JVM unit tests (no Android
     * runtime), so it reports "has triggers" for every constraint there.
     * The property is exact on device and in tests alike.
     */
    fun describeConstraints(constraints: Constraints): String = buildString {
        append("network=").append(constraints.requiredNetworkType.name)
        if (constraints.requiresCharging()) append(", charging")
        if (constraints.requiresDeviceIdle()) append(", deviceIdle")
        if (constraints.requiresBatteryNotLow()) append(", batteryNotLow")
        if (constraints.requiresStorageNotLow()) append(", storageNotLow")
        if (constraints.contentUriTriggers.isNotEmpty()) append(", contentUri")
    }

    // ─── Formatting ──────────────────────────────────────────────────────────

    fun format(
        reports: List<UniqueWorkReport>,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = buildString {
        append("WorkManager snapshot · ").append(formatEpoch(nowMillis, zone)).append('\n')
        append(ENQUEUE_TIME_UNAVAILABLE).append("\n\n")
        reports.forEachIndexed { index, report ->
            if (index > 0) append('\n')
            append(formatReport(report, nowMillis, zone))
        }
    }

    fun formatReport(
        report: UniqueWorkReport,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = buildString {
        append("── ").append(report.uniqueName).append(" ──\n")
        append(formatDiagnostics(report, nowMillis, zone))
        when {
            report.error != null -> append("  QUERY FAILED: ").append(report.error).append('\n')

            report.entries.isEmpty() ->
                append("  NO ENTRY — WorkManager returned nothing ")
                    .append("(never enqueued, or pruned)\n")

            report.hasExactlyOneEntry -> {
                append("  1 entry returned (expected 1)\n")
                append(formatEntry(report.entries[0], 1, nowMillis, zone))
            }

            else -> {
                append("  ").append(report.entryCount)
                    .append(" ENTRIES returned (expected 1) — all shown\n")
                report.entries.forEachIndexed { index, entry ->
                    if (index > 0) append('\n')
                    append(formatEntry(entry, index + 1, nowMillis, zone))
                }
            }
        }
    }

    /**
     * The app's side of the story: intended clock target, the last next run we
     * asked WorkManager for, and when the run actually last started — with the
     * slot that start belongs to and how late it was. Lines whose data was
     * never recorded are omitted rather than printed as unknown.
     */
    fun formatDiagnostics(
        report: UniqueWorkReport,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = buildString {
        report.target?.let { target ->
            append("    intended target: ").append(CLOCK_FORMAT.format(target))
                .append(" local (").append(zone).append(")\n")
        }
        val telemetry = report.telemetry ?: return@buildString
        telemetry.pinnedNextMillis?.let { pinned ->
            append("    pinned next run: ").append(formatEpoch(pinned, zone))
            telemetry.pinSource?.let { append(" (").append(it).append(')') }
            append('\n')
        }
        telemetry.lastStartMillis?.let { start ->
            append("    last actual start: ").append(formatEpoch(start, zone))
            report.target?.let { target ->
                val slot = DailySchedule.previousOccurrence(target, zone, start)
                val late = start - slot
                append(" · slot ").append(formatEpoch(slot, zone))
                if (late >= 60_000L) {
                    append(" · ").append(formatDuration(late)).append(" late")
                }
            }
            append('\n')
        }
    }

    fun formatEntry(
        entry: Entry,
        index: Int,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = buildString {
        append("  #").append(index).append(' ').append(entry.state)
        if (entry.finished) append(" (finished)")
        append(" · attempt ").append(entry.runAttemptCount)
        append(" · gen ").append(entry.generation).append('\n')

        append("    id=").append(entry.id).append('\n')
        append("    tags=").append(entry.tags).append('\n')

        append("    periodic: ")
        val interval = entry.repeatIntervalMillis
        append(
            if (interval == null) {
                "not periodic (one-time request)"
            } else {
                "every ${formatDuration(interval)}, flex " +
                    formatDuration(entry.flexIntervalMillis ?: 0L)
            }
        ).append('\n')

        append("    initial delay: ").append(formatDuration(entry.initialDelayMillis)).append('\n')
        append("    next run: ")
            .append(formatNextRun(entry.nextScheduleTimeMillis, nowMillis, zone)).append('\n')
        append("    constraints: ").append(entry.constraints).append('\n')

        if (entry.stopReason != WorkInfo.STOP_REASON_NOT_STOPPED) {
            append("    stop reason: ")
                .append(STOP_REASONS[entry.stopReason] ?: "code ${entry.stopReason}")
                .append(" (").append(entry.stopReason).append(")\n")
        }
    }

    /** `not scheduled`, or an absolute time plus how far away it is. */
    fun formatNextRun(
        nextScheduleTimeMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        if (nextScheduleTimeMillis <= 0L) return "not scheduled"
        val delta = nextScheduleTimeMillis - nowMillis
        val relative = if (delta >= 0) {
            "in ${formatDuration(delta)}"
        } else {
            "${formatDuration(-delta)} ago"
        }
        return "${formatEpoch(nextScheduleTimeMillis, zone)} ($relative)"
    }

    /** 24h 0m · 5m 0s · 1m 30s · 0s — negative input is treated as magnitude. */
    fun formatDuration(millis: Long): String {
        val totalSeconds = kotlin.math.abs(millis) / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }
    }

    fun formatEpoch(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        TIME_FORMAT.format(Instant.ofEpochMilli(millis).atZone(zone))
}
