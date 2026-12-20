package com.example.pawcare.viewmodel.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.hewan.HewanModel
import com.example.pawcare.data.model.hewan.HewanRequest
import com.example.pawcare.data.repository.HewanRepository
import com.example.pawcare.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _hewanListState = MutableStateFlow<UiState<List<HewanModel>>>(UiState.Idle)
    val hewanListState: StateFlow<UiState<List<HewanModel>>> = _hewanListState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun loadHewan(query: String = _searchQuery.value) {
        _searchQuery.value = query
        viewModelScope.launch {
            _hewanListState.value = UiState.Loading
            when (val result = hewanRepository.getHewan(query)) {
                is Resource.Success -> _hewanListState.value = UiState.Success(result.data)
                is Resource.Error -> _hewanListState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun getHewanById(id: Int): HewanModel? {
        return (_hewanListState.value as? UiState.Success)?.data?.find { it.id == id }
    }

    fun createHewan(nama: String, jenis: String, umur: Int?, berat: Double?, foto: String?) {
        if (nama.isBlank() || jenis.isBlank()) {
            _actionState.value = UiState.Error("Nama dan jenis hewan wajib diisi")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                umur = umur,
                berat = berat,
                foto = foto
            )
            when (val result = hewanRepository.createHewan(request)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Data hewan berhasil ditambahkan")
                    loadHewan()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateHewan(id: Int, nama: String, jenis: String, umur: Int?, berat: Double?, foto: String?) {
        if (nama.isBlank() || jenis.isBlank()) {
            _actionState.value = UiState.Error("Nama dan jenis hewan wajib diisi")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                umur = umur,
                berat = berat,
                foto = foto
            )
            when (val result = hewanRepository.updateHewan(id, request)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Data hewan berhasil diperbarui")
                    loadHewan()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val result = hewanRepository.deleteHewan(id)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success(result.data)
                    loadHewan()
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
        fun provideFactory(hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(hewanRepository) as T
                }
            }
    }
}