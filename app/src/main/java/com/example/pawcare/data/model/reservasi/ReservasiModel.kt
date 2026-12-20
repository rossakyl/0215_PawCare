package com.example.pawcare.data.model.reservasi

data class ReservasiModel(
    val id: Int,
    val user_id: Int,
    val hewan_id: Int,
    val layanan_id: Int,
    val tanggal: String,
    val jam: String,
    val keluhan: String,
    val status: String,
    val nama_hewan: String? = null,
    val jenis_hewan: String? = null,
    val nama_layanan: String? = null,
    val estimasi_tarif: Double? = null,
    val nama_pemilik: String? = null
)