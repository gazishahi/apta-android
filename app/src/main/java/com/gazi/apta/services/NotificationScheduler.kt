package com.gazi.apta.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.gazi.apta.models.PrayerName
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.notifications.NotificationMessages
import com.gazi.apta.notifications.NotificationReceiver
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class NotificationScheduler(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "apta_prayer_times"

        // Request code namespaces — must not overlap
        private const val RC_SUHOOR_BASE = 100_000
        private const val RC_IFTAR_BASE  = 200_000

        fun createNotificationChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Prayer Times",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Prayer time reminders"
                enableVibration(true)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleNotifications(
        prayerSettings: PrayerSettings,
        latitude: Double,
        longitude: Double
    ) {
        cancelAll()
        val calcService = PrayerCalculationService()
        val today = LocalDate.now()

        repeat(3) { dayOffset ->
            val date = today.plusDays(dayOffset.toLong())
            val times = calcService.getPrayerTimes(latitude, longitude, date, prayerSettings)

            // ── Standard prayer notifications ────────────────────────────────
            PrayerName.entries
                .filter { it != PrayerName.SUNRISE && it != PrayerName.ISHRAQ }
                .forEach { prayer ->
                    val pref = prayerSettings.prayerNotifications[prayer.name]
                    if (pref?.enabled != false) {
                        val adhanPrayer = prayer.toAdhanPrayer()
                        val time = times.timeForPrayer(adhanPrayer) ?: return@forEach
                        if (time.time > System.currentTimeMillis()) {
                            scheduleAlarm(prayer, time.time, prayerSettings, date)
                        }
                    }
                }

            // ── Ramadan: Suhoor (before Fajr) ────────────────────────────────
            val ramadan = prayerSettings.ramadan
            if (ramadan.suhoorEnabled) {
                val fajrTime = times.timeForPrayer(com.batoulapps.adhan.Prayer.FAJR)
                if (fajrTime != null) {
                    val suhoorAt = fajrTime.time - TimeUnit.MINUTES.toMillis(ramadan.suhoorOffsetMinutes.toLong())
                    if (suhoorAt > System.currentTimeMillis()) {
                        scheduleRamadanAlarm(
                            title = "Suhoor",
                            message = NotificationMessages.pickSuhoor(date, prayerSettings.notificationStyle, ramadan.suhoorOffsetMinutes),
                            triggerAtMillis = suhoorAt,
                            requestCode = RC_SUHOOR_BASE + (date.toEpochDay() % 10000).toInt()
                        )
                    }
                }
            }

            // ── Ramadan: Iftar (at Maghrib with special message) ──────────────
            if (ramadan.iftarEnabled) {
                val maghribTime = times.timeForPrayer(com.batoulapps.adhan.Prayer.MAGHRIB)
                if (maghribTime != null && maghribTime.time > System.currentTimeMillis()) {
                    scheduleRamadanAlarm(
                        title = "Iftar",
                        message = NotificationMessages.pickIftar(date, prayerSettings.notificationStyle),
                        triggerAtMillis = maghribTime.time,
                        requestCode = RC_IFTAR_BASE + (date.toEpochDay() % 10000).toInt()
                    )
                }
            }
        }
    }

    private fun scheduleAlarm(
        prayer: PrayerName,
        triggerAtMillis: Long,
        settings: PrayerSettings,
        date: LocalDate
    ) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_PRAYER_NAME, prayer.displayName)
            putExtra(NotificationReceiver.EXTRA_MESSAGE, NotificationMessages.pick(prayer, date, settings.notificationStyle))
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor(prayer, date),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager().setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    private fun scheduleRamadanAlarm(
        title: String,
        message: String,
        triggerAtMillis: Long,
        requestCode: Int
    ) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_PRAYER_NAME, title)
            putExtra(NotificationReceiver.EXTRA_MESSAGE, message)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager().setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    fun cancelAll() {
        val today = LocalDate.now()
        repeat(4) { dayOffset ->
            val date = today.plusDays(dayOffset.toLong())

            // Cancel prayer alarms
            PrayerName.entries
                .filter { it != PrayerName.SUNRISE && it != PrayerName.ISHRAQ }
                .forEach { prayer ->
                    cancelPendingIntent(requestCodeFor(prayer, date))
                }

            // Cancel Ramadan alarms
            val dayCode = (date.toEpochDay() % 10000).toInt()
            cancelPendingIntent(RC_SUHOOR_BASE + dayCode)
            cancelPendingIntent(RC_IFTAR_BASE + dayCode)
        }
    }

    private fun cancelPendingIntent(requestCode: Int) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pi?.let { alarmManager().cancel(it) }
    }

    private fun requestCodeFor(prayer: PrayerName, date: LocalDate): Int {
        val dayCode = (date.toEpochDay() % 10000).toInt()
        return dayCode * 10 + prayer.ordinal
    }

    private fun alarmManager() =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
}
