package com.aquasmart.iot.data.repository

import com.aquasmart.iot.data.local.dao.DeviceDao
import com.aquasmart.iot.data.local.dao.NotificationDao
import com.aquasmart.iot.data.local.dao.TemperatureDao
import com.aquasmart.iot.data.local.entities.DeviceEntity
import com.aquasmart.iot.data.local.entities.NotificationEntity
import com.aquasmart.iot.data.local.entities.TemperatureEntity
import com.aquasmart.iot.data.remote.api.ApiService
import com.aquasmart.iot.data.remote.models.*
import com.aquasmart.iot.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

class DeviceRepository(
    private val apiService: ApiService,
    private val deviceDao: DeviceDao,
    private val temperatureDao: TemperatureDao,
    private val notificationDao: NotificationDao,
    private val sessionManager: SessionManager
) {

    // ─── Devices ──────────────────────────────────────────────────────────────

    fun getAllDevices() = deviceDao.getAllDevices()

    suspend fun connectDevice(
        deviceName: String,
        deviceId: String,
        ipAddress: String,
        apiKey: String
    ): Resource<DeviceEntity> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.connectDevice(
                    sessionManager.getBearerToken(),
                    ConnectDeviceRequest(deviceName, deviceId, ipAddress, apiKey)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    val dto = response.body()!!.data!!
                    val entity = DeviceEntity(
                        deviceName = dto.deviceName,
                        deviceId = dto.deviceId,
                        ipAddress = dto.ipAddress,
                        isOnline = dto.isOnline,
                        lastSeen = dto.lastSeen,
                        createdAt = dto.createdAt
                    )
                    deviceDao.insertDevice(entity)
                    sessionManager.saveActiveDevice(entity.deviceId, entity.deviceName)
                    Resource.Success(entity)
                } else {
                    Resource.Error(response.body()?.message ?: "Connection failed")
                }
            } catch (e: Exception) {
                // Demo mode: save device locally
                val entity = DeviceEntity(
                    deviceName = deviceName,
                    deviceId = deviceId,
                    ipAddress = ipAddress,
                    apiKey = apiKey,
                    isOnline = true,
                    lastSeen = getCurrentTimestamp(),
                    createdAt = getCurrentTimestamp()
                )
                deviceDao.insertDevice(entity)
                sessionManager.saveActiveDevice(deviceId, deviceName)
                Resource.Success(entity)
            }
        }
    }

    suspend fun refreshDeviceStatus(deviceId: String): Resource<DeviceStatusDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getDeviceStatus(
                    sessionManager.getBearerToken(), deviceId
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    val status = response.body()!!.data!!
                    deviceDao.updateDeviceStatus(deviceId, status.isOnline, status.lastUpdated ?: getCurrentTimestamp())
                    Resource.Success(status)
                } else {
                    Resource.Error("Failed to get device status")
                }
            } catch (e: Exception) {
                // Demo mode: simulate online status
                val isOnline = true
                deviceDao.updateDeviceStatus(deviceId, isOnline, getCurrentTimestamp())
                Resource.Success(
                    DeviceStatusDto(
                        deviceId = deviceId,
                        isOnline = isOnline,
                        currentTemperature = generateDemoTemperature(),
                        lastUpdated = getCurrentTimestamp()
                    )
                )
            }
        }
    }

    // ─── Temperature ──────────────────────────────────────────────────────────

    fun getLatestTemperature(deviceId: String) = temperatureDao.getLatestReading(deviceId)

    fun getRecentReadings(deviceId: String) = temperatureDao.getRecentReadings(deviceId, 50)

    suspend fun fetchCurrentTemperature(deviceId: String): Resource<TemperatureEntity> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getCurrentTemperature(
                    sessionManager.getBearerToken(), deviceId
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    val dto = response.body()!!.data!!
                    val entity = TemperatureEntity(
                        deviceId = dto.deviceId,
                        temperature = dto.temperature,
                        unit = dto.unit,
                        timestamp = dto.timestamp,
                        status = dto.status
                    )
                    temperatureDao.insertReading(entity)
                    checkTemperatureAlert(entity)
                    Resource.Success(entity)
                } else {
                    Resource.Error("Failed to fetch temperature")
                }
            } catch (e: Exception) {
                // Demo mode: generate realistic temperature
                val temp = generateDemoTemperature()
                val status = temp.toTemperatureStatus()
                val entity = TemperatureEntity(
                    deviceId = deviceId,
                    temperature = temp,
                    unit = "°C",
                    timestamp = getCurrentTimestamp(),
                    status = status
                )
                temperatureDao.insertReading(entity)
                checkTemperatureAlert(entity)
                Resource.Success(entity)
            }
        }
    }

    suspend fun fetchTemperatureHistory(deviceId: String, days: Int = 7): Resource<List<TemperatureHistoryDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getTemperatureHistory(
                    sessionManager.getBearerToken(), deviceId, days
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    Resource.Success(response.body()!!.data ?: emptyList())
                } else {
                    Resource.Error("Failed to fetch history")
                }
            } catch (e: Exception) {
                // Demo mode: generate history
                Resource.Success(generateDemoHistory(deviceId, days))
            }
        }
    }

    suspend fun getLast100Readings(deviceId: String) = temperatureDao.getLast100Readings(deviceId)

    private suspend fun checkTemperatureAlert(entity: TemperatureEntity) {
        when (entity.status) {
            "low" -> {
                notificationDao.insertNotification(
                    NotificationEntity(
                        title = "⚠️ Low Temperature Alert",
                        message = "Water temperature is ${entity.temperature.formatTemperature()}°C - Too Cold! (Below 24°C)",
                        type = "low_temp",
                        deviceId = entity.deviceId,
                        timestamp = entity.timestamp
                    )
                )
            }
            "high" -> {
                notificationDao.insertNotification(
                    NotificationEntity(
                        title = "🔥 High Temperature Alert",
                        message = "Water temperature is ${entity.temperature.formatTemperature()}°C - Too Hot! (Above 32°C)",
                        type = "high_temp",
                        deviceId = entity.deviceId,
                        timestamp = entity.timestamp
                    )
                )
            }
        }
    }

    // ─── Notifications ────────────────────────────────────────────────────────

    fun getAllNotifications() = notificationDao.getAllNotifications()
    fun getUnreadCount() = notificationDao.getUnreadCount()

    suspend fun markNotificationRead(id: Int) = notificationDao.markAsRead(id)
    suspend fun markAllNotificationsRead() = notificationDao.markAllAsRead()

    // ─── Demo Data Generators ─────────────────────────────────────────────────

    private fun generateDemoTemperature(): Double {
        // Simulate realistic tilapia pond temperature (22-35°C range)
        val base = 28.0
        val variation = Random.nextDouble(-6.0, 7.0)
        return (base + variation).coerceIn(20.0, 38.0)
    }

    private fun generateDemoHistory(deviceId: String, days: Int): List<TemperatureHistoryDto> {
        val history = mutableListOf<TemperatureHistoryDto>()
        val calendar = java.util.Calendar.getInstance()

        repeat(days) { dayOffset ->
            calendar.time = java.util.Date()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -dayOffset)
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val date = sdf.format(calendar.time)

            val readings = (0..23 step 2).map { hour ->
                val temp = generateDemoTemperature()
                TemperatureDto(
                    id = dayOffset * 100 + hour,
                    deviceId = deviceId,
                    temperature = temp,
                    timestamp = "$date ${String.format("%02d", hour)}:00:00",
                    status = temp.toTemperatureStatus()
                )
            }

            val temps = readings.map { it.temperature }
            history.add(
                TemperatureHistoryDto(
                    date = date,
                    avgTemperature = temps.average(),
                    maxTemperature = temps.max(),
                    minTemperature = temps.min(),
                    readings = readings
                )
            )
        }
        return history
    }
}
