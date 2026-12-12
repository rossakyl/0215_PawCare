package com.example.pawcare.util

import android.util.Patterns

object Validators {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    fun isValidNama(nama: String): Boolean {
        return nama.trim().length >= 3
    }

    fun isValidNoHp(noHp: String): Boolean {
        val cleaned = noHp.trim()
        return cleaned.length in 10..13 && cleaned.all { it.isDigit() }
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    fun validateRegister(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        konfirmasiPassword: String
    ): String? {
        if (!isValidNama(nama)) return "Nama minimal 3 karakter"
        if (!isValidEmail(email)) return "Format email tidak valid"
        if (noHp.isNotBlank() && !isValidNoHp(noHp)) return "Nomor HP harus 10–13 digit angka"
        if (!isValidPassword(password)) return "Password minimal 6 karakter"
        if (password != konfirmasiPassword) return "Konfirmasi password tidak cocok"
        return null
    }
}