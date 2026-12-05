package com.funderla.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.funderla.data.models.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "funderla_settings")

interface SettingsRepository {
    val settingsFlow: Flow<Settings>
    suspend fun updateSettings(transform: (Settings) -> Settings)
}

class SettingsDataStore(private val context: Context) : SettingsRepository {

    private object Keys {
        val INSTANT_NOTIFICATIONS = booleanPreferencesKey("instant_notifications")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }

    override val settingsFlow: Flow<Settings> = context.dataStore.data.map { prefs ->
        Settings(
            instantNotifications = prefs[Keys.INSTANT_NOTIFICATIONS] ?: true,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "Bahasa Indonesia"
        )
    }

    override suspend fun updateSettings(transform: (Settings) -> Settings) {
        context.dataStore.edit { prefs ->
            val current = Settings(
                instantNotifications = prefs[Keys.INSTANT_NOTIFICATIONS] ?: true,
                biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
                darkMode = prefs[Keys.DARK_MODE] ?: false,
                language = prefs[Keys.LANGUAGE] ?: "Bahasa Indonesia"
            )
            val updated = transform(current)
            prefs[Keys.INSTANT_NOTIFICATIONS] = updated.instantNotifications
            prefs[Keys.BIOMETRIC_ENABLED] = updated.biometricEnabled
            prefs[Keys.DARK_MODE] = updated.darkMode
            prefs[Keys.LANGUAGE] = updated.language
        }
    }
}
