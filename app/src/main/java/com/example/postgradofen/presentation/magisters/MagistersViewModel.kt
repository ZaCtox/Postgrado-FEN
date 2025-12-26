package com.example.postgradofen.presentation.magisters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class MagistersCrudState(
    val isLoading: Boolean = false,
    val magisters: List<Magister> = emptyList(),
    val error: String? = null,
    val selectedMagister: Magister? = null,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val operationSuccess: Boolean = false,
    val operationMessage: String? = null,
    val anioIngreso: Int? = null,
    val availableYears: List<Int> = emptyList(),
    val isLoadingYears: Boolean = false
)

@HiltViewModel
class MagistersCrudViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val savedStateHandle: androidx.lifecycle.SavedStateHandle
) : ViewModel() {

    private val _magistersState = MutableStateFlow(MagistersCrudState())
    val magistersState: StateFlow<MagistersCrudState> = _magistersState.asStateFlow()

    init {
        // Cargar años primero
        viewModelScope.launch {
            _magistersState.update { it.copy(isLoadingYears = true) }
            
            when (val result = authRepository.getAvailableYears()) {
                is Result.Success -> {
                    val years = result.data
                    _magistersState.update {
                        it.copy(
                            isLoadingYears = false,
                            availableYears = years
                        )
                    }
                    
                    // Restaurar el filtro de año si existe, si no, usar el más reciente
                    val savedAnioIngreso = savedStateHandle.get<Int?>("anio_ingreso")
                    val defaultYear = savedAnioIngreso ?: years.maxOrNull()
                    
                    if (defaultYear != null) {
                        _magistersState.update { it.copy(anioIngreso = defaultYear) }
                        loadMagisters(defaultYear)
                    } else {
                        loadMagisters(null)
                    }
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isLoadingYears = false,
                            error = result.message
                        )
                    }
                    // Cargar magísteres de todos modos
                    loadMagisters(null)
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isLoadingYears = true) }
                }
            }
        }
    }
    
    fun loadAvailableYears() {
        viewModelScope.launch {
            _magistersState.update { it.copy(isLoadingYears = true) }
            
            when (val result = authRepository.getAvailableYears()) {
                is Result.Success -> {
                    _magistersState.update {
                        it.copy(
                            isLoadingYears = false,
                            availableYears = result.data
                        )
                    }
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isLoadingYears = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isLoadingYears = true) }
                }
            }
        }
    }

    fun loadMagisters(anioIngreso: Int? = null) {
        viewModelScope.launch {
            _magistersState.update { it.copy(isLoading = true, error = null, anioIngreso = anioIngreso) }
            
            when (val result = authRepository.getMagisters(anioIngreso)) {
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
    
    fun setAnioIngresoFilter(anio: Int?) {
        // Guardar en SavedStateHandle para persistir entre navegaciones
        savedStateHandle["anio_ingreso"] = anio
        _magistersState.update { it.copy(anioIngreso = anio) }
        loadMagisters(anio)
    }
    
    fun loadMagisterDetail(magisterId: Int, anioIngreso: Int?) {
        viewModelScope.launch {
            android.util.Log.d("MagistersCrudVM", "loadMagisterDetail: id=$magisterId, anioIngreso=$anioIngreso")
            when (val result = authRepository.getMagister(magisterId, anioIngreso)) {
                is Result.Success -> {
                    android.util.Log.d("MagistersCrudVM", "loadMagisterDetail SUCCESS: courses=${result.data.courses.size}, sct=${result.data.courses.sumOf { it.sct ?: 0 }}")
                    // Actualizar el magíster en la lista
                    _magistersState.update { currentState ->
                        val updatedList = currentState.magisters.map { magister ->
                            if (magister.id == magisterId) {
                                result.data
                            } else {
                                magister
                            }
                        }
                        currentState.copy(
                            magisters = updatedList,
                            selectedMagister = result.data
                        )
                    }
                }
                is Result.Error -> {
                    android.util.Log.e("MagistersCrudVM", "loadMagisterDetail ERROR: ${result.message}")
                    _magistersState.update {
                        it.copy(error = result.message)
                    }
                }
                is Result.Loading -> {
                    // No hacemos nada en loading para evitar conflictos
                }
            }
        }
    }

    fun selectMagister(magister: Magister) {
        _magistersState.update { it.copy(selectedMagister = magister) }
    }

    fun clearSelection() {
        _magistersState.update { it.copy(selectedMagister = null) }
    }

    fun createMagister(
        nombre: String,
        color: String,
        encargado: String? = null,
        asistente: String? = null,
        telefono: String? = null,
        anexo: String? = null,
        correo: String? = null
    ) {
        viewModelScope.launch {
            _magistersState.update {
                it.copy(
                    isCreating = true,
                    operationSuccess = false,
                    operationMessage = null
                )
            }
            
            when (val result = authRepository.createMagister(
                nombre = nombre,
                color = color,
                encargado = encargado,
                asistente = asistente,
                telefono = telefono,
                anexo = anexo,
                correo = correo
            )) {
                is Result.Success -> {
                    _magistersState.update {
                        it.copy(
                            isCreating = false,
                            operationSuccess = true,
                            operationMessage = "Magíster creado exitosamente"
                        )
                    }
                    loadMagisters() // Recargar la lista
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isCreating = false,
                            operationSuccess = false,
                            operationMessage = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun updateMagister(
        id: Int,
        nombre: String? = null,
        color: String? = null,
        encargado: String? = null,
        asistente: String? = null,
        telefono: String? = null,
        anexo: String? = null,
        correo: String? = null
    ) {
        viewModelScope.launch {
            _magistersState.update {
                it.copy(
                    isUpdating = true,
                    operationSuccess = false,
                    operationMessage = null
                )
            }
            
            when (val result = authRepository.updateMagister(
                id = id,
                nombre = nombre,
                color = color,
                encargado = encargado,
                asistente = asistente,
                telefono = telefono,
                anexo = anexo,
                correo = correo
            )) {
                is Result.Success -> {
                    _magistersState.update {
                        it.copy(
                            isUpdating = false,
                            operationSuccess = true,
                            operationMessage = "Magíster actualizado exitosamente"
                        )
                    }
                    loadMagisters() // Recargar la lista
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isUpdating = false,
                            operationSuccess = false,
                            operationMessage = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isUpdating = true) }
                }
            }
        }
    }

    fun deleteMagister(id: Int) {
        viewModelScope.launch {
            _magistersState.update {
                it.copy(
                    isDeleting = true,
                    operationSuccess = false,
                    operationMessage = null
                )
            }
            
            when (val result = authRepository.deleteMagister(id)) {
                is Result.Success -> {
                    _magistersState.update {
                        it.copy(
                            isDeleting = false,
                            operationSuccess = true,
                            operationMessage = "Magíster eliminado exitosamente",
                            selectedMagister = null
                        )
                    }
                    loadMagisters() // Recargar la lista
                }
                is Result.Error -> {
                    _magistersState.update {
                        it.copy(
                            isDeleting = false,
                            operationSuccess = false,
                            operationMessage = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _magistersState.update { it.copy(isDeleting = true) }
                }
            }
        }
    }

    fun clearOperationStatus() {
        _magistersState.update {
            it.copy(
                operationSuccess = false,
                operationMessage = null
            )
        }
    }
}
