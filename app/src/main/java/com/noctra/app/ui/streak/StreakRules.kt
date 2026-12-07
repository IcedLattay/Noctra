package com.noctra.app.ui.streak

import com.noctra.app.data.model.RewardLedger
import com.noctra.app.domain.usecase.RewardCalculationUseCase
import java.time.LocalDate

/**
 * P7 — streak rule transparency (SRS UC-2.1.3, UC-1.5.1).
 *
 * Pure, read-only helpers behind the Streak Rules sheet and the at-risk
 * indicator. Nothing here takes a repository or writes anything: it only
 * reads values the screens already loaded. The sheet's numbers come from
 * the streak code itself (getMultiplier, applyMissPenalty), so the words
 * cannot drift from the rule. The rule itself lives in
 * RewardCalculationUseCase and is not changed here.
 */
object StreakRules {

    data class MultiplierTier(val nights: Int, val multiplier: Double)

    /**
     * At risk = the first miss is set AND the streak is still above zero.
     * The code keeps has_first_miss set after a second miss resets the
     * streak to 0 (and after the 14-day reset), so the streak check is what
     * makes the indicator clear when the streak reads zero.
     */
    fun isAtRisk(hasFirstMiss: Boolean, currentStreak: Int): Boolean =
        hasFirstMiss && currentStreak > 0

    fun isAtRisk(ledger: RewardLedger?): Boolean =
        ledger != null && isAtRisk(ledger.hasFirstMiss, ledger.currentStreak)

    /**
     * The streak lengths where the Dream Token multiplier steps up, read by
     * calling the real multiplier function for each streak length.
     */
    fun multiplierTiers(
        scanUpTo: Int = 60,
        multiplierFor: (Int) -> Double = RewardCalculationUseCase()::getMultiplier
    ): List<MultiplierTier> {
        val tiers = mutableListOf<MultiplierTier>()
        var previous = multiplierFor(0)
        for (streak in 1..scanUpTo) {
            val m = multiplierFor(streak)
            if (m > previous) tiers += MultiplierTier(streak, m)
            previous = m
        }
        return tiers
    }

    /** What two misses in a row leave the streak at, from the real miss rule. */
    fun resetValue(): Int {
        val night = LocalDate.of(2000, 1, 1)
        val start = RewardLedger(
            userId = "",
            currentStreak = 5,
            hasFirstMiss = false,
            lastSessionDate = night.toString(),
            lastUpdated = ""
        )
        val first = RewardCalculationUseCase.applyMissPenalty(start, night.plusDays(1))
        return RewardCalculationUseCase.applyMissPenalty(first, night.plusDays(2)).currentStreak
    }

    fun multiplierLine(tiers: List<MultiplierTier> = multiplierTiers()): String {
        val parts = tiers.mapIndexed { i, tier ->
            val nights = if (i == 0) "${tier.nights} nights" else "${tier.nights}"
            "×${formatMultiplier(tier.multiplier)} at $nights"
        }
        return "Longer streaks earn more Dream Tokens: ${parts.joinToString(", ")}."
    }

    /** The sheet's rule lines, in the order the SRS lists them. */
    fun ruleLines(): List<String> = listOf(
        "Miss a night and your streak is safe, but it's marked at risk.",
        "Miss the next night too and it resets to ${resetValue()}.",
        "A night you started but didn't finish neither warns nor resets while it's still being checked.",
        multiplierLine()
    )

    /** 1.25 → "1.25", 1.5 → "1.5", 2.0 → "2". */
    private fun formatMultiplier(m: Double): String =
        if (m % 1.0 == 0.0) m.toInt().toString() else m.toString()
}
