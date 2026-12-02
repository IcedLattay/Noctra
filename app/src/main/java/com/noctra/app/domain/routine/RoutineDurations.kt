package com.noctra.app.domain.routine

import com.noctra.app.data.model.Activity

/**
 * RoutineDurations — the routine's total length (FR-1.2).
 *
 * The total is the sum of every step's seconds, rounded UP to whole minutes.
 * The routine window opens at target bedtime minus this total, so rounding up
 * opens it slightly early (safe); rounding down could open it late and let
 * the routine run past bedtime.
 *
 * The 15-second "get ready" countdown and the 5-second countdown between
 * activities are not part of the total, as before.
 *
 * A routine saved before durations were selectable has no stored seconds, so
 * each step uses its library default and the total equals the old sum.
 */
object RoutineDurations {

    fun totalSeconds(stepSeconds: List<Int>): Int = stepSeconds.sum()

    fun totalMinutes(stepSeconds: List<Int>): Int = (totalSeconds(stepSeconds) + 59) / 60

    fun totalMinutesOf(activities: List<Activity>): Int =
        totalMinutes(activities.map { it.durationSeconds })
}
