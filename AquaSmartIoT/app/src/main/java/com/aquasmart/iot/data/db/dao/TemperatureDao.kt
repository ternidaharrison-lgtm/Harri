package com.aquasmart.iot.data.db.dao

import androidx.room.*
import com.aquasmart.iot.data.db.entities.TemperatureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TemperatureDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: TemperatureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadings(readings: List<TemperatureEntity>)

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC")
    fun getReadingsByDevice(deviceId: String): Flow<List<TemperatureEntity>>

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReading(deviceId: String): TemperatureEntity?

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%' ORDER BY timestamp ASC")
    fun getReadingsByDate(deviceId: String, date: String): Flow<List<TemperatureEntity>>

    @Query("SELECT AVG(temperature) FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%'")
    suspend fun getDailyAverage(deviceId: String, date: String): Float?

    @Query("SELECT MAX(temperature) FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%'")
    suspend fun getDailyMax(deviceId: String, date: String): Float?

    @Query("SELECT MIN(temperature) FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%'")
    suspend fun getDailyMin(deviceId: String, date: String): Float?

    @Query("DELETE FROM temperature_readings WHERE device_id = :deviceId")
    suspend fun clearDeviceReadings(deviceId: String)

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentReadings(deviceId: String, limit: Int = 50): Flow<List<TemperatureEntity>>
}
