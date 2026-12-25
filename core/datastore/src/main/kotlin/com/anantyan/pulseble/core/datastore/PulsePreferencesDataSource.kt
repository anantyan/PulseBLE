package com.anantyan.pulseble.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.anantyan.pulseble.core.model.MAX_RSSI_THRESHOLD
import com.anantyan.pulseble.core.model.MIN_RSSI_THRESHOLD
import com.anantyan.pulseble.core.model.PulsePreferences
import com.anantyan.pulseble.core.model.PulseThemeMode
import com.anantyan.pulseble.core.model.repository.PulsePreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PulsePreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PulsePreferencesRepository {

    override val preferences: Flow<PulsePreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeName = prefs[KEY_THEME_MODE]
            val themeMode = themeName
                ?.let { runCatching { PulseThemeMode.valueOf(it) }.getOrNull() }
                ?: PulseThemeMode.SYSTEM

            PulsePreferences(
                themeMode = themeMode,
                dynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
                minRssiThreshold = (prefs[KEY_MIN_RSSI_THRESHOLD] ?: MIN_RSSI_THRESHOLD)
                    .coerceIn(MIN_RSSI_THRESHOLD, MAX_RSSI_THRESHOLD),
                hapticEnabled = prefs[KEY_HAPTIC_ENABLED] ?: true,
            )
        }

    override suspend fun setThemeMode(mode: PulseThemeMode) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_DYNAMIC_COLOR] = enabled
        }
    }

    override suspend fun setMinRssiThreshold(threshold: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_MIN_RSSI_THRESHOLD] = threshold.coerceIn(MIN_RSSI_THRESHOLD, MAX_RSSI_THRESHOLD)
        }
    }

    override suspend fun setHapticEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_HAPTIC_ENABLED] = enabled
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_MIN_RSSI_THRESHOLD = intPreferencesKey("min_rssi_threshold")
        val KEY_HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    }
}
