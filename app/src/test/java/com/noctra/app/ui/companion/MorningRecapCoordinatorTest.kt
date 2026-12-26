package com.noctra.app.ui.companion

import com.noctra.app.utils.FakePrefs
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * INC-052: the morning recap must survive the gap between being produced
 * by the ViewModel and the dialog actually starting — and the shown guard
 * may only be written at that second moment.
 */
class MorningRecapCoordinatorTest {

    private lateinit var prefs: FakePrefs
    private lateinit var coordinator: MorningRecapCoordinator

    private val date = "2026-12-25"
    private val userA = "user-a"
    private val userB = "user-b"

    @Before
    fun setUp() {
        prefs = FakePrefs()
        coordinator = MorningRecapCoordinator(prefs)
    }

    private fun recap(
        type: MorningRecapType = MorningRecapType.SCORE,
        userId: String = userA,
        score: Int = 72,
        xp: Int = 14
    ) = MorningRecap(date, userId, type, score, xp)

    // ── Pending until a collector exists ─────────────────────────────────────

    @Test
    fun `recap stays pending while no collector is active`() = runBlocking {
        // Produced with zero subscribers — the old SharedFlow dropped it here.
        coordinator.produce(recap())
        assertNotNull(coordinator.pending.value)

        // A collector that subscribes later still receives it immediately.
        assertEquals(recap(), coordinator.pending.first())
        // …and nothing was persisted by merely producing it.
        assertNull(prefs.getString(MorningRecapCoordinator.recapKey(date), null))
        assertNull(prefs.getString(MorningRecapCoordinator.KEY_LAST_SHOWN_DATE, null))
    }

    @Test
    fun `returning to the companion after backgrounding replays the pending recap`() = runBlocking {
        val seen = mutableListOf<MorningRecap?>()

        // Foregrounded: repeatOnLifecycle(STARTED) has an active collector.
        val foreground = launch { coordinator.pending.collect { seen += it } }
        yield() // collector subscribed, received the initial null
        foreground.cancelAndJoin() // backgrounded — collector stopped

        // Produced while backgrounded (fragment not collecting).
        coordinator.produce(recap())
        assertFalse("value must not reach a stopped collector", seen.contains(recap()))

        // Returning to the companion: the collector resubscribes and the
        // StateFlow replays the retained value — nothing was lost.
        val replayed = coordinator.pending.first { it != null }
        assertEquals(recap(), replayed)
    }

    // ── Guard written only when the dialog starts ────────────────────────────

    @Test
    fun `guard is saved only after the dialog starts`() {
        coordinator.produce(recap())
        // ViewModel produced it — still nothing persisted.
        assertNull(prefs.getString(MorningRecapCoordinator.recapKey(date), null))
        assertNull(prefs.getString(MorningRecapCoordinator.KEY_LAST_SHOWN_DATE, null))

        // Dialog onStart() reports success.
        coordinator.onShown(recap())

        assertEquals(
            "user-a|score",
            prefs.getString(MorningRecapCoordinator.recapKey(date), null)
        )
        assertEquals(
            date,
            prefs.getString(MorningRecapCoordinator.KEY_LAST_SHOWN_DATE, null)
        )
        assertNull(coordinator.pending.value)
    }

    @Test
    fun `repeated loads do not produce duplicate recaps`() {
        assertTrue(coordinator.shouldProduce(date, userA, hasRecord = true))
        coordinator.produce(recap())

        // Repeated loadData while the dialog hasn't started: pending blocks.
        assertFalse(coordinator.shouldProduce(date, userA, hasRecord = true))
        assertFalse(coordinator.shouldProduce(date, userA, hasRecord = false))

        // After the dialog started: the persisted guard blocks.
        coordinator.onShown(recap())
        assertFalse(coordinator.shouldProduce(date, userA, hasRecord = true))

        // A fresh coordinator (process restart) is blocked by prefs alone.
        assertFalse(MorningRecapCoordinator(prefs).shouldProduce(date, userA, hasRecord = true))
    }

    // ── DC-13: no-data, then the score arrives ───────────────────────────────

    @Test
    fun `no data recap re-fires once the score becomes available`() {
        val noData = recap(type = MorningRecapType.NO_DATA, score = 0, xp = 0)
        assertTrue(coordinator.shouldProduce(date, userA, hasRecord = false))
        coordinator.produce(noData)
        coordinator.onShown(noData)

        assertEquals(
            "user-a|no_data",
            prefs.getString(MorningRecapCoordinator.recapKey(date), null)
        )
        // No record yet → stays quiet; record arrives → re-fires exactly once.
        assertFalse(coordinator.shouldProduce(date, userA, hasRecord = false))
        assertTrue(coordinator.shouldProduce(date, userA, hasRecord = true))

        val scored = recap(type = MorningRecapType.SCORE, score = 77, xp = 12)
        coordinator.produce(scored)
        coordinator.onShown(scored)

        assertEquals(
            "user-a|score",
            prefs.getString(MorningRecapCoordinator.recapKey(date), null)
        )
        // Shown with score → never again for this date.
        assertFalse(coordinator.shouldProduce(date, userA, hasRecord = true))
    }

    // ── Logout and account switching ─────────────────────────────────────────

    @Test
    fun `logout clears the pending recap without persisting anything`() {
        coordinator.produce(recap())
        coordinator.clearPending() // CompanionViewModel.onLogout()

        assertNull(coordinator.pending.value)
        // Nothing was written — the next account inherits no shown-state
        // and no ghost recap.
        assertNull(prefs.getString(MorningRecapCoordinator.recapKey(date), null))
        assertNull(prefs.getString(MorningRecapCoordinator.KEY_LAST_SHOWN_DATE, null))
    }

    @Test
    fun `a recap produced for one account is discarded rather than shown for another`() {
        val aRecap = recap(userId = userA)
        coordinator.produce(aRecap)

        // CompanionFragment's uid check discards it when user B is signed in.
        coordinator.discard(aRecap)
        assertNull(coordinator.pending.value)
        assertNull(prefs.getString(MorningRecapCoordinator.recapKey(date), null))
    }

    @Test
    fun `one account's persisted guard does not bind another account`() {
        // A saw today's recap.
        val aRecap = recap(userId = userA)
        coordinator.produce(aRecap)
        coordinator.onShown(aRecap)

        assertFalse(coordinator.shouldProduce(date, userA, hasRecord = true))
        // B logs in on the same device: A's guard must not silence B.
        assertTrue(coordinator.shouldProduce(date, userB, hasRecord = true))
    }

    @Test
    fun `a pending recap of one account does not block another account's production`() {
        coordinator.produce(recap(userId = userA))
        assertTrue(coordinator.shouldProduce(date, userB, hasRecord = true))
        // B's production replaces A's pending recap.
        coordinator.produce(recap(userId = userB, score = 61, xp = 9))
        assertEquals(userB, coordinator.pending.value?.userId)
    }

    @Test
    fun `discarding one account's recap does not clear another's pending recap`() {
        val aRecap = recap(userId = userA)
        coordinator.produce(aRecap)
        val bRecap = recap(userId = userB, score = 61, xp = 9)
        coordinator.produce(bRecap)

        coordinator.discard(aRecap) // equality mismatch → no effect
        assertEquals(bRecap, coordinator.pending.value)
    }

    @Test
    fun `legacy guard values without an owner remain device-wide`() {
        // Pre-INC-052 values were written without an owner: they keep their
        // old device-wide meaning, so an updating user's once-per-day rule
        // doesn't regress into a duplicate popup.
        prefs.edit().putString(MorningRecapCoordinator.recapKey(date), "score").apply()
        assertFalse(coordinator.shouldProduce(date, userB, hasRecord = true))

        prefs.edit().putString(MorningRecapCoordinator.recapKey(date), "no_data").apply()
        assertFalse(coordinator.shouldProduce(date, userB, hasRecord = false))
        assertTrue(coordinator.shouldProduce(date, userB, hasRecord = true))
    }
}
