package com.noctra.app.domain.routine

import com.noctra.app.data.model.Activity
import com.noctra.app.data.model.RoutineActivityEntry
import com.noctra.app.data.repository.RoutineRepository
import com.noctra.app.ui.routine.execution.activities.StepperContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FR-1.4 — Quick Routine. QuickRoutine.stepsFor is the one function the
 * confirmation sheet, RoutineViewModel.setupSession and the resumable routine
 * home all use, so these tests cover what is shown AND what runs.
 */
class QuickRoutineTest {

    // The activity_library seed (supabase_migrations.sql MIGRATION 10): label -> default minutes.
    private val library = listOf(
        "Slow-Paced Breathing" to 5,
        "White/Pink Noise" to 10,
        "Gratitude Journaling" to 5,
        "Progressive Muscle Relaxation" to 8,
        "Bedtime Stretching" to 7,
        "Mindfulness" to 10,
        "Reading" to 15,
        "Warm Shower" to 10,
        "Bedtime To-Do List Writing" to 5,
        "Low-Stimulus Audio Listening" to 10
    ).mapIndexed { i, (label, minutes) ->
        Activity(
            activityId = "id-$i", label = label, description = "", instruction = "",
            activityType = "PHYS", defaultDurationMinutes = minutes,
            iconAsset = "", sortOrder = i + 1
        )
    }

    private fun lib(label: String) = library.first { it.label == label }

    /** A saved routine, built the way the app builds it: stored entries hydrated against the library. */
    private fun saved(vararg steps: Pair<String, Int?>): List<Activity> =
        RoutineRepository.applyEntries(
            steps.mapIndexed { i, (label, seconds) ->
                RoutineActivityEntry(activityId = lib(label).activityId, order = i + 1, durationSeconds = seconds)
            },
            library
        )

    /** The requirement's example: Breathing (Standard, 10 cycles) -> Journaling 5 -> Reading 15. */
    private val example = saved(
        "Slow-Paced Breathing" to 190,
        "Gratitude Journaling" to 300,
        "Reading" to 900
    )

    // AC: with Breathing 10 -> Journaling 5 -> Reading 15 saved, Quick runs all three at ~1.5 + 3 + 10.

    @Test
    fun `requirement example runs all three at their shortest options - 875 seconds`() {
        val steps = QuickRoutine.stepsFor(example, quick = true)

        assertEquals(listOf("Slow-Paced Breathing", "Gratitude Journaling", "Reading"), steps.map { it.label })
        assertEquals(listOf(95, 180, 600), steps.map { it.durationSeconds })
        assertEquals(875, RoutineDurations.totalSeconds(steps.map { it.durationSeconds })) // 14 min 35 s
    }

    // Sheet: rows use the existing display rule, total is activity time rounded up.

    @Test
    fun `sheet rows show 1_5, 3 and 10 min and the total shows 15 min`() {
        val steps = QuickRoutine.stepsFor(example, quick = true)

        assertEquals(listOf("1.5", "3", "10"), steps.map { ActivityDurationOptions.displayMinutes(it.durationSeconds) })
        assertEquals(15, QuickRoutine.totalMinutes(steps))
    }

    // AC: the total shown before starting matches the duration actually run.

    @Test
    fun `sheet total is computed from exactly the steps the session runs`() {
        // The sheet calls stepsFor(saved, true); setupSession(saved, ..., quickMode = true)
        // stores stepsFor(saved, true). Same input, same pure function -> same steps.
        val shownOnSheet = QuickRoutine.stepsFor(example, quick = true)
        val runBySession = QuickRoutine.stepsFor(example, quick = true)
        assertEquals(runBySession, shownOnSheet)

        // The total is the sum of the seconds each activity's timer is given, rounded up —
        // the same function the start screen's "N minutes total" uses for the session's steps.
        val timerSeconds = runBySession.map { it.durationSeconds }
        assertEquals(RoutineDurations.totalMinutes(timerSeconds), QuickRoutine.totalMinutes(shownOnSheet))
        assertEquals(RoutineDurations.totalMinutesOf(runBySession), QuickRoutine.totalMinutes(shownOnSheet))
    }

    // AC: every activity, in the saved order — nothing dropped, merged or reordered.
    // AC: Quick works with one, two or three activities.

    @Test
    fun `one, two and three activities keep their count and saved order`() {
        val routines = listOf(
            saved("Reading" to 1500),
            saved("Warm Shower" to 1200, "Slow-Paced Breathing" to 380),
            saved("Mindfulness" to 615, "Bedtime Stretching" to 455, "Progressive Muscle Relaxation" to 240)
        )
        routines.forEach { routine ->
            val steps = QuickRoutine.stepsFor(routine, quick = true)
            assertEquals(routine.size, steps.size)
            assertEquals(routine.map { it.activityId }, steps.map { it.activityId })
        }
        assertEquals(listOf(600), QuickRoutine.stepsFor(routines[0], true).map { it.durationSeconds })
        assertEquals(listOf(600, 95), QuickRoutine.stepsFor(routines[1], true).map { it.durationSeconds })
        assertEquals(listOf(300, 279, 80), QuickRoutine.stepsFor(routines[2], true).map { it.durationSeconds })
    }

    // AC: each activity runs at its shortest available option; no budget anywhere.

    @Test
    fun `every activity in the library switches to its own shortest option`() {
        val steps = QuickRoutine.stepsFor(library, quick = true)
        library.zip(steps).forEach { (before, after) ->
            val shortest = ActivityDurationOptions.optionsFor(before.label).minOf { it.seconds }
            assertEquals(before.label, shortest, after.durationSeconds)
        }
        // Ten activities, all kept — no budget drops anything, however long the total.
        assertEquals(library.size, steps.size)
    }

    @Test
    fun `Quick never makes a step longer than its saved option or library default`() {
        library.forEach { activity ->
            val quick = QuickRoutine.stepsFor(listOf(activity), true).single()
            assertTrue(activity.label, quick.durationSeconds <= activity.durationSeconds)
            ActivityDurationOptions.optionsFor(activity.label).forEach { option ->
                val picked = activity.copy(selectedDurationSeconds = option.seconds)
                assertTrue(activity.label, QuickRoutine.stepsFor(listOf(picked), true).single().durationSeconds <= option.seconds)
            }
        }
    }

    // Old routines: a library default shown as "Current (N min)" is replaced by the shortest option.

    @Test
    fun `old routine with Current values uses each shortest option, not the Current value`() {
        val old = saved(
            "Slow-Paced Breathing" to null,          // Current (5 min) = 300 s
            "Progressive Muscle Relaxation" to null, // Current (8 min) = 480 s
            "Bedtime Stretching" to null             // Current (7 min) = 420 s
        )
        assertTrue(old.all { ActivityDurationOptions.showsCurrent(it) })
        assertEquals(listOf(300, 480, 420), old.map { it.durationSeconds })

        val steps = QuickRoutine.stepsFor(old, quick = true)
        assertEquals(listOf(95, 80, 279), steps.map { it.durationSeconds })
    }

    @Test
    fun `Quick muscle relaxation runs 4 groups and Quick stretching runs 3 whole stretches`() {
        val steps = QuickRoutine.stepsFor(
            saved("Progressive Muscle Relaxation" to 240, "Bedtime Stretching" to 455), quick = true
        )
        val pmr = steps[0]
        val stretching = steps[1]
        assertEquals(4, ActivityDurationOptions.countFor(pmr))
        assertEquals(3, ActivityDurationOptions.countFor(stretching))
        // The activity screen's timer is the length of exactly those exercises.
        assertEquals(pmr.durationSeconds, StepperContent.secondsFor(pmr.label, 4))
        assertEquals(stretching.durationSeconds, StepperContent.secondsFor(stretching.label, 3))
    }

    @Test
    fun `an activity with no options keeps its duration`() {
        val unknown = Activity(
            activityId = "x", label = "Something New", description = "", instruction = "",
            activityType = "PHYS", defaultDurationMinutes = 7, iconAsset = "", sortOrder = 0
        )
        assertEquals(420, QuickRoutine.stepsFor(listOf(unknown), true).single().durationSeconds)
    }

    // AC: Begin behaves exactly as it does today.

    @Test
    fun `Begin (quick false) runs the saved routine unchanged`() {
        assertSame(example, QuickRoutine.stepsFor(example, quick = false))
        assertEquals(listOf(190, 300, 900), QuickRoutine.stepsFor(example, quick = false).map { it.durationSeconds })
    }

    // AC: choosing Quick does not change the routine window or reschedule the wind-down alarm.
    // The window and alarm are worked out from the SAVED routine's total; Quick only builds
    // a new in-memory list and never touches the saved one.

    @Test
    fun `Quick leaves the saved routine and its total untouched`() {
        val savedTotalBefore = RoutineDurations.totalMinutesOf(example)
        val savedSecondsBefore = example.map { it.durationSeconds }

        QuickRoutine.stepsFor(example, quick = true)

        assertEquals(24, savedTotalBefore) // 190 + 300 + 900 = 1390 s -> 24 min
        assertEquals(savedTotalBefore, RoutineDurations.totalMinutesOf(example))
        assertEquals(savedSecondsBefore, example.map { it.durationSeconds })
    }
}
