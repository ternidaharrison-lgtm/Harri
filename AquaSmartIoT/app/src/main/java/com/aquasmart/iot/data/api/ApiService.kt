package com.aquasmart.iot.data.api

import com.aquasmart.iot.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth Endpoints
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("auth/profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<ApiResponse<User>>

    @PUT("auth/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<User>>

    @PUT("auth/change-password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body request: ChangePasswordRequest
    ): Response<ApiResponse<Unit>>

    // Device Endpoints
    @GET("devices")
    suspend fun getDevices(@Header("Authorization") token: String): Response<ApiResponse<List<Device>>>

    @POST("devices/connect")
    suspend fun connectDevice(
        @Header("Authorization") token: String,
        @Body request: ConnectDeviceRequest
    ): Response<ApiResponse<Device>>

    @GET("devices/{deviceId}/status")
    suspend fun getDeviceStatus(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String
    ): Response<ApiResponse<DeviceStatusResponse>>

    @DELETE("devices/{deviceId}")
    suspend fun deleteDevice(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String
    ): Response<ApiResponse<Unit>>

    // Temperature Endpoints
    @GET("temperature/{deviceId}/current")
    suspend fun getCurrentTemperature(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String
    ): Response<ApiResponse<CurrentTemperatureResponse>>

    @GET("temperature/{deviceId}/history")
    suspend fun getTemperatureHistory(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String,
        @Query("date") date: String? = null,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<TemperatureHistoryResponse>>

    @GET("temperature/{deviceId}/stats")
    suspend fun getTemperatureStats(
        @Header("Authorization") token: String,
        @Path("deviceId") deviceId: String,
        @Query("date") date: String
    ): Response<ApiResponse<TemperatureHistoryResponse>>
}
