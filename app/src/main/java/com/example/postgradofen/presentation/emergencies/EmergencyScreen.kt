package com.example.postgradofen.presentation.emergencies

import androidx.compose.foundation.background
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
import com.example.postgradofen.domain.model.Emergency
import com.example.postgradofen.presentation.common.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    viewModel: EmergencyViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val emergencyState by viewModel.emergencyState.collectAsState()
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var emergencyToEdit by remember { mutableStateOf<Emergency?>(null) }
    var emergencyToDeactivate by remember { mutableStateOf<Emergency?>(null) }
    var emergencyToDelete by remember { mutableStateOf<Emergency?>(null) }
    
    // Show error snackbar
    LaunchedEffect(emergencyState.error) {
        emergencyState.error?.let {
            viewModel.clearError()
        }
    }
    
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val errorRed = Color(0xFFDC2626)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Gestión de Emergencias",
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
                containerColor = errorRed,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Emergencia")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Active emergency banner
            emergencyState.activeEmergency?.let { activeEmergency ->
                ActiveEmergencyBanner(
                    emergency = activeEmergency,
                    onDeactivate = { emergencyToDeactivate = activeEmergency }
                )
            }
            
            // Content
            when {
                emergencyState.isLoading -> {
                    LoadingIndicator()
                }
                emergencyState.error != null -> {
                    ErrorMessage(
                        message = emergencyState.error!!,
                        onRetry = { viewModel.refresh() }
                    )
                }
                emergencyState.emergencies.isEmpty() -> {
                    EmptyState(
                        message = "No hay emergencias registradas",
                        icon = Icons.Default.Warning
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Historial de Emergencias",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        
                        items(
                            items = emergencyState.emergencies,
                            key = { it.id }
                        ) { emergency ->
                            EmergencyCard(
                                emergency = emergency,
                                onEdit = { emergencyToEdit = emergency },
                                onDeactivate = { emergencyToDeactivate = emergency },
                                onDelete = { emergencyToDelete = emergency }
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
        CreateEmergencyDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, message ->
                viewModel.createEmergency(title, message)
            }
        )
    }
    
    emergencyToEdit?.let { emergency ->
        EditEmergencyDialog(
            emergency = emergency,
            onDismiss = { emergencyToEdit = null },
            onUpdate = { id, title, message ->
                viewModel.updateEmergency(id, title, message)
            }
        )
    }
    
    emergencyToDeactivate?.let { emergency ->
        DeactivateEmergencyDialog(
            emergency = emergency,
            onDismiss = { emergencyToDeactivate = null },
            onDeactivate = { id ->
                viewModel.deactivateEmergency(id)
            }
        )
    }
    
    emergencyToDelete?.let { emergency ->
        DeleteEmergencyDialog(
            emergency = emergency,
            onDismiss = { emergencyToDelete = null },
            onDelete = { id ->
                viewModel.deleteEmergency(id)
            }
        )
    }
}

@Composable
fun ActiveEmergencyBanner(
    emergency: Emergency,
    onDeactivate: () -> Unit
) {
    val errorRed = Color(0xFFDC2626)
    val errorBg = Color(0xFFFEF2F2)
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        color = errorBg,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(2.dp, errorRed)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = errorRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "EMERGENCIA ACTIVA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = errorRed
                    )
                }
                
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = errorRed
                ) {
                    Text(
                        text = "ACTIVA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = emergency.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = errorRed
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = emergency.message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight.times(1.5f)
            )
            
            emergency.expiresAt?.let { expiresAt ->
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = errorRed
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Expira: ${expiresAt.take(16).replace("T", " ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = errorRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onDeactivate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = errorRed
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Block, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Desactivar Emergencia", color = Color.White)
            }
        }
    }
}

@Composable
fun EmergencyCard(
    emergency: Emergency,
    onEdit: () -> Unit,
    onDeactivate: () -> Unit,
    onDelete: () -> Unit
) {
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val borderColor = Color(0xFF84B6F4).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    val errorRed = Color(0xFFDC2626)
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = whiteBlue,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (emergency.active) errorRed.copy(alpha = 0.5f) else borderColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Barra de color lateral
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (emergency.active) errorRed else Color.Gray)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = emergency.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (emergency.active) errorRed else primaryBlue,
                            maxLines = 2
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = emergency.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (emergency.active) errorRed else Color.Gray
                    ) {
                        Text(
                            text = if (emergency.active) "ACTIVA" else "INACTIVA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                emergency.expiresAt?.let { expiresAt ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = mediumBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Expira: ${expiresAt.take(16).replace("T", " ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (emergency.active) {
                        IconButton(
                            onClick = onDeactivate,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Block,
                                contentDescription = "Desactivar",
                                tint = errorRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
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
                            tint = errorRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

