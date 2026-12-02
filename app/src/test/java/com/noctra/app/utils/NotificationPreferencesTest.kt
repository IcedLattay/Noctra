package com.noctra.app.utils

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.noctra.app.workers.WindDownNotificationScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

/**
 * FR-1.3: the facts the one-notification-per-app-day guard relies on. The guard
 * itself lives inside WindDownNotificationScheduler.scheduleNext and is checked
 * on a phone.
 */
class NotificationPreferencesTest {

    private fun fakeContext(): Context {
        val fake = FakePrefs()
        return object : ContextWrapper(null) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = fake
        }
    }

    private fun appDay(day: Int, hour: Int, minute: Int) =
        NotificationPreferences.appDayFor(LocalDateTime.of(2026, 12, day, hour, minute))

    @Test
    fun `app day changes at 2am, not at midnight`() {
        assertEquals("2026-12-02", appDay(2, 23, 59))
        assertEquals("2026-12-02", appDay(3, 0, 0))
        assertEquals("2026-12-02", appDay(3, 1, 59))
        assertEquals("2026-12-03", appDay(3, 2, 0))
    }

    @Test
    fun `a new trigger later the same evening shares the fired app day`() {
        val fired = appDay(2, 21, 49)
        val afternoonOfFire = LocalDateTime.of(2026, 12, 2, 21, 50)

        // Later bedtime, and separately a shorter routine.
        val laterBedtime = WindDownNotificationScheduler.computeNextTrigger("23:00", 11, afternoonOfFire)
        val shorterRoutine = WindDownNotificationScheduler.computeNextTrigger("22:00", 5, afternoonOfFire)
        assertEquals(fired, NotificationPreferences.appDayFor(laterBedtime))
        assertEquals(fired, NotificationPreferences.appDayFor(shorterRoutine))

        // A window opening after midnight is still the same app day.
        val pastMidnight = WindDownNotificationScheduler.computeNextTrigger("01:00", 11, afternoonOfFire)
        assertEquals(fired, NotificationPreferences.appDayFor(pastMidnight))

        // Rolling it forward one day leaves the fired app day.
        assertNotEquals(fired, NotificationPreferences.appDayFor(laterBedtime.plusDays(1)))
    }

    @Test
    fun `fired day is remembered across settings changes`() {
        val context = fakeContext()
        assertNull(NotificationPreferences.getLastWindDownFireDay(context))

        NotificationPreferences.setLastWindDownFireDay(context, "2026-12-02")
        NotificationPreferences.updateCachedSettings(context, bedtime = "23:00:00")
        NotificationPreferences.updateCachedSettings(context, durationMinutes = 5)

        assertEquals("2026-12-02", NotificationPreferences.getLastWindDownFireDay(context))
        assertEquals("23:00:00", NotificationPreferences.getCachedBedtime(context))
        assertEquals(5, NotificationPreferences.getCachedDuration(context))
    }
}
