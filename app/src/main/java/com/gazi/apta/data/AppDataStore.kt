package com.gazi.apta.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.gazi.apta.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "apta_prefs")

object AppDataStoreKeys {
    val ONBOARDING_COMPLETE  = booleanPreferencesKey("onboarding_complete")
    val IS_PRO_USER          = booleanPreferencesKey("is_pro_user")
    val PRAYER_SETTINGS_JSON = stringPreferencesKey("prayer_settings_json")
    val BACKGROUND_THEME_JSON = stringPreferencesKey("background_theme_json")
    val CACHED_LATITUDE      = doublePreferencesKey("cached_latitude")
    val CACHED_LONGITUDE     = doublePreferencesKey("cached_longitude")
    val CACHED_CITY_NAME     = stringPreferencesKey("cached_city_name")
    val LOCATION_TIMESTAMP   = longPreferencesKey("location_timestamp")
}

class AppDataStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val isOnboardingComplete: Flow<Boolean> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[AppDataStoreKeys.ONBOARDING_COMPLETE] ?: false }

    val isProUser: Flow<Boolean> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[AppDataStoreKeys.IS_PRO_USER] ?: false }

    val prayerSettings: Flow<PrayerSettings> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            prefs[AppDataStoreKeys.PRAYER_SETTINGS_JSON]?.let {
                runCatching { json.decodeFromString<PrayerSettings>(it) }.getOrNull()
            } ?: PrayerSettings()
        }

    val backgroundTheme: Flow<BackgroundTheme> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            prefs[AppDataStoreKeys.BACKGROUND_THEME_JSON]?.let {
                runCatching { json.decodeFromString<BackgroundTheme>(it) }.getOrNull()
            } ?: BackgroundTheme()
        }

    val cachedLocation: Flow<Triple<Double, Double, String>?> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            val lat = prefs[AppDataStoreKeys.CACHED_LATITUDE]
            val lon = prefs[AppDataStoreKeys.CACHED_LONGITUDE]
            val city = prefs[AppDataStoreKeys.CACHED_CITY_NAME] ?: ""
            if (lat != null && lon != null) Triple(lat, lon, city) else null
        }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[AppDataStoreKeys.ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setIsProUser(isPro: Boolean) {
        context.dataStore.edit { it[AppDataStoreKeys.IS_PRO_USER] = isPro }
    }

    suspend fun savePrayerSettings(settings: PrayerSettings) {
        context.dataStore.edit { it[AppDataStoreKeys.PRAYER_SETTINGS_JSON] = json.encodeToString(settings) }
    }

    suspend fun saveBackgroundTheme(theme: BackgroundTheme) {
        context.dataStore.edit { it[AppDataStoreKeys.BACKGROUND_THEME_JSON] = json.encodeToString(theme) }
    }

    suspend fun saveLocation(latitude: Double, longitude: Double, cityName: String) {
        context.dataStore.edit { prefs ->
            prefs[AppDataStoreKeys.CACHED_LATITUDE]    = latitude
            prefs[AppDataStoreKeys.CACHED_LONGITUDE]   = longitude
            prefs[AppDataStoreKeys.CACHED_CITY_NAME]   = cityName
            prefs[AppDataStoreKeys.LOCATION_TIMESTAMP] = System.currentTimeMillis()
        }
    }
}
