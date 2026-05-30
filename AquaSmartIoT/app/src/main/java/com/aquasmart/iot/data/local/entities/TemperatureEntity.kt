package com.aquasmart.iot.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "temperature_readings")
data class TemperatureEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id") val id: Int = 0,
    @ColumnInfo(name = "device_id") val deviceId: String,
    @ColumnInfo(name = "temperature") val temperature: Double,
    @ColumnInfo(name = "unit") val unit: String = "°C",
    @ColumnInfo(name = "timestamp") val timestamp: String,
    @ColumnInfo(name = "status") val status: String = "normal" // "normal", "low", "high"
)
