package com.aquasmart.iot.data.api

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>()
    object Loading : NetworkResult<Nothing>()
}

suspend fun <T> safeApiCall(apiCall: suspend () -> retrofit2.Response<T>): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                NetworkResult.Success(body)
            } else {
                NetworkResult.Error("Empty response body", response.code())
            }
        } else {
            NetworkResult.Error(
                response.errorBody()?.string() ?: "Unknown error occurred",
                response.code()
            )
        }
    } catch (e: Exception) {
        NetworkResult.Error(e.localizedMessage ?: "Network error occurred")
    }
}
