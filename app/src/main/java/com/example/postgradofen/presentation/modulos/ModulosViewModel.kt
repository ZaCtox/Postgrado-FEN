package com.example.postgradofen.presentation.modulos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ModulosState(
    val isLoading: Boolean = false,
    val magisters: List<Magister> = emptyList(),
    val availableYears: List<Int> = emptyList(),
    val selectedYear: Int = 2024,
    val expandedMagisters: Set<Int> = emptySet(),
    val error: String? = null
)

@HiltViewModel
class ModulosViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {

    private val _modulosState = MutableStateFlow(ModulosState())
    val modulosState: StateFlow<ModulosState> = _modulosState.asStateFlow()

    init {
        loadModulos()
    }

    fun loadModulos() {
        viewModelScope.launch {
            _modulosState.update { it.copy(isLoading = true, error = null) }

            // Primero obtener los años disponibles
            when (val yearsResult = publicRepository.getAvailableYears()) {
                is Result.Success -> {
                    val years = yearsResult.data
                    val selectedYear = years.firstOrNull() ?: 2024

                    // Luego obtener los magisters CON CURSOS para el año seleccionado
                    when (val result = publicRepository.getMagistersWithCourses(selectedYear)) {
                        is Result.Success -> {
                            _modulosState.update {
                                it.copy(
                                    isLoading = false,
                                    magisters = result.data,
                                    availableYears = years,
                                    selectedYear = selectedYear,
                                    error = null
                                )
                            }
                        }
                        is Result.Error -> {
                            _modulosState.update {
                                it.copy(
                                    isLoading = false,
                                    error = result.message
                                )
                            }
                        }
                        is Result.Loading -> {
                            _modulosState.update { it.copy(isLoading = true) }
                        }
                    }
                }
                is Result.Error -> {
                    // Si falla obtener años, usar años por defecto
                    val years = generateYears()
                    val selectedYear = years.firstOrNull() ?: 2024

                    when (val result = publicRepository.getMagistersWithCourses(selectedYear)) {
                        is Result.Success -> {
                            _modulosState.update {
                                it.copy(
                                    isLoading = false,
                                    magisters = result.data,
                                    availableYears = years,
                                    selectedYear = selectedYear,
                                    error = null
                                )
                            }
                        }
                        is Result.Error -> {
                            _modulosState.update {
                                it.copy(
                                    isLoading = false,
                                    error = result.message
                                )
                            }
                        }
                        is Result.Loading -> {
                            _modulosState.update { it.copy(isLoading = true) }
                        }
                    }
                }
                is Result.Loading -> {
                    _modulosState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun onYearSelected(year: Int) {
        _modulosState.update { it.copy(selectedYear = year) }
        loadModulosForYear(year)
    }

    private fun loadModulosForYear(year: Int) {
        viewModelScope.launch {
            _modulosState.update { it.copy(isLoading = true, error = null) }

            when (val result = publicRepository.getMagistersWithCourses(year)) {
                is Result.Success -> {
                    _modulosState.update {
                        it.copy(
                            isLoading = false,
                            magisters = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _modulosState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _modulosState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun toggleMagisterExpansion(magisterId: Int) {
        _modulosState.update { state ->
            val newExpanded = if (state.expandedMagisters.contains(magisterId)) {
                state.expandedMagisters - magisterId
            } else {
                state.expandedMagisters + magisterId
            }
            state.copy(expandedMagisters = newExpanded)
        }
    }

    fun refresh() {
        loadModulos()
    }

    private fun generateYears(): List<Int> {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return (currentYear downTo currentYear - 5).toList()
    }
}
