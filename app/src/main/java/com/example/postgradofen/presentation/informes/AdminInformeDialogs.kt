package com.example.postgradofen.presentation.informes

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.postgradofen.data.remote.dto.InformeResourcesDto
import com.example.postgradofen.data.remote.dto.MagisterBasicDto
import com.example.postgradofen.domain.model.Informe
import java.io.File
import java.io.FileOutputStream

/**
 * Diálogo para crear un nuevo informe
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateInformeDialog(
    resources: InformeResourcesDto?,
    onDismiss: () -> Unit,
    onCreate: (nombre: String, tipo: String, magisterId: Int?, archivo: File) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var selectedTipo by remember { mutableStateOf("") }
    var selectedMagister by remember { mutableStateOf<MagisterBasicDto?>(null) }
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var showTipoMenu by remember { mutableStateOf(false) }
    var showMagisterMenu by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // Valores por defecto si no hay recursos del backend
    val tiposDisponibles = resources?.tipos ?: listOf(
        "calendario",
        "academico",
        "administrativo",
        "general"
    )
    
    val magistersDisponibles = resources?.magisters ?: emptyList()
    
    // Logs para debugging
    LaunchedEffect(resources) {
        android.util.Log.d("CreateInformeDialog", "📦 Resources recibidos: ${resources != null}")
        android.util.Log.d("CreateInformeDialog", "📋 Tipos disponibles: ${tiposDisponibles.size} - $tiposDisponibles")
        android.util.Log.d("CreateInformeDialog", "🎓 Magisters disponibles: ${magistersDisponibles.size}")
        magistersDisponibles.forEach {
            android.util.Log.d("CreateInformeDialog", "  - ${it.name} (ID: ${it.id})")
        }
    }
    
    // File picker
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val fileName = getFileName(context, uri)
                    val tempFile = File(context.cacheDir, fileName)
                    val outputStream = FileOutputStream(tempFile)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()
                    selectedFile = tempFile
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Crear Nuevo Registro",
                    color = primaryBlue,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Sección 1: Información Básica
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightBlueBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Información Básica",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Nombre del Informe
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del Informe *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue
                        )
                    )
                    
                    // Tipo de Informe
                    ExposedDropdownMenuBox(
                        expanded = showTipoMenu,
                        onExpandedChange = { showTipoMenu = !showTipoMenu }
                    ) {
                        OutlinedTextField(
                            value = if (selectedTipo.isNotBlank()) {
                                selectedTipo.replaceFirstChar { it.uppercase() }
                            } else {
                                "Seleccionar tipo"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de Informe *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showTipoMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showTipoMenu,
                            onDismissRequest = { showTipoMenu = false }
                        ) {
                            tiposDisponibles.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(tipo.replaceFirstChar { it.uppercase() }) },
                                    onClick = {
                                        selectedTipo = tipo
                                        showTipoMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Programa (Dirigido a)
                    ExposedDropdownMenuBox(
                        expanded = showMagisterMenu,
                        onExpandedChange = { showMagisterMenu = !showMagisterMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedMagister?.name ?: "Todos",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dirigido a") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showMagisterMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showMagisterMenu,
                            onDismissRequest = { showMagisterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todos") },
                                onClick = {
                                    selectedMagister = null
                                    showMagisterMenu = false
                                }
                            )
                            magistersDisponibles.forEach { magister ->
                                DropdownMenuItem(
                                    text = { Text(magister.name) },
                                    onClick = {
                                        selectedMagister = magister
                                        showMagisterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Sección 2: Archivo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightBlueBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Archivo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // File selector button
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_GET_CONTENT)
                            intent.type = "*/*"
                            val mimeTypes = arrayOf(
                                "application/pdf",
                                "application/msword",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "application/vnd.ms-excel",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "application/vnd.ms-powerpoint",
                                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                "image/jpeg",
                                "image/png"
                            )
                            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
                            filePickerLauncher.launch(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteBlue
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, lightBlue)
                    ) {
                        Icon(
                            imageVector = if (selectedFile != null) Icons.Default.CheckCircle else Icons.Default.AttachFile,
                            contentDescription = null,
                            tint = if (selectedFile != null) Color(0xFF10B981) else mediumBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            selectedFile?.name ?: "Seleccionar Archivo *",
                            color = if (selectedFile != null) Color(0xFF10B981) else mediumBlue
                        )
                    }
                    
                    if (selectedFile != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFECFDF5))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedFile?.name ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF059669),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && selectedTipo.isNotBlank() && selectedFile != null) {
                        onCreate(nombre, selectedTipo, selectedMagister?.id, selectedFile!!)
                        onDismiss()
                    }
                },
                enabled = nombre.isNotBlank() && selectedTipo.isNotBlank() && selectedFile != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = mediumBlue,
                    disabledContainerColor = lightBlue.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Crear", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

/**
 * Diálogo para editar un informe
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditInformeDialog(
    informe: Informe,
    resources: InformeResourcesDto?,
    onDismiss: () -> Unit,
    onUpdate: (id: Int, nombre: String, tipo: String, magisterId: Int?, archivo: File?) -> Unit
) {
    var nombre by remember { mutableStateOf(informe.titulo) }
    var selectedTipo by remember { mutableStateOf(informe.tipo) }
    var selectedMagister by remember { 
        mutableStateOf(resources?.magisters?.find { it.id == informe.magisterId }) 
    }
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var showTipoMenu by remember { mutableStateOf(false) }
    var showMagisterMenu by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // Valores por defecto si no hay recursos del backend
    val tiposDisponibles = resources?.tipos ?: listOf(
        "calendario",
        "academico",
        "administrativo",
        "general"
    )
    
    val magistersDisponibles = resources?.magisters ?: emptyList()
    
    // File picker
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val fileName = getFileName(context, uri)
                    val tempFile = File(context.cacheDir, fileName)
                    val outputStream = FileOutputStream(tempFile)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()
                    selectedFile = tempFile
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Editar Registro",
                    color = primaryBlue,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Sección 1: Información Básica
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightBlueBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Información Básica",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Nombre del Informe
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del Informe *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue
                        )
                    )
                    
                    // Tipo de Informe
                    ExposedDropdownMenuBox(
                        expanded = showTipoMenu,
                        onExpandedChange = { showTipoMenu = !showTipoMenu }
                    ) {
                        OutlinedTextField(
                            value = if (selectedTipo.isNotBlank()) {
                                selectedTipo.replaceFirstChar { it.uppercase() }
                            } else {
                                "Seleccionar tipo"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de Informe *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showTipoMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showTipoMenu,
                            onDismissRequest = { showTipoMenu = false }
                        ) {
                            tiposDisponibles.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(tipo.replaceFirstChar { it.uppercase() }) },
                                    onClick = {
                                        selectedTipo = tipo
                                        showTipoMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Programa (Dirigido a)
                    ExposedDropdownMenuBox(
                        expanded = showMagisterMenu,
                        onExpandedChange = { showMagisterMenu = !showMagisterMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedMagister?.name ?: "Todos",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dirigido a") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showMagisterMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showMagisterMenu,
                            onDismissRequest = { showMagisterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todos") },
                                onClick = {
                                    selectedMagister = null
                                    showMagisterMenu = false
                                }
                            )
                            magistersDisponibles.forEach { magister ->
                                DropdownMenuItem(
                                    text = { Text(magister.name) },
                                    onClick = {
                                        selectedMagister = magister
                                        showMagisterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Sección 2: Archivo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightBlueBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Archivo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Archivo actual
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF3F4F6))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Archivo actual: ${informe.archivo?.substringAfterLast("/") ?: "N/A"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    // File selector button
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_GET_CONTENT)
                            intent.type = "*/*"
                            val mimeTypes = arrayOf(
                                "application/pdf",
                                "application/msword",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "application/vnd.ms-excel",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "application/vnd.ms-powerpoint",
                                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                "image/jpeg",
                                "image/png"
                            )
                            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
                            filePickerLauncher.launch(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteBlue
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, lightBlue)
                    ) {
                        Icon(
                            imageVector = if (selectedFile != null) Icons.Default.CheckCircle else Icons.Default.AttachFile,
                            contentDescription = null,
                            tint = if (selectedFile != null) Color(0xFF10B981) else mediumBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            selectedFile?.name ?: "Cambiar Archivo (Opcional)",
                            color = if (selectedFile != null) Color(0xFF10B981) else mediumBlue
                        )
                    }
                    
                    if (selectedFile != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFECFDF5))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nuevo: ${selectedFile?.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF059669),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && selectedTipo.isNotBlank()) {
                        onUpdate(informe.id, nombre, selectedTipo, selectedMagister?.id, selectedFile)
                        onDismiss()
                    }
                },
                enabled = nombre.isNotBlank() && selectedTipo.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = mediumBlue,
                    disabledContainerColor = lightBlue.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

/**
 * Diálogo para confirmar eliminación de informe
 */
@Composable
fun DeleteInformeDialog(
    informe: Informe,
    onDismiss: () -> Unit,
    onDelete: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Eliminar Informe") },
        text = {
            Text("¿Estás seguro de que deseas eliminar el informe \"${informe.titulo}\"? Esta acción no se puede deshacer.")
        },
        confirmButton = {
            Button(
                onClick = {
                    onDelete(informe.id)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Helper function para obtener el nombre del archivo desde URI
 */
private fun getFileName(context: android.content.Context, uri: Uri): String {
    var fileName = "file"
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0) {
                fileName = it.getString(nameIndex)
            }
        }
    }
    return fileName
}
