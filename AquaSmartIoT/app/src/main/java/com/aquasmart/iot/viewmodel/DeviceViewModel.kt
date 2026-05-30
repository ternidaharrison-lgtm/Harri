package com.aquasmart.iot.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquasmart.iot.data.local.entities.DeviceEntity
import com.aquasmart.iot.data.local.entities.NotificationEntity
import com.aquasmart.iot.data.local.entities.TemperatureEntity
import com.aquasmart.iot.data.remote.models.TemperatureHistoryDto
import com.aquasmart.iot.data.repository.DeviceRepository
import com.aquasmart.iot.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class DeviceViewModel(private val repository: DeviceRepository) : ViewModel() {

    private val _connectDeviceState = MutableLiveData<Resource<DeviceEntity>>()
    val connectDeviceState: LiveData<Resource<DeviceEntity>> = _connectDeviceState

    private val _temperatureState = MutableLiveData<Resource<TemperatureEntity>>()
    val temperatureState: LiveData<Resource<TemperatureEntity>> = _temperatureState

    private val _historyState = MutableLiveData<Resource<List<TemperatureHistoryDto>>>()
    val historyState: LiveData<Resource<List<TemperatureHistoryDto>>> = _historyState

    private val _deviceStatusState = MutableLiveData<Resource<Boolean>>()
    val deviceStatusState: LiveData<Resource<Boolean>> = _deviceStatusState

    val allDevices: LiveData<List<DeviceEntity>> = repository.getAllDevices()
    val allNotifications: LiveData<List<NotificationEntity>> = repository.getAllNotifications()
    val unreadCount: LiveData<Int> = repository.getUnreadCount()

    private var pollingJob: Job? = null

    fun getLatestTemperature(deviceId: String) = repository.getLatestTemperature(deviceId)
    fun getRecentReadings(deviceId: String) = repository.getRecentReadings(deviceId)

    fun connectDevice(deviceName: String, deviceId: String, ipAddress: String, apiKey: String) {
        _connectDeviceState.value = Resource.Loading
        viewModelScope.launch {
            _connectDeviceState.value = repository.connectDevice(deviceName, deviceId, ipAddress, apiKey)
        }
    }

    fun fetchCurrentTemperature(deviceId: String) {
        viewModelScope.launch {
            val result = repository.fetchCurrentTemperature(deviceId)
            _temperatureState.value = result
        }
    }

    fun fetchTemperatureHistory(deviceId: String, days: Int = 7) {
        _historyState.value = Resource.Loading
        viewModelScope.launch {
            _historyState.value = repository.fetchTemperatureHistory(deviceId, days)
        }
    }

    fun refreshDeviceStatus(deviceId: String) {
        viewModelScope.launch {
            val result = repository.refreshDeviceStatus(deviceId)
            _deviceStatusState.value = when (result) {
                is Resource.Success -> Resource.Success(result.data.isOnline)
                is Resource.Error -> Resource.Error(result.message)
                else -> Resource.Loading
            }
        }
    }

    /**
     * Start polling temperature every [intervalSeconds] seconds.
     */
    fun startTemperaturePolling(deviceId: String, intervalSeconds: Long = 30) {
        stopPolling()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                fetchCurrentTemperature(deviceId)
                delay(intervalSeconds * 1000)
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    suspend fun markNotificationRead(id: Int) = repository.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = repository.markAllNotificationsRead()

    suspend fun getLast100Readings(deviceId: String) = repository.getLast100Readings(deviceId)

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}
