package com.example.postgradofen.presentation.incidents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.IncidentRepository
import com.example.postgradofen.domain.model.Incident
import com.example.postgradofen.domain.model.IncidentEstado
import com.example.postgradofen.domain.model.IncidentStats
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class IncidentViewModel @Inject constructor(
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val _incidentState = MutableStateFlow(IncidentState())
    val incidentState: StateFlow<IncidentState> = _incidentState.asStateFlow()

    init {
        loadIncidents()
        loadResources()
    }
    
    private fun loadResources() {
        viewModelScope.launch {
            // Load rooms
            when (val roomsResult = incidentRepository.getRoomsForIncidents()) {
                is Result.Success -> {
                    _incidentState.update { it.copy(rooms = roomsResult.data) }
                }
                is Result.Error -> {
                    println("Error loading rooms: ${roomsResult.message}")
                }
                is Result.Loading -> {}
            }
            
            // Load magisters
            when (val magistersResult = incidentRepository.getMagistersForIncidents()) {
                is Result.Success -> {
                    _incidentState.update { it.copy(magisters = magistersResult.data) }
                }
                is Result.Error -> {
                    println("Error loading magisters: ${magistersResult.message}")
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadIncidents(
        search: String? = null,
        estado: IncidentEstado? = null,
        roomId: Int? = null,
        anio: Int? = null,
        trimestre: Int? = null,
        anioIngreso: Int? = null,
        magisterId: Int? = null,
        historico: Boolean? = null
    ) {
        viewModelScope.launch {
            _incidentState.update { it.copy(isLoading = true, error = null) }

            when (val result = incidentRepository.getIncidents(
                search, estado, roomId, anio, trimestre, anioIngreso, magisterId, historico
            )) {
                is Result.Success -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            incidents = result.data,
                            allIncidents = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _incidentState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadIncidentDetail(id: Int) {
        viewModelScope.launch {
            _incidentState.update { it.copy(isLoading = true, error = null) }

            when (val result = incidentRepository.getIncident(id)) {
                is Result.Success -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            selectedIncident = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _incidentState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun createIncident(
        titulo: String,
        descripcion: String,
        roomId: Int,
        magisterId: Int?,
        nroTicket: String?,
        imagen: File?
    ) {
        viewModelScope.launch {
            _incidentState.update { it.copy(isLoading = true, error = null) }

            when (val result = incidentRepository.createIncident(
                titulo, descripcion, roomId, magisterId, nroTicket, imagen
            )) {
                is Result.Success -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadIncidents()
                }
                is Result.Error -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _incidentState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun updateIncident(
        id: Int,
        estado: IncidentEstado,
        nroTicket: String?,
        comentario: String?
    ) {
        viewModelScope.launch {
            _incidentState.update { it.copy(isLoading = true, error = null, operationSuccess = null) }

            when (val result = incidentRepository.updateIncident(id, estado, nroTicket, comentario)) {
                is Result.Success -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            operationSuccess = "✅ Incidencia actualizada exitosamente"
                        )
                    }
                    loadIncidents()
                }
                is Result.Error -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = "❌ Error al actualizar: ${result.message}",
                            operationSuccess = null
                        )
                    }
                }
                is Result.Loading -> {
                    _incidentState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun deleteIncident(id: Int) {
        viewModelScope.launch {
            _incidentState.update { it.copy(isLoading = true, error = null, operationSuccess = null) }

            when (val result = incidentRepository.deleteIncident(id)) {
                is Result.Success -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            operationSuccess = "✅ Incidencia eliminada exitosamente"
                        )
                    }
                    loadIncidents()
                }
                is Result.Error -> {
                    _incidentState.update {
                        it.copy(
                            isLoading = false,
                            error = "❌ Error al eliminar: ${result.message}",
                            operationSuccess = null
                        )
                    }
                }
                is Result.Loading -> {
                    _incidentState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadStats(
        anio: Int? = null,
        roomId: Int? = null,
        estado: IncidentEstado? = null,
        trimestre: Int? = null,
        anioIngreso: Int? = null,
        magisterId: Int? = null,
        historico: Boolean? = null
    ) {
        viewModelScope.launch {
            _incidentState.update { it.copy(isLoadingStats = true, errorStats = null) }

            when (val result = incidentRepository.getIncidentStats(
                anio, roomId, estado, trimestre, anioIngreso, magisterId, historico
            )) {
                is Result.Success -> {
                    _incidentState.update {
                        it.copy(
                            isLoadingStats = false,
                            stats = result.data,
                            errorStats = null
                        )
                    }
                }
                is Result.Error -> {
                    _incidentState.update {
                        it.copy(
                            isLoadingStats = false,
                            errorStats = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _incidentState.update { it.copy(isLoadingStats = true) }
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _incidentState.update { currentState ->
            val filteredIncidents = currentState.allIncidents.filter {
                it.titulo.contains(query, ignoreCase = true) ||
                it.descripcion.contains(query, ignoreCase = true)
            }
            currentState.copy(searchQuery = query, incidents = filteredIncidents)
        }
    }

    fun setEstadoFilter(estado: IncidentEstado?) {
        _incidentState.update { it.copy(selectedEstado = estado) }
        loadIncidents(estado = estado)
    }

    fun setRoomFilter(roomId: Int?) {
        _incidentState.update { it.copy(selectedRoomId = roomId) }
        loadIncidents(roomId = roomId)
    }

    fun setMagisterFilter(magisterId: Int?) {
        _incidentState.update { it.copy(selectedMagisterId = magisterId) }
        loadIncidents(magisterId = magisterId)
    }

    fun refresh() {
        loadIncidents()
    }

    fun clearError() {
        _incidentState.update { it.copy(error = null) }
    }

    fun clearSelectedIncident() {
        _incidentState.update { it.copy(selectedIncident = null) }
    }
    
    fun clearOperationSuccess() {
        _incidentState.update { it.copy(operationSuccess = null) }
    }
}

data class IncidentState(
    val isLoading: Boolean = false,
    val isLoadingStats: Boolean = false,
    val incidents: List<Incident> = emptyList(),
    val allIncidents: List<Incident> = emptyList(),
    val selectedIncident: Incident? = null,
    val stats: IncidentStats? = null,
    val rooms: List<com.example.postgradofen.data.remote.dto.RoomBasicDto> = emptyList(),
    val magisters: List<com.example.postgradofen.data.remote.dto.MagisterBasicDto> = emptyList(),
    val searchQuery: String = "",
    val selectedEstado: IncidentEstado? = null,
    val selectedRoomId: Int? = null,
    val selectedMagisterId: Int? = null,
    val error: String? = null,
    val errorStats: String? = null,
    val operationSuccess: String? = null
)

