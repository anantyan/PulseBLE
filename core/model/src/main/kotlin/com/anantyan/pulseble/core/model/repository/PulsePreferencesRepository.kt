package com.anantyan.pulseble.core.model.repository

import com.anantyan.pulseble.core.model.PulsePreferences
import com.anantyan.pulseble.core.model.PulseThemeMode
import kotlinx.coroutines.flow.Flow

interface PulsePreferencesRepository {
    val preferences: Flow<PulsePreferences>

    suspend fun setThemeMode(mode: PulseThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setMinRssiThreshold(threshold: Int)
    suspend fun setHapticEnabled(enabled: Boolean)
}
