package com.gazi.apta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.BackgroundTheme
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.navigation.RootNavGraph
import com.gazi.apta.services.NotificationScheduler
import com.gazi.apta.ui.design.AptaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationScheduler.createNotificationChannel(this)

        val dataStore = AppDataStore(applicationContext)

        setContent {
            val settings by dataStore.prayerSettings.collectAsStateWithLifecycle(PrayerSettings())
            val bgTheme  by dataStore.backgroundTheme.collectAsStateWithLifecycle(BackgroundTheme())

            AptaTheme(settings = settings, backgroundTheme = bgTheme) {
                RootNavGraph(dataStore = dataStore)
            }
        }
    }
}
