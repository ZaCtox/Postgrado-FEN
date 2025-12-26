package com.example.postgradofen.presentation.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.PublicRepositoryImpl
import com.example.postgradofen.domain.model.Room
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublicRoomViewModel @Inject constructor(
    private val publicRepository: PublicRepositoryImpl
) : ViewModel() {
    
    private val _roomState = MutableStateFlow(PublicRoomState())
    val roomState: StateFlow<PublicRoomState> = _roomState.asStateFlow()
    
    init {
        loadRooms()
    }
    
    fun loadRooms() {
        viewModelScope.launch {
            _roomState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = publicRepository.getPublicRooms()) {
                is Result.Success -> {
                    _roomState.update { 
                        it.copy(
                            isLoading = false,
                            rooms = result.data,
                            allRooms = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _roomState.update { 
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _roomState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun setSearchQuery(query: String) {
        _roomState.update { it.copy(searchQuery = query) }
        // Filtrar localmente las salas
        val filteredRooms = if (query.isBlank()) {
            _roomState.value.allRooms
        } else {
            _roomState.value.allRooms.filter { room ->
                room.name.contains(query, ignoreCase = true) ||
                room.location.contains(query, ignoreCase = true)
            }
        }
        _roomState.update { it.copy(rooms = filteredRooms) }
    }
    
    fun refresh() {
        loadRooms()
    }
    
    fun clearError() {
        _roomState.update { it.copy(error = null) }
    }
}

data class PublicRoomState(
    val isLoading: Boolean = false,
    val rooms: List<Room> = emptyList(),
    val allRooms: List<Room> = emptyList(), // Para filtrado local
    val error: String? = null,
    val searchQuery: String = ""
)
