package com.noctra.app.ui.routine.execution

import com.noctra.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * "Not Now" on the resume dialog after the app was closed in the background: Android
 * can bring back the routine screen the user was on, with no session behind it. Not Now
 * must leave such a screen for the routine home; anywhere else it stays.
 */
class NotNowLandingTest {

    private val routineScreens = listOf(
        R.id.audioscapeActivityFragment,
        R.id.breathingActivityFragment,
        R.id.gratitudeJournalingActivityFragment,
        R.id.genericTimerActivityFragment,
        R.id.timesUpTransitionFragment,
        R.id.routineCompletionOverlayFragment
    )

    @Test
    fun `each routine screen goes to the routine home`() {
        routineScreens.forEach { id ->
            assertTrue("screen $id", leaveForRoutineHomeAfterNotNow(id))
        }
    }

    @Test
    fun `the routine screen list is exactly the six routine screens`() {
        assertEquals(routineScreens.toSet(), ROUTINE_SCREEN_IDS)
    }

    @Test
    fun `routine home stays - the live 5 to 60 minute path already lands there`() {
        assertFalse(leaveForRoutineHomeAfterNotNow(R.id.routineHomeFragment))
    }

    @Test
    fun `companion stays - dialog over a fresh launch`() {
        assertFalse(leaveForRoutineHomeAfterNotNow(R.id.companionFragment))
    }

    @Test
    fun `other tabs and the start screen stay`() {
        assertFalse(leaveForRoutineHomeAfterNotNow(R.id.analyticsDashboardFragment))
        assertFalse(leaveForRoutineHomeAfterNotNow(R.id.userProfileFragment))
        assertFalse(leaveForRoutineHomeAfterNotNow(R.id.routineStartFragment))
    }

    @Test
    fun `no destination yet stays - nothing to navigate from`() {
        assertFalse(leaveForRoutineHomeAfterNotNow(null))
    }
}
