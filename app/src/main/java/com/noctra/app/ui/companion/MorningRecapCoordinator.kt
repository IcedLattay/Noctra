package com.noctra.app.ui.companion

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the morning recap was produced from: a scored record, or none (yet). */
enum class MorningRecapType { SCORE, NO_DATA }

/**
 * INC-052: one pending morning recap. Carries everything the dialog needs
 * (and everything the shown-guard write needs) so the recap survives
 * backgrounding, navigation and config changes until the dialog starts.
 */
data class MorningRecap(
    val sessionDate: String,
    val userId: String,
    val type: MorningRecapType,
    val score: Int,
    val xp: Int
)

/**
 * Owns the morning-recap lifecycle decision:
 *
 * 1. [shouldProduce] + [produce] — the recap becomes *pending* in a
 *    replaying [StateFlow]. Nothing is persisted yet, so a collector that
 *    isn't active (app backgrounded, fragment between STARTED states) can
 *    never lose it: the value is still there when it subscribes again.
 * 2. [onShown] — called only when the dialog has actually STARTED. This
 *    is the single place the `recap_state_<date>` / `last_shown_sleep_date`
 *    guard is written. Producing the recap never marks it shown.
 *
 * The guard value is `<userId>|score` / `<userId>|no_data` so one
 * account's shown-state never binds another account on the same device.
 * Legacy bare `score`/`no_data` values (written before INC-052) remain
 * device-wide, exactly as they behaved before.
 */
class MorningRecapCoordinator(private val prefs: SharedPreferences) {

    private val _pending = MutableStateFlow<MorningRecap?>(null)

    /** Lifecycle-aware: replays the current recap to every new subscriber. */
    val pending: StateFlow<MorningRecap?> = _pending.asStateFlow()

    fun shouldProduce(sessionDate: String, userId: String, hasRecord: Boolean): Boolean {
        // Already produced for this date and the dialog hasn't started yet —
        // repeated loadData calls must not stack a second copy.
        val inFlight = _pending.value
        if (inFlight != null && inFlight.sessionDate == sessionDate && inFlight.userId == userId) {
            return false
        }
        return when (stateFor(sessionDate, userId)) {
            null -> true                              // never shown for this date
            "no_data" -> hasRecord                    // DC-13: re-fire once data arrives
            else -> false                             // shown with score — never again today
        }
    }

    fun produce(recap: MorningRecap) {
        _pending.value = recap
    }

    /** The dialog started: persist the shown guard, then release the pending recap. */
    fun onShown(recap: MorningRecap) {
        prefs.edit()
            .putString(recapKey(recap.sessionDate), encode(recap.userId, recap.type))
            .putString(KEY_LAST_SHOWN_DATE, recap.sessionDate)
            .apply()
        _pending.compareAndSet(recap, null)
    }

    /** The recap can't surface here (e.g. account switched) — drop it without a guard write. */
    fun discard(recap: MorningRecap) {
        _pending.compareAndSet(recap, null)
    }

    /** Logout: the next account must never inherit a pending recap. */
    fun clearPending() {
        _pending.value = null
    }

    private fun stateFor(sessionDate: String, userId: String): String? =
        parse(prefs.getString(recapKey(sessionDate), null), userId)

    companion object {
        const val KEY_LAST_SHOWN_DATE = "last_shown_sleep_date"
        private const val KEY_RECAP_PREFIX = "recap_state_"

        fun recapKey(sessionDate: String): String = KEY_RECAP_PREFIX + sessionDate

        fun encode(userId: String, type: MorningRecapType): String =
            "$userId|${type.name.lowercase()}"

        /**
         * Resolves the stored guard for [userId]: the state string, or null
         * when there is no guard for this user (never shown, or owned by a
         * different account). Legacy values without an owner apply device-wide.
         */
        fun parse(raw: String?, userId: String): String? {
            raw ?: return null
            val sep = raw.indexOf('|')
            if (sep < 0) return raw // pre-INC-052 value: no owner recorded
            return if (raw.substring(0, sep) == userId) raw.substring(sep + 1) else null
        }
    }
}
