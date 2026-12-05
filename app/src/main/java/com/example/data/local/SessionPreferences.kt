package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vriksha_prefs")

data class UserSessionPrefs(
    val activeUserId: String,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val remindersEnabled: Boolean,
    val rainOverrideDemo: Boolean
)

class SessionPreferences(private val context: Context) {

    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val RAIN_OVERRIDE_DEMO = booleanPreferencesKey("rain_override_demo")
    }

    val sessionPrefs: Flow<UserSessionPrefs> = context.dataStore.data.map { prefs ->
        UserSessionPrefs(
            activeUserId = prefs[Keys.ACTIVE_USER_ID] ?: DEFAULT_USER_ID,
            cityName = prefs[Keys.CITY_NAME] ?: "Bengaluru",
            latitude = prefs[Keys.LATITUDE] ?: 12.9716,
            longitude = prefs[Keys.LONGITUDE] ?: 77.5946,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            rainOverrideDemo = prefs[Keys.RAIN_OVERRIDE_DEMO] ?: false
        )
    }

    suspend fun setActiveUserId(userId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_USER_ID] = userId }
    }

    suspend fun setCityLocation(cityName: String, latitude: Double, longitude: Double) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = cityName
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
        }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setRainOverrideDemo(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RAIN_OVERRIDE_DEMO] = enabled }
    }

    companion object {
        const val DEFAULT_USER_ID = "gardener_default"
    }
}
