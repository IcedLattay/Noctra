package com.noctra.app

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.noctra.app.data.utils.RoutinePersistenceHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * FR-2.5 — real SharedPreferences, real file. Writes a full resume cache, forces it to disk
 * (commit via a fresh SharedPreferences read through a re-init) and checks every field is
 * intact after RoutinePersistenceHelper.init is run again, as NoctraApplication.onCreate
 * does in a new process after an install.
 *
 * This is NOT a real APK install (instrumentation can't replace its own target app); the
 * real thing is the manual script in refactor-docs/fr-2.5-device-test.md.
 */
@RunWith(AndroidJUnit4::class)
class RoutineCacheSurvivesReinitTest {

    private lateinit var ctx: Context

    @Before
    fun setUp() {
        ctx = InstrumentationRegistry.getInstrumentation().targetContext
        RoutinePersistenceHelper.init(ctx)
        RoutinePersistenceHelper.clear()
    }

    @After
    fun tearDown() {
        RoutinePersistenceHelper.clear()
    }

    @Test
    fun allFieldsSurviveReinit() {
        val h = RoutinePersistenceHelper
        h.setActiveSessionId("session-xyz")
        h.setCurrentStepIndex(2)
        h.setTotalSteps(2) // FR-1.1: the resume dialog's N
        h.setLastActivityTimestamp(1_700_000_000_001L)
        h.setInSessionElapsedMillis(420_000L)
        h.setAwaySince(1_700_000_000_002L)
        h.setStepStart(1_700_000_000_003L)
        h.setInSessionAnchor(1_700_000_000_004L)
        h.setQuickMode(true) // FR-1.4: the ninth field — a Quick session stays Quick on resume
        // apply() is async; make sure it is on disk before "the process dies".
        ctx.getSharedPreferences("routine_persistence_prefs", Context.MODE_PRIVATE).edit().commit()

        h.init(ctx) // what the new process does on launch

        assertEquals("session-xyz", h.getActiveSessionId())
        assertEquals(2, h.getCurrentStepIndex())
        assertEquals(2, h.getTotalSteps())
        assertEquals(1_700_000_000_001L, h.getLastActivityTimestamp())
        assertEquals(420_000L, h.getInSessionElapsedMillis())
        assertEquals(1_700_000_000_002L, h.getAwaySince())
        assertEquals(1_700_000_000_003L, h.getStepStart())
        assertEquals(1_700_000_000_004L, h.getInSessionAnchor())
        assertTrue(h.isQuickMode())
        assertTrue(h.hasActiveSession())
    }
}
