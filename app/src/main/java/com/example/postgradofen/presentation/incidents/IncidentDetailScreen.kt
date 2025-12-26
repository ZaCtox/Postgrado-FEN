package com.example.postgradofen.presentation.incidents

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.postgradofen.domain.model.Incident
import com.example.postgradofen.domain.model.IncidentEstado
import com.example.postgradofen.domain.model.IncidentLog
import com.example.postgradofen.presentation.common.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailScreen(
    incidentId: Int,
    viewModel: IncidentViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val incidentState by viewModel.incidentState.collectAsState()
    val incident = incidentState.selectedIncident
    
    val primaryBlue = Color(0xFF005187)
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Mostrar mensajes de éxito/error
    LaunchedEffect(incidentState.operationSuccess) {
        incidentState.operationSuccess?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearOperationSuccess()
        }
    }
    
    LaunchedEffect(incidentState.error) {
        incidentState.error?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Long
            )
            viewModel.clearError()
        }
    }
    
    LaunchedEffect(incidentId) {
        viewModel.loadIncidentDetail(incidentId)
    }
    
    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = { snackbarData ->
                    Snackbar(
                        snackbarData = snackbarData,
                        containerColor = Color(0xFF4D82BC),
                        contentColor = Color.White,
                        actionColor = Color.White
                    )
                }
            )
        },
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Detalle de Incidencia",
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.clearSelectedIncident()
                        onBackClick()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        when {
            incidentState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            incidentState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    ErrorMessage(
                        message = incidentState.error!!,
                        onRetry = { viewModel.loadIncidentDetail(incidentId) }
                    )
                }
            }
            incident != null -> {
                IncidentDetailContent(
                    incident = incident,
                    viewModel = viewModel,
                    onBackClick = onBackClick,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailContent(
    incident: Incident,
    viewModel: IncidentViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    val coroutineScope = rememberCoroutineScope()
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Verificar si la incidencia está bloqueada (no se puede editar/eliminar)
    val isLocked = incident.estado == IncidentEstado.RESUELTA || 
                   incident.estado == IncidentEstado.NO_RESUELTA
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Título Principal con botones de acción
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = whiteBlue,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = incident.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
                Text(
                    text = "Registrada el ${incident.createdAt.take(10).replace("-", "/")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mediumBlue
                )
                
                // Botones de acción (solo si no está bloqueada)
                if (!isLocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botón Editar
                        OutlinedButton(
                            onClick = { showUpdateDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, mediumBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = mediumBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Actualizar Estado",
                                color = mediumBlue
                            )
                        }
                        
                        // Botón Eliminar
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF5350))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = Color(0xFFEF5350),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Eliminar",
                                color = Color(0xFFEF5350)
                            )
                        }
                    }
                } else {
                    // Mensaje de incidencia bloqueada
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF2F2)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Incidencia bloqueada. Esta incidencia ha sido marcada como ${incident.estado.displayName.uppercase()} y no puede modificarse.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }
        }
        
        // Información General y Responsables en Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Información General
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = whiteBlue,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = mediumBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Información General",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    InfoItem(label = "ID", value = "#${incident.id}")
                    InfoItem(label = "Ticket", value = incident.nroTicket ?: "N/A")
                    InfoItem(label = "Sala", value = incident.roomName ?: "Sin sala")
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estado:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        EstadoChip(estado = incident.estado)
                    }
                }
            }
            
            // Responsables
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = whiteBlue,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = mediumBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Responsables",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    InfoItem(
                        label = "Registrado por",
                        value = incident.userName ?: "Usuario #${incident.userId}"
                    )
                    
                    if (incident.resueltaEn != null) {
                        InfoItem(
                            label = "Resuelta el",
                            value = incident.resueltaEn.take(16).replace("T", " ")
                        )
                    }
                    
                    InfoItem(
                        label = "Resuelta por",
                        value = "Pendiente" // TODO: Add resolvedBy field
                    )
                }
            }
        }
        
        // Descripción del Problema
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = whiteBlue,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = mediumBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Descripción del Problema",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryBlue
                    )
                }
                
                Text(
                    text = incident.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight.times(1.5f)
                )
            }
        }
        
        // Imagen (Evidencia Fotográfica)
        incident.imagen?.let { imageUrl ->
            var showImageDialog by remember { mutableStateOf(false) }
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = whiteBlue,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = mediumBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Evidencia Fotográfica",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showImageDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Imagen de la incidencia",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = ContentScale.Crop
                            )
                            // Overlay indicator
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ZoomIn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Ver más grande",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Image zoom dialog
            if (showImageDialog) {
                ImageZoomDialog(
                    imageUrl = imageUrl,
                    onDismiss = { showImageDialog = false }
                )
            }
        }
        
        // Historial de Cambios
        if (incident.logs.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = whiteBlue,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = mediumBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Historial de Cambios",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        incident.logs.forEachIndexed { index, log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Timeline indicator
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFC4DAFA)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val estadoIcon = when (log.estado) {
                                            IncidentEstado.PENDIENTE -> Icons.Default.Schedule
                                            IncidentEstado.EN_REVISION -> Icons.Default.Visibility
                                            IncidentEstado.RESUELTA -> Icons.Default.CheckCircle
                                            IncidentEstado.NO_RESUELTA -> Icons.Default.Cancel
                                        }
                                        Icon(
                                            imageVector = estadoIcon,
                                            contentDescription = null,
                                            tint = mediumBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    
                                    if (index < incident.logs.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(60.dp)
                                                .background(lightBlue)
                                        )
                                    }
                                }
                                
                                // Log content
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = lightBlueBg
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = log.estado.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = primaryBlue
                                                )
                                                EstadoChip(estado = log.estado)
                                            }
                                            
                                            Text(
                                                text = "${log.createdAt.take(16).replace("T", " ")} — por ${log.userName ?: "Sistema"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = mediumBlue
                                            )
                                            
                                            log.comentario?.let { comentario ->
                                                Text(
                                                    text = comentario,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.DarkGray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Spacer al final
        Spacer(modifier = Modifier.height(16.dp))
    }
    
    // Diálogos
    if (showUpdateDialog) {
        UpdateIncidentDialog(
            incident = incident,
            onDismiss = { showUpdateDialog = false },
            onUpdate = { id, estado, nroTicket, comentario ->
                viewModel.updateIncident(id, estado, nroTicket, comentario)
                showUpdateDialog = false
                
                // Recargar para ver cambios
                coroutineScope.launch {
                    kotlinx.coroutines.delay(500)
                    viewModel.loadIncidentDetail(id)
                }
            }
        )
    }
    
    if (showDeleteDialog) {
        DeleteIncidentDialog(
            incident = incident,
            onDismiss = { showDeleteDialog = false },
            onDelete = { id ->
                viewModel.deleteIncident(id)
                showDeleteDialog = false
                
                // Navegar de vuelta después de eliminar
                coroutineScope.launch {
                    kotlinx.coroutines.delay(1000) // Delay para mostrar mensaje
                    onBackClick()
                }
            }
        )
    }
}

@Composable
fun InfoItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF005187)
        )
    }
}

/**
 * Diálogo para ver imagen en tamaño completo con zoom
 */
@Composable
fun ImageZoomDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    val primaryBlue = Color(0xFF005187)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Image,
                    contentDescription = null,
                    tint = primaryBlue
                )
                Text(
                    "Evidencia Fotográfica",
                    color = primaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Imagen ampliada",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                contentScale = ContentScale.Fit
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = Color.Gray)
            }
        }
    )
}
