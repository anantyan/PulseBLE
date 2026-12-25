package com.anantyan.pulseble.core.model

import androidx.compose.runtime.Immutable

const val MIN_RSSI_THRESHOLD = -100
const val MAX_RSSI_THRESHOLD = -30

enum class PulseThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Immutable
data class PulsePreferences(
    val themeMode: PulseThemeMode = PulseThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val minRssiThreshold: Int = MIN_RSSI_THRESHOLD,
    val hapticEnabled: Boolean = true,
)
