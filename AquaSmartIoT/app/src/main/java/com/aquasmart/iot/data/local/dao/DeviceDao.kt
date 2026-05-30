package com.aquasmart.iot.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.aquasmart.iot.data.local.entities.DeviceEntity

@Dao
interface DeviceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Update
    suspend fun updateDevice(device: DeviceEntity)

    @Delete
    suspend fun deleteDevice(device: DeviceEntity)

    @Query("SELECT * FROM devices")
    fun getAllDevices(): LiveData<List<DeviceEntity>>

    @Query("SELECT * FROM devices")
    suspend fun getAllDevicesSync(): List<DeviceEntity>

    @Query("SELECT * FROM devices WHERE device_id = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: String): DeviceEntity?

    @Query("SELECT * FROM devices WHERE is_online = 1")
    fun getOnlineDevices(): LiveData<List<DeviceEntity>>

    @Query("UPDATE devices SET is_online = :isOnline, last_seen = :lastSeen WHERE device_id = :deviceId")
    suspend fun updateDeviceStatus(deviceId: String, isOnline: Boolean, lastSeen: String)

    @Query("DELETE FROM devices")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM devices")
    suspend fun getDeviceCount(): Int
}
