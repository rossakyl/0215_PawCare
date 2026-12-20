package com.example.pawcare.data.model

enum class StatusReservasi(val label: String) {
    MENUNGGU("Menunggu"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan");

    companion object {
        fun fromString(status: String?): StatusReservasi {
            return entries.find { it.label.equals(status, ignoreCase = true) } ?: MENUNGGU
        }
    }
}