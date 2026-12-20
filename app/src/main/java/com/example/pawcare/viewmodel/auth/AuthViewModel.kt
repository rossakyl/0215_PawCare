package com.example.pawcare.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.auth.AuthResponse
import com.example.pawcare.data.repository.AuthRepository
import com.example.pawcare.util.UiState
import com.example.pawcare.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val roleState: StateFlow<String?> = authRepository.roleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val accessTokenState: StateFlow<String?> = authRepository.accessTokenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userNameState: StateFlow<String?> = authRepository.userNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _loginState = MutableStateFlow<UiState<AuthResponse>>(UiState.Idle)
    val loginState: StateFlow<UiState<AuthResponse>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        if (!Validators.isValidEmail(email)) {
            _loginState.value = UiState.Error("Format email tidak valid")
            return
        }
        if (password.isBlank()) {
            _loginState.value = UiState.Error("Password wajib diisi")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> _loginState.value = UiState.Success(result.data)
                is Resource.Error -> _loginState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        konfirmasiPassword: String
    ) {
        val validationError = Validators.validateRegister(nama, email, noHp, password, konfirmasiPassword)
        if (validationError != null) {
            _registerState.value = UiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            when (val result = authRepository.register(nama, email, noHp, password, konfirmasiPassword)) {
                is Resource.Success -> _registerState.value = UiState.Success(result.data)
                is Resource.Error -> _registerState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = UiState.Idle
            onLoggedOut()
        }
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
