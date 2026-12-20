package com.example.pawcare.data.model.rekam_medis

data class RekamMedisModel(
    val id: Int,
    val reservasi_id: Int,
    val diagnosa: String,
    val tindakan: String,
    val resep: String? = null,
    val catatan: String? = null,
    val created_at: String? = null,
    val tanggal: String? = null,
    val jam: String? = null,
    val nama_hewan: String? = null,
    val jenis_hewan: String? = null,
    val nama_layanan: String? = null,
    val nama_pemilik: String? = null
)