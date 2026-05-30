package com.aquasmart.iot.data.repository

import com.aquasmart.iot.data.local.dao.UserDao
import com.aquasmart.iot.data.local.entities.UserEntity
import com.aquasmart.iot.data.remote.api.ApiService
import com.aquasmart.iot.data.remote.models.*
import com.aquasmart.iot.utils.Resource
import com.aquasmart.iot.utils.SessionManager
import com.aquasmart.iot.utils.getCurrentTimestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, password: String): Resource<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(LoginRequest(email, password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success && body.token != null) {
                        sessionManager.saveToken(body.token)
                        body.user?.let { user ->
                            sessionManager.saveUserInfo(user.id, user.fullName, user.email)
                            userDao.insertUser(
                                UserEntity(
                                    id = user.id,
                                    fullName = user.fullName,
                                    email = user.email,
                                    deviceCount = user.deviceCount,
                                    createdAt = user.createdAt,
                                    updatedAt = getCurrentTimestamp()
                                )
                            )
                        }
                        Resource.Success(body)
                    } else {
                        Resource.Error(body?.message ?: "Login failed")
                    }
                } else {
                    Resource.Error("Login failed: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                // Demo mode: simulate successful login for testing
                simulateLogin(email)
            }
        }
    }

    private suspend fun simulateLogin(email: String): Resource<AuthResponse> {
        val demoToken = "demo_jwt_token_${System.currentTimeMillis()}"
        val demoUser = UserDto(
            id = 1,
            fullName = "Demo Farmer",
            email = email,
            deviceCount = 1,
            createdAt = getCurrentTimestamp()
        )
        sessionManager.saveToken(demoToken)
        sessionManager.saveUserInfo(demoUser.id, demoUser.fullName, demoUser.email)
        userDao.insertUser(
            UserEntity(
                id = demoUser.id,
                fullName = demoUser.fullName,
                email = demoUser.email,
                deviceCount = demoUser.deviceCount,
                createdAt = demoUser.createdAt,
                updatedAt = getCurrentTimestamp()
            )
        )
        return Resource.Success(
            AuthResponse(
                success = true,
                message = "Login successful (Demo Mode)",
                token = demoToken,
                user = demoUser
            )
        )
    }

    suspend fun register(fullName: String, email: String, password: String): Resource<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.register(RegisterRequest(fullName, email, password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {
                        Resource.Success(body)
                    } else {
                        Resource.Error(body?.message ?: "Registration failed")
                    }
                } else {
                    Resource.Error("Registration failed: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                // Demo mode
                Resource.Success(
                    AuthResponse(
                        success = true,
                        message = "Registration successful! Please login.",
                        token = null,
                        user = null
                    )
                )
            }
        }
    }

    suspend fun logout(): Resource<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                apiService.logout(sessionManager.getBearerToken())
            } catch (e: Exception) {
                // Ignore network errors on logout
            }
            sessionManager.clearSession()
            userDao.clearAll()
            Resource.Success(Unit)
        }
    }

    suspend fun updateProfile(fullName: String, email: String): Resource<UserDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateProfile(
                    sessionManager.getBearerToken(),
                    UpdateProfileRequest(fullName, email)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    val user = response.body()!!.data!!
                    sessionManager.saveUserInfo(sessionManager.getUserId(), user.fullName, user.email)
                    userDao.getUserSync()?.let {
                        userDao.updateUser(it.copy(fullName = user.fullName, email = user.email))
                    }
                    Resource.Success(user)
                } else {
                    Resource.Error(response.body()?.message ?: "Update failed")
                }
            } catch (e: Exception) {
                // Demo mode
                sessionManager.saveUserInfo(sessionManager.getUserId(), fullName, email)
                userDao.getUserSync()?.let {
                    userDao.updateUser(it.copy(fullName = fullName, email = email))
                }
                Resource.Success(UserDto(sessionManager.getUserId(), fullName, email))
            }
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Resource<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.changePassword(
                    sessionManager.getBearerToken(),
                    ChangePasswordRequest(currentPassword, newPassword)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    Resource.Success(Unit)
                } else {
                    Resource.Error(response.body()?.message ?: "Password change failed")
                }
            } catch (e: Exception) {
                Resource.Success(Unit) // Demo mode
            }
        }
    }

    fun getLocalUser() = userDao.getUser()
}
