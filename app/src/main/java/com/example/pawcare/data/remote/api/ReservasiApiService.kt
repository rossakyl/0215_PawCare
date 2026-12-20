package com.example.pawcare.data.remote.api

import com.example.pawcare.data.model.ApiResponse
import com.example.pawcare.data.model.reservasi.ReservasiModel
import com.example.pawcare.data.model.reservasi.ReservasiRequest
import com.example.pawcare.data.model.reservasi.UpdateReservasiRequest
import com.example.pawcare.data.model.reservasi.UpdateStatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ReservasiApiService {
    @GET("reservasi")
    suspend fun getReservasi(@Query("q") query: String = ""): Response<List<ReservasiModel>>

    @POST("reservasi")
    suspend fun createReservasi(@Body request: ReservasiRequest): Response<ReservasiModel>

    @PUT("reservasi/{id}")
    suspend fun updateReservasi(
        @Path("id") id: Int,
        @Body request: UpdateReservasiRequest
    ): Response<ReservasiModel>

    @PATCH("reservasi/{id}/status")
    suspend fun updateStatusReservasi(
        @Path("id") id: Int,
        @Body request: UpdateStatusRequest
    ): Response<ReservasiModel>

    @DELETE("reservasi/{id}")
    suspend fun deleteReservasi(@Path("id") id: Int): Response<ApiResponse>
}