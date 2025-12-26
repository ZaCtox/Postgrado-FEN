package com.example.postgradofen.presentation.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Staff
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption {
    NOMBRE_ASC,
    NOMBRE_DESC,
    CARGO_ASC,
    CARGO_DESC
}

data class StaffState(
    val isLoading: Boolean = true,
    val allStaff: List<Staff> = emptyList(),
    val filteredStaff: List<Staff> = emptyList(),
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.NOMBRE_ASC,
    val error: String? = null,
    val selectedStaff: Staff? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class StaffViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _staffState = MutableStateFlow(StaffState())
    val staffState: StateFlow<StaffState> = _staffState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    
    init {
        loadStaff()
        
        // Debounce search query - espera 300ms después de dejar de escribir
        _searchQuery
            .debounce(300)
            .onEach { query ->
                _staffState.update { state ->
                    state.copy(
                        searchQuery = query,
                        filteredStaff = filterAndSort(state.allStaff, query, state.sortOption)
                    )
                }
            }
            .launchIn(viewModelScope)
    }
    
    fun loadStaff() {
        viewModelScope.launch {
            _staffState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = publicRepository.getPublicStaff()) {
                is Result.Success -> {
                    _staffState.update { state ->
                        state.copy(
                            isLoading = false,
                            allStaff = result.data,
                            filteredStaff = filterAndSort(result.data, state.searchQuery, state.sortOption),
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
    
    fun onSearchQueryChange(query: String) {
        // Actualizar solo el query en el estado (UI), el filtrado se hará con debounce
        _staffState.update { it.copy(searchQuery = query) }
        _searchQuery.value = query
    }
    
    fun onSortChange(sortOption: SortOption) {
        _staffState.update { state ->
            state.copy(
                sortOption = sortOption,
                filteredStaff = filterAndSort(state.allStaff, state.searchQuery, sortOption)
            )
        }
    }
    
    fun clearFilters() {
        _staffState.update { state ->
            state.copy(
                searchQuery = "",
                sortOption = SortOption.NOMBRE_ASC,
                filteredStaff = filterAndSort(state.allStaff, "", SortOption.NOMBRE_ASC)
            )
        }
    }
    
    fun selectStaff(staff: Staff) {
        _staffState.update { it.copy(selectedStaff = staff) }
    }
    
    fun clearSelectedStaff() {
        _staffState.update { it.copy(selectedStaff = null) }
    }
    
    private fun filterAndSort(
        staff: List<Staff>,
        query: String,
        sortOption: SortOption
    ): List<Staff> {
        // Filter
        val filtered = if (query.isBlank()) {
            staff
        } else {
            staff.filter { member ->
                member.nombre.contains(query, ignoreCase = true) ||
                member.cargo.contains(query, ignoreCase = true) ||
                member.email?.contains(query, ignoreCase = true) == true
            }
        }
        
        // Sort
        return when (sortOption) {
            SortOption.NOMBRE_ASC -> filtered.sortedBy { it.nombre }
            SortOption.NOMBRE_DESC -> filtered.sortedByDescending { it.nombre }
            SortOption.CARGO_ASC -> filtered.sortedBy { it.cargo }
            SortOption.CARGO_DESC -> filtered.sortedByDescending { it.cargo }
        }
    }
    
    fun refresh() {
        loadStaff()
    }
}
