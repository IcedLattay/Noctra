package com.noctra.app.ui.companion

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * Morning XP settlement through the atomic `settle_morning_xp()` Postgres
 * function (MIGRATION 13 in supabase_migrations.sql).
 *
 * The database function does everything in ONE transaction: it verifies
 * p_user_id against auth.uid(), locks that user's reward_ledger row,
 * claims only their unsettled sleep_records, adds the xp_accrued sum to
 * total_xp and flips xp_settled — all or nothing. That closes the INC-052
 * limitation: a crash, a retry, a second device or a repeated load can no
 * longer pay the same rows twice (previously the ledger write and the
 * row marks were separate PostgREST calls with a double-pay window).
 *
 * This class keeps only the in-process extras:
 *
 * - a [Mutex] serializes attempts, so the dialog collector, a retry and
 *   a re-subscribed collector can never interleave RPCs;
 * - [lastPaid] remembers what this process paid per user: if the same
 *   recap is collected again after its rows were claimed (the view is
 *   recreated between settlement and dialog start), the dialog still
 *   shows the amounts that were actually paid instead of 0/0;
 * - any exception from the RPC propagates — the transaction rolled
 *   back, nothing was settled, so callers can retry later. A failed
 *   attempt never populates [lastPaid].
 *
 * Exactly-once now holds across processes because the claim is a single
 * database transaction; the in-process guards only keep the UI honest.
 */
class MorningXpSettlement(
    private val settleAtomically: suspend (userId: String) -> AtomicResult
) {

    /** What one `settle_morning_xp()` call returned from the database. */
    data class AtomicResult(val settledXp: Int, val settledCount: Int)

    /** UI result shape (unchanged from INC-052): XP settled (can be negative) and nights settled. */
    data class Settlement(val total: Int, val nights: Int)

    private val mutex = Mutex()

    /** Last successful payment per user in this process — display only, never a payment guard. */
    private val lastPaid = ConcurrentHashMap<String, Settlement>()

    suspend fun settle(userId: String): Settlement = mutex.withLock {
        // Throws → transaction rolled back → nothing settled → caller retries.
        val result = settleAtomically(userId)
        if (result.settledCount > 0) {
            Settlement(result.settledXp, result.settledCount).also { lastPaid[userId] = it }
        } else {
            // Nothing new was claimed. If this process already paid for
            // this user, the rows now settled belong to that payment —
            // report it again so a re-shown dialog keeps its totals.
            lastPaid[userId] ?: Settlement(0, 0)
        }
    }

    /** Logout / account switch: drop the remembered payment so it can never surface again. */
    fun clear() {
        lastPaid.clear()
    }
}
