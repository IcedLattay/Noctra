package com.noctra.app.ui.companion

import com.noctra.app.data.model.SleepRecord
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * INC-052: settlement must survive interruption without paying twice, and
 * duplicate attempts inside one process must collapse to a single payment.
 */
class MorningXpSettlementTest {

    /** In-memory stand-in for sleep_records + the xp_settled column. */
    private class FakeRecords {
        val rows = mutableMapOf<String, SleepRecord>()

        fun add(date: String, xp: Int, settled: Boolean = false) {
            rows[date] = SleepRecord(
                id = date,
                userId = "u1",
                sessionDate = date,
                xpAccrued = xp,
                xpSettled = settled
            )
        }

        fun unsettled(): List<SleepRecord> =
            rows.values.filter { !it.xpSettled }.sortedBy { it.sessionDate }

        fun markSettled(date: String) {
            rows[date] = rows.getValue(date).copy(xpSettled = true)
        }
    }

    private class Harness(
        val store: FakeRecords,
        val applications: MutableList<Int> = mutableListOf()
    ) {
        var failApply = false
        var failMark = false

        val settlement = MorningXpSettlement(
            fetchUnsettled = { _ -> store.unsettled() },
            applyXp = { _, amount ->
                if (failApply) throw IOException("ledger write failed")
                applications += amount
            },
            markSettled = { _, date ->
                if (failMark) throw IOException("mark failed")
                store.markSettled(date)
            }
        )
    }

    // ── Happy path + duplicate attempts ──────────────────────────────────────

    @Test
    fun `settlement pays once marks every row and a duplicate attempt is a no-op`() = runBlocking {
        val h = Harness(FakeRecords().apply {
            add("2026-12-25", 10)
            add("2026-12-24", 5)
        })

        val first = h.settlement.settle("u1")
        assertEquals(15, first.total)
        assertEquals(2, first.nights)
        assertEquals(listOf(15), h.applications)
        assertTrue(h.store.unsettled().isEmpty())

        // Second attempt in the same process: nothing left to pay.
        val second = h.settlement.settle("u1")
        assertEquals(0, second.total)
        assertEquals(0, second.nights)
        assertEquals(listOf(15), h.applications)
    }

    @Test
    fun `nothing unsettled means no ledger write at all`() = runBlocking {
        val h = Harness(FakeRecords().apply { add("2026-12-25", 10, settled = true) })

        val result = h.settlement.settle("u1")
        assertEquals(0, result.total)
        assertEquals(0, result.nights)
        assertTrue(h.applications.isEmpty())
    }

    @Test
    fun `concurrent duplicate attempts settle exactly once`() = runBlocking {
        val h = Harness(FakeRecords().apply { add("2026-12-25", 10) })

        val results = listOf(
            async { h.settlement.settle("u1") },
            async { h.settlement.settle("u1") }
        ).awaitAll()

        assertEquals(10, results.sumOf { it.total })
        assertEquals(listOf(10), h.applications)
        assertTrue(h.store.unsettled().isEmpty())
    }

    // ── Interruption handling ────────────────────────────────────────────────

    @Test
    fun `interrupted settle marks are retried without paying twice`() = runBlocking {
        val h = Harness(FakeRecords().apply { add("2026-12-25", 10) })
        h.failMark = true

        // Ledger write succeeded, marks failed (the pre-existing danger window).
        val interrupted = h.settlement.settle("u1")
        assertEquals(10, interrupted.total)
        assertEquals(listOf(10), h.applications)
        assertEquals(1, h.store.unsettled().size) // marks did not land

        // Retry: the marks are re-run, the payment is NOT repeated.
        h.failMark = false
        val retry = h.settlement.settle("u1")
        assertEquals(0, retry.total)
        assertEquals(listOf(10), h.applications)
        assertTrue(h.store.unsettled().isEmpty())
    }

    @Test
    fun `failed ledger write leaves rows unsettled and is retried later`() = runBlocking {
        val h = Harness(FakeRecords().apply { add("2026-12-25", 10) })
        h.failApply = true

        var threw = false
        try {
            h.settlement.settle("u1")
        } catch (e: IOException) {
            threw = true
        }
        assertTrue(threw)
        assertTrue("nothing may be applied", h.applications.isEmpty())
        // The old code swallowed the failure and marked the rows anyway —
        // XP was silently lost. Now the row stays unsettled for a retry.
        assertEquals(1, h.store.unsettled().size)

        h.failApply = false
        val retry = h.settlement.settle("u1")
        assertEquals(10, retry.total)
        assertEquals(listOf(10), h.applications)
        assertTrue(h.store.unsettled().isEmpty())
    }

    @Test
    fun `partial mark failure settles the rest and only retries the failed night`() = runBlocking {
        val store = FakeRecords().apply {
            add("2026-12-25", 10)
            add("2026-12-24", 5)
        }
        val applications = mutableListOf<Int>()
        var failDate: String? = "2026-12-24"
        val settlement = MorningXpSettlement(
            fetchUnsettled = { _ -> store.unsettled() },
            applyXp = { _, amount -> applications += amount },
            markSettled = { _, date ->
                if (date == failDate) throw IOException("mark failed")
                store.markSettled(date)
            }
        )

        val first = settlement.settle("u1")
        assertEquals(15, first.total)
        assertEquals(listOf(15), applications)
        assertEquals(listOf("2026-12-24"), store.unsettled().map { it.sessionDate })

        // Retry pays only what is still outstanding: nothing (both nights
        // were already applied), then marks the failed night.
        failDate = null
        val retry = settlement.settle("u1")
        assertEquals(0, retry.total)
        assertEquals(listOf(15), applications)
        assertTrue(store.unsettled().isEmpty())
    }
}
