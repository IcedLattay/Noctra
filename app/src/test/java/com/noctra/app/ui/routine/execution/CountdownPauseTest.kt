package com.noctra.app.ui.routine.execution

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FR-2.3 — the pre-countdown and transition countdown pause when the user leaves
 * Noctra, keep running through a screen lock, and resume from the time left.
 */
class CountdownPauseTest {

    @Test
    fun `leaving Noctra pauses a running countdown`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.onTick(9_000L)

        assertTrue(p.shouldPauseOnStop(isAway = true))
    }

    @Test
    fun `screen lock does not pause the countdown`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.onTick(9_000L)

        assertFalse(p.shouldPauseOnStop(isAway = false))
        assertNull(p.takeResume(sessionLive = true))
    }

    @Test
    fun `resume restarts from the time left when the user left`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.onTick(9_000L)
        p.shouldPauseOnStop(isAway = true)

        assertEquals(9_000L, p.takeResume(sessionLive = true))
    }

    @Test
    fun `resume before the first tick uses the full start time`() {
        val p = CountdownPause()
        p.onStarted(5_000L)
        p.shouldPauseOnStop(isAway = true)

        assertEquals(5_000L, p.takeResume(sessionLive = true))
    }

    @Test
    fun `resume is taken only once`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.shouldPauseOnStop(isAway = true)

        p.takeResume(sessionLive = true)
        assertNull(p.takeResume(sessionLive = true))
    }

    @Test
    fun `first resume of a fresh screen restarts nothing`() {
        val p = CountdownPause()
        p.onStarted(15_500L)

        assertNull(p.takeResume(sessionLive = true))
    }

    @Test
    fun `finished countdown is not paused or restarted`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.onFinished()

        assertFalse(p.shouldPauseOnStop(isAway = true))
        assertNull(p.takeResume(sessionLive = true))
    }

    @Test
    fun `countdown is not restarted when the session ended while away`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.onTick(9_000L)
        p.shouldPauseOnStop(isAway = true)

        assertNull(p.takeResume(sessionLive = false))
        assertNull(p.takeResume(sessionLive = true))
    }

    @Test
    fun `second stop while already paused does not cancel again`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        assertTrue(p.shouldPauseOnStop(isAway = true))

        assertFalse(p.shouldPauseOnStop(isAway = true))
    }

    @Test
    fun `restarted countdown can be paused again`() {
        val p = CountdownPause()
        p.onStarted(15_500L)
        p.onTick(9_000L)
        p.shouldPauseOnStop(isAway = true)
        p.onStarted(p.takeResume(sessionLive = true)!!)
        p.onTick(4_000L)

        assertTrue(p.shouldPauseOnStop(isAway = true))
        assertEquals(4_000L, p.takeResume(sessionLive = true))
    }
}
