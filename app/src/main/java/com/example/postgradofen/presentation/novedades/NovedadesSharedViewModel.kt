package com.example.postgradofen.presentation.novedades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NovedadesSharedViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _novedades = MutableStateFlow<List<Novedad>>(emptyList())
    val novedades: StateFlow<List<Novedad>> = _novedades.asStateFlow()
    
    private val _selectedNovedad = MutableStateFlow<Novedad?>(null)
    val selectedNovedad: StateFlow<Novedad?> = _selectedNovedad.asStateFlow()
    
    init {
        loadNovedades()
    }
    
    private fun loadNovedades() {
        viewModelScope.launch {
            when (val result = publicRepository.getPublicNovedades()) {
                is Result.Success -> {
                    _novedades.value = result.data
                }
                is Result.Error -> {
                    // Manejar error si es necesario
                }
                is Result.Loading -> {
                    // Manejar loading si es necesario
                }
            }
        }
    }
    
    fun selectNovedad(novedadId: Int) {
        val novedad = _novedades.value.find { it.id == novedadId }
        _selectedNovedad.value = novedad
    }
    
    fun clearSelection() {
        _selectedNovedad.value = null
    }
    
    fun getNovedadById(id: Int): Novedad? {
        return _novedades.value.find { it.id == id }
    }
}
