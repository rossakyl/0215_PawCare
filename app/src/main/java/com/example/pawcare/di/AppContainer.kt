package com.example.pawcare.di

import android.content.Context
import com.example.pawcare.data.local.TokenManager
import com.example.pawcare.data.remote.RetrofitClient
import com.example.pawcare.data.repository.AuthRepository
import com.example.pawcare.data.repository.HewanRepository
import com.example.pawcare.data.repository.LayananRepository
import com.example.pawcare.data.repository.PemilikRepository
import com.example.pawcare.data.repository.RekamMedisRepository
import com.example.pawcare.data.repository.ReservasiRepository

class AppContainer(context: Context) {

    val tokenManager = TokenManager(context.applicationContext)
    private val retrofitClient = RetrofitClient(tokenManager)

    val authRepository = AuthRepository(
        authApiService = retrofitClient.authApiService,
        tokenManager = tokenManager
    )

    val pemilikRepository = PemilikRepository(
        pemilikApiService = retrofitClient.pemilikApiService,
        tokenManager = tokenManager
    )

    val hewanRepository = HewanRepository(
        hewanApiService = retrofitClient.hewanApiService
    )

    val layananRepository = LayananRepository(
        layananApiService = retrofitClient.layananApiService
    )

    val reservasiRepository = ReservasiRepository(
        reservasiApiService = retrofitClient.reservasiApiService
    )

    val rekamMedisRepository = RekamMedisRepository(
        rekamMedisApiService = retrofitClient.rekamMedisApiService
    )
}