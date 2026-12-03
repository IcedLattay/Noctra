package com.noctra.app.domain.routine

import com.noctra.app.data.model.Activity
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutineDurationsTest {

    private fun activity(label: String, defaultMinutes: Int, picked: Int? = null) = Activity(
        activityId = label, label = label, description = "", instruction = "",
        activityType = "PHYS", defaultDurationMinutes = defaultMinutes,
        iconAsset = "", sortOrder = 0, selectedDurationSeconds = picked
    )

    // AC: the window calculation rounds the total UP.

    @Test
    fun `total rounds up to whole minutes`() {
        assertEquals(4, RoutineDurations.totalMinutes(listOf(190)))        // 3 min 10 s -> 4
        assertEquals(3, RoutineDurations.totalMinutes(listOf(180)))        // exact stays
        assertEquals(1, RoutineDurations.totalMinutes(listOf(1)))
        assertEquals(0, RoutineDurations.totalMinutes(emptyList()))
        // Breathing Short + Journaling 3 + Reading 10 = 95 + 180 + 600 = 875 s -> 15
        assertEquals(15, RoutineDurations.totalMinutes(listOf(95, 180, 600)))
    }

    // AC: changing a duration recalculates total_duration_minutes.

    @Test
    fun `changing one step's duration changes the total`() {
        val before = listOf(activity("Slow-Paced Breathing", 5, picked = 95), activity("Reading", 15))
        val after = listOf(activity("Slow-Paced Breathing", 5, picked = 380), activity("Reading", 15))
        assertEquals(17, RoutineDurations.totalMinutesOf(before)) // 95 + 900 = 995 s
        assertEquals(22, RoutineDurations.totalMinutesOf(after))  // 380 + 900 = 1280 s
    }

    // AC: an old routine behaves exactly as today (total = sum of library defaults).

    @Test
    fun `old routine total equals the sum of library defaults`() {
        val old = listOf(
            activity("Slow-Paced Breathing", 5),
            activity("Progressive Muscle Relaxation", 8),
            activity("Bedtime Stretching", 7)
        )
        assertEquals(5 + 8 + 7, RoutineDurations.totalMinutesOf(old))
    }

    @Test
    fun `countdowns are not part of the total`() {
        // Three 5-minute steps: exactly 15, nothing added for the 15 s
        // get-ready countdowns or the 5 s transitions.
        val steps = listOf(activity("Gratitude Journaling", 5), activity("Bedtime To-Do List Writing", 5), activity("Reading", 5))
        assertEquals(15, RoutineDurations.totalMinutesOf(steps))
    }
}
