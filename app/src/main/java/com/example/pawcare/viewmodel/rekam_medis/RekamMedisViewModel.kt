package com.example.pawcare.viewmodel.rekam_medis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.rekam_medis.RekamMedisModel
import com.example.pawcare.data.model.rekam_medis.RekamMedisRequest
import com.example.pawcare.data.model.rekam_medis.UpdateRekamMedisRequest
import com.example.pawcare.data.repository.RekamMedisRepository
import com.example.pawcare.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RekamMedisViewModel(
    private val rekamMedisRepository: RekamMedisRepository
) : ViewModel() {

    private val _rekamMedisListState = MutableStateFlow<UiState<List<RekamMedisModel>>>(UiState.Idle)
    val rekamMedisListState: StateFlow<UiState<List<RekamMedisModel>>> = _rekamMedisListState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun loadRekamMedis(query: String = _searchQuery.value) {
        _searchQuery.value = query
        viewModelScope.launch {
            _rekamMedisListState.value = UiState.Loading
            when (val result = rekamMedisRepository.getRekamMedis(query)) {
                is Resource.Success -> _rekamMedisListState.value = UiState.Success(result.data)
                is Resource.Error -> _rekamMedisListState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun getRekamMedisById(id: Int): RekamMedisModel? {
        return (_rekamMedisListState.value as? UiState.Success)?.data?.find { it.id == id }
    }

    fun createRekamMedis(
        reservasiId: Int,
        diagnosa: String,
        tindakan: String,
        resep: String,
        catatan: String
    ) {
        if (reservasiId <= 0 || diagnosa.isBlank() || tindakan.isBlank()) {
            _actionState.value = UiState.Error("Reservasi, diagnosa, dan tindakan wajib diisi")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val request = RekamMedisRequest(
                reservasi_id = reservasiId,
                diagnosa = diagnosa.trim(),
                tindakan = tindakan.trim(),
                resep = resep.trim().ifBlank { null },
                catatan = catatan.trim().ifBlank { null }
            )
            when (val result = rekamMedisRepository.createRekamMedis(request)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Rekam medis berhasil disimpan")
                    loadRekamMedis()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateRekamMedis(
        id: Int,
        diagnosa: String,
        tindakan: String,
        resep: String,
        catatan: String
    ) {
        if (diagnosa.isBlank() || tindakan.isBlank()) {
            _actionState.value = UiState.Error("Diagnosa dan tindakan wajib diisi")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val request = UpdateRekamMedisRequest(
                diagnosa = diagnosa.trim(),
                tindakan = tindakan.trim(),
                resep = resep.trim().ifBlank { null },
                catatan = catatan.trim().ifBlank { null }
            )
            when (val result = rekamMedisRepository.updateRekamMedis(id, request)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Rekam medis berhasil diperbarui")
                    loadRekamMedis()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteRekamMedis(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val result = rekamMedisRepository.deleteRekamMedis(id)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success(result.data)
                    loadRekamMedis()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    companion object {
        fun provideFactory(rekamMedisRepository: RekamMedisRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RekamMedisViewModel(rekamMedisRepository) as T
                }
            }
    }
}