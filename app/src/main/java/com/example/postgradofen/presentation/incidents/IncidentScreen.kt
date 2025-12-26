package com.example.postgradofen.presentation.incidents

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.postgradofen.data.remote.dto.MagisterBasicDto
import com.example.postgradofen.data.remote.dto.RoomBasicDto
import com.example.postgradofen.domain.model.Incident
import com.example.postgradofen.domain.model.IncidentEstado
import com.example.postgradofen.presentation.common.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentScreen(
    viewModel: IncidentViewModel = hiltViewModel(),
    onNavigateToDetail: (Int) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val incidentState by viewModel.incidentState.collectAsState()
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var incidentToUpdate by remember { mutableStateOf<Incident?>(null) }
    var incidentToDelete by remember { mutableStateOf<Incident?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    // Show error snackbar
    LaunchedEffect(incidentState.error) {
        incidentState.error?.let {
            viewModel.clearError()
        }
    }
    
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Bitácora de Incidencias",
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = mediumBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Incidencia")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            SearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                    viewModel.setSearchQuery(it)
                },
                modifier = Modifier.padding(16.dp)
            )
            
            // Stats summary
            IncidentStatsSummary(
                incidents = incidentState.incidents,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Content
            when {
                incidentState.isLoading -> {
                    LoadingIndicator()
                }
                incidentState.error != null -> {
                    ErrorMessage(
                        message = incidentState.error!!,
                        onRetry = { viewModel.refresh() }
                    )
                }
                incidentState.incidents.isEmpty() -> {
                    EmptyState(
                        message = "No hay incidencias registradas",
                        icon = Icons.Default.ReportProblem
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
                            items = incidentState.incidents,
                            key = { it.id }
                        ) { incident ->
                            IncidentCard(
                                incident = incident,
                                onClick = { onNavigateToDetail(incident.id) },
                                onUpdate = { incidentToUpdate = incident },
                                onDelete = { incidentToDelete = incident }
                            )
                        }
                        
                        // Spacer para el FAB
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
        CreateIncidentDialog(
            rooms = incidentState.rooms,
            magisters = incidentState.magisters,
            onDismiss = { showCreateDialog = false },
            onCreate = { titulo, descripcion, roomId, magisterId, nroTicket, imagen ->
                viewModel.createIncident(titulo, descripcion, roomId, magisterId, nroTicket, imagen)
            }
        )
    }
    
    incidentToUpdate?.let { incident ->
        UpdateIncidentDialog(
            incident = incident,
            onDismiss = { incidentToUpdate = null },
            onUpdate = { id, estado, nroTicket, comentario ->
                viewModel.updateIncident(id, estado, nroTicket, comentario)
            }
        )
    }
    
    incidentToDelete?.let { incident ->
        DeleteIncidentDialog(
            incident = incident,
            onDismiss = { incidentToDelete = null },
            onDelete = { id ->
                viewModel.deleteIncident(id)
            }
        )
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Buscar incidencias...") },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "Buscar",
                tint = mediumBlue
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "Limpiar",
                        tint = Color.Gray
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = mediumBlue,
            unfocusedBorderColor = lightBlue,
            cursorColor = mediumBlue,
            focusedLeadingIconColor = mediumBlue,
            unfocusedLeadingIconColor = lightBlue
        )
    )
}

@Composable
fun IncidentStatsSummary(
    incidents: List<Incident>,
    modifier: Modifier = Modifier
) {
    val pendientes = incidents.count { it.estado == IncidentEstado.PENDIENTE }
    val enRevision = incidents.count { it.estado == IncidentEstado.EN_REVISION }
    val resueltas = incidents.count { it.estado == IncidentEstado.RESUELTA }
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatChip(
            label = "Pendientes",
            count = pendientes,
            color = Color(0xFFFFA726),
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "En Revisión",
            count = enRevision,
            color = Color(0xFF4D82BC),
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "Resueltas",
            count = resueltas,
            color = Color(0xFF66BB6A),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}

@Composable
fun IncidentCard(
    incident: Incident,
    onClick: () -> Unit,
    onUpdate: () -> Unit,
    onDelete: () -> Unit
) {
    val primaryBlue = Color(0xFF005187)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.1f)
    val borderColor = Color(0xFF84B6F4).copy(alpha = 0.3f)
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFCFFFF),
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Barra de color izquierda según estado
            val estadoColor = when (incident.estado) {
                IncidentEstado.PENDIENTE -> Color(0xFFFFA726)
                IncidentEstado.EN_REVISION -> Color(0xFF4D82BC)
                IncidentEstado.RESUELTA -> Color(0xFF66BB6A)
                IncidentEstado.NO_RESUELTA -> Color(0xFFEF5350)
            }
            
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(estadoColor)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Header con título y estado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = incident.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue,
                            maxLines = 1
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = incident.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    EstadoChip(estado = incident.estado)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Info row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sala
                    incident.roomName?.let { roomName ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.MeetingRoom,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF4D82BC)
                            )
                            Text(
                                text = roomName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                maxLines = 1
                            )
                        }
                    }
                    
                    Text("•", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    
                    // Fecha
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF4D82BC)
                        )
                        Text(
                            text = incident.createdAt.take(10),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    
                    // Ticket si existe
                    incident.nroTicket?.let { ticket ->
                        Text("•", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF4D82BC)
                            )
                            Text(
                                text = ticket,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onUpdate,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Actualizar Estado",
                            tint = Color(0xFF4D82BC),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EstadoChip(estado: IncidentEstado) {
    val (backgroundColor, textColor) = when (estado) {
        IncidentEstado.PENDIENTE -> Color(0xFFFFC107) to Color.White
        IncidentEstado.EN_REVISION -> Color(0xFF2196F3) to Color.White
        IncidentEstado.RESUELTA -> Color(0xFF4CAF50) to Color.White
        IncidentEstado.NO_RESUELTA -> Color(0xFFF44336) to Color.White
    }
    
    Surface(
        shape = MaterialTheme.shapes.small,
        color = backgroundColor
    ) {
        Text(
            text = estado.displayName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InfoBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

