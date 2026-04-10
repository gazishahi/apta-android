package com.gazi.apta.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.data.dataStore
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.services.NotificationScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dataStore = AppDataStore(context)
                val settings = dataStore.prayerSettings.first()
                val location = dataStore.cachedLocation.first()
                if (location != null) {
                    NotificationScheduler(context).scheduleNotifications(
                        settings, location.first, location.second
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
