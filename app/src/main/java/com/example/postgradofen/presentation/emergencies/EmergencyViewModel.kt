package com.example.postgradofen.presentation.emergencies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.EmergencyRepository
import com.example.postgradofen.domain.model.Emergency
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    private val emergencyRepository: EmergencyRepository
) : ViewModel() {

    private val _emergencyState = MutableStateFlow(EmergencyState())
    val emergencyState: StateFlow<EmergencyState> = _emergencyState.asStateFlow()

    init {
        loadEmergencies()
        loadActiveEmergency()
    }

    fun loadEmergencies() {
        viewModelScope.launch {
            _emergencyState.update { it.copy(isLoading = true, error = null) }

            when (val result = emergencyRepository.getEmergencies()) {
                is Result.Success -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            emergencies = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _emergencyState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadActiveEmergency() {
        viewModelScope.launch {
            when (val result = emergencyRepository.getActiveEmergency()) {
                is Result.Success -> {
                    _emergencyState.update {
                        it.copy(activeEmergency = result.data)
                    }
                }
                is Result.Error -> {
                    // No mostrar error si no hay emergencia activa
                }
                is Result.Loading -> { }
            }
        }
    }

    fun createEmergency(title: String, message: String) {
        viewModelScope.launch {
            _emergencyState.update { it.copy(isLoading = true, error = null) }

            when (val result = emergencyRepository.createEmergency(title, message)) {
                is Result.Success -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadEmergencies()
                    loadActiveEmergency()
                }
                is Result.Error -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _emergencyState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun updateEmergency(id: Int, title: String, message: String) {
        viewModelScope.launch {
            _emergencyState.update { it.copy(isLoading = true, error = null) }

            when (val result = emergencyRepository.updateEmergency(id, title, message)) {
                is Result.Success -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadEmergencies()
                    loadActiveEmergency()
                }
                is Result.Error -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _emergencyState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun deactivateEmergency(id: Int) {
        viewModelScope.launch {
            _emergencyState.update { it.copy(isLoading = true, error = null) }

            when (val result = emergencyRepository.deactivateEmergency(id)) {
                is Result.Success -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadEmergencies()
                    loadActiveEmergency()
                }
                is Result.Error -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _emergencyState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun deleteEmergency(id: Int) {
        viewModelScope.launch {
            _emergencyState.update { it.copy(isLoading = true, error = null) }

            when (val result = emergencyRepository.deleteEmergency(id)) {
                is Result.Success -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    loadEmergencies()
                    loadActiveEmergency()
                }
                is Result.Error -> {
                    _emergencyState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _emergencyState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun refresh() {
        loadEmergencies()
        loadActiveEmergency()
    }

    fun clearError() {
        _emergencyState.update { it.copy(error = null) }
    }
}

data class EmergencyState(
    val isLoading: Boolean = false,
    val emergencies: List<Emergency> = emptyList(),
    val activeEmergency: Emergency? = null,
    val error: String? = null
)

