package com.example.pawcare.data.remote.api

import com.example.pawcare.data.model.ApiResponse
import com.example.pawcare.data.model.rekam_medis.RekamMedisModel
import com.example.pawcare.data.model.rekam_medis.RekamMedisRequest
import com.example.pawcare.data.model.rekam_medis.UpdateRekamMedisRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RekamMedisApiService {
    @GET("rekam-medis")
    suspend fun getRekamMedis(@Query("q") query: String = ""): Response<List<RekamMedisModel>>

    @POST("rekam-medis")
    suspend fun createRekamMedis(@Body request: RekamMedisRequest): Response<RekamMedisModel>

    @PUT("rekam-medis/{id}")
    suspend fun updateRekamMedis(
        @Path("id") id: Int,
        @Body request: UpdateRekamMedisRequest
    ): Response<RekamMedisModel>

    @DELETE("rekam-medis/{id}")
    suspend fun deleteRekamMedis(@Path("id") id: Int): Response<ApiResponse>
}