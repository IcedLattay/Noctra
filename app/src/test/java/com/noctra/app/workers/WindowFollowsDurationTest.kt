package com.noctra.app.workers

import com.noctra.app.data.model.Activity
import com.noctra.app.domain.routine.RoutineDurations
import com.noctra.app.utils.RoutineWindowProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * AC: changing a duration recalculates the total, and the routine window and
 * the wind-down alarm move to match (window opens at bedtime − total).
 */
class WindowFollowsDurationTest {

    private fun breathing(picked: Int?) = Activity(
        "b", "Slow-Paced Breathing", "", "", "PHYS", 5, "", 1, selectedDurationSeconds = picked
    )
    private val reading = Activity("r", "Reading", "", "", "PHYS", 15, "", 7)

    private val afternoon = LocalDateTime.of(2026, 12, 2, 15, 0)

    @Test
    fun `wind-down alarm moves when a duration changes`() {
        val short = RoutineDurations.totalMinutesOf(listOf(breathing(95), reading))  // 995 s -> 17
        val long = RoutineDurations.totalMinutesOf(listOf(breathing(380), reading))  // 1280 s -> 22
        assertEquals(17, short)
        assertEquals(22, long)

        val shortAlarm = WindDownNotificationScheduler.computeNextTrigger("22:00", short, afternoon)
        val longAlarm = WindDownNotificationScheduler.computeNextTrigger("22:00", long, afternoon)
        assertEquals(LocalDateTime.of(2026, 12, 2, 21, 43), shortAlarm)
        assertEquals(LocalDateTime.of(2026, 12, 2, 21, 38), longAlarm)
    }

    @Test
    fun `rounding up opens the window early, never late`() {
        // Breathing Standard = 190 s = 3 min 10 s -> total 4 -> opens 21:56, not 21:57.
        val total = RoutineDurations.totalMinutesOf(listOf(breathing(190)))
        assertEquals(4, total)
        assertEquals(
            LocalDateTime.of(2026, 12, 2, 21, 56),
            WindDownNotificationScheduler.computeNextTrigger("22:00", total, afternoon)
        )
        assertTrue(RoutineWindowProvider.isTimeInWindow(LocalTime.of(21, 56), "22:00", total))
        assertFalse(RoutineWindowProvider.isTimeInWindow(LocalTime.of(21, 55), "22:00", total))
    }

    @Test
    fun `routine window open time follows the new total`() {
        val short = RoutineDurations.totalMinutesOf(listOf(breathing(95), reading))  // 17
        val long = RoutineDurations.totalMinutesOf(listOf(breathing(380), reading))  // 22
        val at2140 = LocalTime.of(21, 40)
        assertFalse(RoutineWindowProvider.isTimeInWindow(at2140, "22:00", short))
        assertTrue(RoutineWindowProvider.isTimeInWindow(at2140, "22:00", long))
    }

    @Test
    fun `window follows the total across midnight`() {
        val total = RoutineDurations.totalMinutesOf(listOf(breathing(380), reading)) // 22
        assertEquals(
            LocalDateTime.of(2026, 12, 2, 23, 53),
            WindDownNotificationScheduler.computeNextTrigger("00:15", total, afternoon)
        )
        assertTrue(RoutineWindowProvider.isTimeInWindow(LocalTime.of(23, 53), "00:15", total))
        assertFalse(RoutineWindowProvider.isTimeInWindow(LocalTime.of(23, 52), "00:15", total))
    }

    // --- FR-1.3 regression tests ---

    private fun step(seconds: Int) = breathing(seconds)

    private fun inWindow(hour: Int, minute: Int, bedtime: String, total: Int) =
        RoutineWindowProvider.isTimeInWindow(LocalTime.of(hour, minute), bedtime, total)

    @Test
    fun `window runs from bedtime minus total to 60 minutes after bedtime`() {
        val total = RoutineDurations.totalMinutesOf(listOf(step(190), step(160), step(279))) // 629 s
        assertEquals(11, total)
        assertEquals(
            LocalDateTime.of(2026, 12, 2, 21, 49),
            WindDownNotificationScheduler.computeNextTrigger("22:00:00", total, afternoon)
        )
        assertFalse(inWindow(21, 48, "22:00:00", total))
        assertTrue(inWindow(21, 49, "22:00:00", total))
        assertTrue(inWindow(23, 0, "22:00:00", total))
        assertFalse(inWindow(23, 1, "22:00:00", total))
    }

    @Test
    fun `bedtime after midnight opens the window the evening before`() {
        assertEquals(
            LocalDateTime.of(2026, 12, 2, 23, 45),
            WindDownNotificationScheduler.computeNextTrigger("00:30", 45, afternoon)
        )
        assertFalse(inWindow(23, 44, "00:30", 45))
        assertTrue(inWindow(23, 45, "00:30", 45))
        assertTrue(inWindow(0, 0, "00:30", 45))
        assertTrue(inWindow(1, 30, "00:30", 45))
        assertFalse(inWindow(1, 31, "00:30", 45))
    }

    @Test
    fun `window that opens before midnight can close after it`() {
        assertFalse(inWindow(23, 18, "23:30", 11))
        assertTrue(inWindow(23, 19, "23:30", 11))
        assertTrue(inWindow(0, 0, "23:30", 11))
        assertTrue(inWindow(0, 30, "23:30", 11))
        assertFalse(inWindow(0, 31, "23:30", 11))
    }

    @Test
    fun `alarm goes to tomorrow once today's opening time has arrived`() {
        val atOpening = LocalDateTime.of(2026, 12, 2, 21, 49)
        assertEquals(
            LocalDateTime.of(2026, 12, 3, 21, 49),
            WindDownNotificationScheduler.computeNextTrigger("22:00", 11, atOpening)
        )
    }
}
