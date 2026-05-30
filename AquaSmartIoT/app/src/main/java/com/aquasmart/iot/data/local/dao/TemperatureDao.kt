package com.aquasmart.iot.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.aquasmart.iot.data.local.entities.TemperatureEntity

@Dao
interface TemperatureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: TemperatureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadings(readings: List<TemperatureEntity>)

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestReading(deviceId: String): LiveData<TemperatureEntity?>

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReadingSync(deviceId: String): TemperatureEntity?

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentReadings(deviceId: String, limit: Int = 50): LiveData<List<TemperatureEntity>>

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId AND timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp ASC")
    suspend fun getReadingsByDateRange(deviceId: String, startDate: String, endDate: String): List<TemperatureEntity>

    @Query("SELECT AVG(temperature) FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%'")
    suspend fun getDailyAverage(deviceId: String, date: String): Double?

    @Query("SELECT MAX(temperature) FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%'")
    suspend fun getDailyMax(deviceId: String, date: String): Double?

    @Query("SELECT MIN(temperature) FROM temperature_readings WHERE device_id = :deviceId AND timestamp LIKE :date || '%'")
    suspend fun getDailyMin(deviceId: String, date: String): Double?

    @Query("DELETE FROM temperature_readings WHERE device_id = :deviceId AND timestamp < :cutoffDate")
    suspend fun deleteOldReadings(deviceId: String, cutoffDate: String)

    @Query("DELETE FROM temperature_readings")
    suspend fun clearAll()

    @Query("SELECT * FROM temperature_readings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 100")
    suspend fun getLast100Readings(deviceId: String): List<TemperatureEntity>
}
