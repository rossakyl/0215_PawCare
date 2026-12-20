package com.example.pawcare.data.model.auth

data class RegisterRequest(
    val nama: String,
    val email: String,
    val no_hp: String?,
    val password: String,
    val konfirmasi_password: String
)