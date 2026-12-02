package com.noctra.app.domain.routine

import com.noctra.app.data.model.Activity
import com.noctra.app.ui.routine.execution.activities.BreathingContent
import com.noctra.app.ui.routine.execution.activities.StepperContent
import kotlin.math.roundToInt

/**
 * One duration the user can pick for an activity (FR-1.2).
 *
 * @param name    option name ("Standard"), or null for plain-minute options
 * @param detail  the amount in the activity's own unit ("10 cycles"), or null
 * @param count   how many exercises to run, for PMR / Stretching only
 * @param seconds the running time stored on the activity_sequence entry
 */
data class DurationOption(
    val name: String?,
    val detail: String?,
    val count: Int?,
    val seconds: Int
) {
    /** Sequencing-row text: "Standard (3 min)", "Full track (10 min)" or "5 min". */
    val rowText: String
        get() {
            val minutes = "${ActivityDurationOptions.displayMinutes(seconds)} min"
            return if (name == null) minutes else "$name ($minutes)"
        }

    /** Picker text: "Standard · 10 cycles (3 min)". */
    val pickerText: String
        get() = if (detail == null) rowText
        else "$name · $detail (${ActivityDurationOptions.displayMinutes(seconds)} min)"
}

/** One line in the duration picker. [seconds] null = keep the library default ("Current"). */
data class DurationChoice(val text: String, val seconds: Int?, val selected: Boolean)

/**
 * ActivityDurationOptions — the preset durations each activity offers (FR-1.2).
 *
 * The option sets live here in the app code, not in the activity_library seed:
 * storing them in the seed would need a new column, which is a second database
 * migration, and quick_mode (FR-1.4) is the only migration in the refactor.
 * Their lengths also come from the app's own content (the breath cycle, the
 * PMR and stretching step tables, the audio file lengths), so keeping them
 * next to that content stops the two from drifting apart.
 *
 * Keyed by the exact activity_library label, like the rest of the app.
 * An activity with no entry has no options; it keeps its library default.
 */
object ActivityDurationOptions {

    const val LABEL_BREATHING = "Slow-Paced Breathing"
    const val LABEL_GRATITUDE = "Gratitude Journaling"
    const val LABEL_TODO = "Bedtime To-Do List Writing"
    const val LABEL_READING = "Reading"
    const val LABEL_WARM_SHOWER = "Warm Shower"
    const val LABEL_WHITE_PINK_NOISE = "White/Pink Noise"
    const val LABEL_MINDFULNESS = "Mindfulness"
    const val LABEL_LOW_STIMULUS = "Low-Stimulus Audio Listening"

    /**
     * Real length of each audio file in res/raw, in whole seconds rounded
     * down, so "Full track" never runs past the end of the file.
     * Measured from the files (constant 192 kbps MP3, 44.1 kHz):
     *   whitenoiseaudio.mp3  599.8 s
     *   natureaudio.mp3      615.7 s
     *   meditationaudio.mp3  627.6 s
     * Re-measure if a file is replaced.
     */
    val AUDIO_TRACK_SECONDS: Map<String, Int> = mapOf(
        LABEL_WHITE_PINK_NOISE to 599,
        LABEL_MINDFULNESS to 615,
        LABEL_LOW_STIMULUS to 627
    )

    private fun minutes(vararg mins: Int) =
        mins.map { DurationOption(name = null, detail = null, count = null, seconds = it * 60) }

    private fun breathing(name: String, cycles: Int) =
        DurationOption(name, "$cycles cycles", null, cycles * BreathingContent.CYCLE_SECONDS)

    private fun pmr(name: String, groups: Int) =
        DurationOption(name, "$groups muscle groups", groups,
            StepperContent.secondsFor(StepperContent.LABEL_PMR, groups))

    private fun stretching(name: String, stretches: Int) =
        DurationOption(name, "$stretches stretches", stretches,
            StepperContent.secondsFor(StepperContent.LABEL_STRETCHING, stretches))

    private fun audio(label: String) = listOf(
        DurationOption(null, null, null, 5 * 60),
        DurationOption("Full track", null, null, AUDIO_TRACK_SECONDS.getValue(label))
    )

    private val OPTIONS: Map<String, List<DurationOption>> = mapOf(
        LABEL_BREATHING to listOf(
            breathing("Short", 5), breathing("Standard", 10), breathing("Long", 20)
        ),
        // 5 muscle groups exist; 8 and 12 loop back through them in order.
        StepperContent.LABEL_PMR to listOf(
            pmr("Quick", 4), pmr("Standard", 8), pmr("Long", 12)
        ),
        // Whole stretches only — a stretch is never cut short.
        StepperContent.LABEL_STRETCHING to listOf(
            stretching("Quick", 3), stretching("Full", 5)
        ),
        LABEL_GRATITUDE to minutes(3, 5, 10),
        LABEL_TODO to minutes(3, 5, 10),
        LABEL_READING to minutes(10, 15, 25),
        // The user leaves the app to shower; its audio loops, so it is not capped.
        LABEL_WARM_SHOWER to minutes(10, 15, 20),
        // No "10 min": every file is about 10 minutes, so it would repeat Full track.
        LABEL_WHITE_PINK_NOISE to audio(LABEL_WHITE_PINK_NOISE),
        LABEL_MINDFULNESS to audio(LABEL_MINDFULNESS),
        LABEL_LOW_STIMULUS to audio(LABEL_LOW_STIMULUS)
    )

    /** The authored options for an activity, shortest first. Empty if it has none. */
    fun optionsFor(label: String): List<DurationOption> = OPTIONS[label].orEmpty()

    fun hasOptions(label: String): Boolean = optionsFor(label).isNotEmpty()

    /** The shortest option (what Quick Routine will use, FR-1.4). */
    fun shortest(label: String): DurationOption? = optionsFor(label).minByOrNull { it.seconds }

    /** The option whose length is exactly [seconds], or null. */
    fun optionFor(label: String, seconds: Int): DurationOption? =
        optionsFor(label).firstOrNull { it.seconds == seconds }

    /** How many exercises PMR / Stretching should run, or null for the full list once. */
    fun countFor(activity: Activity): Int? =
        activity.selectedDurationSeconds?.let { optionFor(activity.label, it)?.count }

    /**
     * Minutes for display: nearest half minute under 2 minutes, otherwise the
     * nearest whole minute (95 s -> "1.5", 190 s -> "3"). Display only — the
     * routine total always rounds up (see RoutineDurations).
     */
    fun displayMinutes(seconds: Int): String {
        if (seconds < 120) {
            val halves = (seconds / 30.0).roundToInt()
            return if (halves % 2 == 0) "${halves / 2}" else "${halves / 2}.5"
        }
        return "${(seconds / 60.0).roundToInt()}"
    }

    fun currentText(seconds: Int): String = "Current (${displayMinutes(seconds)} min)"

    /**
     * True when the activity has no picked duration and its library default
     * is not one of its options (Breathing 5, PMR 8, Stretching 7 min). The
     * picker then offers an extra, already-selected "Current (N min)" choice.
     */
    fun showsCurrent(activity: Activity): Boolean =
        activity.selectedDurationSeconds == null &&
            hasOptions(activity.label) &&
            optionFor(activity.label, activity.defaultDurationMinutes * 60) == null

    /** Duration text on the sequencing row. */
    fun rowText(activity: Activity): String {
        val seconds = activity.durationSeconds
        if (showsCurrent(activity)) return currentText(seconds)
        return optionFor(activity.label, seconds)?.rowText
            ?: "${displayMinutes(seconds)} min"
    }

    /** Every line the picker shows, with the active one marked. Empty = no picker. */
    fun choicesFor(activity: Activity): List<DurationChoice> {
        val options = optionsFor(activity.label)
        if (options.isEmpty()) return emptyList()
        val choices = mutableListOf<DurationChoice>()
        if (showsCurrent(activity)) {
            choices += DurationChoice(currentText(activity.durationSeconds), null, selected = true)
        }
        options.forEach { option ->
            choices += DurationChoice(
                option.pickerText, option.seconds,
                selected = option.seconds == activity.durationSeconds && !showsCurrent(activity)
            )
        }
        return choices
    }
}
