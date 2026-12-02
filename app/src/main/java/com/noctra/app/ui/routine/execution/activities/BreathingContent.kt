package com.noctra.app.ui.routine.execution.activities

/**
 * BreathingContent — the 4-7-8 breath that Slow-Paced Breathing runs.
 *
 * Shared by BreathingActivityFragment (the animation) and
 * ActivityDurationOptions (cycles -> seconds), so a "10 cycles" option is
 * exactly 10 full breaths and the timer ends at the end of an exhale.
 */
object BreathingContent {
    const val INHALE_MS = 4_000L
    const val HOLD_MS = 7_000L
    const val EXHALE_MS = 8_000L

    /** One full breath: inhale 4 + hold 7 + exhale 8 = 19 seconds. */
    const val CYCLE_SECONDS = ((INHALE_MS + HOLD_MS + EXHALE_MS) / 1000L).toInt()
}
