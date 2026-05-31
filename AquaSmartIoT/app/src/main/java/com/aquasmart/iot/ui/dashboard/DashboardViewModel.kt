package com.aquasmart.iot.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.db.entities.DeviceEntity
import com.aquasmart.iot.data.models.CurrentTemperatureResponse
import com.aquasmart.iot.data.models.TemperatureStatus
import com.aquasmart.iot.data.models.toTemperatureStatus
import com.aquasmart.iot.data.repository.DeviceRepository
import com.aquasmart.iot.data.repository.TemperatureRepository
import com.aquasmart.iot.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val userName: String = "",
    val activeDevice: DeviceEntity? = null,
    val currentTemperature: Float? = null,
    val temperatureUnit: String = "°C",
    val lastUpdated: String = "",
    val temperatureStatus: TemperatureStatus = TemperatureStatus.NORMAL,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val temperatureRepository: TemperatureRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _temperatureAlert = MutableSharedFlow<String>()
    val temperatureAlert: SharedFlow<String> = _temperatureAlert.asSharedFlow()

    init {
        loadUserInfo()
        startTemperaturePolling()
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            sessionManager.userName.collect { name ->
                _uiState.update { it.copy(userName = name ?: "") }
            }
        }
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: return@launch
            deviceRepository.getLocalDevices(userId).collect { devices ->
                val activeDevice = devices.firstOrNull()
                _uiState.update { it.copy(activeDevice = activeDevice) }
                activeDevice?.let { fetchCurrentTemperature(it.deviceId) }
            }
        }
    }

    private fun startTemperaturePolling() {
        viewModelScope.launch {
            while (true) {
                delay(30_000L) // Poll every 30 seconds
                _uiState.value.activeDevice?.let { device ->
                    fetchCurrentTemperature(device.deviceId)
                }
            }
        }
    }

    fun fetchCurrentTemperature(deviceId: String) {
        viewModelScope.launch {
            when (val result = temperatureRepository.getCurrentTemperature(deviceId)) {
                is NetworkResult.Success -> {
                    result.data.data?.let { temp ->
                        val status = temp.temperature.toTemperatureStatus()
                        _uiState.update {
                            it.copy(
                                currentTemperature = temp.temperature,
                                temperatureUnit = temp.unit,
                                lastUpdated = temp.lastUpdated,
                                temperatureStatus = status,
                                error = null
                            )
                        }
                        when (status) {
                            TemperatureStatus.TOO_COLD -> _temperatureAlert.emit("⚠️ Water Too Cold! Temperature: ${temp.temperature}°C (Below 24°C)")
                            TemperatureStatus.TOO_HOT -> _temperatureAlert.emit("⚠️ Water Too Hot! Temperature: ${temp.temperature}°C (Above 32°C)")
                            else -> {}
                        }
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(error = result.message) }
                }
                else -> {}
            }
        }
    }

    fun refreshDeviceStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            _uiState.value.activeDevice?.let { device ->
                deviceRepository.getDeviceStatus(device.deviceId)
                fetchCurrentTemperature(device.deviceId)
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
