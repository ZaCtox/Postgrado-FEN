package com.example.postgradofen.presentation.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Course
import com.example.postgradofen.domain.repository.AuthRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CoursesCrudState(
    val isLoading: Boolean = false,
    val courses: List<Course> = emptyList(),
    val error: String? = null,
    val selectedCourse: Course? = null,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val operationSuccess: Boolean = false,
    val operationMessage: String? = null
)

@HiltViewModel
class CoursesViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _coursesState = MutableStateFlow(CoursesCrudState())
    val coursesState: StateFlow<CoursesCrudState> = _coursesState.asStateFlow()

    fun loadCourses() {
        viewModelScope.launch {
            _coursesState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = authRepository.getCourses()) {
                is Result.Success -> {
                    _coursesState.update {
                        it.copy(
                            isLoading = false,
                            courses = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _coursesState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _coursesState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun selectCourse(course: Course) {
        _coursesState.update { it.copy(selectedCourse = course) }
    }

    fun clearSelection() {
        _coursesState.update { it.copy(selectedCourse = null) }
    }

    fun createCourse(
        nombre: String,
        magisterId: Int,
        anio: Int,
        numero: Int,
        anioIngreso: Int,
        sct: Int?,
        requisitos: String?
    ) {
        viewModelScope.launch {
            _coursesState.update { it.copy(isCreating = true, error = null) }
            
            // Primero buscar o crear el período
            when (val periodResult = authRepository.findOrCreatePeriod(anio, numero, anioIngreso)) {
                is Result.Success -> {
                    val periodId = periodResult.data
                    
                    // Ahora crear el curso con el periodId obtenido
                    when (val result = authRepository.createCourse(
                        nombre = nombre,
                        magisterId = magisterId,
                        periodId = periodId,
                        sct = sct,
                        requisitos = requisitos
                    )) {
                        is Result.Success -> {
                            _coursesState.update {
                                it.copy(
                                    isCreating = false,
                                    operationSuccess = true,
                                    operationMessage = "Curso creado exitosamente",
                                    error = null
                                )
                            }
                            loadCourses()
                        }
                        is Result.Error -> {
                            _coursesState.update {
                                it.copy(
                                    isCreating = false,
                                    error = result.message
                                )
                            }
                        }
                        is Result.Loading -> {
                            _coursesState.update { it.copy(isCreating = true) }
                        }
                    }
                }
                is Result.Error -> {
                    _coursesState.update {
                        it.copy(
                            isCreating = false,
                            error = "Error al obtener período: ${periodResult.message}"
                        )
                    }
                }
                is Result.Loading -> {
                    _coursesState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun updateCourse(
        id: Int,
        nombre: String,
        magisterId: Int?,
        anio: Int?,
        numero: Int?,
        anioIngreso: Int?,
        sct: Int?,
        requisitos: String?
    ) {
        viewModelScope.launch {
            _coursesState.update { it.copy(isUpdating = true, error = null) }
            
            // Si se proporcionan los parámetros del período, buscar o crear el período
            val periodId: Int? = if (anio != null && numero != null && anioIngreso != null) {
                when (val periodResult = authRepository.findOrCreatePeriod(anio, numero, anioIngreso)) {
                    is Result.Success -> periodResult.data
                    is Result.Error -> {
                        _coursesState.update {
                            it.copy(
                                isUpdating = false,
                                error = "Error al obtener período: ${periodResult.message}"
                            )
                        }
                        return@launch
                    }
                    is Result.Loading -> null
                }
            } else {
                null
            }
            
            when (val result = authRepository.updateCourse(
                id = id,
                nombre = nombre,
                magisterId = magisterId,
                periodId = periodId,
                sct = sct,
                requisitos = requisitos
            )) {
                is Result.Success -> {
                    _coursesState.update {
                        it.copy(
                            isUpdating = false,
                            operationSuccess = true,
                            operationMessage = "Curso actualizado exitosamente",
                            selectedCourse = null,
                            error = null
                        )
                    }
                    loadCourses()
                }
                is Result.Error -> {
                    _coursesState.update {
                        it.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _coursesState.update { it.copy(isUpdating = true) }
                }
            }
        }
    }

    fun deleteCourse(id: Int) {
        viewModelScope.launch {
            _coursesState.update { it.copy(isDeleting = true, error = null) }
            
            when (val result = authRepository.deleteCourse(id)) {
                is Result.Success -> {
                    _coursesState.update {
                        it.copy(
                            isDeleting = false,
                            operationSuccess = true,
                            operationMessage = "Curso eliminado exitosamente",
                            selectedCourse = null,
                            error = null
                        )
                    }
                    loadCourses()
                }
                is Result.Error -> {
                    _coursesState.update {
                        it.copy(
                            isDeleting = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _coursesState.update { it.copy(isDeleting = true) }
                }
            }
        }
    }

    fun clearOperationStatus() {
        _coursesState.update {
            it.copy(
                operationSuccess = false,
                operationMessage = null,
                error = null
            )
        }
    }
}

