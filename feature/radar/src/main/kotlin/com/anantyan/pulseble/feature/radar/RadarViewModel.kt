package com.anantyan.pulseble.feature.radar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anantyan.pulseble.core.model.repository.PulsePreferencesRepository
import com.anantyan.pulseble.core.model.usecase.TrackDeviceUseCase
import com.anantyan.pulseble.core.model.usecase.UpdateCustomDeviceNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class RadarViewModel @Inject constructor(
    trackDeviceUseCase: TrackDeviceUseCase,
    private val updateCustomDeviceNameUseCase: UpdateCustomDeviceNameUseCase,
    preferencesRepository: PulsePreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val macAddress: String = checkNotNull(savedStateHandle.get<String>("macAddress"))

    private var lastPacketTimestamp: Long = 0L
    private val updateIntervals = mutableListOf<Long>()

    private val hapticEnabledFlow = preferencesRepository.preferences
        .map { it.hapticEnabled }
        .distinctUntilChanged()

    val uiState: StateFlow<RadarUiState> = combine(
        trackDeviceUseCase(macAddress),
        hapticEnabledFlow,
    ) { device, hapticEnabled ->
        val now = System.currentTimeMillis()
        var rateHz = 0.0
        if (lastPacketTimestamp > 0L) {
            val interval = now - lastPacketTimestamp
            updateIntervals.add(interval)
            if (updateIntervals.size > 10) updateIntervals.removeAt(0)
            val avgIntervalMs = updateIntervals.average()
            if (avgIntervalMs > 0) {
                rateHz = 1000.0 / avgIntervalMs
            }
        }
        if (device != null) {
            lastPacketTimestamp = now
        }

        val jitter = if (device != null && device.rssiHistory.size >= 2) {
            val history = device.rssiHistory.takeLast(10)
            val mean = history.average()
            history.map { abs(it - mean) }.average()
        } else {
            0.0
        }

        RadarUiState(
            device = device,
            macAddress = macAddress,
            packetReceptionRateHz = rateHz,
            signalJitter = jitter,
            isTracking = true,
            hapticEnabled = hapticEnabled,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RadarUiState(macAddress = macAddress),
    )

    fun updateCustomName(customName: String) {
        viewModelScope.launch {
            updateCustomDeviceNameUseCase(macAddress, customName)
        }
    }
}
