package com.aquasmart.iot.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.aquasmart.iot.data.db.dao.DeviceDao
import com.aquasmart.iot.data.db.dao.TemperatureDao
import com.aquasmart.iot.data.db.dao.UserDao
import com.aquasmart.iot.data.db.entities.DeviceEntity
import com.aquasmart.iot.data.db.entities.TemperatureEntity
import com.aquasmart.iot.data.db.entities.UserEntity

@Database(
    entities = [UserEntity::class, DeviceEntity::class, TemperatureEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun deviceDao(): DeviceDao
    abstract fun temperatureDao(): TemperatureDao
}
