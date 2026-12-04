package com.noctra.app.ui.routine.onboarding

import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs one onboarding step save so a network failure can never crash the app.
 *
 * Pure Kotlin (no Android imports) so it can be unit tested with plain JUnit.
 * The draft is saved first, then the step number, so the stored step never
 * points past data that wasn't saved. If the draft fails, the step is not
 * saved. The caller keeps the user on the same screen when this fails and
 * lets them retry with the same button.
 */
object OnboardingStepSave {

    const val CONNECTION_ERROR = "Couldn't save — check your connection and try again."

    /**
     * @param saveDraft saves the onboarding draft, or null when the step has none
     * @param saveStep saves the onboarding_step number
     * @return null when everything saved, otherwise the error that stopped it.
     *   A CancellationException (the screen closed) is rethrown, not returned.
     */
    suspend fun run(
        saveDraft: (suspend () -> Unit)?,
        saveStep: suspend () -> Unit
    ): Throwable? = try {
        saveDraft?.invoke()
        saveStep()
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e
    }
}
