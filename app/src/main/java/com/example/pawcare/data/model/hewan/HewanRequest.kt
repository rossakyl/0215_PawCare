package com.example.pawcare.data.model.hewan

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val umur: Int?,
    val berat: Double?,
    val foto: String?
)