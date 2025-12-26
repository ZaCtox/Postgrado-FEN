package com.example.postgradofen.presentation.magisters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Course
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PublicMagistersState(
    val isLoading: Boolean = false,
    val magisters: List<Magister> = emptyList(),
    val error: String? = null,
    val selectedMagister: Magister? = null,
    val courses: List<Course> = emptyList(),
    val isLoadingCourses: Boolean = false,
    val availableYears: List<Int> = emptyList(),
    val selectedYear: Int? = null
)

@HiltViewModel
class PublicMagistersViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {

    private val _magistersState = MutableStateFlow(PublicMagistersState())
    val magistersState: StateFlow<PublicMagistersState> = _magistersState.asStateFlow()

    init {
        loadMagisters()
        loadAvailableYears()
    }

    private fun loadAvailableYears() {
        viewModelScope.launch {
            when (val result = publicRepository.getMagisterAvailableYears()) {
                is Result.Success -> {
                    _magistersState.update { it.copy(availableYears = result.data) }
                }
                is Result.Error -> {
                    // Si falla, usar años predeterminados
                    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                    val years = (currentYear - 2..currentYear + 2).toList()
                    _magistersState.update { it.copy(availableYears = years) }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadMagisters(anioIngreso: Int? = null) {
        viewModelScope.launch {
            _magistersState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = publicRepository.getMagistersWithCourseCount(anioIngreso)) {
                is Result.Success -> {
                    _magistersState.update {
                        it.copy(
                            isLoading = false,
                            magisters = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun setYearFilter(year: Int?) {
        _magistersState.update { it.copy(selectedYear = year) }
        loadMagisters(year)
    }

    fun loadCoursesByMagister(magister: Magister) {
        viewModelScope.launch {
            val currentState = _magistersState.value
            _magistersState.update {
                it.copy(
                    selectedMagister = magister,
                    isLoadingCourses = true
                )
            }
            
            // Pasar el año de ingreso seleccionado al cargar los cursos
            when (val result = publicRepository.getCoursesByMagister(magister.id, currentState.selectedYear)) {
                is Result.Success -> {
                    _magistersState.update {
                        it.copy(
                            isLoadingCourses = false,
                            courses = result.data
                        )
                    }
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isLoadingCourses = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isLoadingCourses = true) }
                }
            }
        }
    }

    fun clearSelectedMagister() {
        _magistersState.update {
            it.copy(
                selectedMagister = null,
                courses = emptyList()
            )
        }
    }

    fun refresh() {
        loadMagisters()
    }
}

