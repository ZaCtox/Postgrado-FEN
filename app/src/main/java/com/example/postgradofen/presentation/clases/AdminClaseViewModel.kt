package com.example.postgradofen.presentation.clases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.ClaseRepository
import com.example.postgradofen.data.remote.dto.ClaseCreateRequest
import com.example.postgradofen.data.remote.dto.ClaseResourcesDto
import com.example.postgradofen.data.remote.dto.ClaseUpdateRequest
import com.example.postgradofen.domain.model.Clase
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminClaseViewModel @Inject constructor(
    private val claseRepository: ClaseRepository
) : ViewModel() {

    private val _claseState = MutableStateFlow(AdminClaseState())
    val claseState: StateFlow<AdminClaseState> = _claseState.asStateFlow()

    init {
        loadClases()
        // loadResources() // Endpoint no disponible aún
    }

    fun loadClases(
        anioIngreso: Int? = null,
        anio: Int? = null,
        trimestre: Int? = null,
        magister: String? = null,
        roomId: Int? = null
    ) {
        viewModelScope.launch {
            _claseState.update { it.copy(isLoading = true, error = null) }

            when (val result = claseRepository.getClases(
                anioIngreso, anio, trimestre, magister, roomId
            )) {
                is Result.Success -> {
                    _claseState.update {
                        it.copy(
                            isLoading = false,
                            clases = result.data,
                            allClases = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _claseState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _claseState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    private fun loadResources() {
        viewModelScope.launch {
            when (val result = claseRepository.getResources()) {
                is Result.Success -> {
                    _claseState.update { it.copy(resources = result.data) }
                }
                is Result.Error -> {
                    println("Error loading resources: ${result.message}")
                }
                is Result.Loading -> {}
            }
        }
    }

    fun createClase(
        courseId: Int,
        tipo: String?,
        periodId: Int,
        roomId: Int?,
        urlZoom: String?,
        encargado: String?
    ) {
        viewModelScope.launch {
            _claseState.update { it.copy(isCreating = true, error = null) }

            val request = ClaseCreateRequest(
                courseId = courseId,
                tipo = tipo,
                periodId = periodId,
                roomId = roomId,
                urlZoom = urlZoom,
                encargado = encargado
            )

            when (val result = claseRepository.createClase(request)) {
                is Result.Success -> {
                    _claseState.update { it.copy(isCreating = false) }
                    loadClases()
                }
                is Result.Error -> {
                    _claseState.update {
                        it.copy(
                            isCreating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun updateClase(
        id: Int,
        courseId: Int,
        tipo: String?,
        periodId: Int,
        roomId: Int?,
        urlZoom: String?,
        encargado: String?
    ) {
        viewModelScope.launch {
            _claseState.update { it.copy(isUpdating = true, error = null) }

            val request = ClaseUpdateRequest(
                courseId = courseId,
                tipo = tipo,
                periodId = periodId,
                roomId = roomId,
                urlZoom = urlZoom,
                encargado = encargado
            )

            when (val result = claseRepository.updateClase(id, request)) {
                is Result.Success -> {
                    _claseState.update { it.copy(isUpdating = false) }
                    loadClases()
                }
                is Result.Error -> {
                    _claseState.update {
                        it.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun deleteClase(id: Int) {
        viewModelScope.launch {
            _claseState.update { it.copy(isDeleting = true, error = null) }

            when (val result = claseRepository.deleteClase(id)) {
                is Result.Success -> {
                    _claseState.update { it.copy(isDeleting = false) }
                    loadClases()
                }
                is Result.Error -> {
                    _claseState.update {
                        it.copy(
                            isDeleting = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun setSearchQuery(query: String) {
        _claseState.update { currentState ->
            val filteredClases = currentState.allClases.filter {
                it.tipo.contains(query, ignoreCase = true) ||
                it.courseName?.contains(query, ignoreCase = true) ?: false ||
                it.magisterName?.contains(query, ignoreCase = true) ?: false ||
                it.roomName?.contains(query, ignoreCase = true) ?: false ||
                it.encargado?.contains(query, ignoreCase = true) ?: false
            }
            currentState.copy(searchQuery = query, clases = filteredClases)
        }
    }

    fun setFilters(
        anioIngreso: Int? = null,
        anio: Int? = null,
        trimestre: Int? = null,
        magister: String? = null,
        roomId: Int? = null
    ) {
        _claseState.update {
            it.copy(
                selectedAnioIngreso = anioIngreso,
                selectedAnio = anio,
                selectedTrimestre = trimestre,
                selectedMagister = magister,
                selectedRoomId = roomId
            )
        }
        loadClases(anioIngreso, anio, trimestre, magister, roomId)
    }

    fun refresh() {
        loadClases()
    }

    fun clearError() {
        _claseState.update { it.copy(error = null) }
    }
}

data class AdminClaseState(
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val clases: List<Clase> = emptyList(),
    val allClases: List<Clase> = emptyList(),
    val resources: ClaseResourcesDto? = null,
    val searchQuery: String = "",
    val selectedAnioIngreso: Int? = null,
    val selectedAnio: Int? = null,
    val selectedTrimestre: Int? = null,
    val selectedMagister: String? = null,
    val selectedRoomId: Int? = null,
    val error: String? = null
)
