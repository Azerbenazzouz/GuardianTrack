package com.guardian.track.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "guardian_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        val SENSITIVITY_THRESHOLD = floatPreferencesKey("sensitivity_threshold")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val EMERGENCY_NUMBER = stringPreferencesKey("emergency_number")
        val SMS_SIMULATION_MODE = booleanPreferencesKey("sms_simulation_mode")
    }

    val sensitivityThreshold: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[SENSITIVITY_THRESHOLD] ?: 15.0f
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DARK_MODE] ?: false
    }

    val emergencyNumber: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[EMERGENCY_NUMBER] ?: "+21656793609"
    }

    val smsSimulationMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SMS_SIMULATION_MODE] ?: true
    }

    suspend fun setSensitivityThreshold(value: Float) {
        context.dataStore.edit { prefs ->
            prefs[SENSITIVITY_THRESHOLD] = value
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE] = enabled
        }
    }

    suspend fun setEmergencyNumber(number: String) {
        context.dataStore.edit { prefs ->
            prefs[EMERGENCY_NUMBER] = number
        }
    }

    suspend fun setSmsSimulationMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SMS_SIMULATION_MODE] = enabled
        }
    }
}
