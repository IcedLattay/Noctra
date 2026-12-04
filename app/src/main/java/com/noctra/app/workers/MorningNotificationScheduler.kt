package com.noctra.app.workers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.noctra.app.NoctraApplication
import com.noctra.app.receivers.MorningNotificationReceiver
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * MorningNotificationScheduler
 *
 * Schedules the morning "missing sleep data" notification alarm.
 * Fires once per app-day at a fixed morning time (9:00 AM) when sleep data
 * for last night is missing (NoData or no record).
 *
 * Call sites:
 *   - MainActivity.onCreate() (cold start, fully onboarded)
 *   - BootReceiver.onReceive() (phone reboot)
 *
 * Idempotent: AlarmManager with the same PendingIntent replaces the previous alarm.
 */
object MorningNotificationScheduler {

    private const val MORNING_HOUR = 9
    private const val MORNING_MINUTE = 0

    /**
     * Schedules the morning notification alarm for 9:00 AM tomorrow (or today
     * if 9:00 AM hasn't passed yet).
     *
     * Only schedules if morning notifications are enabled and the user is
     * logged in.
     */
    suspend fun scheduleNext(context: Context) {
        // Only schedule if the user actually wants morning notifications
        if (!NotificationPreferences.isMorningScoreEnabled(context)) return

        // Only proceed if user is logged in
        val userId = UserSession.getUserId(context) ?: return

        // One pop per app-day: if this app-day already fired, skip
        val firedDay = NotificationPreferences.getLastMorningFireDay(context)
        if (firedDay != null && firedDay == LocalDateTime.now().toLocalDate().toString()) return

        val triggerAt = computeNextTrigger()

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MorningNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /** Cancels any previously scheduled morning notification alarm. */
    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MorningNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /** Computes the next 9:00 AM LocalDateTime. */
    internal fun computeNextTrigger(
        now: LocalDateTime = LocalDateTime.now()
    ): LocalDateTime {
        val candidate = now.toLocalDate().atTime(LocalTime.of(MORNING_HOUR, MORNING_MINUTE))
        return if (candidate.isAfter(now)) candidate else candidate.plusDays(1)
    }
}
