package com.example.postgradofen.presentation.dailyreports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.DailyReportRepository
import com.example.postgradofen.domain.model.DailyReport
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DailyReportsViewModel @Inject constructor(
    private val dailyReportRepository: DailyReportRepository
) : ViewModel() {

    private val _reportsState = MutableStateFlow(DailyReportsState())
    val reportsState: StateFlow<DailyReportsState> = _reportsState.asStateFlow()

    init {
        loadReports()
    }

    fun loadReports(
        fechaDesde: String? = null,
        fechaHasta: String? = null,
        escalaMin: Int? = null,
        escalaMax: Int? = null
    ) {
        viewModelScope.launch {
            _reportsState.update { it.copy(isLoading = true, error = null) }

            when (val result = dailyReportRepository.getDailyReports(
                fechaDesde = fechaDesde,
                fechaHasta = fechaHasta,
                escalaMin = escalaMin,
                escalaMax = escalaMax
            )) {
                is Result.Success -> {
                    _reportsState.update {
                        it.copy(
                            isLoading = false,
                            reports = result.data,
                            allReports = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _reportsState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _reportsState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _reportsState.update { currentState ->
            val filteredReports = currentState.allReports.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.summary?.contains(query, ignoreCase = true) ?: false ||
                it.userName?.contains(query, ignoreCase = true) ?: false
            }
            currentState.copy(searchQuery = query, reports = filteredReports)
        }
    }

    fun refresh() {
        loadReports()
    }

    fun clearError() {
        _reportsState.update { it.copy(error = null) }
    }
}

data class DailyReportsState(
    val isLoading: Boolean = false,
    val reports: List<DailyReport> = emptyList(),
    val allReports: List<DailyReport> = emptyList(),
    val searchQuery: String = "",
    val error: String? = null
)
