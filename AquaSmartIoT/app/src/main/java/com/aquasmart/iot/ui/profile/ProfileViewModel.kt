package com.aquasmart.iot.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.models.ApiResponse
import com.aquasmart.iot.data.models.User
import com.aquasmart.iot.data.repository.AuthRepository
import com.aquasmart.iot.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val deviceCount: Int = 0,
    val isLoading: Boolean = false,
    val updateSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _passwordChangeState = MutableStateFlow<NetworkResult<ApiResponse<Unit>>?>(null)
    val passwordChangeState: StateFlow<NetworkResult<ApiResponse<Unit>>?> = _passwordChangeState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            combine(
                sessionManager.userName,
                sessionManager.userEmail
            ) { name, email ->
                Pair(name, email)
            }.collect { (name, email) ->
                _uiState.update {
                    it.copy(fullName = name ?: "", email = email ?: "")
                }
            }
        }
        viewModelScope.launch {
            when (val result = authRepository.getProfile()) {
                is NetworkResult.Success -> {
                    result.data.data?.let { user ->
                        _uiState.update {
                            it.copy(
                                fullName = user.fullName,
                                email = user.email,
                                deviceCount = user.deviceCount
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }

    fun updateProfile(fullName: String, email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = authRepository.updateProfile(fullName, email)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            updateSuccess = true,
                            fullName = result.data.data?.fullName ?: fullName,
                            email = result.data.data?.email ?: email,
                            error = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                else -> {}
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _passwordChangeState.value = NetworkResult.Loading
            _passwordChangeState.value = authRepository.changePassword(currentPassword, newPassword)
        }
    }

    fun resetUpdateSuccess() {
        _uiState.update { it.copy(updateSuccess = false) }
    }
}
