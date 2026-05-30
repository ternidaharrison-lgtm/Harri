package com.aquasmart.iot.data.remote.api

import com.aquasmart.iot.data.remote.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ─── Authentication ───────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<ApiResponse<Unit>>

    @GET("auth/profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<ApiResponse<UserDto>>

    @PUT("auth/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<UserDto>>

    @PUT("auth/change-password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body request: ChangePasswordRequest
    ): Response<ApiResponse<Unit>>

    // ─── Devices ──────────────────────────────────────────────────────────────

    @GET("devices")
    suspend fun getDevices(@Header("Authorization") token: String): Response<ApiResponse<List<DeviceDto>>>

    @POST("devices/connect")
    suspend fun connectDevice(
        @Header("Authorization") token: String,
        @Body request: ConnectDeviceRequest
    ): Response<ApiResponse<DeviceDto>>

    @DELETE("devices/{deviceId}")
    suspend fun deleteDevice(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String
    ): Response<ApiResponse<Unit>>

    @GET("devices/{deviceId}/status")
    suspend fun getDeviceStatus(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String
    ): Response<ApiResponse<DeviceStatusDto>>

    // ─── Temperature ──────────────────────────────────────────────────────────

    @GET("devices/{deviceId}/temperature/current")
    suspend fun getCurrentTemperature(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String
    ): Response<ApiResponse<TemperatureDto>>

    @GET("devices/{deviceId}/temperature/history")
    suspend fun getTemperatureHistory(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String,
        @Query("days") days: Int = 7
    ): Response<ApiResponse<List<TemperatureHistoryDto>>>

    @GET("devices/{deviceId}/temperature/readings")
    suspend fun getTemperatureReadings(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<List<TemperatureDto>>>
}
