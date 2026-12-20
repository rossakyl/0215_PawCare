package com.example.pawcare.data.remote.api

import com.example.pawcare.data.model.ApiResponse
import com.example.pawcare.data.model.hewan.HewanModel
import com.example.pawcare.data.model.hewan.HewanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface HewanApiService {
    @GET("hewan")
    suspend fun getHewan(@Query("q") query: String = ""): Response<List<HewanModel>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanModel>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanModel>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiResponse>
}