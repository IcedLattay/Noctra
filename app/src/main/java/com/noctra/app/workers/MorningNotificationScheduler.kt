package com.noctra.app.workers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavDeepLinkBuilder
import com.noctra.app.NoctraApplication
import com.noctra.app.R
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import com.noctra.app.ui.common.SyncStateUi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * MorningNotificationScheduler
 *
 * Schedules the morning "missing sleep data" notification alarm.
 * Fires once per app-day at a fixed morning time (9:00 AM) when sleep data
 * for last night is missing (SyncResult.NoData).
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
     * Single shared entry point for every sync outcome. Called by
     * [MorningSyncWorker], [DebugMorningNotificationTrigger], and any other
     * sync caller (dashboard foreground sync, recap sync, etc.).
     *
     * Decision table:
     *   Synced        → cancel any posted notification (AC 6: never disagree)
     *   NoData        → post notification (respecting guard + toggle)
     *   PermissionDenied → do nothing
     *   HealthConnectUnavailable → do nothing
     *   Failed        → do nothing
     */
    suspend fun handleSyncResult(context: Context, syncResult: SleepSyncManager.SyncResult) {
        when (syncResult) {
            is SleepSyncManager.SyncResult.Synced -> {
                Log.d("MorningNotif", "SyncResult=Synced -> cancelling posted notification")
                cancelPostedNotification(context)
            }
            SleepSyncManager.SyncResult.NoData -> {
                Log.d("MorningNotif", "SyncResult=NoData -> checking whether to post")
                triggerIfNoData(context, syncResult)
            }
            SleepSyncManager.SyncResult.PermissionDenied -> {
                Log.d("MorningNotif", "SyncResult=PermissionDenied -> withholding notification (not NoData)")
            }
            SleepSyncManager.SyncResult.HealthConnectUnavailable -> {
                Log.d("MorningNotif", "SyncResult=HealthConnectUnavailable -> withholding notification (not NoData)")
            }
            is SleepSyncManager.SyncResult.Failed -> {
                Log.d("MorningNotif", "SyncResult=Failed -> withholding notification (not NoData)")
            }
        }
    }

    /**
     * Posts the morning "missing sleep data" notification if [syncResult] is
     * [SyncResult.NoData]. Respects the one-per-app-day guard and the user's
     * morning-notification toggle.
     */
    private suspend fun triggerIfNoData(context: Context, syncResult: SleepSyncManager.SyncResult) {
        // Only post for NoData — never for Synced, PermissionDenied,
        // HealthConnectUnavailable, or Failed (FR-3.5 AC).
        if (syncResult !is SleepSyncManager.SyncResult.NoData) return

        // Only if morning notifications are enabled
        if (!NotificationPreferences.isMorningScoreEnabled(context)) {
            Log.d("MorningNotif", "triggerIfNoData: withholding — morning notifications disabled")
            return
        }

        // One pop per app-day guard
        val today = LocalDateTime.now().toLocalDate().toString()
        val firedDay = NotificationPreferences.getLastMorningFireDay(context)
        if (firedDay != null && firedDay == today) {
            Log.d("MorningNotif", "triggerIfNoData: withholding — already fired today ($today)")
            return
        }

        // Post notification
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
            .setContentTitle(SyncStateUi.HEADING) // "No sleep data found for last night."
            .setContentText(SyncStateUi.NO_DATA_BODY) // "Sleep score and XP aren't available yet. Open your companion app to sync."
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            Log.d("MorningNotif", "triggerIfNoData: notification posted (id=$NOTIFICATION_ID)")
        } catch (e: SecurityException) {
            Log.d("MorningNotif", "triggerIfNoData: withholding — POST_NOTIFICATIONS not granted")
        }

        // Stamp this app-day as fired BEFORE returning
        NotificationPreferences.setLastMorningFireDay(context, today)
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
        val intent = Intent(context, com.noctra.app.receivers.MorningNotificationReceiver::class.java)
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
        val intent = Intent(context, com.noctra.app.receivers.MorningNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /** Cancels a posted morning notification (AC 6: dashboard and notification never disagree). */
    fun cancelPostedNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        Log.d("MorningNotif", "cancelPostedNotification: notification cancelled (id=$NOTIFICATION_ID)")
    }

    /** Computes the next 9:00 AM LocalDateTime. */
    internal fun computeNextTrigger(
        now: LocalDateTime = LocalDateTime.now()
    ): LocalDateTime {
        val candidate = now.toLocalDate().atTime(LocalTime.of(MORNING_HOUR, MORNING_MINUTE))
        return if (candidate.isAfter(now)) candidate else candidate.plusDays(1)
    }
}
