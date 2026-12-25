package com.anantyan.pulseble.feature.scanner

import com.anantyan.pulseble.core.model.BleDevice
import com.anantyan.pulseble.core.model.ProximityZone
import com.anantyan.pulseble.core.model.PulsePreferences
import com.anantyan.pulseble.core.model.PulseThemeMode
import com.anantyan.pulseble.core.model.repository.BleDeviceRepository
import com.anantyan.pulseble.core.model.repository.PulsePreferencesRepository
import com.anantyan.pulseble.core.model.usecase.GetActiveDevicesUseCase
import com.anantyan.pulseble.core.model.usecase.StartScanUseCase
import com.anantyan.pulseble.core.model.usecase.StopScanUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeRepository : BleDeviceRepository {
        val activeDevicesFlow = MutableStateFlow<List<BleDevice>>(emptyList())
        override val activeDevices: StateFlow<List<BleDevice>> = activeDevicesFlow.asStateFlow()

        val isScanningFlow = MutableStateFlow(false)
        override val isScanning: StateFlow<Boolean> = isScanningFlow.asStateFlow()

        val scanErrorFlow = MutableStateFlow<String?>(null)
        override val scanError: StateFlow<String?> = scanErrorFlow.asStateFlow()

        override fun startScan() { isScanningFlow.value = true }
        override fun stopScan() { isScanningFlow.value = false }
        override fun clearScanError() { scanErrorFlow.value = null }
        override fun trackDevice(macAddress: String): Flow<BleDevice?> = flowOf(null)
        override fun getHistoryDevices(): Flow<List<BleDevice>> = flowOf(emptyList())
        override suspend fun clearHistory() {}
        override suspend fun deleteHistoryDevice(macAddress: String) {}
        override suspend fun updateCustomDeviceName(macAddress: String, customName: String) {}
        override fun isBluetoothEnabled(): Boolean = true
        override fun isBluetoothSupported(): Boolean = true
    }

    private class FakePreferencesRepository : PulsePreferencesRepository {
        val prefsFlow = MutableStateFlow(PulsePreferences())
        override val preferences: Flow<PulsePreferences> = prefsFlow

        override suspend fun setThemeMode(mode: PulseThemeMode) {
            prefsFlow.value = prefsFlow.value.copy(themeMode = mode)
        }

        override suspend fun setDynamicColor(enabled: Boolean) {
            prefsFlow.value = prefsFlow.value.copy(dynamicColor = enabled)
        }

        override suspend fun setMinRssiThreshold(threshold: Int) {
            prefsFlow.value = prefsFlow.value.copy(minRssiThreshold = threshold)
        }

        override suspend fun setHapticEnabled(enabled: Boolean) {
            prefsFlow.value = prefsFlow.value.copy(hapticEnabled = enabled)
        }
    }

    private lateinit var fakeRepository: FakeRepository
    private lateinit var fakePreferences: FakePreferencesRepository
    private lateinit var viewModel: ScannerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeRepository()
        fakePreferences = FakePreferencesRepository()

        viewModel = ScannerViewModel(
            startScanUseCase = StartScanUseCase(fakeRepository),
            stopScanUseCase = StopScanUseCase(fakeRepository),
            getActiveDevicesUseCase = GetActiveDevicesUseCase(fakeRepository),
            repository = fakeRepository,
            preferencesRepository = fakePreferences,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testSearchFilteringByNameAndMac() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val deviceA = BleDevice("AA:11:22:33:44:55", "SmartTag", -35, -35.0, 1.2, ProximityZone.CLOSE, 1000L)
        val deviceB = BleDevice("BB:66:77:88:99:00", "Headphone", -75, -75.0, 12.0, ProximityZone.WEAK, 1000L)

        fakeRepository.activeDevicesFlow.value = listOf(deviceA, deviceB)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.devices.size)

        viewModel.onSearchQueryChanged("Smart")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.devices.size)
        assertEquals("SmartTag", viewModel.uiState.value.devices[0].name)

        viewModel.onSearchQueryChanged("BB:66")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.devices.size)
        assertEquals("Headphone", viewModel.uiState.value.devices[0].name)
    }

    @Test
    fun testSearchFilteringByVendorAndCustomName() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val vendorDevice = BleDevice(
            macAddress = "CC:11:22:33:44:55",
            name = "",
            rawRssi = -50,
            smoothedRssi = -50.0,
            estimatedDistanceMeters = 2.0,
            proximityZone = ProximityZone.CLOSE,
            lastSeenTimestamp = 1000L,
            vendorName = "Apple Device",
        )
        val customDevice = BleDevice(
            macAddress = "DD:66:77:88:99:00",
            name = "Generic Beacon",
            rawRssi = -55,
            smoothedRssi = -55.0,
            estimatedDistanceMeters = 3.0,
            proximityZone = ProximityZone.CLOSE,
            lastSeenTimestamp = 1000L,
            customName = "Arya's Tracker",
        )

        fakeRepository.activeDevicesFlow.value = listOf(vendorDevice, customDevice)
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("Apple")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.devices.size)
        assertEquals("CC:11:22:33:44:55", viewModel.uiState.value.devices[0].macAddress)

        viewModel.onSearchQueryChanged("Arya")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.devices.size)
        assertEquals("Arya's Tracker", viewModel.uiState.value.devices[0].displayName)
    }

    @Test
    fun testRssiThresholdFilteringAndPersistence() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val strongDevice = BleDevice("AA:11:22:33:44:55", "Beacon Strong", -40, -40.0, 1.5, ProximityZone.CLOSE, 1000L)
        val weakDevice = BleDevice("BB:66:77:88:99:00", "Beacon Weak", -85, -85.0, 25.0, ProximityZone.VERY_WEAK, 1000L)

        fakeRepository.activeDevicesFlow.value = listOf(strongDevice, weakDevice)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.devices.size)

        viewModel.onMinRssiThresholdChanged(-60)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.devices.size)
        assertEquals("Beacon Strong", viewModel.uiState.value.devices[0].name)
        assertEquals(-60, fakePreferences.prefsFlow.value.minRssiThreshold)
    }

    @Test
    fun testLifecycleAwareScanningPauseAndResume() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.startScanning()
        advanceUntilIdle()
        assertTrue(fakeRepository.isScanning.value)

        viewModel.onAppBackgrounded()
        advanceUntilIdle()
        assertFalse(fakeRepository.isScanning.value)

        viewModel.onAppForegrounded()
        advanceUntilIdle()
        assertTrue(fakeRepository.isScanning.value)
    }
}
