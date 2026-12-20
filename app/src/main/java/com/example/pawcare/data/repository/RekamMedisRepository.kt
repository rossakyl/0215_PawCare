package com.example.pawcare.data.repository

import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.rekam_medis.RekamMedisModel
import com.example.pawcare.data.model.rekam_medis.RekamMedisRequest
import com.example.pawcare.data.model.rekam_medis.UpdateRekamMedisRequest
import com.example.pawcare.data.remote.api.RekamMedisApiService
import org.json.JSONObject

class RekamMedisRepository(
    private val rekamMedisApiService: RekamMedisApiService
) {
    suspend fun getRekamMedis(query: String = ""): Resource<List<RekamMedisModel>> {
        return try {
            val response = rekamMedisApiService.getRekamMedis(query)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat rekam medis"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun createRekamMedis(request: RekamMedisRequest): Resource<RekamMedisModel> {
        return try {
            val response = rekamMedisApiService.createRekamMedis(request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menyimpan rekam medis"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun updateRekamMedis(id: Int, request: UpdateRekamMedisRequest): Resource<RekamMedisModel> {
        return try {
            val response = rekamMedisApiService.updateRekamMedis(id, request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui rekam medis"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun deleteRekamMedis(id: Int): Resource<String> {
        return try {
            val response = rekamMedisApiService.deleteRekamMedis(id)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.message ?: "Rekam medis berhasil dihapus")
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus rekam medis"))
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