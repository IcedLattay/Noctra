package com.noctra.app.ui.routine

import com.noctra.app.data.utils.RoutinePersistenceHelper
import com.noctra.app.ui.routine.RoutineViewModel.ReturnRule
import com.noctra.app.ui.routine.RoutineViewModel.ReturnRule.LegacyAction
import com.noctra.app.ui.routine.RoutineViewModel.ReturnRule.Outcome
import com.noctra.app.utils.FakePrefs
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * FR-2.2 — the single return rule (continuous time away → outcome), the step a
 * resume starts at, and Leader Decision 4's old-cache fallback.
 *
 * The rule is one pure function, called from BOTH process paths (RoutineViewModel
 * onAppReturned for a live process, checkRecoveryState after a cold start), fed by
 * SessionClock.awayElapsed(). The "same on both paths" tests drive that input from a
 * surviving SessionClock and from a fresh one (process death) and require the same
 * outcome.
 */
class ReturnRuleTest {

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
        RoutinePersistenceHelper.setLastActivityTimestamp(T0)
    }

    // ─── Buckets ─────────────────────────────────────────────────────────────

    @Test
    fun `under 5 minutes resumes the exact step`() {
        assertEquals(Outcome.EXACT_STEP, ReturnRule.classify(0L))
        assertEquals(Outcome.EXACT_STEP, ReturnRule.classify(5 * MIN - 1 * SEC))
    }

    @Test
    fun `5 to 60 minutes restarts at step 1`() {
        assertEquals(Outcome.RESTART_AT_STEP_1, ReturnRule.classify(5 * MIN))
        assertEquals(Outcome.RESTART_AT_STEP_1, ReturnRule.classify(30 * MIN))
        assertEquals(Outcome.RESTART_AT_STEP_1, ReturnRule.classify(60 * MIN - 1 * SEC))
    }

    @Test
    fun `60 minutes or more is expired (no dialog)`() {
        assertEquals(Outcome.EXPIRED, ReturnRule.classify(60 * MIN))
        assertEquals(Outcome.EXPIRED, ReturnRule.classify(9 * 60 * MIN))
    }

    @Test
    fun `resume step is the stored step only under 5 minutes`() {
        assertEquals(2, ReturnRule.resumeStepIndex(Outcome.EXACT_STEP, 2))
        assertEquals(0, ReturnRule.resumeStepIndex(Outcome.RESTART_AT_STEP_1, 2))
    }

    // ─── Same outcome whether or not the process survived ───────────────────

    private fun outcomeAfterAway(awayMs: Long, processDied: Boolean): Pair<Outcome, Int> {
        FakePrefs.install(); t = T0
        RoutinePersistenceHelper.setLastActivityTimestamp(T0)
        val live = clock()
        live.start()
        advance(3 * MIN); live.onStepAdvanced()
        RoutinePersistenceHelper.setCurrentStepIndex(1)
        advance(2 * MIN)
        live.onLeft()
        advance(awayMs)

        val c = if (processDied) clock().also { it.onColdStartPendingDialog() } else live
        val outcome = ReturnRule.classify(c.awayElapsed())
        return outcome to ReturnRule.resumeStepIndex(outcome, RoutinePersistenceHelper.getCurrentStepIndex())
    }

    @Test
    fun `every gap gives the same outcome and step on both process paths`() {
        for (away in listOf(1 * MIN, 4 * MIN + 59 * SEC, 5 * MIN, 37 * MIN, 59 * MIN, 60 * MIN, 3 * 60 * MIN)) {
            assertEquals("away=${away / SEC}s", outcomeAfterAway(away, false), outcomeAfterAway(away, true))
        }
        assertEquals(Outcome.EXACT_STEP to 1, outcomeAfterAway(4 * MIN, true))
        assertEquals(Outcome.RESTART_AT_STEP_1 to 0, outcomeAfterAway(12 * MIN, false))
        assertEquals(Outcome.EXPIRED, outcomeAfterAway(61 * MIN, true).first)
    }

    @Test
    fun `time away is measured from away-since, not from last-activity`() {
        val c = clock()
        c.start()
        RoutinePersistenceHelper.setLastActivityTimestamp(t) // last step advance
        advance(20 * MIN) // long activity, still inside the app
        c.onLeft()
        advance(2 * MIN)

        // Last-activity says 22 minutes; the user has only been away 2.
        assertEquals(Outcome.EXACT_STEP, ReturnRule.classify(clock().awayElapsed()))
    }

    // ─── Leader Decision 4: cache from the old v1.2.8 app ───────────────────

    @Test
    fun `legacy cache with a last-activity gap over 60 minutes is expired`() {
        assertEquals(
            LegacyAction.EXPIRE,
            ReturnRule.legacyAction(inSessionAnchor = 0L, stepStart = 0L, lastActivity = T0, now = T0 + 60 * MIN + 1)
        )
        assertEquals(
            LegacyAction.EXPIRE,
            ReturnRule.legacyAction(0L, 0L, lastActivity = T0, now = T0 + 9 * 60 * MIN)
        )
    }

    @Test
    fun `legacy cache within 60 minutes is seeded from last-activity and follows the normal rule`() {
        assertEquals(
            LegacyAction.SEED_AWAY_FROM_LAST_ACTIVITY,
            ReturnRule.legacyAction(0L, 0L, lastActivity = T0, now = T0 + 60 * MIN)
        )
        // What RoutineViewModel then does: away-since = last-activity.
        RoutinePersistenceHelper.setAwaySince(T0)
        t = T0 + 12 * MIN
        assertEquals(Outcome.RESTART_AT_STEP_1, ReturnRule.classify(clock().awayElapsed()))
    }

    @Test
    fun `a cache with FR-2_1 or FR-2_3 timer values is never treated as legacy`() {
        val c = clock()
        c.start()
        assertEquals(
            LegacyAction.NOT_LEGACY,
            ReturnRule.legacyAction(
                RoutinePersistenceHelper.getInSessionAnchor(),
                RoutinePersistenceHelper.getStepStart(),
                lastActivity = T0,
                now = T0 + 10 * 60 * MIN
            )
        )
        assertEquals(LegacyAction.NOT_LEGACY, ReturnRule.legacyAction(0L, T0, T0, T0 + 10 * 60 * MIN))
        assertEquals(LegacyAction.NOT_LEGACY, ReturnRule.legacyAction(T0, 0L, T0, T0 + 10 * 60 * MIN))
    }

    @Test
    fun `Warm Shower id is the activity_library id, not the label`() {
        assertEquals("7f0d16ce-b715-46b0-b4e0-0eee001287f6", RoutineViewModel.WARM_SHOWER_ACTIVITY_ID)
    }
}
