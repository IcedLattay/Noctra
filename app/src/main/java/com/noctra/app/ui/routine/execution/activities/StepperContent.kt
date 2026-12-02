package com.noctra.app.ui.routine.execution.activities

/**
 * StepperContent — the exercise lists behind Progressive Muscle Relaxation and
 * Bedtime Stretching, and how long each one takes.
 *
 * This is the single source for both what runs (GenericTimerActivityFragment)
 * and what the duration options say (ActivityDurationOptions), so the minutes
 * a user picks always match the minutes that actually run.
 *
 * A routine can ask for a number of exercises (FR-1.2):
 *   - PMR has 5 muscle groups. A count above 5 goes through them in order and
 *     loops back to the first one, e.g. 8 = 1-2-3-4-5-1-2-3.
 *   - Stretching takes the first N stretches, each done fully. No stretch is
 *     ever cut short.
 *   - No count (a routine saved before durations were selectable) runs the
 *     full list once, exactly as before.
 */
object StepperContent {

    const val LABEL_PMR = "Progressive Muscle Relaxation"
    const val LABEL_STRETCHING = "Bedtime Stretching"

    // StepperStepConfig(id, name, instruction, images,
    //                   instructionSecs, prepSecs, executionSecs, restSecs,
    //                   frameDurationsMs (instruction visual), executionCues)
    // Drawable names are without the .png extension.

    // PMR — all static images.
    // Instructions 5s -> Execution 5s -> Releasing tension 10s. No prep. = 20s per group.
    val PMR_GROUPS: List<StepperStepConfig> = listOf(
        StepperStepConfig("hands", "Hands", "Make a fist with your hands as tight as possible for 5 seconds.", listOf("hands"), 5, 0, 5, 10),
        StepperStepConfig("arms", "Arms", "Flex your biceps of your arms as tight as you can for 5 seconds.", listOf("arm1"), 5, 0, 5, 10),
        StepperStepConfig("feet", "Feet", "Curl up your feet’s toes as tight as possible for 5 seconds.", listOf("toes"), 5, 0, 5, 10),
        StepperStepConfig("eyebrows", "Eyebrows", "Raise your brows for 5 seconds.", listOf("eyebrow"), 5, 0, 5, 10),
        StepperStepConfig("eyes", "Eyes", "Squeeze your eyes and make a tight smile for 5 seconds.", listOf("eye"), 5, 0, 5, 10)
    )

    // Bedtime Stretching.
    // Instructions (per exercise) -> Preparation 3s -> Execution 60s -> Break 15s.
    val STRETCHES: List<StepperStepConfig> = listOf(

        // Loop: left hold 2s -> left transition 0.2s -> right transition 0.2s
        //       -> right hold 2s -> right transition 0.2s -> left transition 0.2s
        // One loop = 4.8s, repeats through the 15s instruction screen.
        StepperStepConfig(
            "neck_rolls", "Neck Rolls",
            "Move your head in a slow, continuous half-circle by dropping your chin to your chest and rolling it smoothly from one shoulder to the other.",
            listOf("neckrolllefthold", "neckrolllefttransition", "neckrollrighttransition",
                "neckrollrighthold", "neckrollrighttransition", "neckrolllefttransition"),
            15, 3, 60, 15,
            listOf(2000L, 200L, 200L, 2000L, 200L, 200L)
        ),

        // Loop: up -> back -> down, 0.5s each (1.5s per roll).
        StepperStepConfig(
            "shoulder_rolls", "Shoulder Rolls",
            "Move your shoulders in a slow, continuous circle by lifting them up toward your ears, rolling them backward, and dropping them down in a smooth motion.",
            listOf("shoulderollup", "shoulderollback", "shoulderolldown"),
            15, 3, 60, 15,
            listOf(500L, 500L, 500L)
        ),

        // Static.
        StepperStepConfig(
            "overhead_arm_reach", "Overhead Arm Reach",
            "Interlock your fingers with your palms facing up, then push your hands straight toward the ceiling while reaching as high as you can.",
            listOf("overheadarmreach"),
            15, 3, 60, 15
        ),

        // FLAG: the R13 spec has NO instruction text for this exercise.
        // Keeping the previous text as a placeholder until the team
        // provides the official one.
        // Instruction visual: left 2s -> hold 1s -> right 2s (= 5s instruction).
        // Execution text:    Hold Left 25s -> Rest 10s -> Hold Right 25s (= 60s).
        StepperStepConfig(
            "side_neck_stretch", "Side Neck Stretch",
            "Gently tilt your head to one side, bringing your ear toward your shoulder, and hold before slowly returning to center and repeating on the other side.",
            listOf("sideneckstretchleft", "sideneckstretchhold", "sideneckstretchright"),
            5, 3, 60, 15,
            listOf(2_000L, 1_000L, 2_000L),
            listOf(25 to "Hold Left", 10 to "Rest", 25 to "Hold Right")
        ),

        // Instruction visual: left 7s -> right 8s (= 15s instruction).
        StepperStepConfig(
            "seated_side_stretch", "Seated Side Stretch",
            "Sit down, reach one arm straight up, and lean your upper body to the opposite side until you feel a stretch along your ribs",
            listOf("seatedsidestretchleft", "seatedsidestretchright"),
            15, 3, 60, 15,
            listOf(7_000L, 8_000L)
        )
    )

    /** Title shown during the rest phase, per activity. */
    fun restLabelFor(label: String): String = if (label == LABEL_PMR) "Release." else "Rest."

    /** The full exercise list for an activity label, or empty for any other activity. */
    fun fullListFor(label: String): List<StepperStepConfig> = when (label) {
        LABEL_PMR -> PMR_GROUPS
        LABEL_STRETCHING -> STRETCHES
        else -> emptyList()
    }

    /**
     * The exercises to run. [count] null = the full list once (old routines).
     * PMR loops back to the first group past 5; Stretching never repeats and
     * never goes past the full list.
     */
    fun stepsFor(label: String, count: Int?): List<StepperStepConfig> {
        val full = fullListFor(label)
        if (count == null || full.isEmpty()) return full
        return when (label) {
            LABEL_PMR -> List(count) { i -> full[i % full.size] }
            else -> full.take(count)
        }
    }

    /** Length of one exercise: instruction + preparation + execution + rest. */
    fun secondsOf(step: StepperStepConfig): Int =
        step.instructionDurationSeconds + step.prepDurationSeconds +
            step.actionDurationSeconds + step.restDurationSeconds

    /** Total running time for [count] exercises of [label]. */
    fun secondsFor(label: String, count: Int?): Int = stepsFor(label, count).sumOf(::secondsOf)
}
