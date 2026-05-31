package com.aquasmart.iot.data.repository

import com.aquasmart.iot.data.api.ApiService
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.api.safeApiCall
import com.aquasmart.iot.data.db.dao.TemperatureDao
import com.aquasmart.iot.data.db.entities.TemperatureEntity
import com.aquasmart.iot.data.models.*
import com.aquasmart.iot.utils.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemperatureRepository @Inject constructor(
    private val apiService: ApiService,
    private val temperatureDao: TemperatureDao,
    private val sessionManager: SessionManager
) {
    fun getLocalReadings(deviceId: String): Flow<List<TemperatureEntity>> =
        temperatureDao.getReadingsByDevice(deviceId)

    fun getRecentReadings(deviceId: String, limit: Int = 50): Flow<List<TemperatureEntity>> =
        temperatureDao.getRecentReadings(deviceId, limit)

    suspend fun getCurrentTemperature(deviceId: String): NetworkResult<ApiResponse<CurrentTemperatureResponse>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.getCurrentTemperature(sessionManager.getBearerToken(token), deviceId)
        }
        if (result is NetworkResult.Success) {
            result.data.data?.let { temp ->
                temperatureDao.insertReading(
                    TemperatureEntity(
                        deviceId = deviceId,
                        temperature = temp.temperature,
                        unit = temp.unit,
                        timestamp = temp.lastUpdated,
                        status = temp.status
                    )
                )
            }
        }
        return result
    }

    suspend fun getTemperatureHistory(deviceId: String, date: String? = null): NetworkResult<ApiResponse<TemperatureHistoryResponse>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.getTemperatureHistory(sessionManager.getBearerToken(token), deviceId, date)
        }
        if (result is NetworkResult.Success) {
            result.data.data?.readings?.let { readings ->
                val entities = readings.map { reading ->
                    TemperatureEntity(
                        deviceId = deviceId,
                        temperature = reading.temperature,
                        unit = reading.unit,
                        timestamp = reading.timestamp,
                        status = reading.status.name
                    )
                }
                temperatureDao.insertReadings(entities)
            }
        }
        return result
    }

    suspend fun getDailyStats(deviceId: String, date: String): Triple<Float?, Float?, Float?> {
        return Triple(
            temperatureDao.getDailyAverage(deviceId, date),
            temperatureDao.getDailyMax(deviceId, date),
            temperatureDao.getDailyMin(deviceId, date)
        )
    }
}
