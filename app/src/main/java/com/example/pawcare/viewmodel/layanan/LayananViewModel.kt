package com.example.pawcare.viewmodel.layanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.layanan.LayananModel
import com.example.pawcare.data.model.layanan.LayananRequest
import com.example.pawcare.data.repository.LayananRepository
import com.example.pawcare.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LayananViewModel(
    private val layananRepository: LayananRepository
) : ViewModel() {

    private val _layananListState = MutableStateFlow<UiState<List<LayananModel>>>(UiState.Idle)
    val layananListState: StateFlow<UiState<List<LayananModel>>> = _layananListState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun loadLayanan(query: String = _searchQuery.value) {
        _searchQuery.value = query
        viewModelScope.launch {
            _layananListState.value = UiState.Loading
            when (val result = layananRepository.getLayanan(query)) {
                is Resource.Success -> _layananListState.value = UiState.Success(result.data)
                is Resource.Error -> _layananListState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun getLayananById(id: Int): LayananModel? {
        return (_layananListState.value as? UiState.Success)?.data?.find { it.id == id }
    }

    fun createLayanan(nama: String, kategori: String, deskripsi: String, estimasiTarif: Double) {
        if (nama.isBlank() || kategori.isBlank() || estimasiTarif <= 0.0) {
            _actionState.value = UiState.Error("Nama, kategori, dan estimasi tarif (> 0) wajib diisi")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val request = LayananRequest(
                nama = nama.trim(),
                kategori = kategori.trim(),
                deskripsi = deskripsi.trim().ifBlank { null },
                estimasi_tarif = estimasiTarif
            )
            when (val result = layananRepository.createLayanan(request)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Layanan berhasil ditambahkan")
                    loadLayanan()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateLayanan(id: Int, nama: String, kategori: String, deskripsi: String, estimasiTarif: Double) {
        if (nama.isBlank() || kategori.isBlank() || estimasiTarif <= 0.0) {
            _actionState.value = UiState.Error("Nama, kategori, dan estimasi tarif (> 0) wajib diisi")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val request = LayananRequest(
                nama = nama.trim(),
                kategori = kategori.trim(),
                deskripsi = deskripsi.trim().ifBlank { null },
                estimasi_tarif = estimasiTarif
            )
            when (val result = layananRepository.updateLayanan(id, request)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Layanan berhasil diperbarui")
                    loadLayanan()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteLayanan(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val result = layananRepository.deleteLayanan(id)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success(result.data)
                    loadLayanan()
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
        fun provideFactory(layananRepository: LayananRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LayananViewModel(layananRepository) as T
                }
            }
    }
}