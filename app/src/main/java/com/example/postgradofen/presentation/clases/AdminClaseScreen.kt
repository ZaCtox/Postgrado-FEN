package com.example.postgradofen.presentation.clases

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Clase
import com.example.postgradofen.presentation.common.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminClaseScreen(
    viewModel: AdminClaseViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onNavigateToWizard: () -> Unit = {}
) {
    val claseState by viewModel.claseState.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var claseToEdit by remember { mutableStateOf<Clase?>(null) }
    var claseToDelete by remember { mutableStateOf<Clase?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(claseState.error) {
        claseState.error?.let {
            viewModel.clearError()
        }
    }

    // Obtener el padding de la barra de estado
    val view = LocalView.current
    val statusBarHeight = remember {
        ViewCompat.getRootWindowInsets(view)
            ?.getInsets(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
    }

    Scaffold(
        topBar = {
            // TopAppBar moderno con gradiente
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp + (statusBarHeight / LocalView.current.resources.displayMetrics.density).dp),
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
                        .padding(top = (statusBarHeight / LocalView.current.resources.displayMetrics.density).dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "Gestión de Clases",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { viewModel.refresh() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToWizard() }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Clase")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.setSearchQuery(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Buscar clases...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            viewModel.setSearchQuery("")
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true
            )

            // Filters
            if (claseState.resources != null) {
                FilterChips(
                    resources = claseState.resources!!,
                    selectedAnio = claseState.selectedAnio,
                    selectedTrimestre = claseState.selectedTrimestre,
                    selectedMagister = claseState.selectedMagister,
                    selectedRoomId = claseState.selectedRoomId,
                    onFilterChange = { anio, trimestre, magister, roomId ->
                        viewModel.setFilters(anio = anio, trimestre = trimestre, magister = magister, roomId = roomId)
                    }
                )
            }

            // Content
            when {
                claseState.isLoading -> {
                    LoadingIndicator()
                }
                claseState.error != null -> {
                    ErrorMessage(
                        message = claseState.error!!,
                        onRetry = { viewModel.loadClases() }
                    )
                }
                claseState.clases.isEmpty() -> {
                    EmptyState(
                        message = "No hay clases registradas",
                        icon = Icons.Default.Class
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = claseState.clases,
                            key = { it.id }
                        ) { clase ->
                            ClaseCard(
                                clase = clase,
                                onEdit = { claseToEdit = clase },
                                onDelete = { claseToDelete = clase }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showCreateDialog) {
        CreateClaseDialog(
            resources = claseState.resources,
            onDismiss = { showCreateDialog = false },
            onCreate = { courseId, tipo, periodId, roomId, urlZoom, encargado ->
                viewModel.createClase(courseId, tipo, periodId, roomId, urlZoom, encargado)
                showCreateDialog = false
            },
            isLoading = claseState.isCreating
        )
    }

    claseToEdit?.let { clase ->
        EditClaseDialog(
            clase = clase,
            resources = claseState.resources,
            onDismiss = { claseToEdit = null },
            onUpdate = { id, courseId, tipo, periodId, roomId, urlZoom, encargado ->
                viewModel.updateClase(id, courseId, tipo, periodId, roomId, urlZoom, encargado)
                claseToEdit = null
            },
            isLoading = claseState.isUpdating
        )
    }

    claseToDelete?.let { clase ->
        DeleteClaseDialog(
            clase = clase,
            onDismiss = { claseToDelete = null },
            onConfirm = {
                viewModel.deleteClase(clase.id)
                claseToDelete = null
            },
            isLoading = claseState.isDeleting
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChips(
    resources: com.example.postgradofen.data.remote.dto.ClaseResourcesDto,
    selectedAnio: Int?,
    selectedTrimestre: Int?,
    selectedMagister: String?,
    selectedRoomId: Int?,
    onFilterChange: (Int?, Int?, String?, Int?) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Año
        item {
            var expandedAnio by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedAnio,
                onExpandedChange = { expandedAnio = !expandedAnio }
            ) {
                FilterChip(
                    onClick = { expandedAnio = true },
                    label = { Text(selectedAnio?.toString() ?: "Año") },
                    selected = selectedAnio != null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnio) }
                )
                ExposedDropdownMenu(
                    expanded = expandedAnio,
                    onDismissRequest = { expandedAnio = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Todos") },
                        onClick = {
                            onFilterChange(null, selectedTrimestre, selectedMagister, selectedRoomId)
                            expandedAnio = false
                        }
                    )
                    resources.periods.map { it.anio }.distinct().sorted().forEach { anio ->
                        DropdownMenuItem(
                            text = { Text(anio.toString()) },
                            onClick = {
                                onFilterChange(anio, selectedTrimestre, selectedMagister, selectedRoomId)
                                expandedAnio = false
                            }
                        )
                    }
                }
            }
        }

        // Trimestre
        item {
            var expandedTrimestre by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedTrimestre,
                onExpandedChange = { expandedTrimestre = !expandedTrimestre }
            ) {
                FilterChip(
                    onClick = { expandedTrimestre = true },
                    label = { Text(selectedTrimestre?.toString() ?: "Trimestre") },
                    selected = selectedTrimestre != null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimestre) }
                )
                ExposedDropdownMenu(
                    expanded = expandedTrimestre,
                    onDismissRequest = { expandedTrimestre = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Todos") },
                        onClick = {
                            onFilterChange(selectedAnio, null, selectedMagister, selectedRoomId)
                            expandedTrimestre = false
                        }
                    )
                    resources.periods.map { it.numero }.distinct().sorted().forEach { trimestre ->
                        DropdownMenuItem(
                            text = { Text(trimestre.toString()) },
                            onClick = {
                                onFilterChange(selectedAnio, trimestre, selectedMagister, selectedRoomId)
                                expandedTrimestre = false
                            }
                        )
                    }
                }
            }
        }

        // Sala
        item {
            var expandedRoom by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedRoom,
                onExpandedChange = { expandedRoom = !expandedRoom }
            ) {
                FilterChip(
                    onClick = { expandedRoom = true },
                    label = { Text(selectedRoomId?.let { id -> resources.rooms.find { it.id == id }?.name } ?: "Sala") },
                    selected = selectedRoomId != null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoom) }
                )
                ExposedDropdownMenu(
                    expanded = expandedRoom,
                    onDismissRequest = { expandedRoom = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Todas") },
                        onClick = {
                            onFilterChange(selectedAnio, selectedTrimestre, selectedMagister, null)
                            expandedRoom = false
                        }
                    )
                    resources.rooms.forEach { room ->
                        DropdownMenuItem(
                            text = { Text(room.name) },
                            onClick = {
                                onFilterChange(selectedAnio, selectedTrimestre, selectedMagister, room.id)
                                expandedRoom = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClaseCard(
    clase: Clase,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val primaryBlue = Color(0xFF1976D2)
    val lightBlue = Color(0xFFE3F2FD)
    
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header con badge de tipo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Badge de tipo (solo si tiene valor y no es "Sin tipo")
                    if (clase.tipo.isNotBlank() && clase.tipo != "Sin tipo") {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = primaryBlue.copy(alpha = 0.1f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = clase.tipo,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = primaryBlue,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    
                    // Curso
                    clase.courseName?.let { courseName ->
                        Text(
                            text = courseName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = if (clase.tipo.isNotBlank() && clase.tipo != "Sin tipo") 4.dp else 0.dp)
                        )
                    }
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Información organizada en cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Card: Período
                if (clase.periodNumber != null && clase.periodYear != null) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = lightBlue,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 100.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = primaryBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "T${clase.periodNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = clase.periodYear.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = primaryBlue
                            )
                        }
                    }
                }

                // Card: Sala
                clase.roomName?.let { roomName ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = lightBlue,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 100.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MeetingRoom,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = primaryBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = roomName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = primaryBlue,
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            // Espacio adicional para mantener altura uniforme
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }

                // Card: Sesiones
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = lightBlue,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 100.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = primaryBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${clase.sesiones.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue
                        )
                        Text(
                            text = if (clase.sesiones.size == 1) "sesión" else "sesiones",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Información adicional
            Spacer(modifier = Modifier.height(12.dp))
            
            // Magister
            clase.magisterName?.let { magisterName ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = magisterName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Encargado
            clase.encargado?.let { encargado ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Encargado: $encargado",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Badge de Zoom (con colores azules consistentes)
            clase.urlZoom?.let { urlZoom ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = lightBlue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, primaryBlue.copy(alpha = 0.3f), MaterialTheme.shapes.small)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoCall,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = primaryBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Zoom disponible",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = primaryBlue
                        )
                    }
                }
            }
        }
    }
}


