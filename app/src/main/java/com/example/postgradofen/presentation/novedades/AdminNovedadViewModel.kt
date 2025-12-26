package com.example.postgradofen.presentation.novedades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.remote.dto.NovedadResourcesData
import com.example.postgradofen.data.remote.dto.NovedadStatsDto
import com.example.postgradofen.data.repository.NovedadRepository
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminNovedadViewModel @Inject constructor(
    private val novedadRepository: NovedadRepository
) : ViewModel() {

    private val _novedadState = MutableStateFlow(AdminNovedadState())
    val novedadState: StateFlow<AdminNovedadState> = _novedadState.asStateFlow()

    init {
        loadNovedades()
        loadResources()
        loadStatistics()
    }

    fun loadNovedades() {
        viewModelScope.launch {
            _novedadState.update { it.copy(isLoading = true, error = null) }

            when (val result = novedadRepository.getNovedades()) {
                is Result.Success -> {
                    _novedadState.update {
                        it.copy(
                            isLoading = false,
                            novedades = result.data,
                            allNovedades = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _novedadState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _novedadState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadResources() {
        viewModelScope.launch {
            when (val result = novedadRepository.getNovedadResources()) {
                is Result.Success -> {
                    _novedadState.update { it.copy(resources = result.data) }
                }
                is Result.Error -> {
                    println("Error loading resources: ${result.message}")
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadStatistics() {
        viewModelScope.launch {
            when (val result = novedadRepository.getNovedadStatistics()) {
                is Result.Success -> {
                    _novedadState.update { it.copy(statistics = result.data) }
                }
                is Result.Error -> {
                    println("Error loading statistics: ${result.message}")
                }
                is Result.Loading -> {}
            }
        }
    }

    fun createNovedad(
        titulo: String,
        contenido: String,
        tipo: String,
        color: String,
        icono: String,
        esUrgente: Boolean,
        magisterId: Int?,
        fechaExpiracion: String?
    ) {
        viewModelScope.launch {
            _novedadState.update { it.copy(isLoading = true, error = null) }

            when (val result = novedadRepository.createNovedad(
                titulo, contenido, tipo, color, icono, esUrgente, magisterId, fechaExpiracion, null
            )) {
                is Result.Success -> {
                    _novedadState.update { it.copy(isLoading = false, error = null) }
                    loadNovedades()
                    loadStatistics()
                }
                is Result.Error -> {
                    _novedadState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is Result.Loading -> {
                    _novedadState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun updateNovedad(
        id: Int,
        titulo: String,
        contenido: String,
        tipo: String,
        color: String,
        icono: String,
        esUrgente: Boolean,
        magisterId: Int?,
        fechaExpiracion: String?
    ) {
        viewModelScope.launch {
            _novedadState.update { it.copy(isLoading = true, error = null) }

            when (val result = novedadRepository.updateNovedad(
                id, titulo, contenido, tipo, color, icono, esUrgente, magisterId, fechaExpiracion, null
            )) {
                is Result.Success -> {
                    _novedadState.update { it.copy(isLoading = false, error = null) }
                    loadNovedades()
                    loadStatistics()
                }
                is Result.Error -> {
                    _novedadState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is Result.Loading -> {
                    _novedadState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun deleteNovedad(id: Int) {
        viewModelScope.launch {
            _novedadState.update { it.copy(isLoading = true, error = null) }

            when (val result = novedadRepository.deleteNovedad(id)) {
                is Result.Success -> {
                    _novedadState.update { it.copy(isLoading = false, error = null) }
                    loadNovedades()
                    loadStatistics()
                }
                is Result.Error -> {
                    _novedadState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is Result.Loading -> {
                    _novedadState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _novedadState.update { currentState ->
            val filteredNovedades = currentState.allNovedades.filter {
                it.titulo.contains(query, ignoreCase = true) ||
                it.contenido.contains(query, ignoreCase = true)
            }
            currentState.copy(searchQuery = query, novedades = filteredNovedades)
        }
    }

    fun refresh() {
        loadNovedades()
        loadResources()
        loadStatistics()
    }

    fun clearError() {
        _novedadState.update { it.copy(error = null) }
    }
}

data class AdminNovedadState(
    val isLoading: Boolean = false,
    val novedades: List<Novedad> = emptyList(),
    val allNovedades: List<Novedad> = emptyList(),
    val resources: NovedadResourcesData? = null,
    val statistics: NovedadStatsDto? = null,
    val searchQuery: String = "",
    val error: String? = null
)

