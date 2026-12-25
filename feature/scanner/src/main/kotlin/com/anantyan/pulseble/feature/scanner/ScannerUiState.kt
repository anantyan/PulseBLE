package com.anantyan.pulseble.feature.scanner

import com.anantyan.pulseble.core.model.BleDevice
import com.anantyan.pulseble.core.model.MIN_RSSI_THRESHOLD

data class ScannerUiState(
    val devices: List<BleDevice> = emptyList(),
    val isScanning: Boolean = false,
    val searchQuery: String = "",
    val minRssiThreshold: Int = MIN_RSSI_THRESHOLD,
    val isBluetoothEnabled: Boolean = true,
    val hasPermissions: Boolean = true,
    val scanError: String? = null,
) {
    val activeDeviceCount: Int
        get() = devices.size
}
