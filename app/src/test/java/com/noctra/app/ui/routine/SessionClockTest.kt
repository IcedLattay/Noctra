package com.noctra.app.ui.routine

import com.noctra.app.data.utils.RoutinePersistenceHelper
import com.noctra.app.utils.FakePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FR-2.3 — elapsed time derived from persisted clocks (plus the FR-2.1 ACs and both
 * leader decisions that the clock logic decides).
 *
 * "Process death" is simulated by constructing a NEW SessionClock over the same
 * persisted prefs: SessionClock holds no state of its own, so anything a fresh
 * instance derives is exactly what a relaunched app would derive.
 *
 * Mapping of MainActivity hooks onto clock calls (wired in RoutineViewModel):
 *   Home / another app → onLeft()      screen lock → onLocked()
 *   return (live)      → onReturned()  cold start, dialog pending → onColdStartPendingDialog()
 *   resume accepted    → resumeAt()    activity main timer starts → onActivityTimerStarted()
 */
class SessionClockTest {

    private val MIN = 60_000L
    private val SEC = 1_000L
    private val T0 = 1_700_000_000_000L

    private var t = T0
    private fun clock() = SessionClock { t }
    private fun advance(ms: Long) { t += ms }

    @Before
    fun setUp() {
        FakePrefs.install()
        t = T0
        RoutinePersistenceHelper.setLastActivityTimestamp(T0) // session is "active"
    }

    // ─── FR-2.3 AC1: kill + relaunch after N minutes == backgrounded N minutes ───

    @Test
    fun `AC1 away duration after kill and relaunch equals surviving process`() {
        val live = clock()
        live.start()
        advance(10 * MIN)
        live.onLeft()
        advance(23 * MIN)

        val relaunched = clock() // process died; new instance, same prefs

        assertEquals(23 * MIN, live.awayElapsed())
        assertEquals(live.awayElapsed(), relaunched.awayElapsed())
        assertEquals(live.inSessionElapsed(), relaunched.inSessionElapsed())
        assertEquals(live.isExpired(), relaunched.isExpired())
    }

    @Test
    fun `AC1 kill and relaunch past 60 minutes away expires on both paths`() {
        val live = clock()
        live.start()
        advance(5 * MIN)
        live.onLeft()
        advance(60 * MIN)

        assertTrue(live.isExpired())
        assertTrue(clock().isExpired())
    }

    // ─── FR-2.3 AC2: in-session does not advance while backgrounded ──────────

    @Test
    fun `AC2 in-session counter does not advance while away`() {
        val c = clock()
        c.start()
        advance(12 * MIN)
        c.onLeft()
        val atLeave = c.inSessionElapsed()

        advance(40 * MIN)

        assertEquals(12 * MIN, atLeave)
        assertEquals(atLeave, c.inSessionElapsed())
        assertEquals(atLeave, clock().inSessionElapsed()) // also after process death
    }

    // ─── FR-2.3 AC3 / FR-2.1 AC2: leave, return, leave again — never back to 60 ──

    @Test
    fun `AC3 background return background resumes from accumulated value not 60`() {
        val c = clock()
        c.start()
        advance(10 * MIN); c.onLeft()
        advance(20 * MIN); c.onReturned()
        assertEquals(10 * MIN, c.inSessionElapsed())
        assertEquals(50 * 60, c.sessionRemainingSeconds())

        advance(15 * MIN); c.onLeft()
        advance(30 * MIN)

        assertEquals(25 * MIN, c.inSessionElapsed())
        assertEquals(35 * 60, c.sessionRemainingSeconds())
        assertNotEquals(60 * 60, c.sessionRemainingSeconds())

        c.onReturned()
        advance(1 * MIN)
        assertEquals(26 * MIN, c.inSessionElapsed())
    }

    // ─── FR-2.3 AC4: away starts at backgrounding, resets on return ──────────

    @Test
    fun `AC4 away counter starts at backgrounding and resets on return`() {
        val c = clock()
        c.start()
        advance(3 * MIN)
        assertEquals(0L, c.awayElapsed())

        c.onLeft()
        assertEquals(0L, c.awayElapsed())
        advance(7 * MIN)
        assertEquals(7 * MIN, c.awayElapsed())

        c.onReturned()
        assertEquals(0L, c.awayElapsed())
        assertFalse(c.isAway())

        advance(2 * MIN); c.onLeft(); advance(1 * MIN)
        assertEquals(1 * MIN, c.awayElapsed()) // second away period starts from zero
    }

    // ─── FR-2.3 AC5: destroyed when EITHER counter reaches 60 ────────────────

    @Test
    fun `AC5 in-session reaching 60 minutes of real use expires`() {
        val c = clock()
        c.start()
        advance(30 * MIN); c.onLeft()
        advance(50 * MIN); c.onReturned() // 80 min wall clock, 30 in-session
        assertFalse(c.isExpired())

        advance(30 * MIN - 1 * SEC)
        assertFalse(c.isExpired())
        assertEquals(1, c.sessionRemainingSeconds())

        advance(1 * SEC)
        assertTrue(c.isExpired())
        assertEquals(0, c.sessionRemainingSeconds())
    }

    @Test
    fun `AC5 away reaching 60 minutes expires`() {
        val c = clock()
        c.start()
        advance(5 * MIN); c.onLeft()

        advance(60 * MIN - 1 * SEC)
        assertFalse(c.isExpired())

        advance(1 * SEC)
        assertTrue(c.isExpired())
    }

    // ─── FR-2.1 ACs decided by the clock ─────────────────────────────────────

    @Test
    fun `FR-2_1 leaving writes in-session elapsed and stamps away-since`() {
        val c = clock()
        c.start()
        advance(9 * MIN)
        c.onLeft()

        assertEquals(9 * MIN, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(t, RoutinePersistenceHelper.getAwaySince())
    }

    @Test
    fun `FR-2_1 returning within 60 clears away-since and keeps the stored elapsed`() {
        val c = clock()
        c.start()
        advance(9 * MIN); c.onLeft()
        advance(59 * MIN)
        c.onReturned()

        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(9 * MIN, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(9 * MIN, c.inSessionElapsed())
    }

    @Test
    fun `FR-2_1 step-start written on advance, on activity timer start, and on resume`() {
        val c = clock()
        c.start()
        assertEquals(T0, RoutinePersistenceHelper.getStepStart())

        advance(2 * MIN); c.onStepAdvanced()
        assertEquals(t, RoutinePersistenceHelper.getStepStart())

        // Finding 4: re-stamped when the main timer actually starts (after the
        // transition and the 15s pre-countdown), not left at the advance instant.
        advance(20 * SEC); c.onActivityTimerStarted()
        assertEquals(t, RoutinePersistenceHelper.getStepStart())

        advance(1 * MIN); c.onLeft(); advance(10 * MIN)
        clock().resumeAt(exactStep = false)
        assertEquals(t, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `FR-2_1 resume after kill continues in-session from stored value`() {
        val c = clock()
        c.start()
        advance(14 * MIN); c.onLeft()
        advance(3 * MIN)

        val relaunched = clock()
        relaunched.resumeAt(exactStep = true)
        assertEquals(14 * MIN, relaunched.inSessionElapsed())
        advance(1 * MIN)
        assertEquals(15 * MIN, relaunched.inSessionElapsed())
    }

    // ─── Leader Decision 1: screen lock is NOT backgrounding ─────────────────

    @Test
    fun `LD1 screen lock keeps in-session counting and never starts the away timer`() {
        val c = clock()
        c.start()
        advance(5 * MIN)
        c.onLocked()
        advance(20 * MIN)

        assertEquals(25 * MIN, c.inSessionElapsed())
        assertEquals(0L, c.awayElapsed())
        assertFalse(c.isAway())
    }

    @Test
    fun `LD1 kill during screen lock still counts the locked time (in-session anchor)`() {
        val c = clock()
        c.start()
        advance(5 * MIN)
        c.onLocked()
        advance(20 * MIN) // process killed somewhere in here

        assertEquals(25 * MIN, clock().inSessionElapsed())
    }

    @Test
    fun `LD1 in-session can expire during a screen lock`() {
        val c = clock()
        c.start()
        advance(50 * MIN)
        c.onLocked()
        advance(10 * MIN)
        assertTrue(clock().isExpired())
    }

    // ─── Leader Decision 2: activity timer pauses on leave, keeps running on lock ──

    @Test
    fun `LD2 leaving mid-activity pauses the activity and resumes where it paused`() {
        val c = clock()
        c.start()
        c.onActivityTimerStarted()
        advance(4 * MIN)
        assertEquals(600 - 240, c.activityRemainingSeconds(600))

        c.onLeft()
        advance(10 * MIN)
        c.onReturned() // step-start shifted forward by 10 min

        assertEquals(360, c.activityRemainingSeconds(600))
        assertEquals(T0 + 10 * MIN, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `LD2 screen lock keeps the activity timer running`() {
        val c = clock()
        c.start()
        c.onActivityTimerStarted()
        advance(1 * MIN)
        c.onLocked()
        advance(3 * MIN)

        assertEquals(600 - 240, c.activityRemainingSeconds(600))
    }

    @Test
    fun `LD2 cold start rebuilds the same remaining activity time as a surviving process`() {
        // Surviving-process reference
        val live = clock()
        live.start()
        live.onActivityTimerStarted()
        advance(4 * MIN)
        live.onLeft()
        advance(3 * MIN)
        val liveSnapshot = RoutinePersistenceHelper.getStepStart() to RoutinePersistenceHelper.getAwaySince()
        live.onReturned()
        val liveRemaining = live.activityRemainingSeconds(600)

        // Same history, but the process dies while away
        FakePrefs.install(); t = T0
        RoutinePersistenceHelper.setLastActivityTimestamp(T0)
        val beforeKill = clock()
        beforeKill.start()
        beforeKill.onActivityTimerStarted()
        advance(4 * MIN)
        beforeKill.onLeft()
        advance(3 * MIN)
        assertEquals(liveSnapshot, RoutinePersistenceHelper.getStepStart() to RoutinePersistenceHelper.getAwaySince())

        val relaunched = clock()
        val carried = relaunched.resumeAt(exactStep = true)
        advance(15 * SEC) // fragment pre-countdown replays
        relaunched.onActivityTimerStarted(carried)

        assertEquals(4 * MIN, carried)
        assertEquals(liveRemaining, relaunched.activityRemainingSeconds(600))
    }

    @Test
    fun `LD2 kill during screen lock carries the locked time into the activity`() {
        val c = clock()
        c.start()
        c.onActivityTimerStarted()
        advance(2 * MIN)
        c.onLocked()
        advance(3 * MIN) // killed while locked

        val relaunched = clock()
        relaunched.onColdStartPendingDialog()
        advance(1 * MIN) // user reads the resume dialog — not activity time
        val carried = relaunched.resumeAt(exactStep = true)

        assertEquals(5 * MIN, carried)
    }

    @Test
    fun `resuming at a different step starts the activity fresh`() {
        val c = clock()
        c.start()
        c.onActivityTimerStarted()
        advance(4 * MIN); c.onLeft(); advance(20 * MIN)

        val relaunched = clock()
        val carried = relaunched.resumeAt(exactStep = false)
        relaunched.onActivityTimerStarted(carried)

        assertEquals(0L, carried)
        assertEquals(600, relaunched.activityRemainingSeconds(600))
    }

    // ─── Cold start with dialog pending ──────────────────────────────────────

    @Test
    fun `cold start after lock-kill counts dialog time as away not in-session`() {
        val c = clock()
        c.start()
        advance(10 * MIN)
        c.onLocked()
        advance(5 * MIN) // killed while locked

        val relaunched = clock()
        relaunched.onColdStartPendingDialog()
        advance(8 * MIN) // dialog on screen

        assertEquals(15 * MIN, relaunched.inSessionElapsed())
        assertEquals(8 * MIN, relaunched.awayElapsed())
    }

    @Test
    fun `cold start pending dialog does not restamp an existing away-since`() {
        val c = clock()
        c.start()
        advance(10 * MIN); c.onLeft()
        val awaySince = RoutinePersistenceHelper.getAwaySince()
        advance(5 * MIN)

        clock().onColdStartPendingDialog()

        assertEquals(awaySince, RoutinePersistenceHelper.getAwaySince())
        assertEquals(5 * MIN, clock().awayElapsed())
    }

    @Test
    fun `double onLeft does not restart the away clock`() {
        val c = clock()
        c.start()
        advance(1 * MIN); c.onLeft()
        advance(4 * MIN); c.onLeft()
        assertEquals(4 * MIN, c.awayElapsed())
    }

    // ─── FR-2.2 Leader Decision 3: Warm Shower exception ─────────────────────
    // RoutineViewModel calls onLeftDuringExemptActivity(stepStart + duration) instead
    // of onLeft() when the user leaves Noctra while the Warm Shower timer is running.

    private val SHOWER_SEC = 600 // 10-minute Warm Shower

    /** Session started, 6 min in, shower timer started at 6 min, user leaves at 8 min. */
    private fun leaveDuringShower(): SessionClock {
        val c = clock()
        c.start()
        advance(6 * MIN)
        c.onActivityTimerStarted()
        advance(2 * MIN)
        c.onLeftDuringExemptActivity(RoutinePersistenceHelper.getStepStart() + SHOWER_SEC * SEC)
        return c
    }

    @Test
    fun `LD3 leaving during the shower timer is not away - timers keep running`() {
        val c = leaveDuringShower()
        advance(5 * MIN) // 13 min wall clock, shower at 7/10 min

        assertEquals(0L, c.awayElapsed())
        assertFalse(c.isAwayNow())
        assertEquals(13 * MIN, c.inSessionElapsed())
        assertEquals(SHOWER_SEC - 7 * 60, c.activityRemainingSeconds(SHOWER_SEC))
    }

    @Test
    fun `LD3 away starts the moment the shower timer ends - then normal rules`() {
        val c = leaveDuringShower()
        advance(8 * MIN) // shower ended at 16 min; now 16 min → +0
        assertEquals(0L, c.awayElapsed())
        assertEquals(0, c.activityRemainingSeconds(SHOWER_SEC))

        advance(7 * MIN) // 7 min after the shower ended
        assertTrue(c.isAwayNow())
        assertEquals(7 * MIN, c.awayElapsed())
        assertEquals(16 * MIN, c.inSessionElapsed()) // in-session paused at shower end
    }

    @Test
    fun `LD3 away reaching 60 minutes after the shower ended expires`() {
        val c = leaveDuringShower()
        advance(8 * MIN)                // shower ends
        advance(60 * MIN - 1 * SEC)
        assertFalse(c.isExpired())
        advance(1 * SEC)
        assertTrue(c.isExpired())
    }

    @Test
    fun `LD3 returning before the shower ends continues with no away time`() {
        val c = leaveDuringShower()
        advance(3 * MIN) // back at 11 min, shower 5/10
        c.onReturned()

        assertFalse(c.isAway())
        assertEquals(11 * MIN, c.inSessionElapsed())
        assertEquals(SHOWER_SEC - 5 * 60, c.activityRemainingSeconds(SHOWER_SEC))
        advance(1 * MIN)
        assertEquals(12 * MIN, c.inSessionElapsed())
    }

    @Test
    fun `LD3 returning after the shower ended - activity stays finished, in-session resumes from shower end`() {
        val c = leaveDuringShower()
        advance(8 * MIN + 3 * MIN) // 3 min after the shower ended
        c.onReturned()

        assertEquals(16 * MIN, c.inSessionElapsed())
        assertEquals(0, c.activityRemainingSeconds(SHOWER_SEC))
        advance(1 * MIN)
        assertEquals(17 * MIN, c.inSessionElapsed())
    }

    @Test
    fun `LD3 process death during the shower derives the same values`() {
        val live = leaveDuringShower()
        advance(11 * MIN) // shower ended 3 min ago; process killed meanwhile

        val relaunched = clock()
        relaunched.onColdStartPendingDialog() // must not re-stamp away-since
        assertEquals(live.awayElapsed(), relaunched.awayElapsed())
        assertEquals(3 * MIN, relaunched.awayElapsed())
        assertEquals(live.inSessionElapsed(), relaunched.inSessionElapsed())

        // Resume at the exact step: the full shower time is carried (it ended).
        assertEquals(SHOWER_SEC * SEC, relaunched.resumeAt(exactStep = true))
        assertEquals(16 * MIN, relaunched.inSessionElapsed())
    }

    @Test
    fun `LD3 process death mid-shower carries only the shower time actually elapsed`() {
        leaveDuringShower()
        advance(3 * MIN) // shower at 5/10, process killed

        val relaunched = clock()
        relaunched.onColdStartPendingDialog()
        assertEquals(0L, relaunched.awayElapsed())
        assertEquals(5 * MIN, relaunched.resumeAt(exactStep = true))
        assertEquals(11 * MIN, relaunched.inSessionElapsed())
    }
}
