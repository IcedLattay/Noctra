package com.noctra.app.ui.companion

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * INC-052 follow-up: settlement now runs as one atomic Postgres function
 * (`settle_morning_xp`, MIGRATION 13 in supabase_migrations.sql). These
 * tests pin the app-side contract against a fake database that mirrors the
 * SQL semantics: auth check, ledger row lock, claim-and-sum in one
 * statement, add + mark — or nothing at all on failure.
 *
 * LIMITATION — no database test harness exists in this project (no psql,
 * docker, Supabase CLI or Testcontainers, and the shared Supabase project
 * must not be touched), so the SQL itself — real row locking, transaction
 * rollback, RLS and auth.uid() — is NOT executed here. The fake emulates
 * that behavior; the migration must be verified manually in a Supabase SQL
 * editor (see the INC-052 report for the checklist).
 */
class MorningXpSettlementTest {

    /**
     * In-memory mirror of the `settle_morning_xp()` transaction:
     * auth.uid check → lock ledger row → claim unsettled rows and sum them
     * → add to total_xp (clamped at 0) and mark xp_settled. Any failure
     * undoes every change (rollback).
     */
    private class FakeDb(val authUid: String = "u1") {
        val ledger = mutableMapOf<String, Int>() // user_id -> total_xp (absent = no row)
        private val rows = mutableListOf<Row>()
        private val lock = Mutex() // the reward_ledger row lock

        /** Injected failure — simulates an exception inside the transaction. */
        var failWith: Exception? = null

        data class Row(
            val userId: String,
            val sessionDate: String,
            val xp: Int,
            var settled: Boolean
        )

        fun giveLedger(user: String, totalXp: Int) {
            ledger[user] = totalXp
        }

        fun addRow(user: String, date: String, xp: Int) {
            rows += Row(user, date, xp, settled = false)
        }

        fun unsettled(user: String): List<Row> = rows.filter { it.userId == user && !it.settled }

        suspend fun settleMorningXp(pUserId: String): MorningXpSettlement.AtomicResult =
            lock.withLock {
                // a. p_user_id must be the authenticated caller.
                if (pUserId != authUid) {
                    throw SecurityException(
                        "42501: p_user_id $pUserId does not match auth.uid()"
                    )
                }
                // b. The ledger row must exist and is locked for the call.
                val totalXp = ledger[pUserId]
                    ?: throw IOException("P0002: no reward_ledger row for user $pUserId")

                // c. Claim + sum in one statement: the marked set IS the summed set.
                val claimed = unsettled(pUserId)
                val sum = claimed.sumOf { it.xp }

                // d. Add to the ledger (clamped at 0) and mark the rows.
                claimed.forEach { it.settled = true }
                if (claimed.isNotEmpty()) {
                    ledger[pUserId] = (totalXp + sum).coerceAtLeast(0)
                }

                // Failure inside the transaction → everything above rolls back.
                failWith?.let { failure ->
                    claimed.forEach { it.settled = false }
                    ledger[pUserId] = totalXp
                    throw failure
                }

                MorningXpSettlement.AtomicResult(sum, claimed.size)
            }
    }

    private fun settlement(db: FakeDb) = MorningXpSettlement(
        settleAtomically = { uid -> db.settleMorningXp(uid) }
    )

    // ── Duplicate attempts ──────────────────────────────────────────────────

    @Test
    fun `two sequential calls pay once and the second reports the first payment`() = runBlocking {
        val db = FakeDb().apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 10)
            addRow("u1", "2026-12-24", 5)
        }
        val settlement = settlement(db)

        val first = settlement.settle("u1")
        assertEquals(15, first.total)
        assertEquals(2, first.nights)
        assertEquals(115, db.ledger["u1"])
        assertTrue(db.unsettled("u1").isEmpty())

        // Second call: nothing may be paid again — but a re-shown dialog
        // must still display what was actually paid.
        val second = settlement.settle("u1")
        assertEquals(15, second.total)
        assertEquals(2, second.nights)
        assertEquals("the ledger must not move twice", 115, db.ledger["u1"])
    }

    @Test
    fun `a fresh settlement instance over the same database cannot pay again`() = runBlocking {
        // Simulates the next app process: the in-process state is gone,
        // only the claimed rows in the database prevent a second payment.
        val db = FakeDb().apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 10)
        }

        assertEquals(10, settlement(db).settle("u1").total)
        assertEquals(110, db.ledger["u1"])

        val nextProcess = settlement(db).settle("u1")
        assertEquals(0, nextProcess.total)
        assertEquals(0, nextProcess.nights)
        assertEquals(110, db.ledger["u1"])
        assertTrue(db.unsettled("u1").isEmpty())
    }

    @Test
    fun `concurrent calls settle exactly once`() = runBlocking {
        val db = FakeDb().apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 10)
        }
        val settlement = settlement(db)

        val results = listOf(
            async { settlement.settle("u1") },
            async { settlement.settle("u1") }
        ).awaitAll()

        assertEquals(110, db.ledger["u1"])
        assertTrue(db.unsettled("u1").isEmpty())
        // Both callers see the single payment (the second is the memo).
        results.forEach {
            assertEquals(10, it.total)
            assertEquals(1, it.nights)
        }
    }

    // ── Edge cases in the database function ─────────────────────────────────

    @Test
    fun `no unsettled rows means no payment and a zero result`() = runBlocking {
        val db = FakeDb().apply { giveLedger("u1", 100) }
        val settlement = settlement(db)

        val result = settlement.settle("u1")
        assertEquals(0, result.total)
        assertEquals(0, result.nights)
        assertEquals(100, db.ledger["u1"])

        // Still zero on a repeat — nothing was ever paid, so no memo exists.
        assertEquals(0, settlement.settle("u1").total)
    }

    @Test
    fun `zero XP rows are marked settled without moving the ledger`() = runBlocking {
        val db = FakeDb().apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 0)
        }

        val result = settlement(db).settle("u1")
        assertEquals(0, result.total)
        assertEquals(1, result.nights)
        assertEquals(100, db.ledger["u1"])
        assertTrue(db.unsettled("u1").isEmpty())
    }

    @Test
    fun `negative XP total is applied and the ledger is clamped at zero`() = runBlocking {
        // tierXp() awards -100 for a poor night (SleepSyncManager).
        val db = FakeDb().apply {
            giveLedger("u1", 60)
            addRow("u1", "2026-12-25", -100)
        }

        val result = settlement(db).settle("u1")
        assertEquals(-100, result.total)
        assertEquals(1, result.nights)
        // The app's old client path coerced the new total at 0; the SQL
        // function preserves that with greatest(total_xp + v_total, 0).
        assertEquals(0, db.ledger["u1"])
        assertTrue(db.unsettled("u1").isEmpty())
    }

    // ── Failure paths ───────────────────────────────────────────────────────

    @Test
    fun `missing ledger row fails and leaves rows unsettled for retry`() = runBlocking {
        val db = FakeDb().apply { addRow("u1", "2026-12-25", 10) } // no ledger row yet
        val settlement = settlement(db)

        var threw = false
        try {
            settlement.settle("u1")
        } catch (e: IOException) {
            threw = true
        }
        assertTrue(threw)
        assertEquals("nothing may be claimed", 1, db.unsettled("u1").size)
        assertNull(db.ledger["u1"])

        // Ledger row created later (e.g. onboarding race) → retry pays.
        db.giveLedger("u1", 0)
        val retry = settlement.settle("u1")
        assertEquals(10, retry.total)
        assertEquals(1, retry.nights)
        assertEquals(10, db.ledger["u1"])
    }

    @Test
    fun `unauthorized user id is rejected without touching anything`() = runBlocking {
        val db = FakeDb(authUid = "u1").apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 10)
        }
        val settlement = settlement(db)

        var threw = false
        try {
            settlement.settle("u2") // not auth.uid() — the SQL raises 42501
        } catch (e: SecurityException) {
            threw = true
        }
        assertTrue(threw)
        assertEquals(100, db.ledger["u1"])
        assertEquals(1, db.unsettled("u1").size)

        // The legitimate caller is unaffected afterwards.
        assertEquals(10, settlement.settle("u1").total)
        assertEquals(110, db.ledger["u1"])
    }

    @Test
    fun `failed transaction rolls back and a later retry succeeds`() = runBlocking {
        val db = FakeDb().apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 10)
        }
        val settlement = settlement(db)

        // Real rollback test is impossible without a database harness
        // (see class KDoc) — this fake undoes its changes the way the
        // transaction would, and asserts the app propagates the failure
        // instead of caching a bogus result.
        db.failWith = IOException("connection reset mid-transaction")
        var threw = false
        try {
            settlement.settle("u1")
        } catch (e: IOException) {
            threw = true
        }
        assertTrue(threw)
        assertEquals(100, db.ledger["u1"])
        assertEquals(1, db.unsettled("u1").size)

        db.failWith = null
        val retry = settlement.settle("u1")
        assertEquals(10, retry.total)
        assertEquals(110, db.ledger["u1"])
        assertTrue(db.unsettled("u1").isEmpty())
    }

    @Test
    fun `clear forgets the memoised payment so a new account starts clean`() = runBlocking {
        val db = FakeDb().apply {
            giveLedger("u1", 100)
            addRow("u1", "2026-12-25", 10)
        }
        val settlement = settlement(db)

        assertEquals(10, settlement.settle("u1").total)
        settlement.clear() // logout

        // Rows are claimed in the DB, so nothing is paid again — and the
        // old totals are no longer reported.
        val afterLogout = settlement.settle("u1")
        assertEquals(0, afterLogout.total)
        assertEquals(0, afterLogout.nights)
        assertEquals(110, db.ledger["u1"])
    }
}
