package com.example.postgradofen.presentation.informes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Informe
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InformesViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _informesState = MutableStateFlow(InformesState())
    val informesState: StateFlow<InformesState> = _informesState.asStateFlow()
    
    init {
        loadInformes()
    }
    
    fun loadInformes(tipo: String? = null) {
        viewModelScope.launch {
            _informesState.value = _informesState.value.copy(isLoading = true, error = null)
            
            when (val result = publicRepository.getPublicInformes(tipo)) {
                is Result.Success -> {
                    _informesState.value = _informesState.value.copy(
                        isLoading = false,
                        informes = result.data,
                        error = null
                    )
                }
                is Result.Error -> {
                    _informesState.value = _informesState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {
                    _informesState.value = _informesState.value.copy(isLoading = true)
                }
            }
        }
    }
    
    
    fun downloadInforme(informe: Informe) {
        viewModelScope.launch {
            _informesState.value = _informesState.value.copy(isDownloading = true)
            
            when (val result = publicRepository.downloadInforme(informe.id)) {
                is Result.Success -> {
                    _informesState.value = _informesState.value.copy(
                        isDownloading = false,
                        downloadMessage = "Archivo descargado exitosamente"
                    )
                }
                is Result.Error -> {
                    _informesState.value = _informesState.value.copy(
                        isDownloading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {
                    _informesState.value = _informesState.value.copy(isDownloading = true)
                }
            }
        }
    }
    
    fun clearError() {
        _informesState.value = _informesState.value.copy(error = null)
    }
    
    fun clearDownloadMessage() {
        _informesState.value = _informesState.value.copy(downloadMessage = null)
    }
}

data class InformesState(
    val isLoading: Boolean = false,
    val isDownloading: Boolean = false,
    val informes: List<Informe> = emptyList(),
    val error: String? = null,
    val downloadMessage: String? = null
)

