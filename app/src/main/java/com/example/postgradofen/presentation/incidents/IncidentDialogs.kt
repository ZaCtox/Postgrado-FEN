package com.example.postgradofen.presentation.incidents

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.postgradofen.data.remote.dto.MagisterBasicDto
import com.example.postgradofen.data.remote.dto.RoomBasicDto
import com.example.postgradofen.domain.model.Incident
import com.example.postgradofen.domain.model.IncidentEstado
import java.io.File
import java.io.FileOutputStream

/**
 * Diálogo para crear una nueva incidencia
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateIncidentDialog(
    rooms: List<RoomBasicDto>,
    magisters: List<MagisterBasicDto>,
    onDismiss: () -> Unit,
    onCreate: (titulo: String, descripcion: String, roomId: Int, magisterId: Int?, nroTicket: String?, imagen: File?) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var selectedRoom by remember { mutableStateOf<RoomBasicDto?>(null) }
    var selectedMagister by remember { mutableStateOf<MagisterBasicDto?>(null) }
    var nroTicket by remember { mutableStateOf("") }
    var selectedImage by remember { mutableStateOf<File?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showRoomMenu by remember { mutableStateOf(false) }
    var showMagisterMenu by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    selectedImageUri = uri
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val fileName = getFileName(context, uri)
                    val tempFile = File(context.cacheDir, fileName)
                    val outputStream = FileOutputStream(tempFile)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()
                    selectedImage = tempFile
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
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Registrar Nueva Incidencia",
                    color = primaryBlue,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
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
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReportProblem,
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
                    
                    // Título
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título de la Incidencia *") },
                        placeholder = { Text("Ej: Proyector no funciona") },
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
                    
                    // Descripción
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción del Problema *") },
                        placeholder = { Text("Describe detalladamente el problema...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue
                        )
                    )
                }
                
                // Sección 2: Ubicación
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightBlueBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Ubicación",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Sala (Dropdown)
                    ExposedDropdownMenuBox(
                        expanded = showRoomMenu,
                        onExpandedChange = { showRoomMenu = !showRoomMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedRoom?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sala Afectada *") },
                            placeholder = { Text("Selecciona una sala") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showRoomMenu) },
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
                            expanded = showRoomMenu,
                            onDismissRequest = { showRoomMenu = false }
                        ) {
                            rooms.forEach { room ->
                                DropdownMenuItem(
                                    text = { Text(room.name) },
                                    onClick = {
                                        selectedRoom = room
                                        showRoomMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Programa (Dropdown opcional)
                    ExposedDropdownMenuBox(
                        expanded = showMagisterMenu,
                        onExpandedChange = { showMagisterMenu = !showMagisterMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedMagister?.name ?: "Ninguno",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Programa (Opcional)") },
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
                                text = { Text("Ninguno") },
                                onClick = {
                                    selectedMagister = null
                                    showMagisterMenu = false
                                }
                            )
                            magisters.forEach { magister ->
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
                
                // Sección 3: Evidencia
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightBlueBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Evidencia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Número de ticket
                    OutlinedTextField(
                        value = nroTicket,
                        onValueChange = { nroTicket = it },
                        label = { Text("N° Ticket Jira (Opcional)") },
                        placeholder = { Text("Ej: 2364552") },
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
                    
                    // Image selector
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_GET_CONTENT)
                            intent.type = "image/*"
                            imagePickerLauncher.launch(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteBlue
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, lightBlue)
                    ) {
                        Icon(
                            imageVector = if (selectedImage != null) Icons.Default.CheckCircle else Icons.Default.Image,
                            contentDescription = null,
                            tint = if (selectedImage != null) Color(0xFF10B981) else mediumBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            selectedImage?.name ?: "Agregar Foto del Problema (Opcional)",
                            color = if (selectedImage != null) Color(0xFF10B981) else mediumBlue
                        )
                    }
                    
                    // Image preview
                    selectedImageUri?.let { uri ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(uri),
                                contentDescription = "Vista previa de la imagen",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isNotBlank() && descripcion.isNotBlank() && selectedRoom != null) {
                        onCreate(
                            titulo,
                            descripcion,
                            selectedRoom!!.id,
                            selectedMagister?.id,
                            nroTicket.ifBlank { null },
                            selectedImage
                        )
                        onDismiss()
                    }
                },
                enabled = titulo.isNotBlank() && descripcion.isNotBlank() && selectedRoom != null,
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
                Text("Registrar", color = Color.White)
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
 * Diálogo para actualizar el estado de una incidencia
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateIncidentDialog(
    incident: Incident,
    onDismiss: () -> Unit,
    onUpdate: (id: Int, estado: IncidentEstado, nroTicket: String?, comentario: String?) -> Unit
) {
    var selectedEstado by remember { mutableStateOf(incident.estado) }
    var nroTicket by remember { mutableStateOf(incident.nroTicket ?: "") }
    var comentario by remember { mutableStateOf("") }
    var showEstadoMenu by remember { mutableStateOf(false) }
    
    val isClosed = incident.estado == IncidentEstado.RESUELTA || 
                   incident.estado == IncidentEstado.NO_RESUELTA
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        icon = {
            Icon(
                Icons.Default.Edit,
                contentDescription = null,
                tint = primaryBlue
            )
        },
        title = {
            Text(
                "Actualizar Incidencia",
                color = primaryBlue,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isClosed) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEF2F2))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Esta incidencia está cerrada y no puede modificarse.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(lightBlueBg)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Estado (Dropdown)
                        ExposedDropdownMenuBox(
                            expanded = showEstadoMenu,
                            onExpandedChange = { showEstadoMenu = !showEstadoMenu }
                        ) {
                            OutlinedTextField(
                                value = selectedEstado.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Estado *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showEstadoMenu) },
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
                                expanded = showEstadoMenu,
                                onDismissRequest = { showEstadoMenu = false }
                            ) {
                                IncidentEstado.values().forEach { estado ->
                                    DropdownMenuItem(
                                        text = { Text(estado.displayName) },
                                        onClick = {
                                            selectedEstado = estado
                                            showEstadoMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        // Número de ticket
                        OutlinedTextField(
                            value = nroTicket,
                            onValueChange = { nroTicket = it },
                            label = { Text("N° Ticket Jira") },
                            placeholder = { Text("Ej: 2364552") },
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
                        
                        // Comentario
                        OutlinedTextField(
                            value = comentario,
                            onValueChange = { comentario = it },
                            label = { Text("Comentario") },
                            placeholder = { Text("Agrega un comentario sobre el cambio...") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                cursorColor = mediumBlue,
                                focusedLabelColor = mediumBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpdate(
                        incident.id,
                        selectedEstado,
                        nroTicket.ifBlank { null },
                        comentario.ifBlank { null }
                    )
                    onDismiss()
                },
                enabled = !isClosed,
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
                Text("Actualizar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isClosed) "Cerrar" else "Cancelar", color = Color.Gray)
            }
        }
    )
}

/**
 * Diálogo para confirmar eliminación de incidencia
 */
@Composable
fun DeleteIncidentDialog(
    incident: Incident,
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
        title = { Text("Eliminar Incidencia") },
        text = {
            Column {
                Text("¿Estás seguro de que deseas eliminar la incidencia \"${incident.titulo}\"?")
                Spacer(modifier = Modifier.height(8.dp))
                if (incident.imagen != null) {
                    Text(
                        text = "⚠️ También se eliminará la imagen asociada de Cloudinary.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDelete(incident.id)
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
    var fileName = "image_${System.currentTimeMillis()}.jpg"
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
