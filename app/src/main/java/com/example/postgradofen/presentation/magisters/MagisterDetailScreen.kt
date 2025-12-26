package com.example.postgradofen.presentation.magisters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Magister

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MagisterDetailScreen(
    magisterId: Int,
    onBackClick: () -> Unit,
    viewModel: MagistersCrudViewModel = hiltViewModel()
) {
    val state by viewModel.magistersState.collectAsState()
    var isEditing by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Usar selectedMagister o buscar en la lista como fallback
    val magister = state.selectedMagister 
        ?: state.magisters.find { it.id == magisterId }
    
    // Recargar magíster individual con el filtro actual cuando cambie el año o al iniciar
    LaunchedEffect(state.anioIngreso, magisterId) {
        // Recargar el magíster específico con el filtro
        viewModel.loadMagisterDetail(magisterId, state.anioIngreso)
    }
    
    var nombre by remember(magister) { mutableStateOf(magister?.nombre ?: "") }
    var color by remember(magister) { mutableStateOf(magister?.color ?: "#0066CC") }
    var encargado by remember(magister) { mutableStateOf(magister?.encargado ?: "") }
    var asistente by remember(magister) { mutableStateOf(magister?.asistente ?: "") }
    var telefono by remember(magister) { mutableStateOf(magister?.telefono ?: "") }
    var anexo by remember(magister) { mutableStateOf(magister?.anexo ?: "") }
    var correo by remember(magister) { mutableStateOf(magister?.correo ?: "") }

    // Variable para controlar si estamos esperando la actualización
    var waitingForUpdate by remember { mutableStateOf(false) }
    
    // Mostrar Snackbar cuando haya mensaje
    LaunchedEffect(state.operationMessage) {
        if (state.operationMessage != null) {
            snackbarHostState.showSnackbar(
                message = state.operationMessage!!,
                duration = SnackbarDuration.Short
            )
            viewModel.clearOperationStatus()
        }
    }
    
    // Iniciar recarga tras operación exitosa
    LaunchedEffect(state.operationSuccess) {
        if (state.operationSuccess && isEditing) {
            waitingForUpdate = true
            // Recargar datos actualizados desde el backend
            viewModel.loadMagisterDetail(magisterId, state.anioIngreso)
        }
    }
    
    // Salir del modo edición cuando el magister se actualice después de guardar
    LaunchedEffect(magister?.nombre, magister?.encargado, magister?.asistente, magister?.anexo, waitingForUpdate) {
        if (waitingForUpdate && magister != null && !state.isLoading) {
            // Los datos ya se recargaron desde el backend
            nombre = magister.nombre
            color = magister.color
            encargado = magister.encargado ?: ""
            asistente = magister.asistente ?: ""
            telefono = magister.telefono ?: ""
            anexo = magister.anexo ?: ""
            correo = magister.correo ?: ""
            
            // Salir del modo edición
            isEditing = false
            waitingForUpdate = false
        }
    }
    
    // Actualizar variables locales cuando cambie el magister (solo si NO estamos editando ni esperando actualización)
    LaunchedEffect(magister) {
        if (magister != null && !isEditing && !waitingForUpdate) {
            nombre = magister.nombre
            color = magister.color
            encargado = magister.encargado ?: ""
            asistente = magister.asistente ?: ""
            telefono = magister.telefono ?: ""
            anexo = magister.anexo ?: ""
            correo = magister.correo ?: ""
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                                text = if (isEditing) "Editar Programa" else "Detalle del Programa",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!isEditing) {
                            IconButton(onClick = { isEditing = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (magister == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Cargando...")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                // Mensaje de éxito
                if (state.operationSuccess && state.operationMessage != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = state.operationMessage!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Header con color
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(parseColor(if (isEditing) color else magister.color)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (!isEditing) {
                            Text(
                                text = magister.nombre,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Formulario
                if (isEditing) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            OutlinedTextField(
                                value = nombre,
                                onValueChange = { nombre = it },
                                label = { Text("Nombre *") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = color,
                                onValueChange = { color = it },
                                label = { Text("Color (hex) *") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = encargado,
                                onValueChange = { encargado = it },
                                label = { Text("Encargado del Programa") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = asistente,
                                onValueChange = { asistente = it },
                                label = { Text("Asistente del Programa") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = telefono,
                                onValueChange = { telefono = it },
                                label = { Text("Teléfono Asistente *") },
                                placeholder = { Text("712XXXXXX o 9XXXXXXXX") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = anexo,
                                onValueChange = { anexo = it },
                                label = { Text("Anexo") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = correo,
                                onValueChange = { correo = it },
                                label = { Text("Correo Asistente") },
                                placeholder = { Text("asistente@utalca.cl") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !state.isUpdating
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botones de acción
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = {
                                isEditing = false
                                // Restaurar valores originales
                                nombre = magister.nombre
                                color = magister.color
                                encargado = magister.encargado ?: ""
                                asistente = magister.asistente ?: ""
                                telefono = magister.telefono ?: ""
                                anexo = magister.anexo ?: ""
                                correo = magister.correo ?: ""
                            },
                            enabled = !state.isUpdating
                        ) {
                            Text("Cancelar")
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Button(
                            onClick = {
                                viewModel.updateMagister(
                                    id = magisterId,
                                    nombre = nombre, // Siempre enviar nombre (requerido)
                                    color = color,   // Siempre enviar color (requerido)
                                    encargado = encargado.ifBlank { null },
                                    asistente = asistente.ifBlank { null },
                                    telefono = telefono.ifBlank { null },
                                    anexo = anexo.ifBlank { null },
                                    correo = correo.ifBlank { null }
                                )
                            },
                            enabled = !state.isUpdating && nombre.isNotBlank() && color.isNotBlank() && telefono.isNotBlank()
                        ) {
                            if (state.isUpdating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Guardar")
                        }
                    }
                } else {
                    // Indicador de filtro activo
                    if (state.anioIngreso != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Mostrando datos del año de ingreso: ${state.anioIngreso}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    
                    // Vista de solo lectura - Información completa
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            // Título principal
                            Text(
                                text = "Información del Programa",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            // Encargado
                            if (magister.encargado != null) {
                                DetailRow(
                                    label = "Encargado del Programa",
                                    value = magister.encargado,
                                    icon = Icons.Default.Person
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            // Asistente
                            if (magister.asistente != null) {
                                DetailRow(
                                    label = "Asistente del Programa",
                                    value = magister.asistente,
                                    icon = Icons.Default.PersonAdd
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            // Teléfono
                            if (magister.telefono != null) {
                                DetailRow(
                                    label = "Teléfono Asistente",
                                    value = magister.telefono,
                                    icon = Icons.Default.Phone
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            // Anexo
                            if (magister.anexo != null) {
                                DetailRow(
                                    label = "Anexo",
                                    value = magister.anexo,
                                    icon = Icons.Default.ContactPhone
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            // Correo
                            if (magister.correo != null) {
                                DetailRow(
                                    label = "Correo Asistente",
                                    value = magister.correo,
                                    icon = Icons.Default.Email
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            // Módulos asociados (usar el tamaño real de la lista de cursos)
                            val coursesCount = magister.courses.size
                            DetailRow(
                                label = "Módulos asociados",
                                value = "$coursesCount",
                                icon = Icons.Default.MenuBook
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Total SCT (créditos) - calcular sumando los SCT de los cursos
                            val totalSct = magister.courses.sumOf { it.sct ?: 0 }
                            DetailRow(
                                label = "Total SCT",
                                value = "$totalSct créditos",
                                icon = Icons.Default.School
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Información adicional
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Información Adicional",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Color del programa
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Color del programa: ",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(parseColor(magister.color))
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // ID del programa
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "ID: ${magister.id}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

private fun parseColor(colorString: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(colorString))
    } catch (e: Exception) {
        Color.Gray
    }
}



