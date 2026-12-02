package com.noctra.app.analytics

import com.noctra.app.data.model.SleepRecord
import com.noctra.app.domain.usecase.BedtimeAdherenceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/**
 * FR-4.4 regression tests — NO_DATA honesty baseline.
 *
 * These tests pin down that a night with no sleep data renders as a
 * distinct absence and is never coerced into a pass, a zero-length bar,
 * or a fabricated sleep score. This baseline must hold before Wave 3
 * (FR-3.1, FR-3.2, FR-4.3) touches analytics.
 */
class BedtimeAdherenceCalculatorTest {

    private val oct15: LocalDate = LocalDate.of(2026, 10, 15)
    private val oct16: LocalDate = LocalDate.of(2026, 10, 16)
    private val oct17: LocalDate = LocalDate.of(2026, 10, 17)
    private val targetBedtime: LocalTime = LocalTime.of(22, 0) // 10:00 PM

    // ── classify: single night ──────────────────────────────────────

    @Test
    fun `null sleep onset time classifies as NO_DATA, never coerced`() {
        val result = BedtimeAdherenceCalculator().classify(oct16, targetBedtime, null)

        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, result.adherence)
        assertEquals(null, result.delayMinutes)
    }

    @Test
    fun `blank sleep onset time classifies as NO_DATA`() {
        val result = BedtimeAdherenceCalculator().classify(oct16, targetBedtime, "")

        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, result.adherence)
        assertEquals(null, result.delayMinutes)
    }

    @Test
    fun `null target bedtime classifies as NO_DATA even with onset time present`() {
        val result = BedtimeAdherenceCalculator().classify(oct16, null, "2026-10-16T02:30:00Z")

        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, result.adherence)
        assertEquals(null, result.delayMinutes)
    }

    @Test
    fun `unparseable onset time classifies as NO_DATA`() {
        val result = BedtimeAdherenceCalculator().classify(oct16, targetBedtime, "not-a-timestamp")

        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, result.adherence)
        assertEquals(null, result.delayMinutes)
    }

    @Test
    fun `NO_DATA is never coerced into ADHERENT`() {
        // Missing onset means NO_DATA regardless of target bedtime.
        val result = BedtimeAdherenceCalculator().classify(oct16, targetBedtime, null)

        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, result.adherence)
        assertNotEquals(BedtimeAdherenceCalculator.Adherence.ADHERENT, result.adherence)
    }

    // ── classifyWeek: seven-day window ──────────────────────────────

    @Test
    fun `classifyWeek returns NO_DATA for a date with no SleepRecord`() {
        val records = emptyList<SleepRecord>()
        val week = BedtimeAdherenceCalculator().classifyWeek(oct15, targetBedtime, records)

        assertEquals(7, week.size)
        week.forEach { night ->
            assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, night.adherence)
            assertEquals(null, night.delayMinutes)
        }
    }

    @Test
    fun `classifyWeek returns NO_DATA for a date whose record has null onset`() {
        val records = listOf(
            SleepRecord(
                id = "rec-1",
                userId = "user-1",
                sessionDate = oct16.toString(),
                sleepOnsetTime = null,
                compositeScore = null
            )
        )
        val week = BedtimeAdherenceCalculator().classifyWeek(oct15, targetBedtime, records)

        val oct16Result = week.find { it.date == oct16 }
        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, oct16Result?.adherence)
        assertEquals(null, oct16Result?.delayMinutes)
    }

    @Test
    fun `classifyWeek distinguishes NO_DATA from a classified night within the same week`() {
        val adherentOnset = "2026-10-15T22:15:00Z" // 15 min after 22:00 target
        val records = listOf(
            SleepRecord(
                id = "rec-1",
                userId = "user-1",
                sessionDate = oct15.toString(),
                sleepOnsetTime = adherentOnset,
                compositeScore = 85
            )
        )
        val week = BedtimeAdherenceCalculator().classifyWeek(oct15, targetBedtime, records)

        val oct15Result = week.find { it.date == oct15 }
        // Has data → must NOT be NO_DATA (classification may vary by timezone,
        // but it must never be coerced to absence when a record exists).
        assertNotEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, oct15Result?.adherence)

        // Oct 16 has no record → NO_DATA, never coerced to a pass.
        val oct16Result = week.find { it.date == oct16 }
        assertEquals(BedtimeAdherenceCalculator.Adherence.NO_DATA, oct16Result?.adherence)
    }
}
