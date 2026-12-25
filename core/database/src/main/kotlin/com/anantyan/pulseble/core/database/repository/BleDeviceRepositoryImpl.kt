package com.anantyan.pulseble.core.database.repository

import com.anantyan.pulseble.core.ble.BleScanResult
import com.anantyan.pulseble.core.ble.NativeBleScannerDataSource
import com.anantyan.pulseble.core.database.dao.DeviceDao
import com.anantyan.pulseble.core.database.mapper.DeviceMapper
import com.anantyan.pulseble.core.model.BleDevice
import com.anantyan.pulseble.core.model.DistanceCalculator
import com.anantyan.pulseble.core.model.repository.BleDeviceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleDeviceRepositoryImpl @Inject constructor(
    private val nativeScanner: NativeBleScannerDataSource,
    private val deviceDao: DeviceDao,
) : BleDeviceRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _activeDevices = MutableStateFlow<List<BleDevice>>(emptyList())
    override val activeDevices: StateFlow<List<BleDevice>> = _activeDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    override val scanError: StateFlow<String?> = _scanError.asStateFlow()

    private val deviceCache = ConcurrentHashMap<String, BleDevice>()
    private val pendingDbUpserts = ConcurrentHashMap<String, BleDevice>()

    private var scanJob: Job? = null
    private var dbFlushJob: Job? = null

    init {
        startPeriodicDbFlusher()
    }

    override fun isBluetoothEnabled(): Boolean = nativeScanner.isBluetoothEnabled()

    override fun isBluetoothSupported(): Boolean = nativeScanner.isBluetoothSupported()

    override fun clearScanError() {
        _scanError.value = null
    }

    override fun startScan() {
        if (_isScanning.value) return
        _scanError.value = null
        _isScanning.value = true

        deviceCache.clear()
        _activeDevices.value = emptyList()

        scanJob = repositoryScope.launch {
            nativeScanner.scan()
                .catch { throwable ->
                    _scanError.value = throwable.localizedMessage ?: "Scanning failed"
                    _isScanning.value = false
                }
                .collect { result ->
                    processScanResult(result)
                }
        }
    }

    override fun stopScan() {
        scanJob?.cancel()
        scanJob = null
        _isScanning.value = false
        flushPendingDevicesToDb()

        deviceCache.clear()
        _activeDevices.value = emptyList()
    }

    private fun processScanResult(result: BleScanResult) {
        val existing = deviceCache[result.macAddress]
        val isNewDevice = existing == null

        val smoothedRssi = DistanceCalculator.applyEmaFilter(
            currentRawRssi = result.rssi,
            previousSmoothedRssi = existing?.smoothedRssi,
        )

        val estimatedDistance = DistanceCalculator.calculateDistanceMeters(
            rssi = smoothedRssi,
            txPower1m = result.txPower ?: DistanceCalculator.DEFAULT_TX_POWER_1M,
        )

        val proximityZone = DistanceCalculator.getProximityZone(result.rssi)

        val history = (existing?.rssiHistory ?: emptyList()) + result.rssi
        val trimmedHistory = if (history.size > 25) history.takeLast(25) else history

        val updateCount = (existing?.updateCount ?: 0) + 1

        val resolvedName = if (result.name.isNotBlank()) result.name else (existing?.name ?: "")
        val resolvedVendor = if (!result.vendorName.isNullOrBlank()) result.vendorName else existing?.vendorName
        val currentCustomName = existing?.customName

        val updatedDevice = BleDevice(
            macAddress = result.macAddress,
            name = resolvedName,
            rawRssi = result.rssi,
            smoothedRssi = smoothedRssi,
            estimatedDistanceMeters = estimatedDistance,
            proximityZone = proximityZone,
            lastSeenTimestamp = result.timestamp,
            txPower = result.txPower,
            rssiHistory = trimmedHistory,
            updateCount = updateCount,
            customName = currentCustomName,
            vendorName = resolvedVendor,
        )

        deviceCache[result.macAddress] = updatedDevice
        pendingDbUpserts[result.macAddress] = updatedDevice

        _activeDevices.value = deviceCache.values.sortedByDescending { it.rawRssi }

        if (isNewDevice) {
            repositoryScope.launch(Dispatchers.IO) {
                val savedEntity = deviceDao.getDeviceByMac(result.macAddress)
                if (savedEntity?.customName != null && currentCustomName == null) {
                    deviceCache[result.macAddress]?.let { dev ->
                        val withCustom = dev.copy(customName = savedEntity.customName)
                        deviceCache[result.macAddress] = withCustom
                        _activeDevices.value = deviceCache.values.sortedByDescending { it.rawRssi }
                    }
                }
                deviceDao.upsertDevice(DeviceMapper.toEntity(updatedDevice, savedEntity?.firstSeenTimestamp))
            }
        }
    }

    private fun startPeriodicDbFlusher() {
        dbFlushJob?.cancel()
        dbFlushJob = repositoryScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(2000)
                flushPendingDevicesToDb()
            }
        }
    }

    private fun flushPendingDevicesToDb() {
        if (pendingDbUpserts.isEmpty()) return
        val itemsToFlush = pendingDbUpserts.values.toList()
        pendingDbUpserts.clear()

        repositoryScope.launch(Dispatchers.IO) {
            val entities = itemsToFlush.map { DeviceMapper.toEntity(it) }
            deviceDao.upsertDevices(entities)
        }
    }

    override fun trackDevice(macAddress: String): Flow<BleDevice?> =
        activeDevices.map { devices ->
            devices.find { it.macAddress.equals(macAddress, ignoreCase = true) }
        }

    override fun getHistoryDevices(): Flow<List<BleDevice>> =
        deviceDao.getAllDevices().map { entities ->
            entities.map { DeviceMapper.toDomain(it) }
        }

    override suspend fun clearHistory() {
        deviceDao.clearAll()
    }

    override suspend fun deleteHistoryDevice(macAddress: String) {
        deviceDao.deleteDeviceByMac(macAddress)
    }

    override suspend fun updateCustomDeviceName(macAddress: String, customName: String) {
        val trimmed = customName.trim()
        val existing = deviceCache[macAddress]
        if (existing != null) {
            val updated = existing.copy(customName = trimmed.ifBlank { null })
            deviceCache[macAddress] = updated
            _activeDevices.value = deviceCache.values.sortedByDescending { it.rawRssi }
            deviceDao.upsertDevice(DeviceMapper.toEntity(updated))
        } else {
            deviceDao.updateCustomName(macAddress, trimmed)
        }
    }
}
