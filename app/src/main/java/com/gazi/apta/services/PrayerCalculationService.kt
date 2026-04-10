package com.gazi.apta.services

import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import com.gazi.apta.models.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Date

class PrayerCalculationService {

    fun getPrayerTimes(
        latitude: Double,
        longitude: Double,
        date: LocalDate,
        settings: PrayerSettings
    ): PrayerTimes {
        val coordinates = Coordinates(latitude, longitude)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)

        val params = settings.calculationMethod.toParameters().also { p ->
            p.madhab = if (settings.asrMethod == AsrMethod.HANAFI) Madhab.HANAFI else Madhab.SHAFI
            p.highLatitudeRule = settings.highLatitudeRule.toAdhanRule()
            if (settings.calculationMethod == CalculationMethod.OTHER) {
                p.fajrAngle = settings.customFajrAngle
                p.ishaAngle = settings.customIshaAngle
            }
        }
        return PrayerTimes(coordinates, dateComponents, params)
    }

    fun getQiblaDirection(latitude: Double, longitude: Double): Double {
        return Qibla(Coordinates(latitude, longitude)).direction
    }

    fun buildEntries(
        times: PrayerTimes,
        settings: PrayerSettings,
        date: LocalDate
    ): List<PrayerTimeEntry> {
        val zone = ZoneId.systemDefault()

        fun Date.toLocalTime(): LocalTime =
            toInstant().atZone(zone).toLocalTime()

        val entries = mutableListOf(
            PrayerTimeEntry(PrayerName.FAJR,    times.fajr.toLocalTime()),
            PrayerTimeEntry(PrayerName.SUNRISE,  times.sunrise.toLocalTime()),
            PrayerTimeEntry(PrayerName.DHUHR,    times.dhuhr.toLocalTime()),
            PrayerTimeEntry(PrayerName.ASR,      times.asr.toLocalTime()),
            PrayerTimeEntry(PrayerName.MAGHRIB,  times.maghrib.toLocalTime()),
            PrayerTimeEntry(PrayerName.ISHA,     times.isha.toLocalTime()),
        )

        if (settings.showIshraq) {
            val ishraqTime = times.sunrise.toLocalTime().plusMinutes(20)
            val ishraqIdx = entries.indexOfFirst { it.name == PrayerName.DHUHR }
            entries.add(ishraqIdx.coerceAtLeast(1), PrayerTimeEntry(PrayerName.ISHRAQ, ishraqTime))
        }

        return entries
    }

    fun currentPrayer(times: PrayerTimes): PrayerName? {
        val current = times.currentPrayer()
        return when (current) {
            Prayer.FAJR    -> PrayerName.FAJR
            Prayer.SUNRISE -> PrayerName.SUNRISE
            Prayer.DHUHR   -> PrayerName.DHUHR
            Prayer.ASR     -> PrayerName.ASR
            Prayer.MAGHRIB -> PrayerName.MAGHRIB
            Prayer.ISHA    -> PrayerName.ISHA
            else           -> null
        }
    }

    fun nextPrayer(times: PrayerTimes): Pair<PrayerName, Date>? {
        val next = times.nextPrayer()
        val time = times.timeForPrayer(next) ?: return null
        val name = when (next) {
            Prayer.FAJR    -> PrayerName.FAJR
            Prayer.SUNRISE -> PrayerName.SUNRISE
            Prayer.DHUHR   -> PrayerName.DHUHR
            Prayer.ASR     -> PrayerName.ASR
            Prayer.MAGHRIB -> PrayerName.MAGHRIB
            Prayer.ISHA    -> PrayerName.ISHA
            else           -> return null
        }
        return name to time
    }
}
