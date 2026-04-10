package com.gazi.apta.ui.prayer

import android.app.Application
import android.hardware.SensorEventListener
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.PrayerName
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.models.PrayerTimeEntry
import com.gazi.apta.services.LocationService
import com.gazi.apta.services.PrayerCalculationService
import com.gazi.apta.ui.design.AnimationConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Date

class PrayerTimesViewModel(
    application: Application,
    val dataStore: AppDataStore
) : AndroidViewModel(application) {

    private val calcService = PrayerCalculationService()
    private val locationService = LocationService(application)

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate = _selectedDate.asStateFlow()

    private val _prayerEntries = MutableStateFlow<List<PrayerTimeEntry>>(emptyList())
    val prayerEntries = _prayerEntries.asStateFlow()

    private val _currentPrayer = MutableStateFlow<PrayerName?>(null)
    val currentPrayer = _currentPrayer.asStateFlow()

    private val _nextPrayer = MutableStateFlow<PrayerName?>(null)
    val nextPrayer = _nextPrayer.asStateFlow()

    private val _countdown = MutableStateFlow("")
    val countdown = _countdown.asStateFlow()

    private val _qiblaDirection = MutableStateFlow(0f)
    val qiblaDirection = _qiblaDirection.asStateFlow()

    private val _deviceHeading = MutableStateFlow(0f)
    val deviceHeading = _deviceHeading.asStateFlow()

    private val _cityName = MutableStateFlow("")
    val cityName = _cityName.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private var headingListener: SensorEventListener? = null
    private var latitude = 0.0
    private var longitude = 0.0

    // Holds next prayer time for countdown
    private var nextPrayerTime: Date? = null

    init {
        viewModelScope.launch {
            dataStore.cachedLocation.collect { loc ->
                if (loc != null) {
                    latitude = loc.first
                    longitude = loc.second
                    _cityName.value = loc.third
                    loadPrayerTimes()
                } else {
                    // No cached location — try to obtain it automatically
                    // (permission was already granted during onboarding)
                    tryFetchLocation()
                }
            }
        }

        viewModelScope.launch {
            dataStore.prayerSettings.collect { _ -> loadPrayerTimes() }
        }

        // 1-second countdown ticker
        viewModelScope.launch {
            while (true) {
                updateCountdown()
                delay(AnimationConstants.COUNTDOWN_TICK_MS)
            }
        }

        startHeading()
    }

    /** Called when no location is cached — tries the fused provider then saves to DataStore. */
    private fun tryFetchLocation() {
        viewModelScope.launch {
            val location = locationService.getCurrentLocation()
            if (location != null) {
                val city = locationService.getCityName(location.latitude, location.longitude)
                dataStore.saveLocation(location.latitude, location.longitude, city)
                // cachedLocation Flow will emit with the new value → loadPrayerTimes() triggered
            } else {
                _isLoading.value = false
            }
        }
    }

    private fun loadPrayerTimes() {
        if (latitude == 0.0 && longitude == 0.0) return
        viewModelScope.launch {
            val settings = dataStore.prayerSettings.first()
            val times = calcService.getPrayerTimes(latitude, longitude, _selectedDate.value, settings)
            _prayerEntries.value = calcService.buildEntries(times, settings, _selectedDate.value)
            _currentPrayer.value = calcService.currentPrayer(times)
            val next = calcService.nextPrayer(times)
            nextPrayerTime = next?.second
            _nextPrayer.value = next?.first
            _qiblaDirection.value = calcService.getQiblaDirection(latitude, longitude).toFloat()
            _isLoading.value = false
        }
    }

    private fun updateCountdown() {
        val target = nextPrayerTime ?: return
        val diffMs = target.time - System.currentTimeMillis()
        if (diffMs <= 0) {
            _countdown.value = ""
            loadPrayerTimes()
            return
        }
        val totalSec = diffMs / 1000
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        _countdown.value = if (h > 0) "in ${h}h ${m}m" else "in ${m}m"
    }

    private fun startHeading() {
        headingListener = locationService.startHeadingUpdates { heading ->
            _deviceHeading.value = heading
        }
    }

    fun goToPreviousDay() {
        _selectedDate.update { it.minusDays(1) }
        loadPrayerTimes()
    }

    fun goToNextDay() {
        _selectedDate.update { it.plusDays(1) }
        loadPrayerTimes()
    }

    fun goToToday() {
        _selectedDate.update { LocalDate.now() }
        loadPrayerTimes()
    }

    fun goToDate(date: LocalDate) {
        _selectedDate.update { date }
        loadPrayerTimes()
    }

    override fun onCleared() {
        super.onCleared()
        headingListener?.let { locationService.stopHeadingUpdates(it) }
    }
}
