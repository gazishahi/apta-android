package com.gazi.apta.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import com.gazi.apta.MainActivity
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.models.PrayerTimeEntry
import com.gazi.apta.models.TimeFormat
import com.gazi.apta.services.LocationService
import com.gazi.apta.services.PrayerCalculationService
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class PrayerWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dataStore = AppDataStore(context)
        val settings = dataStore.prayerSettings.first()
        val location = dataStore.cachedLocation.first()

        val entries: List<PrayerTimeEntry> = if (location != null) {
            val calc = PrayerCalculationService()
            val times = calc.getPrayerTimes(location.first, location.second, LocalDate.now(), settings)
            calc.buildEntries(times, settings, LocalDate.now())
        } else emptyList()

        provideContent {
            WidgetContent(entries = entries, settings = settings)
        }
    }

    @Composable
    private fun WidgetContent(entries: List<PrayerTimeEntry>, settings: PrayerSettings) {
        val now = LocalTime.now()
        val nextEntry = entries.firstOrNull { it.time > now }
        val formatter = if (settings.timeFormat == TimeFormat.HOUR_12)
            DateTimeFormatter.ofPattern("h:mm a")
        else
            DateTimeFormatter.ofPattern("HH:mm")

        GlanceTheme {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                if (nextEntry != null) {
                    Text(
                        text = nextEntry.name.displayName,
                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    )
                    Text(
                        text = nextEntry.time.format(formatter),
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    )
                } else {
                    Text("Apta", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
