package com.noctra.app.workers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * INC-051 — the pure next-target arithmetic behind the re-anchoring fix.
 *
 * These tests encode the incident's failure modes directly:
 *  - a late run must not push the next run further out (drift accumulation);
 *  - an app restart must not postpone a run that is due today;
 *  - a timezone change or a DST transition must move the *instant* while the
 *    local clock time stays at the target.
 */
class DailyScheduleTest {

    private val zone: ZoneId = ZoneId.of("Europe/Paris")
    private val checker: LocalTime = LocalTime.of(9, 30)

    /** Epoch millis for a local wall-clock time in [zone]. */
    private fun at(date: LocalDate, time: LocalTime, z: ZoneId = zone): Long =
        date.atTime(time).atZone(z).toInstant().toEpochMilli()

    private val day: LocalDate = LocalDate.of(2026, 12, 24)

    // ─── Next-target calculation ────────────────────────────────────────────

    @Test
    fun `before todays target the next run is today`() {
        val now = at(day, LocalTime.of(7, 0))

        val next = DailySchedule.nextOccurrence(checker, zone, now)

        assertEquals(at(day, checker), next)
    }

    @Test
    fun `after todays target the next run is tomorrow`() {
        val now = at(day, LocalTime.of(14, 0))

        val next = DailySchedule.nextOccurrence(checker, zone, now)

        assertEquals(at(day.plusDays(1), checker), next)
    }

    @Test
    fun `exactly on the target the slot is already served so next is tomorrow`() {
        val now = at(day, checker)

        val next = DailySchedule.nextOccurrence(checker, zone, now)

        assertEquals(at(day.plusDays(1), checker), next)
    }

    // ─── Late execution (the incident: 9:30 target, 11:13 actual) ──────────

    @Test
    fun `a late run at 11-13 pins tomorrow not a shifted slot`() {
        // Worker-side pin: spacing of one minimum periodic interval applies.
        val now = at(day, LocalTime.of(11, 13))

        val next = DailySchedule.nextOccurrence(
            checker, zone, now, DailySchedule.MIN_SPACING_MILLIS,
        )

        assertEquals(at(day.plusDays(1), checker), next)
    }

    @Test
    fun `a very late run at 23-59 still pins tomorrow`() {
        val now = at(day, LocalTime.of(23, 59))

        val next = DailySchedule.nextOccurrence(
            checker, zone, now, DailySchedule.MIN_SPACING_MILLIS,
        )

        assertEquals(at(day.plusDays(1), checker), next)
    }

    @Test
    fun `previous occurrence maps a late start back to the slot it belongs to`() {
        val lateStart = at(day, LocalTime.of(11, 13))

        val slot = DailySchedule.previousOccurrence(checker, zone, lateStart)

        assertEquals(at(day, checker), slot)
        assertTrue(lateStart - slot > 60_000L) // the inspector's "late" line
    }

    @Test
    fun `previous occurrence before the target belongs to yesterday`() {
        val earlyStart = at(day, LocalTime.of(8, 0))

        val slot = DailySchedule.previousOccurrence(checker, zone, earlyStart)

        assertEquals(at(day.minusDays(1), checker), slot)
    }

    // ─── Minimum-spacing guard ─────────────────────────────────────────────

    @Test
    fun `a run at the exact target cannot rebook its own slot`() {
        val now = at(day, checker)

        val next = DailySchedule.nextOccurrence(
            checker, zone, now, DailySchedule.MIN_SPACING_MILLIS,
        )

        assertEquals(at(day.plusDays(1), checker), next)
    }

    @Test
    fun `spacing is measured from now not from the candidate`() {
        // 9:20 with a 15-minute spacing: today's 9:30 is only 10 minutes
        // away, so it is too close — tomorrow's slot wins.
        val now = at(day, LocalTime.of(9, 20))

        val next = DailySchedule.nextOccurrence(
            checker, zone, now, DailySchedule.MIN_SPACING_MILLIS,
        )

        assertEquals(at(day.plusDays(1), checker), next)
    }

    @Test
    fun `without spacing a not-yet-run slot today stays bookable`() {
        // App-start path: 9:20, no spacing → today's 9:30 must remain the
        // intended next run (re-pinning must never skip today's slot).
        val now = at(day, LocalTime.of(9, 20))

        val next = DailySchedule.nextOccurrence(checker, zone, now)

        assertEquals(at(day, checker), next)
    }

    // ─── Restart / idempotence (shouldReanchor) ────────────────────────────

    @Test
    fun `a missing chain is always enqueued`() {
        assertTrue(DailySchedule.shouldReanchor(ReportedNext.NoChain, 0L, 100L))
    }

    @Test
    fun `a failed query never touches the chain`() {
        assertFalse(DailySchedule.shouldReanchor(ReportedNext.QueryFailed, 0L, 100L))
    }

    @Test
    fun `a run that is not scheduled right now gets re-pinned`() {
        // WorkInfo's "not scheduled" sentinel (RUNNING / cancelled state).
        assertTrue(
            DailySchedule.shouldReanchor(
                ReportedNext.At(Long.MAX_VALUE), 1_000L, 2_000L,
            ),
        )
    }

    @Test
    fun `an already correct chain is untouched on restart`() {
        val now = 1_000L
        val intended = 5_000L

        // First launch pins; the second launch sees an equal report → no-op.
        assertTrue(DailySchedule.shouldReanchor(ReportedNext.At(9_999L), now, intended))
        assertFalse(DailySchedule.shouldReanchor(ReportedNext.At(intended), now, intended))
    }

    @Test
    fun `a drifted chain is pulled back to the intended target`() {
        // The incident: a late run pushed WorkManager's report 45 minutes
        // past the target; the intended target is earlier → re-pin.
        val now = 1_000L
        val intended = 5_000L
        val drifted = intended + 45 * 60_000L

        assertTrue(DailySchedule.shouldReanchor(ReportedNext.At(drifted), now, intended))
    }

    @Test
    fun `an overdue run is left to fire instead of being postponed`() {
        // Reported run was due 2 minutes ago. Re-pinning now would compute
        // tomorrow's slot and skip today's late run — the exact bug we are
        // fixing, re-introduced from the other direction.
        val now = 10_000L
        val overdue = now - 120_000L
        val intendedTomorrow = now + 22 * 3_600_000L

        assertFalse(DailySchedule.shouldReanchor(ReportedNext.At(overdue), now, intendedTomorrow))
    }

    @Test
    fun `a reported run later than intended but due sooner is left alone`() {
        // Report is 10 minutes out, our intended target is tomorrow: the
        // reported run is the one that should fire — never postpone it.
        val now = 10_000L
        val reported = now + 600_000L
        val intendedTomorrow = now + 22 * 3_600_000L

        assertFalse(DailySchedule.shouldReanchor(ReportedNext.At(reported), now, intendedTomorrow))
    }

    // ─── Timezone changes ──────────────────────────────────────────────────

    @Test
    fun `the same local target resolves to different instants per zone`() {
        val now = at(day, LocalTime.of(7, 0))
        val paris = DailySchedule.nextOccurrence(checker, zone, now)
        val newYork = DailySchedule.nextOccurrence(
            checker, ZoneId.of("America/New_York"), now,
        )

        // Same wall-clock target, different offsets → different instants.
        assertTrue(paris != newYork)
        // ...and each lands on its own local 09:30.
        assertEquals(
            LocalDateTime.of(day, checker),
            Instant.ofEpochMilli(paris).atZone(zone).toLocalDateTime(),
        )
        assertEquals(
            LocalDateTime.of(day, checker),
            Instant.ofEpochMilli(newYork)
                .atZone(ZoneId.of("America/New_York")).toLocalDateTime(),
        )
    }

    @Test
    fun `a timezone change is corrected at the next pin`() {
        // The chain was pinned for Paris; the device moved to New York. The
        // next computed target differs, so the app-start re-anchor fires.
        val now = at(day, LocalTime.of(7, 0), ZoneId.of("America/New_York"))
        val parisReported = DailySchedule.nextOccurrence(checker, zone, now)
        val newYorkIntended = DailySchedule.nextOccurrence(
            checker, ZoneId.of("America/New_York"), now,
        )

        assertTrue(DailySchedule.shouldReanchor(ReportedNext.At(parisReported), now, newYorkIntended))
    }

    // ─── DST (America/New_York, 2026) ──────────────────────────────────────

    private val ny: ZoneId = ZoneId.of("America/New_York")
    // US DST 2026: spring forward Sun 2026-03-08, fall back Sun 2026-11-01.

    @Test
    fun `spring forward keeps the local target and moves the instant`() {
        // Target 09:30 is unaffected by the 02:00→03:00 gap, but the day is
        // only 23 hours long: the previous day's 09:30 to this day's 09:30
        // spans 23h of real time.
        val before = LocalDate.of(2026, 3, 7)
        val transition = LocalDate.of(2026, 3, 8)

        val from = at(before, LocalTime.of(9, 30), ny)
        val next = DailySchedule.nextOccurrence(checker, ny, from + 60_000L)

        assertEquals(at(transition, checker, ny), next)
        assertEquals(
            LocalDateTime.of(transition, checker),
            Instant.ofEpochMilli(next).atZone(ny).toLocalDateTime(),
        )
        assertEquals(ZoneOffset.ofHours(-4), Instant.ofEpochMilli(next).atZone(ny).offset)
        // 23-hour day: the two local 09:30 slots are only 23 real hours apart.
        assertEquals(23 * 3_600_000L, next - from)
    }

    @Test
    fun `spring forward gap times resolve forward not backward`() {
        // 02:30 does not exist on 2026-03-08 in New York — it resolves to
        // 03:30 EDT rather than to an ambiguous/earlier instant.
        val gap = DailySchedule.nextOccurrence(
            LocalTime.of(2, 30), ny, at(LocalDate.of(2026, 3, 8), LocalTime.of(0, 0), ny),
        )

        assertEquals(
            LocalDateTime.of(2026, 3, 8, 3, 30),
            Instant.ofEpochMilli(gap).atZone(ny).toLocalDateTime(),
        )
        assertEquals(ZoneOffset.ofHours(-4), Instant.ofEpochMilli(gap).atZone(ny).offset)
    }

    @Test
    fun `fall back keeps the local target on the correct side of the repeat`() {
        // 2026-11-01 has a repeated 01:00–02:00 hour; the 22:00 target is
        // well clear of it, but the day is 25 hours long.
        val transition = LocalDate.of(2026, 11, 1)
        val after = LocalDate.of(2026, 11, 2)

        val from = at(transition, LocalTime.of(10, 0), ny)
        val next = DailySchedule.nextOccurrence(
            PeriodicTarget.AUDIT_BACKFILL.localTime, ny, from,
        )

        assertEquals(at(transition, LocalTime.of(22, 0), ny), next)
        assertEquals(
            LocalDateTime.of(transition, LocalTime.of(22, 0)),
            Instant.ofEpochMilli(next).atZone(ny).toLocalDateTime(),
        )
        // 22:00 on that date is EST (UTC−5), after the 02:00 fall-back.
        assertEquals(ZoneOffset.ofHours(-5), Instant.ofEpochMilli(next).atZone(ny).offset)

        // Crossing the transition: Oct 31 22:00 EDT → Nov 1 22:00 EST is the
        // 25-hour span (the repeated hour falls inside it); the day after the
        // transition is back to 24.
        val before = LocalDate.of(2026, 10, 31)
        val previous = at(before, LocalTime.of(22, 0), ny)
        val firstAfter = DailySchedule.nextOccurrence(
            PeriodicTarget.AUDIT_BACKFILL.localTime, ny, previous + 60_000L,
        )
        assertEquals(at(transition, LocalTime.of(22, 0), ny), firstAfter)
        assertEquals(25 * 3_600_000L, firstAfter - previous)

        val following = DailySchedule.nextOccurrence(
            PeriodicTarget.AUDIT_BACKFILL.localTime, ny, next + 60_000L,
        )
        assertEquals(at(after, LocalTime.of(22, 0), ny), following)
        assertEquals(24 * 3_600_000L, following - next)
    }

    // ─── Target table ──────────────────────────────────────────────────────

    @Test
    fun `the four production targets keep their clock times`() {
        assertEquals(9 * 60, PeriodicTarget.MORNING_SYNC.hour * 60 + PeriodicTarget.MORNING_SYNC.minute)
        assertEquals(9 * 60 + 30, PeriodicTarget.MISSED_SESSION_CHECKER.hour * 60 + PeriodicTarget.MISSED_SESSION_CHECKER.minute)
        assertEquals(17 * 60, PeriodicTarget.SLEEP_FINALIZATION.hour * 60 + PeriodicTarget.SLEEP_FINALIZATION.minute)
        assertEquals(22 * 60, PeriodicTarget.AUDIT_BACKFILL.hour * 60 + PeriodicTarget.AUDIT_BACKFILL.minute)
    }

    @Test
    fun `unique names round-trip through the lookup`() {
        PeriodicTarget.ALL.forEach { target ->
            assertEquals(target, PeriodicTarget.fromUniqueName(target.uniqueName))
        }
        assertEquals(null, PeriodicTarget.fromUniqueName("NoSuchWorker"))
    }
}
