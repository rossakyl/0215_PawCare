package com.example.pawcare.data.model.rekam_medis

data class RekamMedisRequest(
    val reservasi_id: Int,
    val diagnosa: String,
    val tindakan: String,
    val resep: String?,
    val catatan: String?
)

data class UpdateRekamMedisRequest(
    val diagnosa: String,
    val tindakan: String,
    val resep: String?,
    val catatan: String?
)