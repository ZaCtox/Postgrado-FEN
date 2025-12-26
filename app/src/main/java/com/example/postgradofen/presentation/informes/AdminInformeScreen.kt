package com.example.postgradofen.presentation.informes

import android.content.Context
import android.content.Intent
import android.os.Environment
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Informe
import com.example.postgradofen.presentation.common.components.*
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminInformeScreen(
    viewModel: AdminInformeViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val informeState by viewModel.informeState.collectAsState()
    val context = LocalContext.current
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var informeToEdit by remember { mutableStateOf<Informe?>(null) }
    var informeToDelete by remember { mutableStateOf<Informe?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    // Show error snackbar
    LaunchedEffect(informeState.error) {
        informeState.error?.let {
            // Handle error display
            viewModel.clearError()
        }
    }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Registros",
                        color = Color.White
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryBlue,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = mediumBlue
            ) {
                Icon(
                    Icons.Default.Add, 
                    contentDescription = "Crear Informe",
                    tint = Color.White
                )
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
            
            // Content
            when {
                informeState.isLoading -> {
                    LoadingIndicator()
                }
                informeState.error != null -> {
                    ErrorMessage(
                        message = informeState.error!!,
                        onRetry = { viewModel.refresh() }
                    )
                }
                informeState.informes.isEmpty() -> {
                    EmptyState(
                        message = "No hay informes disponibles",
                        icon = Icons.Default.Description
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
                            items = informeState.informes,
                            key = { it.id }
                        ) { informe ->
                            AdminInformeCard(
                                informe = informe,
                                onEdit = { informeToEdit = informe },
                                onDelete = { informeToDelete = informe },
                                onDownload = {
                                    viewModel.downloadInforme(informe.id) { bytes ->
                                        saveAndOpenFile(context, bytes, informe)
                                    }
                                },
                                isDownloading = informeState.isDownloading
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
        CreateInformeDialog(
            resources = informeState.resources,
            onDismiss = { showCreateDialog = false },
            onCreate = { nombre, tipo, magisterId, archivo ->
                viewModel.createInforme(nombre, tipo, magisterId, archivo)
            }
        )
    }
    
    informeToEdit?.let { informe ->
        EditInformeDialog(
            informe = informe,
            resources = informeState.resources,
            onDismiss = { informeToEdit = null },
            onUpdate = { id, nombre, tipo, magisterId, archivo ->
                viewModel.updateInforme(id, nombre, tipo, magisterId, archivo)
            }
        )
    }
    
    informeToDelete?.let { informe ->
        DeleteInformeDialog(
            informe = informe,
            onDismiss = { informeToDelete = null },
            onDelete = { id ->
                viewModel.deleteInforme(id)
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
    val lightBlue = Color(0xFF84B6F4)
    val mediumBlue = Color(0xFF4D82BC)
    
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Buscar por nombre...") },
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
                        tint = mediumBlue
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = mediumBlue,
            unfocusedBorderColor = lightBlue,
            cursorColor = mediumBlue
        ),
        singleLine = true
    )
}

@Composable
fun AdminInformeCard(
    informe: Informe,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDownload: () -> Unit,
    isDownloading: Boolean
) {
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val softRed = Color(0xFFE57373)
    
    // Color del tipo badge
    val tipoColor = when(informe.tipo.lowercase()) {
        "calendario" -> Color(0xFF3B82F6) // Blue
        "academico" -> Color(0xFF10B981) // Green
        "administrativo" -> Color(0xFF8B5CF6) // Purple
        else -> Color(0xFFF97316) // Orange
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nombre e info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = informe.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
                
                // Badge de tipo
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(tipoColor.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = informe.tipo.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = tipoColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Dirigido a / Programa
                Text(
                    text = informe.magisterNombre ?: "Todos",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                
                // Fecha
                Text(
                    text = informe.fechaCreacion.take(10),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            // Botones de acción
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Descargar
                IconButton(
                    onClick = onDownload,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(mediumBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Descargar",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                
                // Editar
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(lightBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                
                // Eliminar
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(softRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Save file to Downloads and open it
 */
private fun saveAndOpenFile(context: Context, bytes: ByteArray, informe: Informe) {
    try {
        val fileName = "${informe.titulo}.${informe.getFileExtension()}"
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)
        
        FileOutputStream(file).use { it.write(bytes) }
        
        // Open file
        val intent = Intent(Intent.ACTION_VIEW)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        intent.setDataAndType(uri, getMimeType(informe.getFileExtension()))
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun getMimeType(extension: String): String {
    return when (extension.lowercase()) {
        "pdf" -> "application/pdf"
        "doc" -> "application/msword"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "xls" -> "application/vnd.ms-excel"
        "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        "ppt" -> "application/vnd.ms-powerpoint"
        "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        else -> "*/*"
    }
}

