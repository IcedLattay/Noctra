package com.noctra.app.domain.routine

import com.noctra.app.data.model.Activity
import com.noctra.app.ui.routine.execution.activities.StepperContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityDurationOptionsTest {

    private fun activity(label: String, defaultMinutes: Int, picked: Int? = null) = Activity(
        activityId = label, label = label, description = "", instruction = "",
        activityType = "PHYS", defaultDurationMinutes = defaultMinutes,
        iconAsset = "", sortOrder = 0, selectedDurationSeconds = picked
    )

    private fun seconds(label: String) = ActivityDurationOptions.optionsFor(label).map { it.seconds }
    private fun rows(label: String) = ActivityDurationOptions.optionsFor(label).map { it.rowText }

    // AC: opening the duration control shows only that activity's authored options.

    @Test
    fun `every activity offers exactly its authored options`() {
        assertEquals(listOf(95, 190, 380), seconds("Slow-Paced Breathing"))
        assertEquals(listOf(80, 160, 240), seconds("Progressive Muscle Relaxation"))
        assertEquals(listOf(279, 455), seconds("Bedtime Stretching"))
        assertEquals(listOf(180, 300, 600), seconds("Gratitude Journaling"))
        assertEquals(listOf(180, 300, 600), seconds("Bedtime To-Do List Writing"))
        assertEquals(listOf(600, 900, 1500), seconds("Reading"))
        assertEquals(listOf(600, 900, 1200), seconds("Warm Shower"))
        assertEquals(listOf(300, 599), seconds("White/Pink Noise"))
        assertEquals(listOf(300, 615), seconds("Mindfulness"))
        assertEquals(listOf(300, 627), seconds("Low-Stimulus Audio Listening"))
    }

    @Test
    fun `picker lists only the authored options when the current duration is one of them`() {
        val choices = ActivityDurationOptions.choicesFor(activity("Slow-Paced Breathing", 5, picked = 190))
        assertEquals(
            listOf(
                "Short · 5 cycles (1.5 min)",
                "Standard · 10 cycles (3 min)",
                "Long · 20 cycles (6 min)"
            ),
            choices.map { it.text }
        )
        assertTrue(choices.all { it.seconds != null })
        assertEquals(listOf(false, true, false), choices.map { it.selected })
    }

    @Test
    fun `an activity with no authored options has no picker`() {
        assertTrue(ActivityDurationOptions.choicesFor(activity("Something New", 5)).isEmpty())
        assertFalse(ActivityDurationOptions.hasOptions("Something New"))
        assertEquals("5 min", ActivityDurationOptions.rowText(activity("Something New", 5)))
    }

    // AC: selecting Standard for Breathing renders the row as "Breathing · Standard (3 min)".

    @Test
    fun `breathing standard renders as Standard (3 min) on the row`() {
        val breathing = activity("Slow-Paced Breathing", 5, picked = 190)
        assertEquals("Standard (3 min)", ActivityDurationOptions.rowText(breathing))
        assertEquals(
            "Slow-Paced Breathing · Standard (3 min)",
            "${breathing.label} · ${ActivityDurationOptions.rowText(breathing)}"
        )
    }

    @Test
    fun `row texts for every option set`() {
        assertEquals(listOf("Short (1.5 min)", "Standard (3 min)", "Long (6 min)"), rows("Slow-Paced Breathing"))
        assertEquals(listOf("Quick (1.5 min)", "Standard (3 min)", "Long (4 min)"), rows("Progressive Muscle Relaxation"))
        assertEquals(listOf("Quick (5 min)", "Full (8 min)"), rows("Bedtime Stretching"))
        assertEquals(listOf("3 min", "5 min", "10 min"), rows("Gratitude Journaling"))
        assertEquals(listOf("5 min", "Full track (10 min)"), rows("White/Pink Noise"))
    }

    // AC: a cycle-based option stores its value in seconds.

    @Test
    fun `cycle-based options are whole 19-second breaths in seconds`() {
        ActivityDurationOptions.optionsFor("Slow-Paced Breathing").forEach {
            assertEquals(0, it.seconds % 19)
        }
    }

    // PMR: 4 / 8 / 12 muscle groups, looping back through the 5 groups.

    @Test
    fun `PMR goes through the 5 groups in order and loops back to the first`() {
        fun ids(count: Int) = StepperContent.stepsFor("Progressive Muscle Relaxation", count).map { it.stepId }
        val g = listOf("hands", "arms", "feet", "eyebrows", "eyes")
        assertEquals(listOf(g[0], g[1], g[2], g[3]), ids(4))
        assertEquals(listOf(g[0], g[1], g[2], g[3], g[4], g[0], g[1], g[2]), ids(8))
        assertEquals(g + g + listOf(g[0], g[1]), ids(12))
    }

    @Test
    fun `PMR option seconds come from the real 20-second group length`() {
        StepperContent.PMR_GROUPS.forEach { assertEquals(20, StepperContent.secondsOf(it)) }
        ActivityDurationOptions.optionsFor("Progressive Muscle Relaxation").forEach {
            assertEquals(it.count!! * 20, it.seconds)
        }
    }

    // Reworded AC: every Stretching option runs whole stretches; no stretch is cut short.

    @Test
    fun `every stretching option runs whole stretches and none is cut short`() {
        val full = StepperContent.STRETCHES
        ActivityDurationOptions.optionsFor("Bedtime Stretching").forEach { option ->
            val steps = StepperContent.stepsFor("Bedtime Stretching", option.count)
            // Whole, unmodified stretches from the start of the list, no repeats.
            assertEquals(full.take(option.count!!), steps)
            // The option's seconds are exactly the sum of those whole stretches.
            assertEquals(steps.sumOf { StepperContent.secondsOf(it) }, option.seconds)
        }
        assertEquals(listOf(3, 5), ActivityDurationOptions.optionsFor("Bedtime Stretching").map { it.count })
        assertEquals(455, StepperContent.secondsFor("Bedtime Stretching", null)) // all five
    }

    // AC: no audio option exceeds the media file's own length.

    @Test
    fun `no audio option is longer than its file`() {
        ActivityDurationOptions.AUDIO_TRACK_SECONDS.forEach { (label, fileSeconds) ->
            val options = ActivityDurationOptions.optionsFor(label)
            assertEquals(2, options.size)
            options.forEach { assertTrue("$label ${it.seconds}s > file ${fileSeconds}s", it.seconds <= fileSeconds) }
            assertEquals(fileSeconds, options.last().seconds) // Full track = the file's length
        }
    }

    // Old routines: a default that isn't an option shows "Current (N min)", already selected.

    @Test
    fun `an old default that is not an option shows Current, selected first`() {
        val old = activity("Slow-Paced Breathing", 5)
        assertEquals("Current (5 min)", ActivityDurationOptions.rowText(old))
        val choices = ActivityDurationOptions.choicesFor(old)
        assertEquals("Current (5 min)", choices.first().text)
        assertNull(choices.first().seconds) // keeping it writes no duration key
        assertEquals(listOf(true, false, false, false), choices.map { it.selected })

        assertEquals("Current (8 min)", ActivityDurationOptions.rowText(activity("Progressive Muscle Relaxation", 8)))
        assertEquals("Current (7 min)", ActivityDurationOptions.rowText(activity("Bedtime Stretching", 7)))
    }

    @Test
    fun `an old default that is an option selects that option without Current`() {
        val old = activity("Gratitude Journaling", 5)
        assertFalse(ActivityDurationOptions.showsCurrent(old))
        assertEquals("5 min", ActivityDurationOptions.rowText(old))
        assertEquals(listOf(false, true, false), ActivityDurationOptions.choicesFor(old).map { it.selected })
    }

    @Test
    fun `picking an option replaces Current`() {
        val picked = activity("Slow-Paced Breathing", 5, picked = 95)
        assertFalse(ActivityDurationOptions.showsCurrent(picked))
        assertEquals("Short (1.5 min)", ActivityDurationOptions.rowText(picked))
        assertEquals(3, ActivityDurationOptions.choicesFor(picked).size)
    }

    @Test
    fun `old stepper routines run the full list once and new ones run the picked count`() {
        assertNull(ActivityDurationOptions.countFor(activity("Progressive Muscle Relaxation", 8)))
        assertEquals(5, StepperContent.stepsFor("Progressive Muscle Relaxation", null).size)
        assertEquals(12, ActivityDurationOptions.countFor(activity("Progressive Muscle Relaxation", 8, picked = 240)))
        assertEquals(3, ActivityDurationOptions.countFor(activity("Bedtime Stretching", 7, picked = 279)))
    }

    @Test
    fun `shortest option per activity`() {
        assertEquals(95, ActivityDurationOptions.shortest("Slow-Paced Breathing")!!.seconds)
        assertEquals(80, ActivityDurationOptions.shortest("Progressive Muscle Relaxation")!!.seconds)
        assertEquals(279, ActivityDurationOptions.shortest("Bedtime Stretching")!!.seconds)
        assertEquals(600, ActivityDurationOptions.shortest("Reading")!!.seconds)
    }

    @Test
    fun `display minutes - half minutes under 2, whole minutes above`() {
        assertEquals("1", ActivityDurationOptions.displayMinutes(60))
        assertEquals("1.5", ActivityDurationOptions.displayMinutes(95))
        assertEquals("1.5", ActivityDurationOptions.displayMinutes(80))
        assertEquals("3", ActivityDurationOptions.displayMinutes(190))
        assertEquals("6", ActivityDurationOptions.displayMinutes(380))
        assertEquals("10", ActivityDurationOptions.displayMinutes(599))
        assertEquals("15", ActivityDurationOptions.displayMinutes(900))
    }
}
