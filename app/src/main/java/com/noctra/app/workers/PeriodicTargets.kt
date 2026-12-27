package com.noctra.app.workers

import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * INC-051 — the four daily wall-clock targets, plus the pure arithmetic that
 * keeps each periodic chain anchored to its target.
 *
 * Why this file exists: WorkManager anchors a periodic run to *when the
 * previous run finished* + interval (2.11.2 `WorkerWrapper.resetPeriodic()`
 * stamps `lastEnqueueTime = now` at completion, and `WorkSpec.calculateNextRunTime()`
 * returns `lastEnqueueTime + intervalDuration`). Any late delivery is therefore
 * added to the schedule permanently. The fix is to re-state the desired next
 * run with `PeriodicWorkRequest.Builder.setNextScheduleTimeOverride` on every
 * cycle (and at app start) — that is exactly what [DailySchedule] computes.
 *
 * Everything here is plain `java.time`: no Android types, so the target,
 * timezone, DST and restart rules are unit-testable on the JVM.
 */

/**
 * One scheduled worker: its unique WorkManager name and the local clock time
 * it is meant to run at. The unique name doubles as the request's tag, which
 * is how [PeriodicSchedule.onRunStarted] tells a real periodic run apart from
 * a manual one-time "run now".
 */
enum class PeriodicTarget(
    /** Unique WorkManager name — must match the tag added to the request. */
    val uniqueName: String,
    val hour: Int,
    val minute: Int,
) {
    /** 9:00 AM — provisional sleep sync feeding the morning recap. */
    MORNING_SYNC("MorningSyncWorker", 9, 0),

    /** 9:30 AM — missed-session checker (network required). */
    MISSED_SESSION_CHECKER("MissedSessionCheckerWorker", 9, 30),

    /** 5:00 PM — finalization sync after the 4:00 PM anchor window closes. */
    SLEEP_FINALIZATION("SleepFinalizationWorker", 17, 0),

    /** 10:00 PM — audit backfill (network required). */
    AUDIT_BACKFILL("AuditBackfillWorker", 22, 0);

    val localTime: LocalTime
        get() = LocalTime.of(hour, minute)

    companion object {
        val ALL: List<PeriodicTarget> = values().toList()

        fun fromUniqueName(uniqueName: String): PeriodicTarget? =
            ALL.firstOrNull { it.uniqueName == uniqueName }
    }
}

/**
 * What the app recorded about its own scheduling, kept in SharedPreferences so
 * the debug inspector can compare it against what WorkManager reports.
 *
 * @property lastStartMillis when the periodic run actually began (device clock).
 * @property pinnedNextMillis the next-run instant we last asked WorkManager for.
 * @property pinSource `"app-start"` or `"worker"` — who did the pinning.
 * @property pinnedAtMillis when that pin was made.
 */
data class ScheduleTelemetry(
    val lastStartMillis: Long? = null,
    val pinnedNextMillis: Long? = null,
    val pinSource: String? = null,
    val pinnedAtMillis: Long? = null,
)

/**
 * What the app could find out about a chain's currently reported next run.
 * Separated from a bare `Long` so "couldn't look" is never mistaken for
 * "nothing there" — guessing wrong at app start could postpone a run that is
 * due right now.
 */
sealed class ReportedNext {
    /** No work is registered under the unique name yet. */
    object NoChain : ReportedNext()

    /** The WorkManager query failed — do not touch the chain. */
    object QueryFailed : ReportedNext()

    /**
     * WorkManager's own next-run estimate. [Long.MAX_VALUE] is WorkInfo's
     * convention for "not scheduled right now" (state is not ENQUEUED, e.g.
     * the worker is RUNNING).
     */
    data class At(val millis: Long) : ReportedNext()
}

/**
 * Pure next/previous slot arithmetic for [PeriodicTarget.localTime].
 *
 * All results are exact instants of the local target time in [zone], so a
 * timezone change or a DST transition moves the instant while the *clock time*
 * the user sees stays put.
 */
object DailySchedule {

    /**
     * WorkManager's own minimum periodic interval (`PeriodicWorkRequest.MIN_PERIODIC_INTERVAL_MILLIS`).
     * Used as the guard that stops a run from pinning the very slot it is
     * currently serving — WorkManager coerces any override that close anyway.
     */
    const val MIN_SPACING_MILLIS = 15 * 60 * 1000L

    /**
     * First occurrence of [target] in [zone] strictly after `now + minSpacing`.
     *
     * @param minSpacingMillis extra distance required after `now`. Periodic
     *   runs pass [MIN_SPACING_MILLIS] so an early run can never re-book the
     *   slot it is in; app start passes `0` so a not-yet-run slot today stays
     *   bookable.
     */
    fun nextOccurrence(
        target: LocalTime,
        zone: ZoneId,
        nowMillis: Long,
        minSpacingMillis: Long = 0L,
    ): Long {
        val earliest = nowMillis + minSpacingMillis
        // Resolve from the *instant* so a spacing that crosses midnight (or a
        // DST change) still lands on the right local date.
        var day = Instant.ofEpochMilli(earliest).atZone(zone).toLocalDate()
        var candidate = resolve(day.atTime(target), zone)
        // Terminates: each step advances a whole local day (~24h) while
        // `earliest` is fixed.
        while (candidate <= earliest) {
            day = day.plusDays(1)
            candidate = resolve(day.atTime(target), zone)
        }
        return candidate
    }

    /**
     * Most recent occurrence of [target] at or before `nowMillis` — the slot a
     * late run actually belongs to, used by the inspector to say how late a
     * recorded start was.
     */
    fun previousOccurrence(target: LocalTime, zone: ZoneId, nowMillis: Long): Long {
        var day = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        var candidate = resolve(day.atTime(target), zone)
        while (candidate > nowMillis) {
            day = day.minusDays(1)
            candidate = resolve(day.atTime(target), zone)
        }
        return candidate
    }

    /**
     * Should the app re-state the chain's next run at app start?
     *
     * Rules, in order of importance:
     *  - no chain → enqueue one;
     *  - query failed → leave it alone (guessing could postpone a due run);
     *  - WorkManager says "not scheduled right now" (RUNNING / cancelled) →
     *    state the next slot, which lands as APPLIED_FOR_NEXT_RUN and never
     *    interrupts the current run;
     *  - the reported run is due now or overdue → leave it alone. Re-pinning
     *    here would compute tomorrow's slot and skip today's late run;
     *  - our target is *earlier* than what WorkManager reports → re-pin
     *    (this is the drift fix: a late run pushed the report forward);
     *  - otherwise → do nothing. Equal means already correct; a target *later*
     *    than the report would postpone a scheduled run, which we never do —
     *    an overdue run is left to fire, and it re-pins itself when it starts.
     */
    fun shouldReanchor(reported: ReportedNext, nowMillis: Long, intendedNextMillis: Long): Boolean =
        when (reported) {
            ReportedNext.NoChain -> true
            ReportedNext.QueryFailed -> false
            is ReportedNext.At -> when {
                reported.millis == Long.MAX_VALUE -> true
                reported.millis <= nowMillis -> false
                intendedNextMillis < reported.millis -> true
                else -> false
            }
        }

    /** `ZonedDateTime` resolution: DST gaps shift forward, overlaps keep the local time. */
    private fun resolve(localDateTime: LocalDateTime, zone: ZoneId): Long =
        ZonedDateTime.of(localDateTime, zone).toInstant().toEpochMilli()
}
