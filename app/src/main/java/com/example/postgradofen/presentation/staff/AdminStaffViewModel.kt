package com.example.postgradofen.presentation.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.StaffRepository
import com.example.postgradofen.domain.model.Staff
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
class AdminStaffViewModel @Inject constructor(
    private val staffRepository: StaffRepository
) : ViewModel() {

    private val _staffState = MutableStateFlow(AdminStaffState())
    val staffState: StateFlow<AdminStaffState> = _staffState.asStateFlow()

    init {
        loadStaff()
    }

    fun loadStaff(search: String? = null, cargo: String? = null) {
        viewModelScope.launch {
            _staffState.update { it.copy(isLoading = true, error = null) }

            when (val result = staffRepository.getStaff(search, cargo)) {
                is Result.Success -> {
                    _staffState.update {
                        it.copy(
                            isLoading = false,
                            staff = result.data,
                            allStaff = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _staffState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _staffState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun createStaffMember(
        nombre: String,
        cargo: String,
        telefono: String?,
        anexo: String?,
        email: String?,
        fotoFile: File?,
        avatarColor: String?
    ) {
        viewModelScope.launch {
            _staffState.update { it.copy(isCreating = true, error = null) }

            when (val result = staffRepository.createStaffMember(
                nombre, cargo, telefono, anexo, email, fotoFile, avatarColor
            )) {
                is Result.Success -> {
                    _staffState.update { it.copy(isCreating = false) }
                    loadStaff()
                }
                is Result.Error -> {
                    _staffState.update {
                        it.copy(
                            isCreating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun updateStaffMember(
        id: Int,
        nombre: String,
        cargo: String,
        telefono: String?,
        anexo: String?,
        email: String?,
        fotoFile: File?,
        avatarColor: String?
    ) {
        viewModelScope.launch {
            _staffState.update { it.copy(isUpdating = true, error = null) }

            when (val result = staffRepository.updateStaffMember(
                id, nombre, cargo, telefono, anexo, email, fotoFile, avatarColor
            )) {
                is Result.Success -> {
                    _staffState.update { it.copy(isUpdating = false) }
                    loadStaff()
                }
                is Result.Error -> {
                    _staffState.update {
                        it.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun deleteStaffMember(id: Int) {
        viewModelScope.launch {
            _staffState.update { it.copy(isDeleting = true, error = null) }

            when (val result = staffRepository.deleteStaffMember(id)) {
                is Result.Success -> {
                    _staffState.update { it.copy(isDeleting = false) }
                    loadStaff()
                }
                is Result.Error -> {
                    _staffState.update {
                        it.copy(
                            isDeleting = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun setSearchQuery(query: String) {
        _staffState.update { currentState ->
            val filteredStaff = currentState.allStaff.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                it.cargo.contains(query, ignoreCase = true) ||
                it.email?.contains(query, ignoreCase = true) ?: false
            }
            currentState.copy(searchQuery = query, staff = filteredStaff)
        }
    }

    fun setCargoFilter(cargo: String?) {
        _staffState.update { it.copy(selectedCargo = cargo) }
        loadStaff(cargo = cargo)
    }

    fun refresh() {
        loadStaff()
    }

    fun clearError() {
        _staffState.update { it.copy(error = null) }
    }
}

data class AdminStaffState(
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val staff: List<Staff> = emptyList(),
    val allStaff: List<Staff> = emptyList(), // Para filtros locales
    val searchQuery: String = "",
    val selectedCargo: String? = null,
    val error: String? = null
)
