package com.example.postgradofen.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Emergency
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val isLoading: Boolean = false,
    val activeEmergency: Emergency? = null,
    val novedades: List<Novedad> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _homeState = MutableStateFlow(HomeState())
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()
    
    init {
        loadInitialData()
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            Log.d("HomeViewModel", "🔄 Cargando datos iniciales...")
            _homeState.update { it.copy(isLoading = true, error = null) }
            
            // Cargar emergencia activa y novedades en paralelo
            val emergencyResult = publicRepository.getActiveEmergency()
            val novedadesResult = publicRepository.getPublicNovedades()
            
            Log.d("HomeViewModel", "📊 Resultados:")
            Log.d("HomeViewModel", "  - Emergency: ${emergencyResult::class.simpleName}")
            Log.d("HomeViewModel", "  - Novedades: ${novedadesResult::class.simpleName}")
            
            val emergency = if (emergencyResult is Result.Success) emergencyResult.data else null
            val novedades = if (novedadesResult is Result.Success) {
                Log.d("HomeViewModel", "✅ Novedades cargadas: ${novedadesResult.data.size}")
                novedadesResult.data.forEachIndexed { index, novedad ->
                    Log.d("HomeViewModel", "  [$index] ${novedad.titulo} - ${novedad.color}")
                }
                novedadesResult.data
            } else {
                Log.e("HomeViewModel", "❌ Error cargando novedades: ${(novedadesResult as? Result.Error)?.message}")
                emptyList()
            }
            
            _homeState.update { 
                it.copy(
                    isLoading = false,
                    activeEmergency = emergency,
                    novedades = novedades,
                    error = null
                )
            }
            
            Log.d("HomeViewModel", "🏠 Estado actualizado - Novedades: ${_homeState.value.novedades.size}")
        }
    }
    
    fun loadActiveEmergency() {
        viewModelScope.launch {
            when (val result = publicRepository.getActiveEmergency()) {
                is Result.Success -> {
                    _homeState.update { 
                        it.copy(
                            activeEmergency = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _homeState.update { 
                        it.copy(
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _homeState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun loadNovedades() {
        viewModelScope.launch {
            when (val result = publicRepository.getPublicNovedades()) {
                is Result.Success -> {
                    _homeState.update { 
                        it.copy(
                            novedades = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _homeState.update { 
                        it.copy(
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _homeState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun refresh() {
        loadInitialData()
    }
}

