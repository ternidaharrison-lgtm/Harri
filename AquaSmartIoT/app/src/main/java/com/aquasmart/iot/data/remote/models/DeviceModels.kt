package com.aquasmart.iot.data.remote.models

import com.google.gson.annotations.SerializedName

// ─── Request Models ───────────────────────────────────────────────────────────

data class ConnectDeviceRequest(
    @SerializedName("device_name") val deviceName: String,
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("ip_address") val ipAddress: String,
    @SerializedName("api_key") val apiKey: String
)

// ─── Response Models ──────────────────────────────────────────────────────────

data class DeviceDto(
    @SerializedName("id") val id: Int,
    @SerializedName("device_name") val deviceName: String,
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("ip_address") val ipAddress: String,
    @SerializedName("is_online") val isOnline: Boolean,
    @SerializedName("last_seen") val lastSeen: String?,
    @SerializedName("created_at") val createdAt: String
)

data class TemperatureDto(
    @SerializedName("id") val id: Int,
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("unit") val unit: String = "°C",
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("status") val status: String // "normal", "low", "high"
)

data class TemperatureHistoryDto(
    @SerializedName("date") val date: String,
    @SerializedName("avg_temperature") val avgTemperature: Double,
    @SerializedName("max_temperature") val maxTemperature: Double,
    @SerializedName("min_temperature") val minTemperature: Double,
    @SerializedName("readings") val readings: List<TemperatureDto>
)

data class DeviceStatusDto(
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("is_online") val isOnline: Boolean,
    @SerializedName("current_temperature") val currentTemperature: Double?,
    @SerializedName("last_updated") val lastUpdated: String?
)
