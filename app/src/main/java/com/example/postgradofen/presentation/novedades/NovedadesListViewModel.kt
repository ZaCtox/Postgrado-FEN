package com.example.postgradofen.presentation.novedades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NovedadesListUiState(
    val isLoading: Boolean = false,
    val novedades: List<Novedad> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class NovedadesListViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(NovedadesListUiState())
    val uiState: StateFlow<NovedadesListUiState> = _uiState.asStateFlow()
    
    init {
        loadNovedades()
    }
    
    private fun loadNovedades() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = publicRepository.getPublicNovedades()) {
                is Result.Success -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            novedades = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            novedades = emptyList(),
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun refresh() {
        loadNovedades()
    }
}
