package com.noctra.app.utils

import com.noctra.app.data.utils.RoutinePersistenceHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FR-2.1 — the three persisted timing fields (in-session elapsed, away-since,
 * step-start) sit next to the existing session id / step index / last-activity
 * timestamp, and clear() removes all of them.
 *
 * The helper is an object backed by SharedPreferences; the project has no
 * Robolectric/Mockito, so an in-memory fake is injected into its `prefs` field.
 */
class RoutinePersistenceHelperTest {

    @Before
    fun setUp() {
        FakePrefs.install()
    }

    @Test
    fun `new fields default to zero`() {
        assertEquals(0L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(0L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `new fields round trip`() {
        RoutinePersistenceHelper.setInSessionElapsedMillis(754_000L)
        RoutinePersistenceHelper.setAwaySince(1_700_000_000_000L)
        RoutinePersistenceHelper.setStepStart(1_700_000_005_000L)

        assertEquals(754_000L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(1_700_000_000_000L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(1_700_000_005_000L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `new fields coexist with existing fields without clobbering`() {
        RoutinePersistenceHelper.setActiveSessionId("abc")
        RoutinePersistenceHelper.setCurrentStepIndex(2)
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setInSessionElapsedMillis(222L)
        RoutinePersistenceHelper.setAwaySince(333L)
        RoutinePersistenceHelper.setStepStart(444L)

        assertEquals("abc", RoutinePersistenceHelper.getActiveSessionId())
        assertEquals(2, RoutinePersistenceHelper.getCurrentStepIndex())
        assertEquals(111L, RoutinePersistenceHelper.getLastActivityTimestamp())
        assertEquals(222L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(333L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(444L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `clearAwaySince only clears away-since`() {
        RoutinePersistenceHelper.setInSessionElapsedMillis(222L)
        RoutinePersistenceHelper.setAwaySince(333L)
        RoutinePersistenceHelper.setStepStart(444L)

        RoutinePersistenceHelper.clearAwaySince()

        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(222L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(444L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `clear removes every field including the three new ones`() {
        RoutinePersistenceHelper.setActiveSessionId("abc")
        RoutinePersistenceHelper.setCurrentStepIndex(2)
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setInSessionElapsedMillis(222L)
        RoutinePersistenceHelper.setAwaySince(333L)
        RoutinePersistenceHelper.setStepStart(444L)
        assertTrue(RoutinePersistenceHelper.hasActiveSession())

        RoutinePersistenceHelper.clear()

        assertEquals(null, RoutinePersistenceHelper.getActiveSessionId())
        assertEquals(0, RoutinePersistenceHelper.getCurrentStepIndex())
        assertEquals(0L, RoutinePersistenceHelper.getLastActivityTimestamp())
        assertEquals(0L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(0L, RoutinePersistenceHelper.getStepStart())
        assertFalse(RoutinePersistenceHelper.hasActiveSession())
    }

    // ─── FR-2.3: fourth timing field ─────────────────────────────────────

    @Test
    fun `in-session anchor defaults to zero and round trips`() {
        assertEquals(0L, RoutinePersistenceHelper.getInSessionAnchor())
        RoutinePersistenceHelper.setInSessionAnchor(1_700_000_009_000L)
        assertEquals(1_700_000_009_000L, RoutinePersistenceHelper.getInSessionAnchor())
    }

    @Test
    fun `clear removes the in-session anchor`() {
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setInSessionAnchor(555L)

        RoutinePersistenceHelper.clear()

        assertEquals(0L, RoutinePersistenceHelper.getInSessionAnchor())
    }

    // ─── FR-1.1: total_steps ─────────────────────────────────────────────

    @Test
    fun `clear removes total steps`() {
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setTotalSteps(2)
        assertEquals(2, RoutinePersistenceHelper.getTotalSteps())

        RoutinePersistenceHelper.clear()

        // 0 = not recorded, so offerResume falls back instead of reusing a stale count.
        assertEquals(0, RoutinePersistenceHelper.getTotalSteps())
    }

    // ─── FR-1.4: quick_mode (ninth field) ────────────────────────────────

    @Test
    fun `quick mode defaults to false - a normal session or a cache from before Quick`() {
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        assertFalse(RoutinePersistenceHelper.isQuickMode())
    }

    @Test
    fun `quick mode round trips and coexists with the other fields`() {
        RoutinePersistenceHelper.setActiveSessionId("abc")
        RoutinePersistenceHelper.setCurrentStepIndex(1)
        RoutinePersistenceHelper.setTotalSteps(3)
        RoutinePersistenceHelper.setQuickMode(true)

        assertTrue(RoutinePersistenceHelper.isQuickMode())
        assertEquals("abc", RoutinePersistenceHelper.getActiveSessionId())
        assertEquals(1, RoutinePersistenceHelper.getCurrentStepIndex())
        assertEquals(3, RoutinePersistenceHelper.getTotalSteps())

        RoutinePersistenceHelper.setQuickMode(false) // a later normal session overwrites it
        assertFalse(RoutinePersistenceHelper.isQuickMode())
    }

    @Test
    fun `clear removes quick mode`() {
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setQuickMode(true)

        RoutinePersistenceHelper.clear()

        assertFalse(RoutinePersistenceHelper.isQuickMode())
        assertFalse(FakePrefsKeys.present().contains("quick_mode"))
    }

    private object FakePrefsKeys {
        fun present(): Set<String> {
            val f = RoutinePersistenceHelper::class.java.getDeclaredField("prefs")
            f.isAccessible = true
            return (f.get(RoutinePersistenceHelper) as FakePrefs).map.keys
        }
    }
}
