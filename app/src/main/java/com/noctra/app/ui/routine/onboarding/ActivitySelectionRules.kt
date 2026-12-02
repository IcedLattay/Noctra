package com.noctra.app.ui.routine.onboarding

/**
 * ActivitySelectionRules — FR-1.1 (relaxed activity count).
 *
 * Single source of truth for "how many activities a routine may have":
 * 1 to 3 inclusive. Shared by OnboardingViewModel.toggleActivity, the
 * Activity Library Continue guard, the grid adapter and the Routine
 * Sequencing Confirm guard so the bound lives in one place.
 *
 * Pure Kotlin (no Android / Supabase types) so it is JVM-unit-testable.
 */
object ActivitySelectionRules {
    const val MIN = 1
    const val MAX = 3

    /** True when [count] activities form a savable routine (1..3). */
    fun isValid(count: Int): Boolean = count in MIN..MAX

    /** True when no further activity may be added. */
    fun isAtMax(count: Int): Boolean = count >= MAX

    /** Result of a toggle: the new list, and whether a 4th add was refused. */
    data class ToggleResult<T>(val selection: List<T>, val maxReached: Boolean)

    /**
     * Toggles [item] in [current]: removes it when already selected,
     * adds it when there is room, and otherwise leaves the list unchanged
     * and reports [ToggleResult.maxReached] so the UI can say so.
     */
    fun <T> toggle(current: List<T>, item: T, idOf: (T) -> String): ToggleResult<T> {
        val id = idOf(item)
        if (current.any { idOf(it) == id }) {
            return ToggleResult(current.filterNot { idOf(it) == id }, maxReached = false)
        }
        if (isAtMax(current.size)) {
            return ToggleResult(current, maxReached = true)
        }
        return ToggleResult(current + item, maxReached = false)
    }
}
