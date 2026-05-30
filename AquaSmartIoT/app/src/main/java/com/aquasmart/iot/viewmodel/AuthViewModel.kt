package com.aquasmart.iot.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquasmart.iot.data.local.entities.UserEntity
import com.aquasmart.iot.data.remote.models.UserDto
import com.aquasmart.iot.data.repository.AuthRepository
import com.aquasmart.iot.utils.Resource
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<String>>()
    val loginState: LiveData<Resource<String>> = _loginState

    private val _registerState = MutableLiveData<Resource<String>>()
    val registerState: LiveData<Resource<String>> = _registerState

    private val _logoutState = MutableLiveData<Resource<Unit>>()
    val logoutState: LiveData<Resource<Unit>> = _logoutState

    private val _updateProfileState = MutableLiveData<Resource<UserDto>>()
    val updateProfileState: LiveData<Resource<UserDto>> = _updateProfileState

    private val _changePasswordState = MutableLiveData<Resource<Unit>>()
    val changePasswordState: LiveData<Resource<Unit>> = _changePasswordState

    val currentUser: LiveData<UserEntity?> = repository.getLocalUser()

    fun login(email: String, password: String, rememberMe: Boolean = false) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            _loginState.value = when (result) {
                is Resource.Success -> Resource.Success(result.data.message)
                is Resource.Error -> Resource.Error(result.message)
                else -> Resource.Error("Unknown error")
            }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.register(fullName, email, password)
            _registerState.value = when (result) {
                is Resource.Success -> Resource.Success(result.data.message)
                is Resource.Error -> Resource.Error(result.message)
                else -> Resource.Error("Unknown error")
            }
        }
    }

    fun logout() {
        _logoutState.value = Resource.Loading
        viewModelScope.launch {
            _logoutState.value = repository.logout()
        }
    }

    fun updateProfile(fullName: String, email: String) {
        _updateProfileState.value = Resource.Loading
        viewModelScope.launch {
            _updateProfileState.value = repository.updateProfile(fullName, email)
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        _changePasswordState.value = Resource.Loading
        viewModelScope.launch {
            _changePasswordState.value = repository.changePassword(currentPassword, newPassword)
        }
    }
}
