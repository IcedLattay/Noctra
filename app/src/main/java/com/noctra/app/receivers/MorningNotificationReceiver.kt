package com.noctra.app.receivers

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.navigation.NavDeepLinkBuilder
import com.noctra.app.NoctraApplication
import com.noctra.app.R
import com.noctra.app.data.repository.SleepRecordRepository
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.utils.UserSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * MorningNotificationReceiver
 *
 * Triggered by AlarmManager at 9:00 AM. Checks whether sleep data for last
 * night is missing (no SleepRecord row for yesterday's session date). If so,
 * posts a morning notification on the CHANNEL_MORNING channel directing the
 * user to open Gadgetbridge to sync.
 *
 * One notification per app-day: once fired, it does not re-fire until the
 * next app-day.
 */
class MorningNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // One pop per app-day guard
                val today = LocalDateTime.now().toLocalDate().toString()
                val firedDay = NotificationPreferences.getLastMorningFireDay(context)
                if (firedDay != null && firedDay == today) {
                    return@launch
                }

                // Only if morning notifications are enabled
                if (!NotificationPreferences.isMorningScoreEnabled(context)) {
                    return@launch
                }

                // Only proceed if user is logged in
                val userId = UserSession.getUserId(context) ?: return@launch

                // Check if sleep data exists for last night
                val yesterday = LocalDate.now().minusDays(1)
                val existing = SleepRecordRepository()
                    .getRecordsInRange(userId, yesterday.toString(), yesterday.toString())
                    .firstOrNull()

                if (existing != null) {
                    // Sleep data exists — no notification needed
                    return@launch
                }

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
                    .setColor(androidx.core.content.ContextCompat.getColor(context, R.color.noctra_purple))
                    .setContentTitle("Sleep data missing for last night")
                    .setContentText("Open Gadgetbridge to sync your sleep data.")
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

                try {
                    NotificationManagerCompat.from(context).notify(2001, notification)
                } catch (e: SecurityException) {
                    // Permission not granted on API 33+
                }
            } catch (e: Exception) {
                android.util.Log.e("MorningNotif", "Receiver failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val NOTIFICATION_ID = 2001
    }
}
