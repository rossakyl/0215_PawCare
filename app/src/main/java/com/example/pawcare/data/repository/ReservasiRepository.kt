package com.example.pawcare.data.repository

import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.reservasi.ReservasiModel
import com.example.pawcare.data.model.reservasi.ReservasiRequest
import com.example.pawcare.data.model.reservasi.UpdateReservasiRequest
import com.example.pawcare.data.model.reservasi.UpdateStatusRequest
import com.example.pawcare.data.remote.api.ReservasiApiService
import org.json.JSONObject

class ReservasiRepository(
    private val reservasiApiService: ReservasiApiService
) {
    suspend fun getReservasi(query: String = ""): Resource<List<ReservasiModel>> {
        return try {
            val response = reservasiApiService.getReservasi(query)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal memuat reservasi"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun createReservasi(request: ReservasiRequest): Resource<ReservasiModel> {
        return try {
            val response = reservasiApiService.createReservasi(request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal membuat reservasi"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun updateReservasi(id: Int, request: UpdateReservasiRequest): Resource<ReservasiModel> {
        return try {
            val response = reservasiApiService.updateReservasi(id, request)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal mengubah reservasi"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun updateStatusReservasi(id: Int, status: String): Resource<ReservasiModel> {
        return try {
            val response = reservasiApiService.updateStatusReservasi(id, UpdateStatusRequest(status))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal mengubah status reservasi"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Error"}")
        }
    }

    suspend fun deleteReservasi(id: Int): Resource<String> {
        return try {
            val response = reservasiApiService.deleteReservasi(id)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.message ?: "Reservasi berhasil dibatalkan/dihapus")
            } else {
                Resource.Error(parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus reservasi"))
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