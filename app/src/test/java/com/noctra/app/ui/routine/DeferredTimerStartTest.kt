package com.noctra.app.ui.routine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FR-2.3 — a main-timer start requested while the user is away waits for the return.
 */
class DeferredTimerStartTest {

    @Test
    fun `start while in Noctra is not deferred`() {
        val d = DeferredTimerStart()

        assertFalse(d.deferIfAway(isAway = false, durationSeconds = 600))
        assertNull(d.take())
    }

    @Test
    fun `start while away is deferred and kept for the return`() {
        val d = DeferredTimerStart()

        assertTrue(d.deferIfAway(isAway = true, durationSeconds = 600))
        assertEquals(600, d.take())
    }

    @Test
    fun `deferred start is taken only once`() {
        val d = DeferredTimerStart()
        d.deferIfAway(isAway = true, durationSeconds = 600)

        d.take()
        assertNull(d.take())
    }

    @Test
    fun `a zero-length timer is still deferred`() {
        val d = DeferredTimerStart()

        assertTrue(d.deferIfAway(isAway = true, durationSeconds = 0))
        assertEquals(0, d.take())
    }

    @Test
    fun `latest request wins`() {
        val d = DeferredTimerStart()
        d.deferIfAway(isAway = true, durationSeconds = 300)
        d.deferIfAway(isAway = true, durationSeconds = 600)

        assertEquals(600, d.take())
    }

    @Test
    fun `clear drops a waiting start`() {
        val d = DeferredTimerStart()
        d.deferIfAway(isAway = true, durationSeconds = 600)
        d.clear()

        assertNull(d.take())
    }
}
