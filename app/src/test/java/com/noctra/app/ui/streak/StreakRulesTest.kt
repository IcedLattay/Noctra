package com.noctra.app.ui.streak

import com.noctra.app.data.model.RewardLedger
import com.noctra.app.domain.usecase.RewardCalculationUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * P7 — streak rule transparency. The sheet and the at-risk indicator only
 * READ the streak: these pin that what they say comes from the same rule
 * code the streak itself runs on, so the words cannot drift from the rule.
 */
class StreakRulesTest {

    private val oct20 = LocalDate.of(2026, 10, 20)
    private val oct21 = LocalDate.of(2026, 10, 21)
    private val oct22 = LocalDate.of(2026, 10, 22)

    private fun ledger(streak: Int, firstMiss: Boolean, last: LocalDate? = oct20) = RewardLedger(
        userId = "test-user",
        currentStreak = streak,
        hasFirstMiss = firstMiss,
        lastSessionDate = last?.toString(),
        lastUpdated = "2026-10-25T00:00:00+00:00"
    )

    // ── At-risk indicator ────────────────────────────────────────────────

    @Test
    fun `first miss with a streak shows at risk`() {
        assertTrue(StreakRules.isAtRisk(ledger(3, firstMiss = true)))
    }

    @Test
    fun `no first miss is not at risk`() {
        assertFalse(StreakRules.isAtRisk(ledger(5, firstMiss = false)))
    }

    @Test
    fun `a zero streak is never at risk even with the flag still set`() {
        // The code keeps has_first_miss TRUE after the second miss resets
        // the streak (and after the 14-day reset) — the indicator must clear.
        assertFalse(StreakRules.isAtRisk(ledger(0, firstMiss = true)))
    }

    @Test
    fun `no ledger is not at risk`() {
        assertFalse(StreakRules.isAtRisk(null))
    }

    @Test
    fun `indicator follows the real miss rule - first miss on, second miss off`() {
        val start = ledger(3, firstMiss = false, last = oct20)
        assertFalse(StreakRules.isAtRisk(start))

        val afterFirst = RewardCalculationUseCase.applyMissPenalty(start, oct21)
        assertEquals(3, afterFirst.currentStreak) // still non-zero
        assertTrue(StreakRules.isAtRisk(afterFirst))

        val afterSecond = RewardCalculationUseCase.applyMissPenalty(afterFirst, oct22)
        assertEquals(0, afterSecond.currentStreak) // reads zero
        assertFalse(StreakRules.isAtRisk(afterSecond)) // indicator cleared
    }

    @Test
    fun `completing a night clears the indicator`() {
        // Completion writes hasFirstMiss = false (RewardCalculationUseCase.execute);
        // the next render reads that ledger.
        val atRisk = ledger(3, firstMiss = true)
        assertTrue(StreakRules.isAtRisk(atRisk))
        assertFalse(StreakRules.isAtRisk(atRisk.copy(currentStreak = 4, hasFirstMiss = false)))
    }

    // ── Sheet text, built from the rule code ─────────────────────────────

    @Test
    fun `multiplier tiers are read from getMultiplier - 3, 7, 14`() {
        assertEquals(
            listOf(
                StreakRules.MultiplierTier(3, 1.25),
                StreakRules.MultiplierTier(7, 1.5),
                StreakRules.MultiplierTier(14, 2.0)
            ),
            StreakRules.multiplierTiers()
        )
    }

    @Test
    fun `tiers follow whatever the multiplier function says`() {
        // Proves the text is derived, not typed: a different rule gives a different line.
        val tiers = StreakRules.multiplierTiers { streak -> if (streak >= 5) 3.0 else 1.0 }
        assertEquals(listOf(StreakRules.MultiplierTier(5, 3.0)), tiers)
        assertEquals(
            "Longer streaks earn more Dream Tokens: ×3 at 5 nights.",
            StreakRules.multiplierLine(tiers)
        )
    }

    @Test
    fun `reset value in the sheet is what two misses in a row produce`() {
        assertEquals(0, StreakRules.resetValue())
    }

    @Test
    fun `sheet lists the four rules in the SRS order with the agreed copy`() {
        assertEquals(
            listOf(
                "Miss a night and your streak is safe, but it's marked at risk.",
                "Miss the next night too and it resets to 0.",
                "A night you started but didn't finish neither warns nor resets while it's still being checked.",
                "Longer streaks earn more Dream Tokens: ×1.25 at 3 nights, ×1.5 at 7, ×2 at 14."
            ),
            StreakRules.ruleLines()
        )
    }

    @Test
    fun `first miss keeps the streak, as the first sheet line says`() {
        val out = RewardCalculationUseCase.applyMissPenalty(ledger(6, firstMiss = false), oct21)
        assertEquals(6, out.currentStreak)
    }

    // ── Read-only ────────────────────────────────────────────────────────

    @Test
    fun `building the sheet and the indicator leaves the ledger untouched`() {
        val before = ledger(3, firstMiss = true)
        val copy = before.copy()
        StreakRules.isAtRisk(before)
        StreakRules.ruleLines()
        assertEquals(copy, before)
    }
}
