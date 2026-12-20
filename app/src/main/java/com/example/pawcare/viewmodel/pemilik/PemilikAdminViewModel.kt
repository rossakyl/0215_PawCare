package com.example.pawcare.viewmodel.pemilik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pawcare.data.model.Resource
import com.example.pawcare.data.model.pemilik.UserModel
import com.example.pawcare.data.repository.PemilikRepository
import com.example.pawcare.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PemilikAdminViewModel(
    private val pemilikRepository: PemilikRepository
) : ViewModel() {

    private val _pemilikListState = MutableStateFlow<UiState<List<UserModel>>>(UiState.Idle)
    val pemilikListState: StateFlow<UiState<List<UserModel>>> = _pemilikListState.asStateFlow()

    private val _pemilikDetailState = MutableStateFlow<UiState<UserModel>>(UiState.Idle)
    val pemilikDetailState: StateFlow<UiState<UserModel>> = _pemilikDetailState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun loadPemilikList(query: String = _searchQuery.value) {
        _searchQuery.value = query
        viewModelScope.launch {
            _pemilikListState.value = UiState.Loading
            when (val result = pemilikRepository.getPemilik(query)) {
                is Resource.Success -> _pemilikListState.value = UiState.Success(result.data)
                is Resource.Error -> _pemilikListState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    fun loadPemilikDetail(id: Int) {
        viewModelScope.launch {
            _pemilikDetailState.value = UiState.Loading
            when (val result = pemilikRepository.getPemilikDetail(id)) {
                is Resource.Success -> _pemilikDetailState.value = UiState.Success(result.data)
                is Resource.Error -> _pemilikDetailState.value = UiState.Error(result.message)
                is Resource.Loading -> Unit
            }
        }
    }

    companion object {
        fun provideFactory(pemilikRepository: PemilikRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PemilikAdminViewModel(pemilikRepository) as T
                }
            }
    }
}