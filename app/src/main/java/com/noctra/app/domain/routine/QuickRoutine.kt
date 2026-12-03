package com.noctra.app.domain.routine

import com.noctra.app.data.model.Activity

/**
 * QuickRoutine — the steps a Quick Routine runs (FR-1.4).
 *
 * Quick runs EVERY saved activity, in the saved order, each at its shortest
 * duration option. Nothing is dropped, merged or reordered, and there is no
 * time budget. The saved routine itself is never changed, so the routine
 * window and the wind-down alarm (both worked out from the saved total) stay
 * where they are.
 *
 * This is the one place the Quick run is built. The confirmation sheet on the
 * routine home, RoutineViewModel.setupSession, and the routine home while a
 * Quick session can be resumed all call it, so the list and total the user
 * sees are exactly the steps that run.
 */
object QuickRoutine {

    /**
     * The steps to run. [quick] false (Begin) returns [saved] unchanged.
     * [quick] true switches each step to its activity's shortest option,
     * whatever was saved for it — including an old library default shown as
     * "Current (N min)". An activity with no options keeps its duration.
     */
    fun stepsFor(saved: List<Activity>, quick: Boolean): List<Activity> {
        if (!quick) return saved
        return saved.map { activity ->
            val shortest = ActivityDurationOptions.shortest(activity.label)
            if (shortest == null) activity
            else activity.copy(selectedDurationSeconds = shortest.seconds)
        }
    }

    /**
     * Total shown before a Quick run: activity time only, rounded UP to whole
     * minutes — the same rule as every other routine total. The 15-second
     * get-ready before each activity and the 5-second transitions are not
     * counted; the sheet says so in a line under the total.
     */
    fun totalMinutes(steps: List<Activity>): Int = RoutineDurations.totalMinutesOf(steps)
}
