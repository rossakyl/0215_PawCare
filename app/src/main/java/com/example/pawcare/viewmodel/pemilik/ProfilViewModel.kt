package com.example.pawcare.viewmodel.pemilik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.pemilik.UserModel
import com.example.pawcare.data.repository.PemilikRepository
import com.example.pawcare.util.UiState
import com.example.pawcare.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfilViewModel(
    private val pemilikRepository: PemilikRepository
) : ViewModel() {

    private val _profilState = MutableStateFlow<UiState<UserModel>>(UiState.Idle)
    val profilState: StateFlow<UiState<UserModel>> = _profilState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun loadProfil() {
        viewModelScope.launch {
            _profilState.value = UiState.Loading
            when (val result = pemilikRepository.getProfil()) {
                is Resource.Success -> _profilState.value = UiState.Success(result.data)
                is Resource.Error -> _profilState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateProfil(nama: String, noHp: String) {
        if (!Validators.isValidNama(nama)) {
            _actionState.value = UiState.Error("Nama minimal 3 karakter")
            return
        }
        if (noHp.isNotBlank() && !Validators.isValidNoHp(noHp)) {
            _actionState.value = UiState.Error("Nomor HP harus 10–13 digit angka")
            return
        }

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val result = pemilikRepository.updateProfil(nama, noHp)) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success(result.data.message)
                    loadProfil()
                }
                is Resource.Error -> _actionState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteProfil(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val result = pemilikRepository.deleteProfil()) {
                is Resource.Success -> {
                    _actionState.value = UiState.Success(result.data)
                    onDeleted()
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