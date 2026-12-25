package com.anantyan.pulseble.core.ble

import kotlinx.coroutines.flow.Flow

interface BleScannerDataSource {
    fun scan(): Flow<BleScanResult>
}
