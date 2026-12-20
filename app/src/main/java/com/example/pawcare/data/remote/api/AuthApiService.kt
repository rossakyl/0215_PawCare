package com.example.pawcare.data.remote.api

import com.example.pawcare.data.model.ApiResponse
import com.example.pawcare.data.model.auth.AuthResponse
import com.example.pawcare.data.model.auth.LoginRequest
import com.example.pawcare.data.model.auth.RefreshRequest
import com.example.pawcare.data.model.auth.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>
}