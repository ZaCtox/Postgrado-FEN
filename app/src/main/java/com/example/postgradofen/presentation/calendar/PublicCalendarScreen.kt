package com.example.postgradofen.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import android.util.Log
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Event
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.domain.model.Room
import com.example.postgradofen.presentation.common.components.AppCard
import com.example.postgradofen.presentation.common.components.EmptyState
import com.example.postgradofen.presentation.common.components.ErrorMessage
import com.example.postgradofen.presentation.common.components.LoadingIndicator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicCalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val calendarState by viewModel.calendarState.collectAsState()
    var selectedEvent by remember { mutableStateOf<Event?>(null) }
    var currentWeek by remember { mutableStateOf(getCurrentWeek()) }
    var showFiltersModal by remember { mutableStateOf(false) }
    var sortOrder by remember { mutableStateOf("hora") }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedTrimester by remember { mutableStateOf<Int?>(null) }
    
    // 📊 LOG: Estado del calendario
    LaunchedEffect(calendarState) {
        Log.d("CalendarScreen", "📊 ===== ESTADO DEL CALENDARIO =====")
        Log.d("CalendarScreen", "📊 isLoading: ${calendarState.isLoading}")
        Log.d("CalendarScreen", "📊 error: ${calendarState.error}")
        Log.d("CalendarScreen", "📊 events.size: ${calendarState.events.size}")
        Log.d("CalendarScreen", "📊 filteredEvents.size: ${calendarState.filteredEvents.size}")
        Log.d("CalendarScreen", "📊 magisters.size: ${calendarState.magisters.size}")
        Log.d("CalendarScreen", "📊 rooms.size: ${calendarState.rooms.size}")
        Log.d("CalendarScreen", "📊 availableYears: ${calendarState.availableYears}")
        if (calendarState.events.isNotEmpty()) {
            Log.d("CalendarScreen", "📊 Primeros 3 eventos:")
            calendarState.events.take(3).forEachIndexed { index, event ->
                Log.d("CalendarScreen", "📊   [$index] ${event.title} - ${event.start}")
            }
        }
        Log.d("CalendarScreen", "📊 ================================")
    }
    
    Scaffold(
        topBar = {
            // TopAppBar moderno con gradiente
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF005187),
                                    Color(0xFF1976D2)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Calendario Académico",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Botones de control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón para abrir filtros modal
                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = { showFiltersModal = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filtros",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Filtros",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    
                    // Badge de filtros activos
                    if (calendarState.selectedMagisterId != null || 
                        calendarState.selectedRoomId != null || 
                        calendarState.selectedYear != null ||
                        selectedYear != null ||
                        selectedTrimester != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 8.dp, y = (-4).dp)
                        ) {}
                    }
                }
                
                // Botón para limpiar filtros (solo visible cuando hay filtros activos)
                if (calendarState.selectedMagisterId != null || 
                    calendarState.selectedRoomId != null || 
                    calendarState.selectedYear != null ||
                    selectedYear != null ||
                    selectedTrimester != null) {
                    Button(
                        onClick = { 
                            viewModel.clearFilters()
                            selectedYear = null
                            selectedTrimester = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Limpiar")
                    }
                }
            }
            
            // Navegación de semana
            WeekNavigationSection(
                currentWeek = currentWeek,
                onWeekChanged = { currentWeek = it }
            )
            
            // Contenido principal
            when {
                calendarState.isLoading -> {
                    Log.d("CalendarScreen", "🔄 Mostrando LoadingIndicator")
                    LoadingIndicator()
                }
                calendarState.error != null -> {
                    Log.e("CalendarScreen", "❌ Mostrando Error: ${calendarState.error}")
                    ErrorMessage(
                        message = calendarState.error ?: "Error desconocido",
                        onRetry = { viewModel.refresh() }
                    )
                }
                calendarState.filteredEvents.isEmpty() -> {
                    Log.w("CalendarScreen", "⚠️ Mostrando EmptyState - events: ${calendarState.events.size}, filtered: ${calendarState.filteredEvents.size}")
                    EmptyState(
                        message = if (calendarState.events.isEmpty()) "No hay eventos programados" else "No se encontraron eventos con los filtros aplicados",
                        icon = Icons.Default.Event
                    )
                }
                else -> {
                    Log.d("CalendarScreen", "✅ Mostrando WeekEventsList con ${calendarState.filteredEvents.size} eventos")
                    val sortedEvents = remember(calendarState.filteredEvents, sortOrder) {
                        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        
                        calendarState.filteredEvents.sortedWith { e1, e2 ->
                            when (sortOrder) {
                                "hora" -> {
                                    try {
                                        // Comparar por hora del día
                                        val hour1 = e1.start.substring(11, 19)
                                        val hour2 = e2.start.substring(11, 19)
                                        hour1.compareTo(hour2)
                                    } catch (e: Exception) {
                                        e1.start.compareTo(e2.start)
                                    }
                                }
                                "titulo" -> e1.title.compareTo(e2.title, ignoreCase = true)
                                else -> {
                                    try {
                                        // Por defecto ordenar por fecha y hora completa
                                        val date1 = inputFormat.parse(e1.start)
                                        val date2 = inputFormat.parse(e2.start)
                                        date1?.compareTo(date2 ?: Date()) ?: 0
                                    } catch (e: Exception) {
                                        e1.start.compareTo(e2.start)
                                    }
                                }
                            }
                        }
                    }
                    WeekEventsList(
                        events = sortedEvents,
                        currentWeek = currentWeek,
                        onEventClick = { selectedEvent = it }
                    )
                }
            }
        }
        
        // Dialog de detalles del evento
        selectedEvent?.let { event ->
            EventDetailDialog(
                event = event,
                onDismiss = { selectedEvent = null }
            )
        }
        
        // Modal de filtros
        if (showFiltersModal) {
            FiltersModal(
                magisters = calendarState.magisters,
                rooms = calendarState.rooms,
                availableYears = calendarState.availableYears,
                selectedMagisterId = calendarState.selectedMagisterId,
                selectedRoomId = calendarState.selectedRoomId,
                selectedYear = calendarState.selectedYear,
                selectedYearAcademic = selectedYear,
                selectedTrimester = selectedTrimester,
                onMagisterSelected = viewModel::onMagisterSelected,
                onRoomSelected = viewModel::onRoomSelected,
                onYearSelected = viewModel::onYearSelected,
                onYearAcademicSelected = { selectedYear = it },
                onTrimesterSelected = { selectedTrimester = it },
                onClearFilters = { 
                    viewModel.clearFilters()
                    selectedYear = null
                    selectedTrimester = null
                    showFiltersModal = false
                },
                onDismiss = { showFiltersModal = false }
            )
        }
    }
}

@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit = {}
) {
    AppCard(
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Color indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(80.dp)
                    .background(
                        try {
                            Color(event.backgroundColor.toColorInt())
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        },
                        RoundedCornerShape(2.dp)
                    )
            )
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Título con tipo de evento
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Badge de tipo de evento
                    EventTypeBadge(type = event.type)
                }
                
                // Modalidad
                event.modality?.let { modality ->
                    ModalityBadge(modality = modality)
                }
                
                // Descripción
                event.description?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Información adicional
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    event.room?.let { room ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MeetingRoom,
                                contentDescription = "Sala",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = room.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    event.magister?.let { magister ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Programa",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        Text(
                            text = magister.name,
                            style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                
                // Horario
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Horario",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatEventTime(event.start, event.end),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun EventTypeBadge(type: String?) {
    val (backgroundColor, textColor, text) = when (type) {
        "manual" -> Triple(Color(0xFFE3F2FD), Color(0xFF1976D2), "🚩 Evento")
        "break" -> Triple(Color(0xFFFFF3E0), Color(0xFFF57C00), "☕ Break")
        "clase" -> Triple(Color(0xFFE8F5E8), Color(0xFF2E7D32), "📚 Clase")
        else -> Triple(Color(0xFFF3E5F5), Color(0xFF7B1FA2), "📅 Evento")
    }
    
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ModalityBadge(modality: String) {
    val (backgroundColor, textColor, text) = when (modality.lowercase()) {
        "online" -> Triple(Color(0xFFE3F2FD), Color(0xFF1976D2), "🌐 Online")
        "hibrida" -> Triple(Color(0xFFFFF3E0), Color(0xFFF57C00), "🔄 Híbrida")
        "presencial" -> Triple(Color(0xFFE8F5E8), Color(0xFF2E7D32), "🏫 Presencial")
        else -> Triple(Color(0xFFF3E5F5), Color(0xFF7B1FA2), modality)
    }
    
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun FiltersSection(
    magisters: List<Magister>,
    rooms: List<Room>,
    availableYears: List<Int>,
    selectedMagisterId: Int?,
    selectedRoomId: Int?,
    selectedYear: Int?,
    searchQuery: String,
    onMagisterSelected: (Int?) -> Unit,
    onRoomSelected: (Int?) -> Unit,
    onYearSelected: (Int?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearFilters: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Título y botón limpiar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtros",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                TextButton(onClick = onClearFilters) {
                    Text("Limpiar")
                }
            }
            
            // Búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Buscar eventos...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar"
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Filtros en filas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Filtro de Magíster
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Programa",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    MagisterDropdown(
                        magisters = magisters,
                        selectedId = selectedMagisterId,
                        onSelectionChange = onMagisterSelected
                    )
                }
                
                // Filtro de Sala
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Sala",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RoomDropdown(
                        rooms = rooms,
                        selectedId = selectedRoomId,
                        onSelectionChange = onRoomSelected
                    )
                }
            }
            
            // Filtro de Año
            Column {
                Text(
                    text = "Año de Ingreso",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                YearDropdown(
                    years = availableYears,
                    selectedYear = selectedYear,
                    onSelectionChange = onYearSelected
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MagisterDropdown(
    magisters: List<Magister>,
    selectedId: Int?,
    onSelectionChange: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = magisters.find { it.id == selectedId }?.nombre ?: "Todos los programas",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Todos los programas") },
                onClick = {
                    onSelectionChange(null)
                    expanded = false
                }
            )
            magisters.forEach { magister ->
                DropdownMenuItem(
                    text = { Text(magister.nombre) },
                    onClick = {
                        onSelectionChange(magister.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDropdown(
    rooms: List<Room>,
    selectedId: Int?,
    onSelectionChange: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = rooms.find { it.id == selectedId }?.name ?: "Todas las salas",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Todas las salas") },
                onClick = {
                    onSelectionChange(null)
                    expanded = false
                }
            )
            rooms.forEach { room ->
                DropdownMenuItem(
                    text = { Text(room.name) },
                    onClick = {
                        onSelectionChange(room.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearDropdown(
    years: List<Int>,
    selectedYear: Int?,
    onSelectionChange: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedYear?.toString() ?: "Todos los años",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Todos los años") },
                onClick = {
                    onSelectionChange(null)
                    expanded = false
                }
            )
            years.forEach { year ->
                DropdownMenuItem(
                    text = { Text(year.toString()) },
                    onClick = {
                        onSelectionChange(year)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun EventDetailDialog(
    event: Event,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                // Header con gradiente
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF005187),
                                    Color(0xFF1976D2)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatEventTime(event.start, event.end),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White
                            )
                        }
                    }
                }
                
                // Contenido
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tipo y modalidad
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        EventTypeBadge(type = event.type)
                        event.modality?.let { modality ->
                            ModalityBadge(modality = modality)
                        }
                    }
                    
                    // Descripción
                    event.description?.let { desc ->
                        if (desc.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    
                    HorizontalDivider()
                    
                    // Información detallada en cards
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        event.magister?.let { magister ->
                            ModernInfoCard(
                                icon = Icons.Default.School,
                                label = "Programa",
                                value = magister.name,
                                color = Color(0xFF1976D2)
                            )
                        }
                        
                        event.room?.let { room ->
                            ModernInfoCard(
                                icon = Icons.Default.MeetingRoom,
                                label = "Sala",
                                value = room.name,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        
                        event.profesor?.let { profesor ->
                            ModernInfoCard(
                                icon = Icons.Default.Person,
                                label = "Profesor",
                                value = profesor,
                                color = Color(0xFF7B1FA2)
                            )
                        }
                        
                        event.urlZoom?.let { url ->
                            ModernInfoCard(
                                icon = Icons.Default.VideoCall,
                                label = "Zoom",
                                value = "Enlace disponible",
                                color = Color(0xFFF57C00)
                            )
                        }
                    }
                    
                    // Botón de cerrar
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF005187)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Cerrar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModernInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = color,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ===== NUEVOS COMPONENTES PARA CALENDARIO WEB-LIKE =====

@Composable
fun CalendarFiltersSection(
    magisters: List<Magister>,
    rooms: List<Room>,
    availableYears: List<Int>,
    selectedMagisterId: Int?,
    selectedRoomId: Int?,
    selectedYear: Int?,
    onMagisterSelected: (Int?) -> Unit,
    onRoomSelected: (Int?) -> Unit,
    onYearSelected: (Int?) -> Unit,
    onClearFilters: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 4.dp,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Primera fila: Programa y Año de Ingreso
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Programa
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Programa:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    MagisterDropdown(
                        magisters = magisters,
                        selectedId = selectedMagisterId,
                        onSelectionChange = onMagisterSelected
                    )
                }
                
                // Año de Ingreso
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Año de Ingreso:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    YearDropdown(
                        years = availableYears,
                        selectedYear = selectedYear,
                        onSelectionChange = onYearSelected
                    )
                }
            }
            
            // Segunda fila: Sala, Año, Trimestre
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sala
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sala:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RoomDropdown(
                        rooms = rooms,
                        selectedId = selectedRoomId,
                        onSelectionChange = onRoomSelected
                    )
                }
                
                // Año Académico
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Año:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    YearDropdown(
                        years = listOf(1, 2),
                        selectedYear = null,
                        onSelectionChange = { }
                    )
                }
                
                // Trimestre
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trimestre:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TrimesterDropdown(
                        selectedTrimester = null,
                        onSelectionChange = { }
                    )
                }
                
                // Botón limpiar
                IconButton(
                    onClick = onClearFilters,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Limpiar filtros",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearAcademicDropdown(
    selectedYearAcademic: Int?,
    onSelectionChange: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedYearAcademic?.toString() ?: "Todos",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Todos") },
                onClick = {
                    onSelectionChange(null)
                    expanded = false
                }
            )
            (1..2).forEach { year ->
                DropdownMenuItem(
                    text = { Text("Año $year") },
                    onClick = {
                        onSelectionChange(year)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrimesterDropdown(
    selectedTrimester: Int?,
    onSelectionChange: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedTrimester?.let { "Trimestre $it" } ?: "Todos",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Todos") },
                onClick = {
                    onSelectionChange(null)
                    expanded = false
                }
            )
            (1..6).forEach { trimester ->
                DropdownMenuItem(
                    text = { Text("Trimestre $trimester") },
                    onClick = {
                        onSelectionChange(trimester)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun WeekNavigationSection(
    currentWeek: WeekRange,
    onWeekChanged: (WeekRange) -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botones de navegación
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onWeekChanged(currentWeek.previousWeek()) }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Semana anterior"
                    )
                }
                
                IconButton(
                    onClick = { onWeekChanged(getCurrentWeek()) }
                ) {
                    Text(
                        text = "Hoy",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                IconButton(
                    onClick = { onWeekChanged(currentWeek.nextWeek()) }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Semana siguiente"
                    )
                }
            }
            
            // Rango de fechas
            Text(
                text = currentWeek.formatRange(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun WeekEventsList(
    events: List<Event>,
    currentWeek: WeekRange,
    onEventClick: (Event) -> Unit
) {
    Log.d("WeekEventsList", "🗓️ ===== RENDERIZANDO LISTA SEMANAL =====")
    Log.d("WeekEventsList", "🗓️ Total eventos recibidos: ${events.size}")
    Log.d("WeekEventsList", "🗓️ Semana: ${currentWeek.formatRange()}")
    
    val eventsByDay = events.groupBy { event ->
        try {
            // El formato de la API es "yyyy-MM-dd HH:mm:ss" (con espacio, no con T)
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = inputFormat.parse(event.start)
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            // Fallback: extraer solo la fecha (primeros 10 caracteres)
            event.start.substring(0, 10)
        }
    }
    
    Log.d("WeekEventsList", "🗓️ Eventos agrupados por día: ${eventsByDay.size} días con eventos")
    eventsByDay.forEach { (date, dayEvents) ->
        Log.d("WeekEventsList", "  📅 $date: ${dayEvents.size} eventos")
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mostrar cada día de la semana
        currentWeek.days.forEach { day ->
            val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(day.time)
            val dayEvents = eventsByDay[dayKey] ?: emptyList()
            
            Log.d("WeekEventsList", "🗓️ Renderizando día $dayKey con ${dayEvents.size} eventos")
            
            item {
                DaySection(
                    day = day,
                    events = dayEvents,
                    onEventClick = onEventClick
                )
            }
        }
    }
    
    Log.d("WeekEventsList", "🗓️ ===================================")
}

@Composable
fun DaySection(
    day: Calendar,
    events: List<Event>,
    onEventClick: (Event) -> Unit
) {
    val dayName = SimpleDateFormat("EEEE", Locale("es", "ES")).format(day.time)
    val dayNumber = SimpleDateFormat("d", Locale.getDefault()).format(day.time)
    val monthYear = SimpleDateFormat("MMMM yyyy", Locale("es", "ES")).format(day.time)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (events.isEmpty()) 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header del día
            Text(
                text = dayName.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$dayNumber de $monthYear",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Eventos del día
            if (events.isEmpty()) {
                Text(
                    text = "No hay clases programadas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic
                )
            } else {
                events.forEach { event ->
                    EventListItem(
                        event = event,
                        onClick = { onEventClick(event) }
                    )
                }
            }
        }
    }
}

@Composable
fun EventListItem(
    event: Event,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicador de color
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .background(
                        try {
                            Color(event.backgroundColor.toColorInt())
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        },
                        RoundedCornerShape(2.dp)
                    )
            )
            
            // Hora
            Text(
                text = formatEventTime(event.start, event.end),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(80.dp)
            )
            
            // Contenido del evento
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    event.modality?.let { modality ->
                        ModalityBadge(modality = modality)
                    }
                    
                    event.room?.let { room ->
                        Text(
                            text = room.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ===== CLASES DE DATOS PARA MANEJO DE SEMANAS =====

data class WeekRange(
    val start: Calendar,
    val end: Calendar
) {
    val days: List<Calendar> = generateDays()
    
    private fun generateDays(): List<Calendar> {
        val days = mutableListOf<Calendar>()
        val current = start.clone() as Calendar
        
        while (current <= end) {
            days.add(current.clone() as Calendar)
            current.add(Calendar.DAY_OF_MONTH, 1)
        }
        
        return days
    }
    
    fun previousWeek(): WeekRange {
        val newStart = start.clone() as Calendar
        newStart.add(Calendar.WEEK_OF_YEAR, -1)
        val newEnd = newStart.clone() as Calendar
        newEnd.add(Calendar.DAY_OF_MONTH, 6)
        return WeekRange(newStart, newEnd)
    }
    
    fun nextWeek(): WeekRange {
        val newStart = start.clone() as Calendar
        newStart.add(Calendar.WEEK_OF_YEAR, 1)
        val newEnd = newStart.clone() as Calendar
        newEnd.add(Calendar.DAY_OF_MONTH, 6)
        return WeekRange(newStart, newEnd)
    }
    
    fun formatRange(): String {
        val startFormat = SimpleDateFormat("d MMM", Locale("es", "ES"))
        val endFormat = SimpleDateFormat("d MMM yyyy", Locale("es", "ES"))
        return "${startFormat.format(start.time)} – ${endFormat.format(end.time)}"
    }
}

fun getCurrentWeek(): WeekRange {
    val calendar = Calendar.getInstance()
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val daysFromMonday = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
    
    val start = calendar.clone() as Calendar
    start.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
    start.set(Calendar.HOUR_OF_DAY, 0)
    start.set(Calendar.MINUTE, 0)
    start.set(Calendar.SECOND, 0)
    start.set(Calendar.MILLISECOND, 0)
    
    val end = start.clone() as Calendar
    end.add(Calendar.DAY_OF_MONTH, 6)
    end.set(Calendar.HOUR_OF_DAY, 23)
    end.set(Calendar.MINUTE, 59)
    end.set(Calendar.SECOND, 59)
    
    return WeekRange(start, end)
}

private fun formatEventTime(start: String, end: String): String {
    return try {
        // El formato de la API es "yyyy-MM-dd HH:mm:ss" (con espacio, no con T)
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        
        val startDate = inputFormat.parse(start)
        val endDate = inputFormat.parse(end)
        
        if (startDate != null && endDate != null) {
            "${timeFormat.format(startDate)} - ${timeFormat.format(endDate)}"
        } else {
            "$start - $end"
        }
    } catch (e: Exception) {
        "$start - $end"
    }
}

@Composable
fun FiltersModal(
    magisters: List<Magister>,
    rooms: List<Room>,
    availableYears: List<Int>,
    selectedMagisterId: Int?,
    selectedRoomId: Int?,
    selectedYear: Int?,
    selectedYearAcademic: Int?,
    selectedTrimester: Int?,
    onMagisterSelected: (Int?) -> Unit,
    onRoomSelected: (Int?) -> Unit,
    onYearSelected: (Int?) -> Unit,
    onYearAcademicSelected: (Int?) -> Unit,
    onTrimesterSelected: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header con gradiente
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF005187),
                                    Color(0xFF1976D2)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Filtros de Búsqueda",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White
                            )
                        }
                    }
                }
                
                // Contenido con scroll
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Programa
                    FilterCard(
                        icon = Icons.Default.School,
                        label = "Programa",
                        color = Color(0xFF1976D2)
                    ) {
                        MagisterDropdown(
                            magisters = magisters,
                            selectedId = selectedMagisterId,
                            onSelectionChange = onMagisterSelected
                        )
                    }
                    
                    // Sala
                    FilterCard(
                        icon = Icons.Default.MeetingRoom,
                        label = "Sala",
                        color = Color(0xFF2E7D32)
                    ) {
                        RoomDropdown(
                            rooms = rooms,
                            selectedId = selectedRoomId,
                            onSelectionChange = onRoomSelected
                        )
                    }
                    
                    // Año de Ingreso
                    FilterCard(
                        icon = Icons.Default.DateRange,
                        label = "Año de Ingreso",
                        color = Color(0xFF7B1FA2)
                    ) {
                        YearDropdown(
                            years = availableYears,
                            selectedYear = selectedYear,
                            onSelectionChange = onYearSelected
                        )
                    }
                    
                    // Año Académico
                    FilterCard(
                        icon = Icons.Default.CalendarToday,
                        label = "Año Académico",
                        color = Color(0xFFF57C00)
                    ) {
                        YearAcademicDropdown(
                            selectedYearAcademic = selectedYearAcademic,
                            onSelectionChange = onYearAcademicSelected
                        )
                    }
                    
                    // Trimestre
                    FilterCard(
                        icon = Icons.Default.EventNote,
                        label = "Trimestre",
                        color = Color(0xFFD32F2F)
                    ) {
                        TrimesterDropdown(
                            selectedTrimester = selectedTrimester,
                            onSelectionChange = onTrimesterSelected
                        )
                    }
                    
                    HorizontalDivider()
                    
                    // Botones de acción
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onClearFilters()
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF005187))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color(0xFF005187)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Limpiar",
                                color = Color(0xFF005187),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF005187)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Aplicar",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.1f),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortDropdownButton(
    sortOrder: String,
    onSortChanged: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        Button(
            onClick = { expanded = !expanded },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Icon(
                imageVector = Icons.Default.Sort,
                contentDescription = "Ordenar",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (sortOrder) {
                    "hora" -> "Por Hora"
                    "titulo" -> "Por Título"
                    else -> "Ordenar"
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("🕐 Por Hora") },
                onClick = {
                    onSortChanged("hora")
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("📝 Por Título") },
                onClick = {
                    onSortChanged("titulo")
                    expanded = false
                }
            )
        }
    }
}

