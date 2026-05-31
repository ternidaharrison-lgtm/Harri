package com.aquasmart.iot.data.models

import com.google.gson.annotations.SerializedName

data class TemperatureReading(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("device_id") val deviceId: String = "",
    @SerializedName("temperature") val temperature: Float = 0f,
    @SerializedName("unit") val unit: String = "°C",
    @SerializedName("timestamp") val timestamp: String = "",
    @SerializedName("status") val status: TemperatureStatus = TemperatureStatus.NORMAL
)

enum class TemperatureStatus {
    TOO_COLD, NORMAL, TOO_HOT
}

data class TemperatureHistoryResponse(
    @SerializedName("readings") val readings: List<TemperatureReading>,
    @SerializedName("daily_average") val dailyAverage: Float,
    @SerializedName("max_temperature") val maxTemperature: Float,
    @SerializedName("min_temperature") val minTemperature: Float,
    @SerializedName("date") val date: String
)

data class CurrentTemperatureResponse(
    @SerializedName("temperature") val temperature: Float,
    @SerializedName("unit") val unit: String,
    @SerializedName("last_updated") val lastUpdated: String,
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("status") val status: String
)

fun Float.toTemperatureStatus(): TemperatureStatus = when {
    this < 24f -> TemperatureStatus.TOO_COLD
    this > 32f -> TemperatureStatus.TOO_HOT
    else -> TemperatureStatus.NORMAL
}
