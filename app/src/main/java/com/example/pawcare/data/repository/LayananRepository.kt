package com.example.pawcare.data.repository

import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.layanan.LayananModel
import com.example.pawcare.data.model.layanan.LayananRequest
import com.example.pawcare.data.remote.api.LayananApiService
import org.json.JSONObject

class LayananRepository(
    private val layananApiService: LayananApiService
) {
    suspend fun getLayanan(query: String = ""): Resource<List<LayananModel>> {
        return try {
            val response = layananApiService.getLayanan(query)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat daftar layanan"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun createLayanan(request: LayananRequest): Resource<LayananModel> {
        return try {
            val response = layananApiService.createLayanan(request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menambah layanan"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun updateLayanan(id: Int, request: LayananRequest): Resource<LayananModel> {
        return try {
            val response = layananApiService.updateLayanan(id, request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui layanan"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun deleteLayanan(id: Int): Resource<String> {
        return try {
            val response = layananApiService.deleteLayanan(id)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.message ?: "Layanan berhasil dihapus")
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus layanan"))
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