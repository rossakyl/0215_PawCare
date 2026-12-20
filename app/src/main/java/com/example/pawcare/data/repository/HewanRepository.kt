package com.example.pawcare.data.repository

import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.hewan.HewanModel
import com.example.pawcare.data.model.hewan.HewanRequest
import com.example.pawcare.data.remote.api.HewanApiService
import org.json.JSONObject

class HewanRepository(
    private val hewanApiService: HewanApiService
) {
    suspend fun getHewan(query: String = ""): Resource<List<HewanModel>> {
        return try {
            val response = hewanApiService.getHewan(query)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat data hewan"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun createHewan(request: HewanRequest): Resource<HewanModel> {
        return try {
            val response = hewanApiService.createHewan(request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menambah data hewan"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<HewanModel> {
        return try {
            val response = hewanApiService.updateHewan(id, request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal mengubah data hewan"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun deleteHewan(id: Int): Resource<String> {
        return try {
            val response = hewanApiService.deleteHewan(id)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.message ?: "Data hewan berhasil dihapus")
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus data hewan"))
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