package com.example.pawcare.data.remote.api

import com.example.pawcare.data.model.ApiResponse
import com.example.pawcare.data.model.layanan.LayananModel
import com.example.pawcare.data.model.layanan.LayananRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LayananApiService {
    @GET("layanan")
    suspend fun getLayanan(@Query("q") query: String = ""): Response<List<LayananModel>>

    @POST("layanan")
    suspend fun createLayanan(@Body request: LayananRequest): Response<LayananModel>

    @PUT("layanan/{id}")
    suspend fun updateLayanan(
        @Path("id") id: Int,
        @Body request: LayananRequest
    ): Response<LayananModel>

    @DELETE("layanan/{id}")
    suspend fun deleteLayanan(@Path("id") id: Int): Response<ApiResponse>
}