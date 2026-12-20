package com.example.pawcare.data.model.layanan

data class LayananModel(
    val id: Int,
    val nama: String,
    val kategori: String,
    val deskripsi: String? = null,
    val estimasi_tarif: Double,
    val created_at: String? = null,
    val updated_at: String? = null
)