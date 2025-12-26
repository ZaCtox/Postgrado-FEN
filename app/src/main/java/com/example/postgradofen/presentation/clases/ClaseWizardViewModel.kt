package com.example.postgradofen.presentation.clases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.remote.dto.ClaseResourcesDto
import com.example.postgradofen.data.remote.dto.ClaseMagisterSimpleDto
import com.example.postgradofen.data.remote.dto.ClaseRoomSimpleDto
import com.example.postgradofen.data.remote.dto.CourseSimpleDto
import com.example.postgradofen.data.remote.dto.PeriodSimpleDto
import com.example.postgradofen.data.repository.ClaseRepository
import com.example.postgradofen.domain.model.Clase
import com.example.postgradofen.domain.util.Result
import com.example.postgradofen.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SessionDraft(
    val fecha: String = "",
    val dia: String? = null,
    val numero: Int = 0,
    val horaInicio: String = "",
    val horaFin: String = "",
    val tipoSesion: String? = null, // online | hibrida | presencial
    val roomId: Int? = null,
    val grabacionUrl: String? = null, // Zoom URL
    val observaciones: String? = null
)

data class ClaseWizardUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isEditing: Boolean = false,
    val resources: ClaseResourcesDto? = null,
    val selectedMagister: String? = null,
    val selectedCourseId: Int? = null,
    val selectedPeriodId: Int? = null,
    val encargado: String = "",
    val roomId: Int? = null,
    val urlZoom: String = "",
    val numSesiones: Int = 0,
    val fechaInicio: String = "",
    val diasSemana: Set<String> = emptySet(),
    val sesiones: List<SessionDraft> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ClaseWizardViewModel @Inject constructor(
    private val claseRepository: ClaseRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaseWizardUiState())
    val uiState: StateFlow<ClaseWizardUiState> = _uiState.asStateFlow()

    fun load(claseId: Int?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isEditing = claseId != null) }

            val resourcesResult = claseRepository.getResources()
            when (resourcesResult) {
                is Result.Success -> _uiState.update { it.copy(resources = resourcesResult.data) }
                is Result.Error -> {
                    // Fallback: construir recursos desde endpoints existentes
                    val coursesRes = authRepository.getCourses()
                    val periodsRes = authRepository.getPeriods()
                    val roomsRes = authRepository.getRooms()

                    if (coursesRes is Result.Success && periodsRes is Result.Success && roomsRes is Result.Success) {
                        val courses = coursesRes.data.map { c ->
                            CourseSimpleDto(
                                id = c.id,
                                nombre = c.nombre,
                                magister = c.magister?.let { m ->
                                    ClaseMagisterSimpleDto(id = m.id, nombre = m.nombre, color = m.color)
                                } ?: c.magisterName?.let { name ->
                                    ClaseMagisterSimpleDto(id = c.magisterId ?: 0, nombre = name, color = null)
                                }
                            )
                        }
                        val periods = periodsRes.data.map { p ->
                            PeriodSimpleDto(id = p.id, numero = p.numero, anio = p.anio)
                        }
                        val rooms = roomsRes.data.map { r ->
                            ClaseRoomSimpleDto(id = r.id, name = r.name, location = r.location, capacity = r.capacity)
                        }
                        _uiState.update { it.copy(resources = ClaseResourcesDto(courses = courses, periods = periods, rooms = rooms)) }
                    } else {
                        _uiState.update { it.copy(error = resourcesResult.message) }
                    }
                }
                is Result.Loading -> {}
            }

            if (claseId != null) {
                when (val claseResult = claseRepository.getClase(claseId)) {
                    is Result.Success -> prefillFromClase(claseResult.data)
                    is Result.Error -> _uiState.update { it.copy(error = claseResult.message) }
                    is Result.Loading -> {}
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun prefillFromClase(clase: Clase) {
        _uiState.update {
            it.copy(
                selectedCourseId = clase.courseId,
                selectedPeriodId = clase.periodId,
                encargado = clase.encargado ?: "",
                roomId = clase.roomId,
                urlZoom = clase.urlZoom ?: ""
            )
        }
    }

    fun setSelectedMagister(name: String?) {
        _uiState.update { it.copy(selectedMagister = name) }
    }

    fun setCourseId(id: Int?) { _uiState.update { it.copy(selectedCourseId = id) } }
    fun setPeriodId(id: Int?) { _uiState.update { it.copy(selectedPeriodId = id) } }
    fun setEncargado(value: String) { _uiState.update { it.copy(encargado = value) } }
    fun setRoomId(id: Int?) { _uiState.update { it.copy(roomId = id) } }
    fun setUrlZoom(value: String) { _uiState.update { it.copy(urlZoom = value) } }
    fun setNumSesiones(n: Int) { _uiState.update { it.copy(numSesiones = n) } }
    fun setFechaInicio(value: String) { _uiState.update { it.copy(fechaInicio = value) } }
    fun setDiasSemana(values: Set<String>) { _uiState.update { it.copy(diasSemana = values) } }

    fun setSesiones(list: List<SessionDraft>) { _uiState.update { it.copy(sesiones = list) } }

    fun generateSesionesFromConfig() {
        val state = _uiState.value
        if (state.numSesiones <= 0 || state.fechaInicio.isBlank() || state.diasSemana.isEmpty()) return

        // Mapping: Viernes=5, Sábado=6 (Java DayOfWeek: 1=Mon..7=Sun)
        val targetDays = state.diasSemana.mapNotNull {
            when (it) {
                "Viernes" -> java.time.DayOfWeek.FRIDAY
                "Sábado" -> java.time.DayOfWeek.SATURDAY
                else -> null
            }
        }.sortedBy { it.value }

        val start = try { java.time.LocalDate.parse(state.fechaInicio) } catch (e: Exception) { null }
        if (start == null) return

        val result = mutableListOf<SessionDraft>()
        var cursor: java.time.LocalDate = start
        var generated = 0
        while (generated < state.numSesiones) {
            if (targetDays.contains(cursor.dayOfWeek)) {
                val diaNombre = when (cursor.dayOfWeek) {
                    java.time.DayOfWeek.FRIDAY -> "Viernes"
                    java.time.DayOfWeek.SATURDAY -> "Sábado"
                    else -> cursor.dayOfWeek.name
                }
                val numero = generated + 1
                val defaults = if (diaNombre == "Viernes")
                    Triple("18:30", "21:30", "online") else Triple("09:00", "14:00", "hibrida")

                result.add(
                    SessionDraft(
                        fecha = cursor.toString(),
                        dia = diaNombre,
                        numero = numero,
                        horaInicio = defaults.first,
                        horaFin = defaults.second,
                        tipoSesion = defaults.third,
                        roomId = null,
                        grabacionUrl = null,
                        observaciones = null
                    )
                )
                generated++
            }
            cursor = cursor.plusDays(1)
        }
        setSesiones(result)
    }

    fun validateGeneral(): Boolean {
        val s = _uiState.value
        val ok = s.selectedCourseId != null && s.selectedPeriodId != null && s.encargado.isNotBlank()
        if (!ok) _uiState.update { it.copy(error = "Completa Programa, Asignatura, Período y Encargado.") }
        return ok
    }

    fun validateConfig(): Boolean {
        val s = _uiState.value
        val ok = s.numSesiones > 0 && s.fechaInicio.isNotBlank() && s.diasSemana.isNotEmpty()
        if (!ok) _uiState.update { it.copy(error = "Configura número de sesiones, fecha de inicio y días.") }
        return ok
    }

    fun validateSesiones(): Boolean {
        val list = _uiState.value.sesiones
        val ok = list.isNotEmpty() && list.all { ses ->
            val timesOk = ses.horaInicio.isNotBlank() && ses.horaFin.isNotBlank() && ses.horaInicio < ses.horaFin
            val modalityOk = !ses.tipoSesion.isNullOrBlank()
            // If online -> Zoom suggested; if presencial/hibrida -> room optional (strict requirement left flexible)
            timesOk && modalityOk
        }
        if (!ok) _uiState.update { it.copy(error = "Revisa horarios y modalidad de cada sesión.") }
        return ok
    }

    fun submit(onSuccess: () -> Unit) {
        val state = _uiState.value
        val courseId = state.selectedCourseId
        val periodId = state.selectedPeriodId
        if (courseId == null || periodId == null || state.encargado.isBlank()) {
            _uiState.update { it.copy(error = "Faltan datos obligatorios") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = if (state.isEditing) {
                // For editing we need an id; not stored in state here. In a full impl we'd carry claseId.
                // Skipping edit API call in this minimal wizard.
                Result.Error("Edición no implementada")
            } else {
                claseRepository.createClase(
                    com.example.postgradofen.data.remote.dto.ClaseCreateRequest(
                        courseId = courseId,
                        tipo = "Clase",
                        periodId = periodId,
                        roomId = state.roomId,
                        urlZoom = state.urlZoom.ifBlank { null },
                        encargado = state.encargado
                    )
                )
            }

            when (result) {
                is Result.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                }
                is Result.Loading -> {}
            }
        }
    }
}


