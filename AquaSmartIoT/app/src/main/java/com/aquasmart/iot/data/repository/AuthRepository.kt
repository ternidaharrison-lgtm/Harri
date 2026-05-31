package com.aquasmart.iot.data.repository

import com.aquasmart.iot.data.api.ApiService
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.api.safeApiCall
import com.aquasmart.iot.data.db.dao.UserDao
import com.aquasmart.iot.data.db.entities.UserEntity
import com.aquasmart.iot.data.models.*
import com.aquasmart.iot.utils.SessionManager
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {
    suspend fun register(fullName: String, email: String, password: String): NetworkResult<AuthResponse> {
        val result = safeApiCall {
            apiService.register(RegisterRequest(fullName, email, password))
        }
        if (result is NetworkResult.Success) {
            val auth = result.data
            sessionManager.saveSession(auth.token, auth.user.id, auth.user.fullName, auth.user.email)
            userDao.insertUser(
                UserEntity(
                    id = auth.user.id,
                    fullName = auth.user.fullName,
                    email = auth.user.email,
                    deviceCount = auth.user.deviceCount,
                    createdAt = auth.user.createdAt
                )
            )
        }
        return result
    }

    suspend fun login(email: String, password: String, rememberMe: Boolean): NetworkResult<AuthResponse> {
        val result = safeApiCall {
            apiService.login(LoginRequest(email, password))
        }
        if (result is NetworkResult.Success) {
            val auth = result.data
            sessionManager.saveSession(auth.token, auth.user.id, auth.user.fullName, auth.user.email, rememberMe)
            userDao.insertUser(
                UserEntity(
                    id = auth.user.id,
                    fullName = auth.user.fullName,
                    email = auth.user.email,
                    deviceCount = auth.user.deviceCount,
                    createdAt = auth.user.createdAt
                )
            )
        }
        return result
    }

    suspend fun getProfile(): NetworkResult<ApiResponse<User>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        return safeApiCall {
            apiService.getProfile(sessionManager.getBearerToken(token))
        }
    }

    suspend fun updateProfile(fullName: String, email: String): NetworkResult<ApiResponse<User>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        val result = safeApiCall {
            apiService.updateProfile(
                sessionManager.getBearerToken(token),
                UpdateProfileRequest(fullName, email)
            )
        }
        if (result is NetworkResult.Success) {
            result.data.data?.let { user ->
                val userId = sessionManager.userId.first() ?: 0
                userDao.updateUser(
                    UserEntity(
                        id = userId,
                        fullName = user.fullName,
                        email = user.email,
                        deviceCount = user.deviceCount
                    )
                )
                sessionManager.saveSession(token, userId, user.fullName, user.email)
            }
        }
        return result
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): NetworkResult<ApiResponse<Unit>> {
        val token = sessionManager.token.first() ?: return NetworkResult.Error("Not authenticated")
        return safeApiCall {
            apiService.changePassword(
                sessionManager.getBearerToken(token),
                ChangePasswordRequest(currentPassword, newPassword)
            )
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
        userDao.clearAll()
    }

    fun isLoggedIn() = sessionManager.token
}
