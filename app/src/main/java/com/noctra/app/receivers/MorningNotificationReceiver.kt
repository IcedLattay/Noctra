package com.noctra.app.receivers

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.noctra.app.utils.NotificationPreferences
import com.noctra.app.workers.MorningNotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * MorningNotificationReceiver
 *
 * Triggered by AlarmManager at 9:00 AM. Delegates to
 * [MorningNotificationScheduler.triggerIfMissingData] which checks whether
 * sleep data exists for last night and posts the morning notification on
 * CHANNEL_MORNING if it is missing.
 */
class MorningNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MorningNotificationScheduler.triggerIfMissingData(context)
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
