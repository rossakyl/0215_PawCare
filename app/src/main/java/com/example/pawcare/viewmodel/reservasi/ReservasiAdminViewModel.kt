package com.example.pawcare.viewmodel.reservasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.reservasi.ReservasiModel
import com.example.pawcare.data.repository.ReservasiRepository
import com.example.pawcare.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReservasiAdminViewModel(
    private val reservasiRepository: ReservasiRepository
) : ViewModel() {

    private val _reservasiListState = MutableStateFlow<UiState<List<ReservasiModel>>>(UiState.Idle)
    val reservasiListState: StateFlow<UiState<List<ReservasiModel>>> = _reservasiListState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun loadReservasi(query: String = _searchQuery.value) {
        _searchQuery.value = query
        viewModelScope.launch {
            _reservasiListState.value = UiState.Loading
            when (val result = reservasiRepository.getReservasi(query)) {
                is Resource.Success -> _reservasiListState.value = UiState.Success(result.data)
                is Resource.Error -> _reservasiListState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun getReservasiById(id: Int): ReservasiModel? {
        return (_reservasiListState.value as? UiState.Success)?.data?.find { it.id == id }
    }

    fun updateStatusReservasi(id: Int, status: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val result = reservasiRepository.updateStatusReservasi(id, status)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success("Status reservasi diubah menjadi $status")
                    loadReservasi()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }
}