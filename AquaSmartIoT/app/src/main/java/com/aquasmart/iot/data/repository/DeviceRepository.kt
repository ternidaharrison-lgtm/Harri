package com.aquasmart.iot.data.repository

import com.aquasmart.iot.data.api.ApiService
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.api.safeApiCall
import com.aquasmart.iot.data.db.dao.DeviceDao
import com.aquasmart.iot.data.db.entities.DeviceEntity
import com.aquasmart.iot.data.models.*
import com.aquasmart.iot.utils.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val apiService: ApiService,
    private val deviceDao: DeviceDao,
    private val sessionManager: SessionManager
) {
    fun getLocalDevices(userId: Int): Flow<List<DeviceEntity>> = deviceDao.getDevicesByUser(userId)

    suspend fun fetchDevices(): NetworkResult<ApiResponse<List<Device>>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.getDevices(sessionManager.getBearerToken(token))
        }
        if (result is NetworkResult.Success) {
            val userId = sessionManager.userId.first() ?: 0
            result.data.data?.forEach { device ->
                deviceDao.insertDevice(
                    DeviceEntity(
                        deviceName = device.deviceName,
                        deviceId = device.deviceId,
                        ipAddress = device.ipAddress,
                        apiKey = device.apiKey,
                        isOnline = device.isOnline,
                        lastSeen = device.lastSeen,
                        userId = userId
                    )
                )
            }
        }
        return result
    }

    suspend fun connectDevice(
        deviceName: String,
        deviceId: String,
        ipAddress: String,
        apiKey: String
    ): NetworkResult<ApiResponse<Device>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.connectDevice(
                sessionManager.getBearerToken(token),
                ConnectDeviceRequest(deviceName, deviceId, ipAddress, apiKey)
            )
        }
        if (result is NetworkResult.Success) {
            result.data.data?.let { device ->
                val userId = sessionManager.userId.first() ?: 0
                deviceDao.insertDevice(
                    DeviceEntity(
                        deviceName = device.deviceName,
                        deviceId = device.deviceId,
                        ipAddress = device.ipAddress,
                        apiKey = device.apiKey,
                        isOnline = device.isOnline,
                        lastSeen = device.lastSeen,
                        userId = userId
                    )
                )
                sessionManager.saveActiveDevice(device.deviceId, device.deviceName)
            }
        }
        return result
    }

    suspend fun getDeviceStatus(deviceId: String): NetworkResult<ApiResponse<DeviceStatusResponse>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.getDeviceStatus(sessionManager.getBearerToken(token), deviceId)
        }
        if (result is NetworkResult.Success) {
            result.data.data?.let { status ->
                deviceDao.updateDeviceStatus(deviceId, status.isOnline, status.lastSeen)
            }
        }
        return result
    }

    suspend fun deleteDevice(deviceId: String): NetworkResult<ApiResponse<Unit>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.deleteDevice(sessionManager.getBearerToken(token), deviceId)
        }
        if (result is NetworkResult.Success) {
            val device = deviceDao.getDeviceById(deviceId)
            device?.let { deviceDao.deleteDevice(it) }
        }
        return result
    }
}
