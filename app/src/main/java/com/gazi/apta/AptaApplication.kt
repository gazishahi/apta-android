package com.gazi.apta

import android.app.Application
import androidx.work.*
import com.gazi.apta.widgets.WidgetUpdateWorker
import java.util.concurrent.TimeUnit

class AptaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleWidgetUpdates()
    }

    private fun scheduleWidgetUpdates() {
        val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.NONE)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "widget_update",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
