package com.noctra.app.update

import com.noctra.app.data.utils.RoutinePersistenceHelper
import com.noctra.app.ui.routine.RoutineViewModel.ReturnRule
import com.noctra.app.ui.routine.RoutineViewModel.ReturnRule.LegacyAction
import com.noctra.app.ui.routine.RoutineViewModel.ReturnRule.Outcome
import com.noctra.app.ui.routine.SessionClock
import com.noctra.app.utils.FakePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * FR-2.5 — regression: an APK update installed during an active routine loses nothing.
 *
 * An install kills the process; SharedPreferences (the resume cache) survive on disk. The
 * JVM stand-in for that: snapshot the backing map, throw away every in-memory object
 * (SessionClock holds no state, RoutineViewModel is gone) and point the helper at a NEW
 * prefs object holding a copy of the snapshot — exactly what NoctraApplication.onCreate's
 * RoutinePersistenceHelper.init does in the new process. Then replay the cold-start path
 * (SessionClock.onColdStartPendingDialog → ReturnRule) that RoutineViewModel runs.
 *
 * What this CANNOT show (needs a device — see refactor-docs/fr-2.5-device-test.md): that
 * the real file really survives `install -r`, that the dialog really appears, that the
 * Supabase row stays PENDING, and that MainActivity really routes to the main graph.
 */
class UpdateInstallRegressionTest {

    private val MIN = 60_000L
    private val T0 = 1_700_000_000_000L
    private var t = T0
    private fun clock() = SessionClock { t }
    private fun advance(ms: Long) { t += ms }

    private val h = RoutinePersistenceHelper

    private data class Snapshot(
        val sessionId: String?, val step: Int, val lastActivity: Long,
        val elapsed: Long, val awaySince: Long, val stepStart: Long, val anchor: Long
    )

    private fun snapshot() = Snapshot(
        h.getActiveSessionId(), h.getCurrentStepIndex(), h.getLastActivityTimestamp(),
        h.getInSessionElapsedMillis(), h.getAwaySince(), h.getStepStart(), h.getInSessionAnchor()
    )

    /** The install: old process gone, new process re-opens the same persisted file. */
    private fun installUpdateAndRelaunch() {
        val persisted = FakePrefsAccess.current().map.toMap()
        val fresh = FakePrefs.install() // brand-new prefs object, as after process death
        fresh.map.putAll(persisted)
    }

    @Before
    fun setUp() {
        FakePrefs.install()
        t = T0
    }

    /** Session at step 2 of a routine, 7 minutes in; returns the live clock. */
    private fun startSessionAtStep2() {
        val c = clock()
        h.setActiveSessionId("session-123")
        h.setLastActivityTimestamp(t)
        c.start()
        advance(3 * MIN); c.onStepAdvanced(); h.setCurrentStepIndex(1); h.setLastActivityTimestamp(t)
        advance(2 * MIN); c.onStepAdvanced(); h.setCurrentStepIndex(2); h.setLastActivityTimestamp(t)
        advance(2 * MIN)
    }

    // ─── AC1: every resume-cache field survives ─────────────────────────────

    @Test
    fun `all seven resume-cache fields survive an install while the user is inside Noctra`() {
        startSessionAtStep2()
        val before = snapshot()
        // sanity: nothing is left at its default, so the comparison below means something
        assertEquals("session-123", before.sessionId)
        assertEquals(2, before.step)
        assertTrue(before.lastActivity != 0L && before.elapsed != 0L && before.stepStart != 0L && before.anchor != 0L)

        installUpdateAndRelaunch()

        assertEquals(before, snapshot())
        assertTrue(h.hasActiveSession())
    }

    @Test
    fun `all seven fields survive an install while the user is away (installer UI on top)`() {
        startSessionAtStep2()
        clock().onLeft() // installer UI covers Noctra → onStop → away-since written
        val before = snapshot()
        assertTrue(before.awaySince != 0L)

        installUpdateAndRelaunch()

        assertEquals(before, snapshot())
        assertTrue(h.hasActiveSession())
    }

    @Test
    fun `Warm Shower future away-since survives and derives the same values`() {
        startSessionAtStep2()
        val showerEnds = t + 4 * MIN
        clock().onLeftDuringExemptActivity(showerEnds)
        val liveElapsed = clock().inSessionElapsed()
        val before = snapshot()

        installUpdateAndRelaunch()

        assertEquals(before, snapshot())
        assertEquals(showerEnds, h.getAwaySince())
        assertEquals(liveElapsed, clock().inSessionElapsed())
        assertEquals(0L, clock().awayElapsed()) // shower still running → not away yet
    }

    // ─── AC1: resume dialog follows FR-2.2 after the install ────────────────

    /** What RoutineViewModel.onAppReturned + checkRecoveryState decide on a cold start. */
    private fun coldStartOutcome(): Outcome? {
        val c = clock() // fresh instance — SessionClock has no state of its own
        assertEquals(LegacyAction.NOT_LEGACY, ReturnRule.legacyAction(
            h.getInSessionAnchor(), h.getStepStart(), h.getLastActivityTimestamp(), t
        ))
        if (c.isExpired()) return null
        c.onColdStartPendingDialog()
        val outcome = ReturnRule.classify(c.awayElapsed())
        return if (c.isExpired()) null else outcome
    }

    private fun installedWhileAway(awayMs: Long): Pair<Outcome?, Int> {
        startSessionAtStep2()
        clock().onLeft()
        advance(awayMs) // install + however long until the user reopens
        installUpdateAndRelaunch()
        val o = coldStartOutcome()
        return o to (if (o == null) -1 else ReturnRule.resumeStepIndex(o, h.getCurrentStepIndex()))
    }

    @Test
    fun `under 5 minutes after install the dialog offers the exact step`() {
        assertEquals(Outcome.EXACT_STEP to 2, installedWhileAway(2 * MIN))
    }

    @Test
    fun `5 to 60 minutes after install the dialog offers Step 1 with the reason line`() {
        assertEquals(Outcome.RESTART_AT_STEP_1 to 0, installedWhileAway(5 * MIN))
        assertEquals(Outcome.RESTART_AT_STEP_1 to 0, installedWhileAway(40 * MIN))
        assertEquals(Outcome.RESTART_AT_STEP_1 to 0, installedWhileAway(59 * MIN))
    }

    @Test
    fun `60 minutes or more after install the session is expired, not offered`() {
        assertEquals(null to -1, installedWhileAway(60 * MIN))
        assertEquals(null to -1, installedWhileAway(5 * 60 * MIN))
    }

    @Test
    fun `an install gives the same outcome as a plain process death for every gap`() {
        for (away in listOf(1 * MIN, 4 * MIN, 5 * MIN, 30 * MIN, 59 * MIN, 60 * MIN, 120 * MIN)) {
            // plain process death: no re-init, just a fresh clock over the same prefs
            FakePrefs.install(); t = T0
            startSessionAtStep2(); clock().onLeft(); advance(away)
            val death = coldStartOutcome()

            FakePrefs.install(); t = T0
            val withInstall = installedWhileAway(away).first
            assertEquals("away=${away / MIN}min", death, withInstall)
        }
    }

    @Test
    fun `install while Noctra is foreground (no onStop) keeps the session and resumes the exact step`() {
        // adb install -r with the app in front: no onStop, so no away-since is written.
        // Documents CURRENT behaviour: the dead time counts as in-session, and the 60-minute
        // in-session cap (not the away rule) is what bounds it.
        startSessionAtStep2()
        assertEquals(0L, h.getAwaySince())
        advance(20 * MIN)
        installUpdateAndRelaunch()

        assertTrue(h.hasActiveSession())
        assertEquals(Outcome.EXACT_STEP, coldStartOutcome())
        assertEquals(2, h.getCurrentStepIndex())

        // …and once in-session time reaches 60 minutes the session is expired.
        FakePrefs.install(); t = T0
        startSessionAtStep2()
        advance(55 * MIN)
        installUpdateAndRelaunch()
        assertEquals(null, coldStartOutcome())
    }

    // ─── AC3: nothing in the update path clears the cache ───────────────────

    @Test
    fun `a post-update cache is never mistaken for an old-app cache and wiped`() {
        startSessionAtStep2()
        installUpdateAndRelaunch()
        assertEquals(
            LegacyAction.NOT_LEGACY,
            ReturnRule.legacyAction(h.getInSessionAnchor(), h.getStepStart(), h.getLastActivityTimestamp(), t + 10 * MIN)
        )
    }

    @Test
    fun `update package never touches the routine resume cache`() {
        val dir = listOf("src/main/java", "app/src/main/java")
            .map { File(it, "com/noctra/app/update") }.first { it.isDirectory }
        val offenders = dir.walkTopDown().filter { it.extension == "kt" }
            .filter { f ->
                val src = f.readText()
                src.contains("RoutinePersistenceHelper.clear") ||
                    Regex("RoutinePersistenceHelper\\.set\\w+").containsMatchIn(src)
            }.map { it.name }.toList()
        assertTrue("update/ code must not write or clear the resume cache: $offenders", offenders.isEmpty())
    }

    @Test
    fun `no first-launch-after-update logic exists in production code`() {
        // FR-2.5's exposure is "first-post-update launch logic clearing state". Guard that none
        // is added unnoticed: nothing may react to a package replace / version change.
        val root = listOf("src/main", "app/src/main").map(::File).first { it.isDirectory }
        val hits = root.walkTopDown().filter { it.extension in setOf("kt", "xml") }
            .filter { f ->
                val s = f.readText()
                s.contains("MY_PACKAGE_REPLACED") || s.contains("PACKAGE_REPLACED") ||
                    s.contains("last_version_code") || s.contains("lastVersionCode") ||
                    s.contains("fallbackToDestructiveMigration")
            }.map { it.name }.toList()
        assertTrue(
            "Version-change logic found — review it against FR-2.5 (must not clear the resume cache): $hits",
            hits.isEmpty()
        )
    }

    @Test
    fun `clear still removes everything (control - proves the survival assertions are not vacuous)`() {
        startSessionAtStep2()
        installUpdateAndRelaunch()
        h.clear()
        assertFalse(h.hasActiveSession())
        assertEquals(Snapshot(null, 0, 0, 0, 0, 0, 0), snapshot())
    }

    private object FakePrefsAccess {
        fun current(): FakePrefs {
            val f = RoutinePersistenceHelper::class.java.getDeclaredField("prefs")
            f.isAccessible = true
            return f.get(RoutinePersistenceHelper) as FakePrefs
        }
    }
}
