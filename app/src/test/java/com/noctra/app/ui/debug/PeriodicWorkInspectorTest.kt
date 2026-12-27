package com.noctra.app.ui.debug

import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.WorkInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.util.UUID

/**
 * INC-051: the inspector must report what WorkManager actually says —
 * including "nothing there" and "more than one thing there" — and must be
 * honest about the field WorkManager does not expose (enqueue time).
 *
 * [WorkInfo]'s constructor is public, so the mapping and formatting are
 * exercised against real WorkInfo instances without Robolectric.
 */
class PeriodicWorkInspectorTest {

    private fun workInfo(
        id: UUID = UUID.randomUUID(),
        state: WorkInfo.State = WorkInfo.State.ENQUEUED,
        tags: Set<String> = setOf("MorningSyncWorker"),
        runAttemptCount: Int = 0,
        generation: Int = 1,
        constraints: Constraints = Constraints.Builder().build(),
        initialDelayMillis: Long = 0L,
        periodicityInfo: WorkInfo.PeriodicityInfo? = null,
        nextScheduleTimeMillis: Long = 0L,
        stopReason: Int = WorkInfo.STOP_REASON_NOT_STOPPED,
    ): WorkInfo = WorkInfo(
        id,
        state,
        tags,
        Data.EMPTY,
        Data.EMPTY,
        runAttemptCount,
        generation,
        constraints,
        initialDelayMillis,
        periodicityInfo,
        nextScheduleTimeMillis,
        stopReason,
    )

    // ─── Mapping ─────────────────────────────────────────────────────────────

    @Test
    fun `all four production unique work names are inspected`() {
        assertEquals(
            listOf(
                "MorningSyncWorker",
                "MissedSessionCheckerWorker",
                "SleepFinalizationWorker",
                "AuditBackfillWorker",
            ),
            PeriodicWorkInspector.UNIQUE_WORK_NAMES,
        )
    }

    @Test
    fun `work info fields are mapped into the entry`() {
        val id = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val info = workInfo(
            id = id,
            state = WorkInfo.State.RUNNING,
            tags = setOf("MissedSessionCheckerWorker", "audit"),
            runAttemptCount = 3,
            generation = 2,
            constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build(),
            initialDelayMillis = 3_600_000L,
            periodicityInfo = WorkInfo.PeriodicityInfo(86_400_000L, 900_000L),
            nextScheduleTimeMillis = 1_700_000_000_000L,
            stopReason = WorkInfo.STOP_REASON_APP_STANDBY,
        )

        val entry = PeriodicWorkInspector.entryOf(info)

        assertEquals("00000000-0000-0000-0000-000000000001", entry.id)
        assertEquals("RUNNING", entry.state)
        assertFalse(entry.finished)
        assertEquals(3, entry.runAttemptCount)
        assertEquals(2, entry.generation)
        // Tags are sorted so the rendering is stable across queries.
        assertEquals(listOf("MissedSessionCheckerWorker", "audit"), entry.tags)
        assertEquals(86_400_000L, entry.repeatIntervalMillis)
        assertEquals(900_000L, entry.flexIntervalMillis)
        assertEquals("network=CONNECTED", entry.constraints)
        assertEquals(3_600_000L, entry.initialDelayMillis)
        assertEquals(1_700_000_000_000L, entry.nextScheduleTimeMillis)
        assertEquals(WorkInfo.STOP_REASON_APP_STANDBY, entry.stopReason)
    }

    @Test
    fun `a finished state is marked finished`() {
        val entry = PeriodicWorkInspector.entryOf(
            workInfo(state = WorkInfo.State.SUCCEEDED)
        )

        assertTrue(entry.finished)
        assertEquals("SUCCEEDED", entry.state)
    }

    @Test
    fun `a one-time work reports no periodic interval`() {
        val entry = PeriodicWorkInspector.entryOf(workInfo(periodicityInfo = null))

        assertNull(entry.repeatIntervalMillis)
        assertNull(entry.flexIntervalMillis)
    }

    @Test
    fun `constraints list only the flags that are actually set`() {
        val plain = Constraints.Builder().build()
        assertEquals(
            "network=NOT_REQUIRED",
            PeriodicWorkInspector.describeConstraints(plain),
        )

        val demanding = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .build()
        assertEquals(
            "network=CONNECTED, charging, batteryNotLow",
            PeriodicWorkInspector.describeConstraints(demanding),
        )
    }

    // ─── Zero / one / many entries ───────────────────────────────────────────

    @Test
    fun `an empty result is reported as missing work, not as one entry`() {
        val report = PeriodicWorkInspector.reportOf("SleepFinalizationWorker", emptyList())

        assertFalse(report.found)
        assertEquals(0, report.entryCount)
        assertFalse(report.hasExactlyOneEntry)

        val text = PeriodicWorkInspector.formatReport(report)
        assertTrue(text.contains("SleepFinalizationWorker"))
        assertTrue(text.contains("NO ENTRY"))
    }

    @Test
    fun `a single entry is labelled as the expected count`() {
        val report = PeriodicWorkInspector.reportOf(
            "MorningSyncWorker", listOf(workInfo())
        )

        assertTrue(report.found)
        assertTrue(report.hasExactlyOneEntry)

        val text = PeriodicWorkInspector.formatReport(report)
        assertTrue(text.contains("1 entry returned (expected 1)"))
    }

    @Test
    fun `multiple entries are all shown instead of assumed to be one`() {
        val first = workInfo(id = UUID.fromString("00000000-0000-0000-0000-00000000000a"))
        val second = workInfo(
            id = UUID.fromString("00000000-0000-0000-0000-00000000000b"),
            state = WorkInfo.State.SUCCEEDED,
        )
        val report = PeriodicWorkInspector.reportOf(
            "AuditBackfillWorker", listOf(first, second)
        )

        assertFalse(report.hasExactlyOneEntry)
        assertEquals(2, report.entryCount)

        val text = PeriodicWorkInspector.formatReport(report)
        assertTrue(text.contains("2 ENTRIES returned (expected 1)"))
        assertTrue(text.contains("00000000-0000-0000-0000-00000000000a"))
        assertTrue(text.contains("00000000-0000-0000-0000-00000000000b"))
        assertTrue(text.contains("#1"))
        assertTrue(text.contains("#2"))
    }

    @Test
    fun `a failed query is reported inline without hiding the name`() {
        val report = PeriodicWorkInspector.UniqueWorkReport(
            uniqueName = "MissedSessionCheckerWorker",
            entries = emptyList(),
            error = "java.util.concurrent.TimeoutException",
        )

        val text = PeriodicWorkInspector.formatReport(report)
        assertTrue(text.contains("MissedSessionCheckerWorker"))
        assertTrue(text.contains("QUERY FAILED"))
        assertTrue(text.contains("TimeoutException"))
    }

    // ─── Formatting ──────────────────────────────────────────────────────────

    @Test
    fun `durations read as hours, minutes and seconds`() {
        assertEquals("24h 0m", PeriodicWorkInspector.formatDuration(86_400_000L))
        assertEquals("9h 12m", PeriodicWorkInspector.formatDuration(33_120_000L))
        assertEquals("5m 0s", PeriodicWorkInspector.formatDuration(300_000L))
        assertEquals("1m 30s", PeriodicWorkInspector.formatDuration(90_000L))
        assertEquals("45s", PeriodicWorkInspector.formatDuration(45_000L))
        assertEquals("0s", PeriodicWorkInspector.formatDuration(0L))
        assertEquals("0s", PeriodicWorkInspector.formatDuration(500L))
        // Magnitude, never a negative duration.
        assertEquals("45s", PeriodicWorkInspector.formatDuration(-45_000L))
    }

    @Test
    fun `next run shows the absolute time and how far away it is`() {
        val zone = ZoneOffset.UTC
        val now = 1_700_000_000_000L
        val inEightHours = now + 8 * 3600_000L

        val text = PeriodicWorkInspector.formatNextRun(inEightHours, now, zone)
        assertTrue(text.contains("8h 0m"))
        assertTrue(text.startsWith(PeriodicWorkInspector.formatEpoch(inEightHours, zone)))

        val overdue = PeriodicWorkInspector.formatNextRun(now - 90_000L, now, zone)
        assertTrue(overdue.contains("1m 30s ago"))
    }

    @Test
    fun `a zero next-run time reads as not scheduled`() {
        assertEquals(
            "not scheduled",
            PeriodicWorkInspector.formatNextRun(0L, 1_700_000_000_000L, ZoneOffset.UTC),
        )
        assertEquals(
            "not scheduled",
            PeriodicWorkInspector.formatNextRun(-1L, 1_700_000_000_000L, ZoneOffset.UTC),
        )
    }

    @Test
    fun `epoch formatting is stable in a fixed zone`() {
        assertEquals(
            "1970-01-01 00:00:00",
            PeriodicWorkInspector.formatEpoch(0L, ZoneOffset.UTC),
        )
        // 1_700_000_000_000 is 2023-11-14 22:13:20 UTC.
        assertEquals(
            "2023-11-14 22:13:20",
            PeriodicWorkInspector.formatEpoch(1_700_000_000_000L, ZoneOffset.UTC),
        )
    }

    @Test
    fun `an entry shows id, tags, interval, delay, next run and constraints`() {
        val info = workInfo(
            id = UUID.fromString("00000000-0000-0000-0000-00000000000c"),
            tags = setOf("SleepFinalizationWorker"),
            periodicityInfo = WorkInfo.PeriodicityInfo(86_400_000L, 0L),
            initialDelayMillis = 33_120_000L,
            nextScheduleTimeMillis = 1_700_000_086_400L,
            constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build(),
        )
        val now = 1_700_000_000_000L

        val text = PeriodicWorkInspector.formatEntry(
            PeriodicWorkInspector.entryOf(info), 1, now, ZoneOffset.UTC
        )

        assertTrue(text.contains("#1 ENQUEUED"))
        assertTrue(text.contains("attempt 0"))
        assertTrue(text.contains("id=00000000-0000-0000-0000-00000000000c"))
        assertTrue(text.contains("tags=[SleepFinalizationWorker]"))
        assertTrue(text.contains("every 24h 0m"))
        assertTrue(text.contains("flex 0s"))
        assertTrue(text.contains("initial delay: 9h 12m"))
        assertTrue(text.contains("next run: 2023-11-14 22:14:46"))
        assertTrue(text.contains("constraints: network=CONNECTED"))
    }

    @Test
    fun `one-time work says it is not periodic`() {
        val text = PeriodicWorkInspector.formatEntry(
            PeriodicWorkInspector.entryOf(workInfo(periodicityInfo = null)),
            index = 1,
            nowMillis = 0L,
            zone = ZoneOffset.UTC,
        )

        assertTrue(text.contains("not periodic (one-time request)"))
        assertTrue(text.contains("next run: not scheduled"))
    }

    @Test
    fun `a non-zero stop reason is spelled out`() {
        val text = PeriodicWorkInspector.formatEntry(
            PeriodicWorkInspector.entryOf(
                workInfo(stopReason = WorkInfo.STOP_REASON_APP_STANDBY)
            ),
            index = 1,
            nowMillis = 0L,
            zone = ZoneOffset.UTC,
        )

        assertTrue(text.contains("stop reason: app standby ("))
    }

    @Test
    fun `no stop reason means no stop reason line`() {
        val text = PeriodicWorkInspector.formatEntry(
            PeriodicWorkInspector.entryOf(workInfo()),
            index = 1,
            nowMillis = 0L,
            zone = ZoneOffset.UTC,
        )

        assertFalse(text.contains("stop reason"))
    }

    @Test
    fun `the unavailable enqueue time is declared instead of guessed`() {
        val text = PeriodicWorkInspector.format(
            listOf(PeriodicWorkInspector.reportOf("MorningSyncWorker", emptyList())),
            nowMillis = 0L,
            zone = ZoneOffset.UTC,
        )

        assertTrue(text.contains(PeriodicWorkInspector.ENQUEUE_TIME_UNAVAILABLE))
        assertTrue(text.contains("WorkManager's public WorkInfo exposes no enqueue timestamp"))
    }

    @Test
    fun `every inspected name appears in a full snapshot`() {
        val reports = PeriodicWorkInspector.UNIQUE_WORK_NAMES.map {
            PeriodicWorkInspector.reportOf(it, emptyList())
        }

        val text = PeriodicWorkInspector.format(reports, nowMillis = 0L, zone = ZoneOffset.UTC)

        PeriodicWorkInspector.UNIQUE_WORK_NAMES.forEach { name ->
            assertTrue("missing $name", text.contains("── $name ──"))
        }
        assertEquals(4, text.split("NO ENTRY").size - 1)
    }
}
