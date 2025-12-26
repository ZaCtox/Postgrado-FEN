package com.example.postgradofen.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.AnalyticsData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val data: AnalyticsData? = null,
    val error: String? = null,
    val selectedMonth: Int = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1,
    val selectedYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val authApiService: AuthApiService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()
    
    init {
        loadAnalytics()
    }
    
    fun loadAnalytics(month: Int? = null, year: Int? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val response = authApiService.getAnalytics(
                    mes = month ?: _uiState.value.selectedMonth,
                    anio = year ?: _uiState.value.selectedYear
                )
                
                if (response.status == "success") {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        data = response.data,
                        selectedMonth = month ?: _uiState.value.selectedMonth,
                        selectedYear = year ?: _uiState.value.selectedYear
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = response.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Error desconocido"
                )
            }
        }
    }
    
    fun setMonth(month: Int) {
        loadAnalytics(month = month, year = _uiState.value.selectedYear)
    }
    
    fun setYear(year: Int) {
        loadAnalytics(month = _uiState.value.selectedMonth, year = year)
    }
    
    fun clearFilters() {
        val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        loadAnalytics(month = currentMonth, year = currentYear)
    }
}
