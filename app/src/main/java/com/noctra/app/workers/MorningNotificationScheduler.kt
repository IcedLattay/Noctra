package com.noctra.app.workers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavDeepLinkBuilder
import com.noctra.app.NoctraApplication
import com.noctra.app.R
import com.noctra.app.data.repository.SleepRecordRepository
import com.noctra.app.receivers.MorningNotificationReceiver
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import java.time.LocalDate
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
    private const val NOTIFICATION_ID = 2001

    /**
     * Checks whether sleep data exists for last night and, if missing, posts
     * the morning notification on CHANNEL_MORNING. Respects the one-per-app-day
     * guard and the user's morning-notification toggle. Used both by the alarm
     * receiver and by the debug panel trigger.
     */
    suspend fun triggerIfMissingData(context: Context) {
        // Only if morning notifications are enabled
        if (!NotificationPreferences.isMorningScoreEnabled(context)) return

        // Only proceed if user is logged in
        val userId = UserSession.getUserId(context) ?: return

        // One pop per app-day guard
        val today = LocalDateTime.now().toLocalDate().toString()
        val firedDay = NotificationPreferences.getLastMorningFireDay(context)
        if (firedDay != null && firedDay == today) return

        // Check if sleep data exists for last night
        val yesterday = LocalDate.now().minusDays(1)
        val existing = SleepRecordRepository()
            .getRecordsInRange(userId, yesterday.toString(), yesterday.toString())
            .firstOrNull()

        if (existing != null) return

        // Stamp this app-day as fired BEFORE posting
        NotificationPreferences.setLastMorningFireDay(context, today)

        val pendingIntent: PendingIntent = NavDeepLinkBuilder(context)
            .setGraph(R.navigation.nav_graph)
            .setDestination(R.id.analyticsDashboardFragment)
            .createPendingIntent()

        val notification = NotificationCompat.Builder(
            context,
            NoctraApplication.CHANNEL_MORNING
        )
            .setSmallIcon(R.drawable.ic_summary_moon)
            .setColor(ContextCompat.getColor(context, R.color.noctra_purple))
            .setContentTitle("Sleep data missing for last night")
            .setContentText("Open Gadgetbridge to sync your sleep data.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Permission not granted on API 33+
        }
    }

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
