package com.aquasmart.iot.data.db.dao

import androidx.room.*
import com.aquasmart.iot.data.db.entities.DeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Update
    suspend fun updateDevice(device: DeviceEntity)

    @Delete
    suspend fun deleteDevice(device: DeviceEntity)

    @Query("SELECT * FROM devices WHERE user_id = :userId")
    fun getDevicesByUser(userId: Int): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE device_id = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: String): DeviceEntity?

    @Query("UPDATE devices SET is_online = :isOnline, last_seen = :lastSeen WHERE device_id = :deviceId")
    suspend fun updateDeviceStatus(deviceId: String, isOnline: Boolean, lastSeen: String)

    @Query("DELETE FROM devices WHERE user_id = :userId")
    suspend fun clearUserDevices(userId: Int)
}
