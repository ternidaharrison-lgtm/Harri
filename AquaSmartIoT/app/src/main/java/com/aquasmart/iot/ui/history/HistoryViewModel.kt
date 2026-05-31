package com.aquasmart.iot.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.db.entities.TemperatureEntity
import com.aquasmart.iot.data.models.TemperatureHistoryResponse
import com.aquasmart.iot.data.repository.TemperatureRepository
import com.aquasmart.iot.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class HistoryUiState(
    val readings: List<TemperatureEntity> = emptyList(),
    val dailyAverage: Float = 0f,
    val maxTemperature: Float = 0f,
    val minTemperature: Float = 0f,
    val selectedDate: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val temperatureRepository: TemperatureRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private var currentDeviceId: String = ""

    init {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        _uiState.update { it.copy(selectedDate = today) }
        loadActiveDevice()
    }

    private fun loadActiveDevice() {
        viewModelScope.launch {
            sessionManager.activeDeviceId.collect { deviceId ->
                if (!deviceId.isNullOrEmpty()) {
                    currentDeviceId = deviceId
                    loadHistory(deviceId)
                    observeLocalReadings(deviceId)
                }
            }
        }
    }

    private fun observeLocalReadings(deviceId: String) {
        viewModelScope.launch {
            temperatureRepository.getRecentReadings(deviceId, 100).collect { readings ->
                val filtered = if (_uiState.value.selectedDate.isNotEmpty()) {
                    readings.filter { it.timestamp.startsWith(_uiState.value.selectedDate) }
                } else readings
                updateStats(filtered)
                _uiState.update { it.copy(readings = filtered) }
            }
        }
    }

    private fun updateStats(readings: List<TemperatureEntity>) {
        if (readings.isEmpty()) return
        val avg = readings.map { it.temperature }.average().toFloat()
        val max = readings.maxOf { it.temperature }
        val min = readings.minOf { it.temperature }
        _uiState.update { it.copy(dailyAverage = avg, maxTemperature = max, minTemperature = min) }
    }

    fun loadHistory(deviceId: String = currentDeviceId, date: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = temperatureRepository.getTemperatureHistory(deviceId, date)) {
                is NetworkResult.Success -> {
                    result.data.data?.let { history ->
                        _uiState.update {
                            it.copy(
                                dailyAverage = history.dailyAverage,
                                maxTemperature = history.maxTemperature,
                                minTemperature = history.minTemperature,
                                isLoading = false,
                                error = null
                            )
                        }
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                else -> {}
            }
        }
    }

    fun selectDate(date: String) {
        _uiState.update { it.copy(selectedDate = date) }
        loadHistory(currentDeviceId, date)
    }
}
