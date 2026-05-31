package com.aquasmart.iot.data.models

import com.google.gson.annotations.SerializedName

data class Device(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("device_name") val deviceName: String = "",
    @SerializedName("device_id") val deviceId: String = "",
    @SerializedName("ip_address") val ipAddress: String = "",
    @SerializedName("api_key") val apiKey: String = "",
    @SerializedName("is_online") val isOnline: Boolean = false,
    @SerializedName("last_seen") val lastSeen: String = "",
    @SerializedName("user_id") val userId: Int = 0
)

data class ConnectDeviceRequest(
    @SerializedName("device_name") val deviceName: String,
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("ip_address") val ipAddress: String,
    @SerializedName("api_key") val apiKey: String
)

data class DeviceStatusResponse(
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("is_online") val isOnline: Boolean,
    @SerializedName("last_seen") val lastSeen: String
)
