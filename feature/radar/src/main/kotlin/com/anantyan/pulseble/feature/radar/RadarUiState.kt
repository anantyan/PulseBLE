package com.anantyan.pulseble.feature.radar

import com.anantyan.pulseble.core.model.BleDevice
import com.anantyan.pulseble.core.model.ProximityZone

data class RadarUiState(
    val device: BleDevice? = null,
    val macAddress: String = "",
    val packetReceptionRateHz: Double = 0.0,
    val signalJitter: Double = 0.0,
    val isTracking: Boolean = true,
    val hapticEnabled: Boolean = true,
) {
    val isLost: Boolean
        get() = device?.proximityZone == ProximityZone.LOST || device == null
}
