package com.gazi.apta.models

import com.batoulapps.adhan.Prayer

enum class PrayerName(val displayName: String) {
    FAJR("Fajr"),
    SUNRISE("Sunrise"),
    DHUHR("Dhuhr"),
    ASR("Asr"),
    MAGHRIB("Maghrib"),
    ISHA("Isha"),
    ISHRAQ("Ishraq");

    fun toAdhanPrayer(): Prayer = when (this) {
        FAJR     -> Prayer.FAJR
        SUNRISE  -> Prayer.SUNRISE
        DHUHR    -> Prayer.DHUHR
        ASR      -> Prayer.ASR
        MAGHRIB  -> Prayer.MAGHRIB
        ISHA     -> Prayer.ISHA
        ISHRAQ   -> Prayer.SUNRISE // Ishraq is ~15-20 min after Sunrise, handled separately
    }
}

data class PrayerTimeEntry(
    val name: PrayerName,
    val time: java.time.LocalTime
)
