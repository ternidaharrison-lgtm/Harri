package com.aquasmart.iot.ui.device

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.models.ApiResponse
import com.aquasmart.iot.data.models.Device
import com.aquasmart.iot.data.repository.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    private val _connectState = MutableStateFlow<NetworkResult<ApiResponse<Device>>?>(null)
    val connectState: StateFlow<NetworkResult<ApiResponse<Device>>?> = _connectState.asStateFlow()

    fun connectDevice(deviceName: String, deviceId: String, ipAddress: String, apiKey: String) {
        viewModelScope.launch {
            _connectState.value = NetworkResult.Loading
            _connectState.value = deviceRepository.connectDevice(deviceName, deviceId, ipAddress, apiKey)
        }
    }

    fun resetState() {
        _connectState.value = null
    }
}
