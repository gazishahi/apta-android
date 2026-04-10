package com.gazi.apta.services

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.*
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

class LocationService(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    /**
     * Returns the best available location. Tries [getCurrentLocation] first (requires active GPS),
     * then falls back to [lastLocation] (works on emulator after setting location in Extended Controls).
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? = suspendCancellableCoroutine { cont ->
        var resumed = false

        fun resumeOnce(location: Location?) {
            if (!resumed) {
                resumed = true
                cont.resume(location)
            }
        }

        // Primary: request a fresh fix
        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    resumeOnce(location)
                } else {
                    // Fallback: last known location (reliable on emulator)
                    fusedClient.lastLocation
                        .addOnSuccessListener { last -> resumeOnce(last) }
                        .addOnFailureListener { resumeOnce(null) }
                }
            }
            .addOnFailureListener {
                // Fallback: last known location
                fusedClient.lastLocation
                    .addOnSuccessListener { last -> resumeOnce(last) }
                    .addOnFailureListener { resumeOnce(null) }
            }
    }

    fun getCityName(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            val address = addresses?.firstOrNull() ?: return ""
            val countryCode = address.countryCode ?: ""
            if (countryCode == "US") {
                val adminArea = address.adminArea ?: ""
                US_STATE_ABBR[adminArea] ?: adminArea.take(2).uppercase()
            } else {
                countryCode
            }
        } catch (e: Exception) {
            ""
        }
    }

    companion object {
        private val US_STATE_ABBR = mapOf(
            "Alabama" to "AL", "Alaska" to "AK", "Arizona" to "AZ", "Arkansas" to "AR",
            "California" to "CA", "Colorado" to "CO", "Connecticut" to "CT", "Delaware" to "DE",
            "Florida" to "FL", "Georgia" to "GA", "Hawaii" to "HI", "Idaho" to "ID",
            "Illinois" to "IL", "Indiana" to "IN", "Iowa" to "IA", "Kansas" to "KS",
            "Kentucky" to "KY", "Louisiana" to "LA", "Maine" to "ME", "Maryland" to "MD",
            "Massachusetts" to "MA", "Michigan" to "MI", "Minnesota" to "MN", "Mississippi" to "MS",
            "Missouri" to "MO", "Montana" to "MT", "Nebraska" to "NE", "Nevada" to "NV",
            "New Hampshire" to "NH", "New Jersey" to "NJ", "New Mexico" to "NM", "New York" to "NY",
            "North Carolina" to "NC", "North Dakota" to "ND", "Ohio" to "OH", "Oklahoma" to "OK",
            "Oregon" to "OR", "Pennsylvania" to "PA", "Rhode Island" to "RI", "South Carolina" to "SC",
            "South Dakota" to "SD", "Tennessee" to "TN", "Texas" to "TX", "Utah" to "UT",
            "Vermont" to "VT", "Virginia" to "VA", "Washington" to "WA", "West Virginia" to "WV",
            "Wisconsin" to "WI", "Wyoming" to "WY", "District of Columbia" to "DC"
        )
    }

    /**
     * Registers a rotation-vector sensor listener for compass heading.
     * Returns the listener so the caller can unregister it.
     */
    fun startHeadingUpdates(onHeading: (Float) -> Unit): SensorEventListener {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                onHeading((azimuthDeg + 360) % 360)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        return listener
    }

    fun stopHeadingUpdates(listener: SensorEventListener) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager.unregisterListener(listener)
    }
}
