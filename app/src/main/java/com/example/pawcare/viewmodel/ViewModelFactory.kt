package com.example.pawcare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pawcare.di.AppContainer
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.hewan.HewanViewModel
import com.example.pawcare.viewmodel.layanan.LayananViewModel
import com.example.pawcare.viewmodel.pemilik.PemilikAdminViewModel
import com.example.pawcare.viewmodel.pemilik.ProfilViewModel
import com.example.pawcare.viewmodel.rekam_medis.RekamMedisViewModel
import com.example.pawcare.viewmodel.reservasi.ReservasiAdminViewModel
import com.example.pawcare.viewmodel.reservasi.ReservasiOwnerViewModel

class ViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T

            modelClass.isAssignableFrom(HewanViewModel::class.java) ->
                HewanViewModel(container.hewanRepository) as T

            modelClass.isAssignableFrom(LayananViewModel::class.java) ->
                LayananViewModel(container.layananRepository) as T

            modelClass.isAssignableFrom(PemilikAdminViewModel::class.java) ->
                PemilikAdminViewModel(container.pemilikRepository) as T

            modelClass.isAssignableFrom(ProfilViewModel::class.java) ->
                ProfilViewModel(container.pemilikRepository) as T

            modelClass.isAssignableFrom(RekamMedisViewModel::class.java) ->
                RekamMedisViewModel(container.rekamMedisRepository) as T

            modelClass.isAssignableFrom(ReservasiOwnerViewModel::class.java) ->
                ReservasiOwnerViewModel(container.reservasiRepository) as T

            modelClass.isAssignableFrom(ReservasiAdminViewModel::class.java) ->
                ReservasiAdminViewModel(container.reservasiRepository) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}