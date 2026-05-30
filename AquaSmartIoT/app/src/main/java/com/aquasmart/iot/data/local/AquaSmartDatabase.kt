package com.aquasmart.iot.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aquasmart.iot.data.local.dao.*
import com.aquasmart.iot.data.local.entities.*

@Database(
    entities = [
        UserEntity::class,
        DeviceEntity::class,
        TemperatureEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AquaSmartDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun deviceDao(): DeviceDao
    abstract fun temperatureDao(): TemperatureDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        const val DATABASE_NAME = "aquasmart_db"

        @Volatile
        private var INSTANCE: AquaSmartDatabase? = null

        fun getInstance(context: Context): AquaSmartDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AquaSmartDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
