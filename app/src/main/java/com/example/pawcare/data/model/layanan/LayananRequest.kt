package com.example.pawcare.data.model.layanan

data class LayananRequest(
    val nama: String,
    val kategori: String,
    val deskripsi: String?,
    val estimasi_tarif: Double
)