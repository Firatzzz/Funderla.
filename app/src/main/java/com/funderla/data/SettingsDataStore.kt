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
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val SECURITY_PIN = stringPreferencesKey("security_pin")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val USER_NAME = stringPreferencesKey("user_name")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    override val settingsFlow: Flow<Settings> = context.dataStore.data.map { prefs ->
        Settings(
            instantNotifications = prefs[Keys.INSTANT_NOTIFICATIONS] ?: true,
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            securityPin = prefs[Keys.SECURITY_PIN],
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "Bahasa Indonesia",
            userName = prefs[Keys.USER_NAME] ?: "Ahmad Fauzi",
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH],
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    override suspend fun updateSettings(transform: (Settings) -> Settings) {
        context.dataStore.edit { prefs ->
            val current = Settings(
                instantNotifications = prefs[Keys.INSTANT_NOTIFICATIONS] ?: true,
                pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
                securityPin = prefs[Keys.SECURITY_PIN],
                darkMode = prefs[Keys.DARK_MODE] ?: false,
                language = prefs[Keys.LANGUAGE] ?: "Bahasa Indonesia",
                userName = prefs[Keys.USER_NAME] ?: "Ahmad Fauzi",
                profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH],
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
            )
            val updated = transform(current)
            prefs[Keys.INSTANT_NOTIFICATIONS] = updated.instantNotifications
            prefs[Keys.PIN_ENABLED] = updated.pinEnabled
            if (updated.securityPin.isNullOrBlank()) {
                prefs.remove(Keys.SECURITY_PIN)
            } else {
                prefs[Keys.SECURITY_PIN] = updated.securityPin
            }
            prefs[Keys.DARK_MODE] = updated.darkMode
            prefs[Keys.LANGUAGE] = updated.language
            prefs[Keys.USER_NAME] = updated.userName
            if (updated.profilePhotoPath.isNullOrBlank()) {
                prefs.remove(Keys.PROFILE_PHOTO_PATH)
            } else {
                prefs[Keys.PROFILE_PHOTO_PATH] = updated.profilePhotoPath
            }
            prefs[Keys.ONBOARDING_COMPLETED] = updated.onboardingCompleted
        }
    }
}
