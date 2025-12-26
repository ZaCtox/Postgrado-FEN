package com.example.postgradofen.presentation.calendar

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.Event
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.domain.model.Room
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class CalendarState(
    val isLoading: Boolean = false,
    val events: List<Event> = emptyList(),
    val filteredEvents: List<Event> = emptyList(),
    val magisters: List<Magister> = emptyList(),
    val rooms: List<Room> = emptyList(),
    val availableYears: List<Int> = emptyList(),
    val selectedMagisterId: Int? = null,
    val selectedRoomId: Int? = null,
    val selectedYear: Int? = null,
    val searchQuery: String = "",
    val error: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val publicRepository: PublicRepository
) : ViewModel() {
    
    private val _calendarState = MutableStateFlow(CalendarState())
    val calendarState: StateFlow<CalendarState> = _calendarState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    
    init {
        loadInitialData()
        
        // Debounce search query
        _searchQuery
            .debounce(300)
            .onEach { query ->
                _calendarState.update { state ->
                    val filtered = filterEvents(state.events, query, state.selectedMagisterId, state.selectedRoomId)
                    state.copy(
                        searchQuery = query,
                        filteredEvents = filtered
                    )
                }
            }
            .launchIn(viewModelScope)
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            Log.d("CalendarViewModel", "🚀 ===== INICIANDO CARGA DE DATOS =====")
            _calendarState.update { it.copy(isLoading = true, error = null) }
            
            // Cargar datos en paralelo
            Log.d("CalendarViewModel", "🔄 Llamando a publicRepository.getPublicEvents()")
            val eventsResult = publicRepository.getPublicEvents()
            Log.d("CalendarViewModel", "📥 Resultado eventos: ${eventsResult.javaClass.simpleName}")
            
            val magistersResult = publicRepository.getPublicMagisters()
            val roomsResult = publicRepository.getPublicRooms()
            val yearsResult = publicRepository.getAvailableYears()
            
            val events = if (eventsResult is Result.Success) {
                Log.d("CalendarViewModel", "✅ Eventos cargados exitosamente: ${eventsResult.data.size} eventos")
                eventsResult.data.take(3).forEachIndexed { index, event ->
                    Log.d("CalendarViewModel", "  [$index] ${event.title} - ${event.start}")
                }
                eventsResult.data
            } else {
                Log.e("CalendarViewModel", "❌ Error al cargar eventos: ${(eventsResult as? Result.Error)?.message}")
                emptyList()
            }
            
            val magisters = if (magistersResult is Result.Success) magistersResult.data else emptyList()
            val rooms = if (roomsResult is Result.Success) roomsResult.data else emptyList()
            val years = if (yearsResult is Result.Success) yearsResult.data else emptyList()
            
            Log.d("CalendarViewModel", "📊 Resumen de datos cargados:")
            Log.d("CalendarViewModel", "  - Eventos: ${events.size}")
            Log.d("CalendarViewModel", "  - Magisters: ${magisters.size}")
            Log.d("CalendarViewModel", "  - Salas: ${rooms.size}")
            Log.d("CalendarViewModel", "  - Años: ${years.size}")
            
            _calendarState.update { 
                it.copy(
                    isLoading = false,
                    events = events,
                    filteredEvents = events,
                    magisters = magisters,
                    rooms = rooms,
                    availableYears = years,
                    error = null
                )
            }
            
            Log.d("CalendarViewModel", "✅ Estado actualizado - filteredEvents: ${events.size}")
            Log.d("CalendarViewModel", "🏁 ===== CARGA DE DATOS COMPLETA =====")
        }
    }
    
    fun loadEvents(start: String? = null, end: String? = null) {
        viewModelScope.launch {
            _calendarState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = publicRepository.getPublicEvents(start, end)) {
                is Result.Success -> {
                    val filtered = filterEvents(result.data, _searchQuery.value, _calendarState.value.selectedMagisterId, _calendarState.value.selectedRoomId)
                    _calendarState.update { 
                        it.copy(
                            isLoading = false,
                            events = result.data,
                            filteredEvents = filtered,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _calendarState.update { 
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _calendarState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun onMagisterSelected(magisterId: Int?) {
        _calendarState.update { state ->
            val filtered = filterEvents(state.events, state.searchQuery, magisterId, state.selectedRoomId)
            state.copy(
                selectedMagisterId = magisterId,
                filteredEvents = filtered
            )
        }
    }
    
    fun onRoomSelected(roomId: Int?) {
        _calendarState.update { state ->
            val filtered = filterEvents(state.events, state.searchQuery, state.selectedMagisterId, roomId)
            state.copy(
                selectedRoomId = roomId,
                filteredEvents = filtered
            )
        }
    }
    
    fun onYearSelected(year: Int?) {
        _calendarState.update { it.copy(selectedYear = year) }
        // Recargar eventos con el año seleccionado
        loadEvents()
    }
    
    fun onSearchQueryChange(query: String) {
        _calendarState.update { it.copy(searchQuery = query) }
        _searchQuery.value = query
    }
    
    private fun filterEvents(
        events: List<Event>, 
        query: String, 
        magisterId: Int?, 
        roomId: Int?
    ): List<Event> {
        return events.filter { event ->
            val matchesQuery = query.isEmpty() || 
                event.title.contains(query, ignoreCase = true) ||
                (event.description?.contains(query, ignoreCase = true) == true) ||
                (event.magister?.name?.contains(query, ignoreCase = true) == true) ||
                (event.room?.name?.contains(query, ignoreCase = true) == true)
            
            val matchesMagister = magisterId == null || event.magister?.id == magisterId
            val matchesRoom = roomId == null || event.room?.id == roomId
            
            matchesQuery && matchesMagister && matchesRoom
        }
    }
    
    fun refresh() {
        loadInitialData()
    }
    
    fun clearFilters() {
        _calendarState.update { state ->
            val filtered = filterEvents(state.events, "", null, null)
            state.copy(
                selectedMagisterId = null,
                selectedRoomId = null,
                selectedYear = null,
                searchQuery = "",
                filteredEvents = filtered
            )
        }
        _searchQuery.value = ""
    }
}

