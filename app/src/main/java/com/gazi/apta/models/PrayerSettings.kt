package com.gazi.apta.models

import kotlinx.serialization.Serializable

enum class AsrMethod { STANDARD, HANAFI }
enum class HighLatitudeRule { MIDDLE_OF_NIGHT, SEVENTH_OF_NIGHT, TWILIGHT_ANGLE, NONE }
enum class AppTheme { LIGHT, DARK, SYSTEM, AUTO }
enum class TimeFormat { HOUR_12, HOUR_24 }
enum class NotificationStyle { FUN, SIMPLE }
enum class PrayerFontSize { SMALL, MEDIUM, LARGE }

fun HighLatitudeRule.toAdhanRule(): com.batoulapps.adhan.HighLatitudeRule = when (this) {
    HighLatitudeRule.MIDDLE_OF_NIGHT  -> com.batoulapps.adhan.HighLatitudeRule.MIDDLE_OF_THE_NIGHT
    HighLatitudeRule.SEVENTH_OF_NIGHT -> com.batoulapps.adhan.HighLatitudeRule.SEVENTH_OF_THE_NIGHT
    HighLatitudeRule.TWILIGHT_ANGLE   -> com.batoulapps.adhan.HighLatitudeRule.TWILIGHT_ANGLE
    HighLatitudeRule.NONE             -> com.batoulapps.adhan.HighLatitudeRule.MIDDLE_OF_THE_NIGHT
}

@Serializable
data class PrayerNotificationPref(
    val enabled: Boolean = true
)

@Serializable
data class RamadanSettings(
    val suhoorEnabled: Boolean = true,
    /** Minutes before Fajr to fire the Suhoor reminder */
    val suhoorOffsetMinutes: Int = 30,
    val iftarEnabled: Boolean = true
)

@Serializable
data class PrayerSettings(
    val calculationMethod: CalculationMethod = CalculationMethod.ISNA,
    val asrMethod: AsrMethod = AsrMethod.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val theme: AppTheme = AppTheme.SYSTEM,
    val timeFormat: TimeFormat = TimeFormat.HOUR_12,
    val notificationStyle: NotificationStyle = NotificationStyle.FUN,
    val fontSize: PrayerFontSize = PrayerFontSize.MEDIUM,
    val simpleMode: Boolean = false,
    val showIshraq: Boolean = false,
    val customFajrAngle: Double = 15.0,
    val customIshaAngle: Double = 15.0,
    val hijriOffset: Int = 0,
    val prayerNotifications: Map<String, PrayerNotificationPref> = emptyMap(),
    val ramadan: RamadanSettings = RamadanSettings()
)
