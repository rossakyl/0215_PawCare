package com.example.pawcare.data.repository

import com.example.pawcare.data.local.TokenManager
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.auth.AuthResponse
import com.example.pawcare.data.model.auth.LoginRequest
import com.example.pawcare.data.model.auth.RegisterRequest
import com.example.pawcare.data.remote.api.AuthApiService
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

class AuthRepository(
    private val authApiService: AuthApiService,
    private val tokenManager: TokenManager
) {
    val roleFlow: Flow<String?> = tokenManager.roleFlow
    val accessTokenFlow: Flow<String?> = tokenManager.accessTokenFlow
    val userNameFlow: Flow<String?> = tokenManager.userNameFlow

    suspend fun login(email: String, password: String): Resource<AuthResponse> {
        return try {
            val response = authApiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(
                    accessToken = body.access_token,
                    refreshToken = body.refresh_token,
                    role = body.role,
                    nama = body.user?.nama,
                    email = body.user?.email ?: email.trim()
                )
                Resource.Success(body)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Login gagal"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}")
        }
    }

    suspend fun register(
        nama: String,
        email: String,
        noHp: String?,
        password: String,
        konfirmasiPassword: String
    ): Resource<String> {
        return try {
            val request = RegisterRequest(
                nama = nama.trim(),
                email = email.trim(),
                no_hp = noHp?.trim()?.ifBlank { null },
                password = password,
                konfirmasi_password = konfirmasiPassword
            )
            val response = authApiService.register(request)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}")
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    private fun parseErrorMessage(errorJson: String?, defaultMsg: String): String {
        if (errorJson.isNullOrBlank()) return defaultMsg
        return try {
            val json = JSONObject(errorJson)
            json.optString("message").ifBlank {
                json.optString("error").ifBlank { defaultMsg }
            }
        } catch (_: Exception) {
            defaultMsg
        }
    }
}