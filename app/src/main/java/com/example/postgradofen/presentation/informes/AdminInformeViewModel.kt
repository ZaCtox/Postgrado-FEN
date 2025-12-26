package com.example.postgradofen.presentation.informes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.remote.dto.InformeResourcesDto
import com.example.postgradofen.data.repository.InformeRepository
import com.example.postgradofen.domain.model.Informe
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
class AdminInformeViewModel @Inject constructor(
    private val informeRepository: InformeRepository
) : ViewModel() {

    private val _informeState = MutableStateFlow(AdminInformeState())
    val informeState: StateFlow<AdminInformeState> = _informeState.asStateFlow()

    init {
        loadInformes()
        loadResources()
    }

    fun loadInformes(
        search: String? = null,
        tipo: String? = null,
        magisterId: Int? = null
    ) {
        viewModelScope.launch {
            _informeState.update { it.copy(isLoading = true, error = null) }

            when (val result = informeRepository.getInformes(search, tipo, magisterId)) {
                is Result.Success -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            informes = result.data,
                            allInformes = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _informeState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadResources() {
        viewModelScope.launch {
            android.util.Log.d("AdminInformeVM", "🔄 Cargando recursos de informes...")
            when (val result = informeRepository.getInformeResources()) {
                is Result.Success -> {
                    android.util.Log.d("AdminInformeVM", "✅ Recursos cargados exitosamente")
                    android.util.Log.d("AdminInformeVM", "📋 Tipos: ${result.data.tipos}")
                    android.util.Log.d("AdminInformeVM", "🎓 Magisters: ${result.data.magisters.size} programas")
                    result.data.magisters.forEach { 
                        android.util.Log.d("AdminInformeVM", "  - ${it.name} (ID: ${it.id})")
                    }
                    _informeState.update {
                        it.copy(resources = result.data)
                    }
                }
                is Result.Error -> {
                    android.util.Log.e("AdminInformeVM", "❌ Error al cargar recursos: ${result.message}")
                    println("Error al cargar recursos: ${result.message}")
                }
                is Result.Loading -> { 
                    android.util.Log.d("AdminInformeVM", "⏳ Cargando recursos...")
                }
            }
        }
    }

    fun createInforme(
        nombre: String,
        tipo: String,
        magisterId: Int?,
        archivo: File
    ) {
        viewModelScope.launch {
            _informeState.update { it.copy(isLoading = true, error = null) }

            when (val result = informeRepository.createInforme(nombre, tipo, magisterId, archivo)) {
                is Result.Success -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadInformes() // Recargar la lista
                }
                is Result.Error -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _informeState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun updateInforme(
        id: Int,
        nombre: String,
        tipo: String,
        magisterId: Int?,
        archivo: File?
    ) {
        viewModelScope.launch {
            _informeState.update { it.copy(isLoading = true, error = null) }

            when (val result = informeRepository.updateInforme(id, nombre, tipo, magisterId, archivo)) {
                is Result.Success -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadInformes() // Recargar la lista
                }
                is Result.Error -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _informeState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun deleteInforme(id: Int) {
        viewModelScope.launch {
            _informeState.update { it.copy(isLoading = true, error = null) }

            when (val result = informeRepository.deleteInforme(id)) {
                is Result.Success -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadInformes() // Recargar la lista
                }
                is Result.Error -> {
                    _informeState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _informeState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun downloadInforme(id: Int, onSuccess: (ByteArray) -> Unit) {
        viewModelScope.launch {
            _informeState.update { it.copy(isDownloading = true, error = null) }

            when (val result = informeRepository.downloadInforme(id)) {
                is Result.Success -> {
                    _informeState.update { it.copy(isDownloading = false) }
                    onSuccess(result.data)
                }
                is Result.Error -> {
                    _informeState.update {
                        it.copy(
                            isDownloading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _informeState.update { it.copy(isDownloading = true) }
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _informeState.update { currentState ->
            val filteredInformes = currentState.allInformes.filter {
                it.titulo.contains(query, ignoreCase = true) ||
                it.tipo.contains(query, ignoreCase = true) ||
                it.magisterNombre?.contains(query, ignoreCase = true) ?: false
            }
            currentState.copy(searchQuery = query, informes = filteredInformes)
        }
    }

    fun setTipoFilter(tipo: String?) {
        _informeState.update { it.copy(selectedTipo = tipo) }
        loadInformes(tipo = tipo)
    }

    fun setMagisterFilter(magisterId: Int?) {
        _informeState.update { it.copy(selectedMagisterId = magisterId) }
        loadInformes(magisterId = magisterId)
    }

    fun refresh() {
        loadInformes()
        loadResources()
    }

    fun clearError() {
        _informeState.update { it.copy(error = null) }
    }
}

data class AdminInformeState(
    val isLoading: Boolean = false,
    val isDownloading: Boolean = false,
    val informes: List<Informe> = emptyList(),
    val allInformes: List<Informe> = emptyList(),
    val resources: InformeResourcesDto? = null,
    val searchQuery: String = "",
    val selectedTipo: String? = null,
    val selectedMagisterId: Int? = null,
    val error: String? = null
)

