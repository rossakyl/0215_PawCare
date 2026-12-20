package com.example.pawcare.data.remote

import com.example.pawcare.data.local.TokenManager
import com.example.pawcare.data.remote.api.AuthApiService
import com.example.pawcare.data.remote.api.HewanApiService
import com.example.pawcare.data.remote.api.LayananApiService
import com.example.pawcare.data.remote.api.PemilikApiService
import com.example.pawcare.data.remote.api.RekamMedisApiService
import com.example.pawcare.data.remote.api.ReservasiApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitClient(tokenManager: TokenManager) {

    companion object {
        private const val BASE_URL = "http://10.0.2.2:3000/"
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val plainClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val plainRetrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(plainClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApiService: AuthApiService = plainRetrofit.create(AuthApiService::class.java)

    private val authorizedClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, authApiService))
        .addInterceptor(loggingInterceptor)
        .build()

    private val authorizedRetrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(authorizedClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val pemilikApiService: PemilikApiService = authorizedRetrofit.create(PemilikApiService::class.java)
    val hewanApiService: HewanApiService = authorizedRetrofit.create(HewanApiService::class.java)
    val layananApiService: LayananApiService = authorizedRetrofit.create(LayananApiService::class.java)
    val reservasiApiService: ReservasiApiService = authorizedRetrofit.create(ReservasiApiService::class.java)
    val rekamMedisApiService: RekamMedisApiService = authorizedRetrofit.create(RekamMedisApiService::class.java)
}