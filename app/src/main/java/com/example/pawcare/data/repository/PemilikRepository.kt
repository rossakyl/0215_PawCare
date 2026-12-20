package com.example.pawcare.data.repository

import com.example.pawcare.data.local.TokenManager
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.pemilik.ProfilUpdateResponse
import com.example.pawcare.data.model.pemilik.UpdateProfilRequest
import com.example.pawcare.data.model.pemilik.UserModel
import com.example.pawcare.data.remote.api.PemilikApiService
import org.json.JSONObject

class PemilikRepository(
    private val pemilikApiService: PemilikApiService,
    private val tokenManager: TokenManager
) {
    suspend fun getProfil(): Resource<UserModel> {
        return try {
            val response = pemilikApiService.getProfil()
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat profil"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun updateProfil(nama: String, noHp: String): Resource<ProfilUpdateResponse> {
        return try {
            val response = pemilikApiService.updateProfil(UpdateProfilRequest(nama.trim(), noHp.trim()))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui profil"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun deleteProfil(): Resource<String> {
        return try {
            val response = pemilikApiService.deleteProfil()
            if (response.isSuccessful) {
                tokenManager.clearSession()
                Resource.Success(response.body()?.message ?: "Akun berhasil dihapus")
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus akun"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun getPemilik(query: String = ""): Resource<List<UserModel>> {
        return try {
            val response = pemilikApiService.getPemilik(query)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat daftar pemilik"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun getPemilikDetail(id: Int): Resource<UserModel> {
        return try {
            val response = pemilikApiService.getPemilikDetail(id)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat detail pemilik"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    private fun parseErrorMessage(errorJson: String?, defaultMsg: String): String {
        if (errorJson.isNullOrBlank()) return defaultMsg
        return try {
            val json = JSONObject(errorJson)
            json.optString("message").ifBlank {
                json.optString("error").ifBlank { defaultMsg }
            }
        } catch (_: Exception) {
            defaultMsg
        }
    }
}