package com.example.pawcare.data.model

data class ApiResponse(
    val message: String,
    val error: String? = null
)

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}