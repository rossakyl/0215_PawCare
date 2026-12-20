package com.example.pawcare.data.model.auth

import com.example.pawcare.data.model.pemilik.UserModel

data class AuthResponse(
    val access_token: String,
    val refresh_token: String,
    val role: String,
    val user: UserModel? = null
)