package com.noctra.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.noctra.app.data.utils.RoutinePersistenceHelper
import com.noctra.app.workers.PeriodicSchedule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoctraApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize Supabase with session persistence
        com.noctra.app.data.supabase.SupabaseClient.init(this)

        RoutinePersistenceHelper.init(this)

        // Live connectivity: one observer for the process, feeding the
        // StateFlow every ViewModel watches (push — not per-load polling).
        com.noctra.app.utils.ConnectivityMonitor.start(this)

        // INC-051: re-state the four daily chains' next run so an accumulated
        // drift (or a timezone/DST change) is corrected on launch. Off the main
        // thread because the decision reads WorkManager; chains whose next run
        // is already correct — or due/overdue right now — are left untouched.
        CoroutineScope(Dispatchers.IO).launch {
            PeriodicSchedule.reanchorAll(this@NoctraApplication)
        }

        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = getSystemService(NotificationManager::class.java)

        // Wind-down channel
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_WIND_DOWN,
                "Wind-Down Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Nightly reminders to start your wind-down routine."
            }
        )

        // Morning score channel
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_MORNING,
                "Morning Sleep Score",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Your sleep quality recap and XP earned overnight."
            }
        )
    }

    companion object {
        const val CHANNEL_WIND_DOWN = "wind_down_reminders"
        const val CHANNEL_MORNING = "morning_sleep_score"

        lateinit var instance: NoctraApplication
            private set
    }
}
