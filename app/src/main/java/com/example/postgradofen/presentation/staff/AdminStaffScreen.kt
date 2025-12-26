package com.example.postgradofen.presentation.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.postgradofen.domain.model.Staff
import com.example.postgradofen.presentation.common.components.*
import com.example.postgradofen.presentation.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStaffScreen(
    viewModel: AdminStaffViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val staffState by viewModel.staffState.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val userRole = authState.user?.rol ?: "administrador"

    var showCreateDialog by remember { mutableStateOf(false) }
    var staffToEdit by remember { mutableStateOf<Staff?>(null) }
    var staffToDelete by remember { mutableStateOf<Staff?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(staffState.error) {
        staffState.error?.let {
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
                        "Gestión del Personal",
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
            // Only show create button if user can edit (not director_programa)
            if (userRole != "director_programa") {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = mediumBlue,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Personal")
                }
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
                placeholder = { Text("Buscar personal...") },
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

            // Content
            when {
                staffState.isLoading -> {
                    LoadingIndicator()
                }
                staffState.error != null -> {
                    ErrorMessage(
                        message = staffState.error!!,
                        onRetry = { viewModel.loadStaff() }
                    )
                }
                staffState.staff.isEmpty() -> {
                    EmptyState(
                        message = "No hay personal registrado",
                        icon = Icons.Default.People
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
                            items = staffState.staff,
                            key = { it.id }
                        ) { staff ->
                            AdminStaffCard(
                                staff = staff,
                                userRole = userRole,
                                onEdit = { staffToEdit = staff },
                                onDelete = { staffToDelete = staff }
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
        CreateStaffDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { nombre, cargo, telefono, anexo, email, fotoFile, avatarColor ->
                viewModel.createStaffMember(nombre, cargo, telefono, anexo, email, fotoFile, avatarColor)
                showCreateDialog = false
            },
            isLoading = staffState.isCreating
        )
    }

    staffToEdit?.let { staff ->
        EditStaffDialog(
            staff = staff,
            onDismiss = { staffToEdit = null },
            onUpdate = { id, nombre, cargo, telefono, anexo, email, fotoFile, avatarColor ->
                viewModel.updateStaffMember(id, nombre, cargo, telefono, anexo, email, fotoFile, avatarColor)
                staffToEdit = null
            },
            isLoading = staffState.isUpdating
        )
    }

    staffToDelete?.let { staff ->
        DeleteStaffDialog(
            staff = staff,
            onDismiss = { staffToDelete = null },
            onConfirm = {
                viewModel.deleteStaffMember(staff.id)
                staffToDelete = null
            },
            isLoading = staffState.isDeleting
        )
    }
}

@Composable
fun AdminStaffCard(
    staff: Staff,
    userRole: String = "administrador",
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val canEdit = userRole != "director_programa"
    val canDelete = userRole != "director_programa"
    
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val whiteBlue = Color(0xFFFCFFFF)
    val softRed = Color(0xFFEF5350)
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = whiteBlue,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, lightBlue.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Avatar/Foto
                AsyncImage(
                    model = staff.getAvatarUrl(),
                    contentDescription = "Foto de ${staff.nombre}",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                
                // Información
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = staff.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = staff.cargo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = mediumBlue,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight.times(1.3f),
                        maxLines = 2
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Contact info compacta
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                staff.email?.let { email ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = mediumBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    staff.telefono?.let { telefono ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = mediumBlue
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = telefono,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                    
                    staff.anexo?.let { anexo ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = mediumBlue
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Anexo: $anexo",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            
            if (canEdit || canDelete) {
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
                    if (canEdit) {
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
                    }
                    
                    if (canDelete) {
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
    }
}
