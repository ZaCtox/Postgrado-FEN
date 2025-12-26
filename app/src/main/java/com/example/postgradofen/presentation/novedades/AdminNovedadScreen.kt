package com.example.postgradofen.presentation.novedades

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.presentation.common.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminNovedadScreen(
    viewModel: AdminNovedadViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val novedadState by viewModel.novedadState.collectAsState()
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var novedadToEdit by remember { mutableStateOf<Novedad?>(null) }
    var novedadToDelete by remember { mutableStateOf<Novedad?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    LaunchedEffect(novedadState.error) {
        novedadState.error?.let {
            viewModel.clearError()
        }
    }
    
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Gestión de Novedades",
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
                Icon(Icons.Default.Add, contentDescription = "Nueva Novedad")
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
                placeholder = { Text("Buscar novedades...") },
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
            
            // Statistics summary
            novedadState.statistics?.let { stats ->
                StatisticsSummary(stats = stats, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Content
            when {
                novedadState.isLoading -> {
                    LoadingIndicator()
                }
                novedadState.error != null -> {
                    ErrorMessage(
                        message = novedadState.error!!,
                        onRetry = { viewModel.refresh() }
                    )
                }
                novedadState.novedades.isEmpty() -> {
                    EmptyState(
                        message = "No hay novedades disponibles",
                        icon = Icons.Default.Notifications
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
                            items = novedadState.novedades,
                            key = { it.id }
                        ) { novedad ->
                            AdminNovedadCard(
                                novedad = novedad,
                                onEdit = { novedadToEdit = novedad },
                                onDelete = { novedadToDelete = novedad }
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
        CreateNovedadDialog(
            resources = novedadState.resources,
            onDismiss = { showCreateDialog = false },
            onCreate = { titulo, contenido, tipo, color, icono, esUrgente, magisterId, fechaExpiracion ->
                viewModel.createNovedad(titulo, contenido, tipo, color, icono, esUrgente, magisterId, fechaExpiracion)
            }
        )
    }
    
    novedadToEdit?.let { novedad ->
        EditNovedadDialog(
            novedad = novedad,
            resources = novedadState.resources,
            onDismiss = { novedadToEdit = null },
            onUpdate = { id, titulo, contenido, tipo, color, icono, esUrgente, magisterId, fechaExpiracion ->
                viewModel.updateNovedad(id, titulo, contenido, tipo, color, icono, esUrgente, magisterId, fechaExpiracion)
            }
        )
    }
    
    novedadToDelete?.let { novedad ->
        DeleteNovedadDialog(
            novedad = novedad,
            onDismiss = { novedadToDelete = null },
            onDelete = { id ->
                viewModel.deleteNovedad(id)
            }
        )
    }
}

@Composable
fun StatisticsSummary(
    stats: com.example.postgradofen.data.remote.dto.NovedadStatsDto,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "Total",
            count = stats.total,
            color = Color(0xFF2196F3),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Activas",
            count = stats.active,
            color = Color(0xFF4CAF50),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Urgentes",
            count = stats.urgent,
            color = Color(0xFFF44336),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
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
            modifier = Modifier.padding(12.dp),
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
fun AdminNovedadCard(
    novedad: Novedad,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val whiteBlue = Color(0xFFFCFFFF)
    val softRed = Color(0xFFEF5350)
    
    // Colores para tipos de novedad
    val tipoColor = when(novedad.tipo?.lowercase()) {
        "academica" -> Color(0xFF2196F3)
        "evento" -> Color(0xFF9C27B0)
        "admision" -> Color(0xFF4CAF50)
        "institucional" -> Color(0xFFFF9800)
        "administrativa" -> Color(0xFF607D8B)
        "sistema" -> Color(0xFF00BCD4)
        "oportunidad" -> Color(0xFFFFEB3B)
        "servicio" -> Color(0xFF795548)
        "mantenimiento" -> Color(0xFF9E9E9E)
        else -> primaryBlue
    }
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        color = whiteBlue,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, lightBlue.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header con icono y título
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icono emoji
                    Text(
                        text = novedad.icono,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    
                    Column {
                        Text(
                            text = novedad.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Tipo badge
                            novedad.tipo?.let { tipo ->
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                                    color = tipoColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = tipo.capitalize(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tipoColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            
                            // Urgente badge
                            if (novedad.esUrgente) {
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                                    color = softRed.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp),
                                            tint = softRed
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "URGENTE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = softRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Contenido
            Text(
                text = novedad.contenido,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 2,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight.times(1.5f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Información compacta en una fila
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Programa
                novedad.magisterNombre?.let { magisterName ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = mediumBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = magisterName,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            maxLines = 1
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Fecha de expiración
                novedad.fechaExpiracion?.let { expiracion ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = mediumBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Expira: ${expiracion.take(10)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
            
            androidx.compose.material3.HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = lightBlue.copy(alpha = 0.3f)
            )
            
            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = mediumBlue,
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
                        tint = softRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

