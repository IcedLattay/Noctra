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
}
