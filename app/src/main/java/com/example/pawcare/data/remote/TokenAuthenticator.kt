package com.example.pawcare.data.remote

import com.example.pawcare.data.local.TokenManager
import com.example.pawcare.data.model.auth.RefreshRequest
import com.example.pawcare.data.remote.api.AuthApiService
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val authApiService: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/login") || path.endsWith("/refresh")) {
            return null
        }

        val refreshToken = runBlocking { tokenManager.getRefreshToken() }
        if (refreshToken.isNullOrBlank()) {
            runBlocking { tokenManager.clearSession() }
            return null
        }

        synchronized(this) {
            val latestAccessToken = runBlocking { tokenManager.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            if (!latestAccessToken.isNullOrBlank() && latestAccessToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestAccessToken")
                    .build()
            }

            val refreshResponse = runBlocking {
                try {
                    authApiService.refresh(RefreshRequest(refreshToken))
                } catch (e: Exception) {
                    null
                }
            }

            return if (refreshResponse != null && refreshResponse.isSuccessful && refreshResponse.body() != null) {
                val body = refreshResponse.body()!!
                runBlocking {
                    tokenManager.updateTokens(body.access_token, body.refresh_token)
                }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${body.access_token}")
                    .build()
            } else {
                runBlocking { tokenManager.clearSession() }
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}