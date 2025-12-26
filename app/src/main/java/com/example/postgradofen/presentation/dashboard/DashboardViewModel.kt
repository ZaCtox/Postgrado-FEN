package com.example.postgradofen.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.DashboardStats
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.domain.model.Analytics
import com.example.postgradofen.domain.repository.AuthRepository
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _dashboardState = MutableStateFlow(DashboardUiState())
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            _dashboardState.update { it.copy(isLoading = true, error = null) }
            
            try {
                // Cargar estadísticas analíticas, dashboard básico y novedades en paralelo
                val analyticsResult = authRepository.getAnalytics()
                val statsResult = authRepository.getDashboardStats()
                val novedadesResult = publicRepository.getPublicNovedades()
                
                val analytics = if (analyticsResult is Result.Success) analyticsResult.data else null
                val stats = if (statsResult is Result.Success) statsResult.data else null
                val novedades = if (novedadesResult is Result.Success) novedadesResult.data else emptyList()
                
                _dashboardState.update { 
                    it.copy(
                        isLoading = false,
                        analytics = analytics,
                        stats = stats,
                        novedades = novedades,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _dashboardState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }
    
    fun refresh() {
        loadDashboardData()
    }
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val analytics: Analytics? = null,
    val stats: DashboardStats? = null,
    val novedades: List<Novedad> = emptyList(),
    val error: String? = null
)
