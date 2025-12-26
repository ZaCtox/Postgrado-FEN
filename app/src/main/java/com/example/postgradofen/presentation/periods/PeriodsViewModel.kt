package com.example.postgradofen.presentation.periods

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Period
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.domain.repository.AuthRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PeriodsViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _periodsState = MutableStateFlow(PeriodsState())
    val periodsState: StateFlow<PeriodsState> = _periodsState.asStateFlow()

    init {
        loadAvailableYears()
        loadPeriods()
        loadMagisters()
    }

    fun loadPeriods() {
        viewModelScope.launch {
            _periodsState.update { it.copy(isLoading = true, error = null) }

            when (val result = authRepository.getPeriods()) {
                is Result.Success -> {
                    // Filtrar períodos por año de ingreso y programa seleccionado
                    val filteredPeriods = result.data.filter { period ->
                        val matchesYear = period.anioIngreso == _periodsState.value.selectedYear
                        val matchesMagister = _periodsState.value.selectedMagisterId?.let { selectedId ->
                            period.magisterId == selectedId
                        } ?: true // Si no hay filtro de magister, mostrar todos
                        
                        matchesYear && matchesMagister
                    }
                    
                    _periodsState.update { 
                        it.copy(
                            isLoading = false,
                            periods = filteredPeriods,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _periodsState.update { 
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _periodsState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadMagisters() {
        viewModelScope.launch {
            when (val result = authRepository.getMagisters(anioIngreso = null)) {
                is Result.Success -> {
                    _periodsState.update { 
                        it.copy(magisters = result.data)
                    }
                }
                is Result.Error -> {
                    // No mostramos error para magisters, es opcional
                }
                is Result.Loading -> {
                    // No actualizamos loading para magisters
                }
            }
        }
    }

    fun createPeriod(
        anio: Int,
        numero: Int,
        fechaInicio: String,
        fechaFin: String,
        anioIngreso: Int?,
        magisterId: Int?
    ) {
        viewModelScope.launch {
            _periodsState.update { it.copy(isCreating = true, error = null) }

            when (val result = authRepository.createPeriod(
                anio = anio,
                numero = numero,
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                anioIngreso = anioIngreso,
                magisterId = magisterId
            )) {
                is Result.Success -> {
                    _periodsState.update { 
                        it.copy(
                            isCreating = false,
                            error = null
                        )
                    }
                    loadPeriods() // Recargar la lista
                }
                is Result.Error -> {
                    _periodsState.update { 
                        it.copy(
                            isCreating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _periodsState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun updatePeriod(
        id: Int,
        anio: Int,
        numero: Int,
        fechaInicio: String,
        fechaFin: String,
        anioIngreso: Int?,
        magisterId: Int?
    ) {
        viewModelScope.launch {
            _periodsState.update { it.copy(isUpdating = true, error = null) }

            when (val result = authRepository.updatePeriod(
                id = id,
                anio = anio,
                numero = numero,
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                anioIngreso = anioIngreso,
                magisterId = magisterId
            )) {
                is Result.Success -> {
                    _periodsState.update { 
                        it.copy(
                            isUpdating = false,
                            error = null
                        )
                    }
                    loadPeriods() // Recargar la lista
                }
                is Result.Error -> {
                    _periodsState.update { 
                        it.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _periodsState.update { it.copy(isUpdating = true) }
                }
            }
        }
    }

    fun deletePeriod(id: Int) {
        viewModelScope.launch {
            _periodsState.update { it.copy(isDeleting = true, error = null) }

            when (val result = authRepository.deletePeriod(id)) {
                is Result.Success -> {
                    _periodsState.update { 
                        it.copy(
                            isDeleting = false,
                            error = null
                        )
                    }
                    loadPeriods() // Recargar la lista
                }
                is Result.Error -> {
                    _periodsState.update { 
                        it.copy(
                            isDeleting = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _periodsState.update { it.copy(isDeleting = true) }
                }
            }
        }
    }

    fun selectPeriod(period: Period) {
        _periodsState.update { it.copy(selectedPeriod = period) }
    }

    fun clearSelection() {
        _periodsState.update { it.copy(selectedPeriod = null) }
    }

    fun clearError() {
        _periodsState.update { it.copy(error = null) }
    }

    fun loadAvailableYears() {
        viewModelScope.launch {
            _periodsState.update { it.copy(isLoadingYears = true) }
            
            when (val result = authRepository.getAvailableYears()) {
                is Result.Success -> {
                    _periodsState.update { 
                        it.copy(
                            availableYears = result.data,
                            selectedYear = result.data.firstOrNull() ?: 2025,
                            isLoadingYears = false
                        )
                    }
                }
                is Result.Error -> {
                    _periodsState.update { 
                        it.copy(
                            availableYears = listOf(2025, 2024), // Fallback
                            selectedYear = 2025,
                            isLoadingYears = false
                        )
                    }
                }
                is Result.Loading -> {
                    _periodsState.update { it.copy(isLoadingYears = true) }
                }
            }
        }
    }
    
    fun setYearFilter(year: Int) {
        _periodsState.update { it.copy(selectedYear = year) }
        loadPeriods() // Recargar períodos con el nuevo filtro
    }
    
    fun setMagisterFilter(magisterId: Int?) {
        _periodsState.update { it.copy(selectedMagisterId = magisterId) }
        loadPeriods() // Recargar períodos con el nuevo filtro
    }
    
    fun refresh() {
        loadPeriods()
    }
}

data class PeriodsState(
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val periods: List<Period> = emptyList(),
    val magisters: List<Magister> = emptyList(),
    val selectedPeriod: Period? = null,
    val error: String? = null,
    val availableYears: List<Int> = emptyList(),
    val selectedYear: Int = 2025,
    val selectedMagisterId: Int? = null,
    val isLoadingYears: Boolean = false
)
