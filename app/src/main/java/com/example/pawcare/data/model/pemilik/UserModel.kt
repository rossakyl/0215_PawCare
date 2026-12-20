package com.example.pawcare.data.model.pemilik

import com.example.pawcare.data.model.hewan.HewanModel

data class UserModel(
    val id: Int,
    val nama: String,
    val email: String,
    val no_hp: String? = null,
    val role: String,
    val created_at: String? = null,
    val hewan: List<HewanModel>? = null
)

data class ProfilUpdateResponse(
    val message: String,
    val user: UserModel? = null
)