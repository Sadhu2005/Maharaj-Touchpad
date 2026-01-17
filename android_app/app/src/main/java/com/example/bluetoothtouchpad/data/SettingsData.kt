package com.example.bluetoothtouchpad.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// 1. The Data Model (What our settings look like)
data class TouchpadSettings(
    val moveSensitivity: Float = 1.5f,
    val scrollSensitivity: Float = 0.5f,
    val enableHaptics: Boolean = true,
    val isDarkMode: Boolean = true // True = Dark, False = Light
)

// 2. The Storage Manager (Handles saving/loading)
class SettingsManager(private val context: Context) {

    // Define the storage file name
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

    // Define keys for the values
    companion object {
        val MOVE_SENSITIVITY_KEY = floatPreferencesKey("move_sensitivity")
        val SCROLL_SENSITIVITY_KEY = floatPreferencesKey("scroll_sensitivity")
        val HAPTIC_KEY = booleanPreferencesKey("haptic_enabled")
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode_enabled")
    }

    // A "Stream" of settings (This updates automatically when data changes)
    val settingsFlow: Flow<TouchpadSettings> = context.dataStore.data.map { preferences ->
        TouchpadSettings(
            moveSensitivity = preferences[MOVE_SENSITIVITY_KEY] ?: 1.5f,
            scrollSensitivity = preferences[SCROLL_SENSITIVITY_KEY] ?: 0.5f,
            enableHaptics = preferences[HAPTIC_KEY] ?: true,
            isDarkMode = preferences[DARK_MODE_KEY] ?: true
        )
    }

    // Function to save new settings
    suspend fun updateSettings(newSettings: TouchpadSettings) {
        context.dataStore.edit { preferences ->
            preferences[MOVE_SENSITIVITY_KEY] = newSettings.moveSensitivity
            preferences[SCROLL_SENSITIVITY_KEY] = newSettings.scrollSensitivity
            preferences[HAPTIC_KEY] = newSettings.enableHaptics
            preferences[DARK_MODE_KEY] = newSettings.isDarkMode
        }
    }
}