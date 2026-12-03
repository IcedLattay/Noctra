package com.noctra.app.update

import com.noctra.app.data.utils.RoutinePersistenceHelper
import com.noctra.app.utils.FakePrefs
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FR-2.4 — the one definition of "updates are withheld". RoutineViewModel feeds it
 * (session InProgress, preview flag, resume dialog pending); the update check and
 * UpdateFlowDialogFragment obey it. Each case below is a state the VM can be in.
 */
class UpdateGateTest {

    @Before
    fun setUp() {
        FakePrefs.install()
    }

    private fun withheld(
        inProgress: Boolean = false,
        preview: Boolean = false,
        resumePending: Boolean = false
    ) = UpdateGate.isWithheld(inProgress, preview, resumePending)

    @Test
    fun `no session active - nothing is withheld (no regression)`() {
        assertFalse(withheld())
    }

    @Test
    fun `session in progress withholds checks offers and install prompts`() {
        assertTrue(withheld(inProgress = true))
    }

    @Test
    fun `warm shower with the user outside Noctra is still InProgress so still withheld`() {
        // Leader Decision 3: the session stays InProgress (not Suspended) while the
        // user is out of the app during Warm Shower.
        assertTrue(withheld(inProgress = true))
    }

    @Test
    fun `suspended session with resume dialog pending is withheld so update waits for the dialog`() {
        // Session left InProgress (Suspended / cold start) but the dialog is being offered.
        assertTrue(withheld(inProgress = false, resumePending = true))
    }

    @Test
    fun `resume dialog dismissed with Not Now releases the deferral`() {
        // Session not InProgress, nothing pending: update proceeds even though a
        // resume cache still exists for the passive Resume button.
        RoutinePersistenceHelper.setLastActivityTimestamp(1_700_000_000_000L)
        assertTrue(RoutinePersistenceHelper.hasActiveSession()) // cache alone is NOT the gate
        assertFalse(withheld(inProgress = false, resumePending = false))
    }

    @Test
    fun `resuming from the dialog puts the deferral back`() {
        assertTrue(withheld(resumePending = true))                       // dialog up
        assertTrue(withheld(inProgress = true, resumePending = false))   // after Resume
    }

    @Test
    fun `completion expiry and process death release the deferral`() {
        // Completed / Exited (either 60-minute timer) / fresh VM (Ready) are not InProgress.
        assertFalse(withheld(inProgress = false))
    }

    @Test
    fun `debug preview sessions never defer updates`() {
        assertFalse(withheld(inProgress = true, preview = true))
    }

    @Test
    fun `preview does not cancel a pending resume dialog`() {
        assertTrue(withheld(inProgress = true, preview = true, resumePending = true))
    }
}
