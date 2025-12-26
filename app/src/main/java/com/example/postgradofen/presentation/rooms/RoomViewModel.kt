package com.example.postgradofen.presentation.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.RoomRepository
import com.example.postgradofen.data.remote.dto.RoomCreateRequest
import com.example.postgradofen.data.remote.dto.RoomUpdateRequest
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
class RoomViewModel @Inject constructor(
    private val roomRepository: RoomRepository
) : ViewModel() {
    
    private val _roomState = MutableStateFlow(RoomState())
    val roomState: StateFlow<RoomState> = _roomState.asStateFlow()
    
    init {
        loadRooms()
    }
    
    fun loadRooms(search: String? = null, location: String? = null) {
        viewModelScope.launch {
            _roomState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = roomRepository.getRooms(search, location)) {
                is Result.Success -> {
                    _roomState.update { 
                        it.copy(
                            isLoading = false,
                            rooms = result.data,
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
    
    fun createRoom(room: RoomCreateRequest) {
        viewModelScope.launch {
            _roomState.update { it.copy(isCreating = true, error = null) }
            
            when (val result = roomRepository.createRoom(room)) {
                is Result.Success -> {
                    _roomState.update { 
                        it.copy(
                            isCreating = false,
                            error = null
                        )
                    }
                    loadRooms() // Recargar la lista
                }
                is Result.Error -> {
                    _roomState.update { 
                        it.copy(
                            isCreating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _roomState.update { it.copy(isCreating = true) }
                }
            }
        }
    }
    
    fun updateRoom(id: Int, room: RoomUpdateRequest) {
        viewModelScope.launch {
            _roomState.update { it.copy(isUpdating = true, error = null) }
            
            when (val result = roomRepository.updateRoom(id, room)) {
                is Result.Success -> {
                    _roomState.update { 
                        it.copy(
                            isUpdating = false,
                            error = null
                        )
                    }
                    loadRooms() // Recargar la lista
                }
                is Result.Error -> {
                    _roomState.update { 
                        it.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _roomState.update { it.copy(isUpdating = true) }
                }
            }
        }
    }
    
    fun deleteRoom(id: Int) {
        viewModelScope.launch {
            _roomState.update { it.copy(isDeleting = true, error = null) }
            
            when (val result = roomRepository.deleteRoom(id)) {
                is Result.Success -> {
                    _roomState.update { 
                        it.copy(
                            isDeleting = false,
                            error = null
                        )
                    }
                    loadRooms() // Recargar la lista
                }
                is Result.Error -> {
                    _roomState.update { 
                        it.copy(
                            isDeleting = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _roomState.update { it.copy(isDeleting = true) }
                }
            }
        }
    }
    
    fun refresh() {
        loadRooms()
    }
    
    fun clearError() {
        _roomState.update { it.copy(error = null) }
    }
    
    fun setSearchQuery(query: String) {
        _roomState.update { it.copy(searchQuery = query) }
        loadRooms(search = query)
    }
    
    fun getRoomDetail(id: Int) {
        viewModelScope.launch {
            _roomState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = roomRepository.getRoom(id)) {
                is Result.Success -> {
                    _roomState.update { 
                        it.copy(
                            isLoading = false,
                            selectedRoom = result.data,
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
}

data class RoomState(
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val rooms: List<Room> = emptyList(),
    val selectedRoom: Room? = null,
    val error: String? = null,
    val searchQuery: String = ""
)
