package com.noctra.app.ui.debug

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.work.NetworkType
import com.noctra.app.utils.FakePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * INC-051: the two things this diagnostic exists to get right — how the
 * one-time request is built (delay + optional CONNECTED constraint + distinct
 * tag/id per run) and what gets recorded about it (enqueue time, start time,
 * final state), so the panel can be reopened later and still tell the story.
 *
 * The project has no Robolectric, so persistence is exercised through the
 * same in-memory [FakePrefs] trick [com.noctra.app.utils.NotificationPreferencesTest]
 * uses; WorkManager request construction is plain object building.
 */
class WorkerDeliveryDiagnosticTest {

    private fun fakeContext(): Context {
        val fake = FakePrefs()
        return object : ContextWrapper(null) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = fake
        }
    }

    private fun enqueuedRun(
        runId: String = "r1",
        delayMillis: Long = 60_000,
        requireNetwork: Boolean = false,
        enqueuedAt: Long = 1_000,
    ) = ProbeRun(runId, delayMillis, requireNetwork, enqueuedAt, null, "ENQUEUED")

    // ─── Request construction ────────────────────────────────────────────────

    // WorkManager 2.11 exposes a request's delay/constraints/input only via
    // WorkSpec (WorkRequest itself carries just id + tags), so that is where
    // the assertions have to look.
    private fun specOf(request: androidx.work.OneTimeWorkRequest) = request.workSpec

    @Test
    fun `initial delay is applied exactly as configured`() {
        assertEquals(60_000L, specOf(WorkerDeliveryDiagnostic.buildRequest("r1", 60_000, false)).initialDelay)
        assertEquals(0L, specOf(WorkerDeliveryDiagnostic.buildRequest("r2", 0, false)).initialDelay)
        assertEquals(5_000L, specOf(WorkerDeliveryDiagnostic.buildRequest("r3", 5_000, false)).initialDelay)
    }

    @Test
    fun `connected network constraint only when requested`() {
        val withNetwork = specOf(WorkerDeliveryDiagnostic.buildRequest("r1", 1_000, true))
        assertEquals(NetworkType.CONNECTED, withNetwork.constraints.requiredNetworkType)

        val withoutNetwork = specOf(WorkerDeliveryDiagnostic.buildRequest("r2", 1_000, false))
        assertEquals(NetworkType.NOT_REQUIRED, withoutNetwork.constraints.requiredNetworkType)
    }

    @Test
    fun `each run gets its own id and tag while sharing the probe tag`() {
        val first = WorkerDeliveryDiagnostic.buildRequest("rA", 1_000, false)
        val second = WorkerDeliveryDiagnostic.buildRequest("rB", 1_000, false)

        assertTrue(first.tags.contains(WorkerDeliveryDiagnostic.SHARED_TAG))
        assertTrue(first.tags.contains(WorkerDeliveryDiagnostic.tagFor("rA")))
        assertFalse(first.tags.contains(WorkerDeliveryDiagnostic.tagFor("rB")))

        // Distinct WorkRequest ids: nothing can replace or cancel a sibling run.
        assertNotEquals(first.id, second.id)
    }

    @Test
    fun `run id travels in the input data`() {
        val request = WorkerDeliveryDiagnostic.buildRequest("r-42", 1_000, true)
        assertEquals("r-42", specOf(request).input.getString(WorkerDeliveryDiagnostic.KEY_RUN_ID))
    }

    @Test
    fun `run ids never repeat`() {
        val now = 1_700_000_000_000L
        assertNotEquals(
            WorkerDeliveryDiagnostic.newRunId(now),
            WorkerDeliveryDiagnostic.newRunId(now)
        )
        assertNotEquals(
            WorkerDeliveryDiagnostic.newRunId(1L),
            WorkerDeliveryDiagnostic.newRunId(2L)
        )
    }

    @Test
    fun `run id is recovered from work info tags`() {
        val tags = setOf(
            WorkerDeliveryDiagnostic.SHARED_TAG,
            WorkerDeliveryDiagnostic.tagFor("r7"),
        )
        assertEquals("r7", WorkerDeliveryDiagnostic.runIdFromTags(tags))
        assertNull(WorkerDeliveryDiagnostic.runIdFromTags(setOf("MissedSessionCheckerWorker")))
    }

    @Test
    fun `delay field parsing falls back to the default and clamps`() {
        assertEquals(60L, WorkerDeliveryDiagnostic.parseDelaySeconds(null))
        assertEquals(60L, WorkerDeliveryDiagnostic.parseDelaySeconds(""))
        assertEquals(60L, WorkerDeliveryDiagnostic.parseDelaySeconds("   "))
        assertEquals(60L, WorkerDeliveryDiagnostic.parseDelaySeconds("soon"))
        assertEquals(45L, WorkerDeliveryDiagnostic.parseDelaySeconds("45"))
        assertEquals(0L, WorkerDeliveryDiagnostic.parseDelaySeconds("-3"))
        assertEquals(12L, WorkerDeliveryDiagnostic.parseDelaySeconds(" 12 "))
        assertEquals(3600L, WorkerDeliveryDiagnostic.parseDelaySeconds("99999"))
    }

    // ─── Timestamp / state recording ─────────────────────────────────────────

    @Test
    fun `enqueue time, start time and state are all recorded`() {
        val context = fakeContext()
        WorkerDeliveryDiagnostic.recordEnqueued(context, enqueuedRun())

        val beforeStart = WorkerDeliveryDiagnostic.loadRun(context, "r1")!!
        assertEquals(1_000L, beforeStart.enqueuedAtMillis)
        assertNull(beforeStart.startedAtMillis)
        assertEquals("ENQUEUED", beforeStart.state)

        assertTrue(WorkerDeliveryDiagnostic.recordStart(context, "r1", 61_500L))

        val afterStart = WorkerDeliveryDiagnostic.loadRun(context, "r1")!!
        assertEquals(61_500L, afterStart.startedAtMillis)
        assertEquals("RUNNING", afterStart.state)
        // The requested delay and network constraint survive the update.
        assertEquals(60_000L, afterStart.delayMillis)
        assertFalse(afterStart.requireNetwork)
        assertEquals(1_000L, afterStart.enqueuedAtMillis)
    }

    @Test
    fun `a start for an unknown run is ignored rather than invented`() {
        val context = fakeContext()

        assertFalse(WorkerDeliveryDiagnostic.recordStart(context, "ghost", 5_000L))

        assertNull(WorkerDeliveryDiagnostic.loadRun(context, "ghost"))
        assertTrue(WorkerDeliveryDiagnostic.loadRuns(context).isEmpty())
    }

    @Test
    fun `parallel runs never overwrite each other`() {
        val context = fakeContext()
        WorkerDeliveryDiagnostic.recordEnqueued(
            context, enqueuedRun(runId = "r1", enqueuedAt = 1_000)
        )
        WorkerDeliveryDiagnostic.recordEnqueued(
            context, enqueuedRun(runId = "r2", delayMillis = 5_000, enqueuedAt = 2_000)
        )
        WorkerDeliveryDiagnostic.recordStart(context, "r1", 61_000L)

        val runs = WorkerDeliveryDiagnostic.loadRuns(context)
        assertEquals(2, runs.size)
        // Newest first.
        assertEquals("r2", runs[0].runId)
        assertEquals("r1", runs[1].runId)

        assertEquals(60_000L, WorkerDeliveryDiagnostic.loadRun(context, "r1")!!.delayMillis)
        assertEquals(5_000L, WorkerDeliveryDiagnostic.loadRun(context, "r2")!!.delayMillis)
        assertEquals(61_000L, WorkerDeliveryDiagnostic.loadRun(context, "r1")!!.startedAtMillis)
        assertNull(WorkerDeliveryDiagnostic.loadRun(context, "r2")!!.startedAtMillis)
    }

    @Test
    fun `network flag round-trips through storage`() {
        val context = fakeContext()
        WorkerDeliveryDiagnostic.recordEnqueued(
            context, enqueuedRun(runId = "r1", requireNetwork = true)
        )

        assertTrue(WorkerDeliveryDiagnostic.loadRun(context, "r1")!!.requireNetwork)
    }

    @Test
    fun `observed final state is persisted alongside the timestamps`() {
        val context = fakeContext()
        WorkerDeliveryDiagnostic.recordEnqueued(context, enqueuedRun())
        WorkerDeliveryDiagnostic.recordStart(context, "r1", 61_500L)

        val merged = WorkerDeliveryDiagnostic.applyObservedStates(
            context, mapOf("r1" to "SUCCEEDED")
        )

        assertEquals(1, merged.size)
        assertEquals("SUCCEEDED", merged[0].state)
        assertEquals(61_500L, merged[0].startedAtMillis)
        assertEquals(1_000L, merged[0].enqueuedAtMillis)
        // Persisted, not just returned: reopening the app still sees it.
        assertEquals(
            "SUCCEEDED",
            WorkerDeliveryDiagnostic.loadRun(context, "r1")!!.state
        )
    }

    @Test
    fun `observations of runs we never recorded are ignored`() {
        val context = fakeContext()
        WorkerDeliveryDiagnostic.recordEnqueued(context, enqueuedRun(runId = "r1"))

        val merged = WorkerDeliveryDiagnostic.applyObservedStates(
            context, mapOf("r1" to "ENQUEUED", "r-unknown" to "FAILED")
        )

        assertEquals(listOf("r1"), merged.map { it.runId })
        assertEquals(1, WorkerDeliveryDiagnostic.loadRuns(context).size)
    }

    @Test
    fun `a terminal state is never rewritten by a later observation`() {
        val succeeded = enqueuedRun().copy(state = "SUCCEEDED")

        assertEquals(
            "SUCCEEDED",
            WorkerDeliveryDiagnostic.mergeObserved(succeeded, "FAILED").state
        )
        assertEquals(
            "SUCCEEDED",
            WorkerDeliveryDiagnostic.mergeObserved(succeeded, "RUNNING").state
        )
    }

    @Test
    fun `a stale earlier state never regresses a record`() {
        val running = enqueuedRun().copy(startedAtMillis = 61_500L, state = "RUNNING")

        assertEquals("RUNNING", WorkerDeliveryDiagnostic.mergeObserved(running, "ENQUEUED").state)
        assertEquals("RUNNING", WorkerDeliveryDiagnostic.mergeObserved(running, null).state)
        assertEquals("RUNNING", WorkerDeliveryDiagnostic.mergeObserved(running, "RUNNING").state)
        assertEquals("SUCCEEDED", WorkerDeliveryDiagnostic.mergeObserved(running, "SUCCEEDED").state)
    }

    // ─── Display contract ────────────────────────────────────────────────────

    @Test
    fun `description shows delay, network, both timestamps and state`() {
        val text = WorkerDeliveryDiagnostic.describe(
            ProbeRun("r1", 60_000, true, 1_000, 61_500, "SUCCEEDED")
        )

        assertTrue(text.contains("r1"))
        assertTrue(text.contains("60s"))
        assertTrue(text.contains("CONNECTED"))
        assertTrue(text.contains("SUCCEEDED"))
        assertTrue(text.contains("enqueued"))
        assertTrue(text.contains("started"))
    }

    @Test
    fun `a run that never started says so instead of guessing`() {
        val text = WorkerDeliveryDiagnostic.describe(
            ProbeRun("r1", 5_000, false, 1_000, null, "ENQUEUED")
        )

        assertTrue(text.contains("none"))
        assertTrue(text.contains("—"))
        assertFalse(text.contains("+"))
    }
}
