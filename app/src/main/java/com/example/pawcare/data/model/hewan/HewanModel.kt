package com.example.pawcare.data.model.hewan

data class HewanModel(
    val id: Int,
    val user_id: Int,
    val nama: String,
    val jenis: String,
    val umur: Int? = null,
    val berat: Double? = null,
    val foto: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)