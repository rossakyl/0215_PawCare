package com.example.pawcare.data.model.reservasi

data class ReservasiRequest(
    val hewan_id: Int,
    val layanan_id: Int,
    val tanggal: String,
    val jam: String,
    val keluhan: String
)

data class UpdateReservasiRequest(
    val tanggal: String,
    val jam: String,
    val keluhan: String
)