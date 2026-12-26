package com.noctra.app.ui.companion

import android.util.Log
import com.noctra.app.data.model.SleepRecord
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * TEMP (XP economy): pays every unsettled row's frozen amount exactly once
 * per app process as far as the current database interface allows.
 *
 * Ordering — apply the ledger first, then mark the rows settled — matches
 * the original behavior (a missed payment is retried; the user is never
 * shown XP that wasn't paid). The protections here:
 *
 * - a [Mutex] serializes settlement attempts inside the process, so the
 *   dialog collector and any retry can never interleave;
 * - [appliedDates] remembers the dates this process already paid: if the
 *   run is interrupted between the ledger write and the settle marks, a
 *   retry only re-runs the marks — it does NOT pay again;
 * - a failed ledger write aborts before any mark, so rows stay unsettled
 *   and the next attempt re-applies (the old code swallowed the failure
 *   and marked the rows anyway — XP was silently lost).
 *
 * LIMITATION (unchanged, requires a backend change): the ledger update and
 * the sleep_records marks are separate PostgREST calls with no shared
 * transaction. If the process dies after a successful ledger write but
 * before any mark — and before [appliedDates] can help (i.e. the next
 * launch) — the same XP can be paid twice. Exactly-once needs one atomic
 * backend operation (see report for INC-052).
 */
class MorningXpSettlement(
    private val fetchUnsettled: suspend (String) -> List<SleepRecord>,
    private val applyXp: suspend (String, Int) -> Unit,
    private val markSettled: suspend (String, String) -> Unit
) {

    data class Settlement(val total: Int, val nights: Int)

    private val mutex = Mutex()

    /** Session dates whose XP this process has already applied. */
    private val appliedDates = mutableSetOf<String>()

    suspend fun settle(userId: String): Settlement = mutex.withLock {
        val rows = fetchUnsettled(userId)
        if (rows.isEmpty()) return@withLock Settlement(0, 0)

        // Already paid in this process (an earlier attempt died before its
        // marks landed) — retry the marks only, never the payment.
        val toApply = rows.filter { it.sessionDate !in appliedDates }
        val total = toApply.sumOf { it.xpAccrued }
        if (total != 0) {
            // Throws on failure → nothing marked → retried next time.
            applyXp(userId, total)
            toApply.forEach { appliedDates += it.sessionDate }
        }

        rows.forEach { row ->
            try {
                markSettled(userId, row.sessionDate)
                appliedDates -= row.sessionDate // settled in the DB now
            } catch (e: Exception) {
                Log.e(TAG, "Mark settled failed for ${row.sessionDate}", e)
            }
        }
        Settlement(total, rows.size)
    }

    companion object {
        private const val TAG = "MorningXpSettlement"
    }
}
