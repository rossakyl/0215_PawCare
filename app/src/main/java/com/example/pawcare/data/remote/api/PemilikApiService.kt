package com.example.pawcare.data.remote.api

import com.example.pawcare.data.model.ApiResponse
import com.example.pawcare.data.model.pemilik.ProfilUpdateResponse
import com.example.pawcare.data.model.pemilik.UpdateProfilRequest
import com.example.pawcare.data.model.pemilik.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PemilikApiService {
    @GET("profil")
    suspend fun getProfil(): Response<UserModel>

    @PUT("profil")
    suspend fun updateProfil(@Body request: UpdateProfilRequest): Response<ProfilUpdateResponse>

    @DELETE("profil")
    suspend fun deleteProfil(): Response<ApiResponse>

    @GET("pemilik")
    suspend fun getPemilik(@Query("q") query: String = ""): Response<List<UserModel>>

    @GET("pemilik/{id}")
    suspend fun getPemilikDetail(@Path("id") id: Int): Response<UserModel>
}