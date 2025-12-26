package com.example.postgradofen.presentation.novedades

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.postgradofen.data.remote.dto.*
import com.example.postgradofen.domain.model.Novedad
import java.util.*

/**
 * Diálogo para crear una nueva novedad con diseño wizard
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNovedadDialog(
    resources: NovedadResourcesData?,
    onDismiss: () -> Unit,
    onCreate: (
        titulo: String,
        contenido: String,
        tipo: String,
        color: String,
        icono: String,
        esUrgente: Boolean,
        magisterId: Int?,
        fechaExpiracion: String?
    ) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var selectedTipo by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("blue") }
    var selectedIcono by remember { mutableStateOf("📰") }
    var esUrgente by remember { mutableStateOf(false) }
    var visiblePublico by remember { mutableStateOf(true) }
    var selectedMagister by remember { mutableStateOf<MagisterBasicDto?>(null) }
    var fechaExpiracion by remember { mutableStateOf("") }
    
    var showTipoMenu by remember { mutableStateOf(false) }
    var showColorMenu by remember { mutableStateOf(false) }
    var showMagisterMenu by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                fechaExpiracion = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    // Lista de iconos disponibles
    val iconos = listOf("📰", "🎓", "📅", "🔔", "📢", "📋", "💡", "⭐", "🚨", "🎉", "📚", "🏆", "💼", "🔧", "📞", "📧", "🌐", "📱", "💻", "🎯")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Nueva Novedad",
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
                    
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título de la Novedad *") },
                        placeholder = { Text("Ej: Inicio del Año Académico 2025") },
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
                    
                    OutlinedTextField(
                        value = contenido,
                        onValueChange = { contenido = it },
                        label = { Text("Contenido *") },
                        placeholder = { Text("Describe los detalles de la novedad...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 6,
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
                
                // Sección 2: Configuración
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
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Configuración",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Tipo
                    ExposedDropdownMenuBox(
                        expanded = showTipoMenu,
                        onExpandedChange = { showTipoMenu = !showTipoMenu }
                    ) {
                        OutlinedTextField(
                            value = if (selectedTipo.isBlank()) "Seleccionar tipo" else selectedTipo.capitalize(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de Novedad *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showTipoMenu) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                cursorColor = mediumBlue,
                                focusedLabelColor = mediumBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showTipoMenu,
                            onDismissRequest = { showTipoMenu = false }
                        ) {
                            resources?.tipos?.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(tipo.capitalize()) },
                                    onClick = {
                                        selectedTipo = tipo
                                        showTipoMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Programa
                    ExposedDropdownMenuBox(
                        expanded = showMagisterMenu,
                        onExpandedChange = { showMagisterMenu = !showMagisterMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedMagister?.name ?: "Todos los programas",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Programa (opcional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showMagisterMenu) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                cursorColor = mediumBlue,
                                focusedLabelColor = mediumBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showMagisterMenu,
                            onDismissRequest = { showMagisterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todos los programas") },
                                onClick = {
                                    selectedMagister = null
                                    showMagisterMenu = false
                                }
                            )
                            resources?.magisters?.forEach { magister ->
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
                    
                    // Fecha de expiración
                    OutlinedTextField(
                        value = fechaExpiracion.ifBlank { "Sin expiración" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha de Expiración (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Row {
                                if (fechaExpiracion.isNotBlank()) {
                                    IconButton(onClick = { fechaExpiracion = "" }) {
                                        Icon(Icons.Default.Clear, "Limpiar", tint = mediumBlue)
                                    }
                                }
                                IconButton(onClick = { datePickerDialog.show() }) {
                                    Icon(Icons.Default.DateRange, "Seleccionar", tint = mediumBlue)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue
                        )
                    )
                    
                    // Checkboxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = visiblePublico,
                                onCheckedChange = { visiblePublico = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = mediumBlue
                                )
                            )
                            Text(
                                "Visible al público",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = esUrgente,
                                onCheckedChange = { esUrgente = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFFEF5350)
                                )
                            )
                            Text(
                                "Urgente",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                
                // Sección 3: Diseño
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
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Diseño",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Selector de iconos
                    Text(
                        "Icono",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = primaryBlue
                    )
                    
                    // Grid de iconos
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        iconos.chunked(6).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { icono ->
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .then(
                                                if (selectedIcono == icono) {
                                                    Modifier.border(
                                                        width = 2.dp,
                                                        color = mediumBlue,
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                } else Modifier
                                            )
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (selectedIcono == icono) mediumBlue.copy(alpha = 0.2f)
                                                else Color.White
                                            )
                                            .clickable { selectedIcono = icono },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = icono,
                                            style = MaterialTheme.typography.headlineMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    // Color
                    ExposedDropdownMenuBox(
                        expanded = showColorMenu,
                        onExpandedChange = { showColorMenu = !showColorMenu }
                    ) {
                        OutlinedTextField(
                            value = resources?.colores?.find { it.value == selectedColor }?.label ?: selectedColor.capitalize(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Color *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showColorMenu) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                cursorColor = mediumBlue,
                                focusedLabelColor = mediumBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showColorMenu,
                            onDismissRequest = { showColorMenu = false }
                        ) {
                            resources?.colores?.forEach { color ->
                                DropdownMenuItem(
                                    text = { Text(color.label) },
                                    onClick = {
                                        selectedColor = color.value
                                        showColorMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Vista previa
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF5F5F5)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedIcono,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = titulo.ifBlank { "Título de la novedad" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedColor.capitalize(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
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
                    if (titulo.isNotBlank() && contenido.isNotBlank() && selectedTipo.isNotBlank()) {
                        onCreate(
                            titulo,
                            contenido,
                            selectedTipo,
                            selectedColor,
                            selectedIcono,
                            esUrgente,
                            selectedMagister?.id,
                            fechaExpiracion.ifBlank { null }
                        )
                        onDismiss()
                    }
                },
                enabled = titulo.isNotBlank() && contenido.isNotBlank() && selectedTipo.isNotBlank(),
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
                Text("Crear Novedad", color = Color.White)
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
 * Diálogo para editar una novedad - Similar estructura
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNovedadDialog(
    novedad: Novedad,
    resources: NovedadResourcesData?,
    onDismiss: () -> Unit,
    onUpdate: (
        id: Int,
        titulo: String,
        contenido: String,
        tipo: String,
        color: String,
        icono: String,
        esUrgente: Boolean,
        magisterId: Int?,
        fechaExpiracion: String?
    ) -> Unit
) {
    var titulo by remember { mutableStateOf(novedad.titulo) }
    var contenido by remember { mutableStateOf(novedad.contenido) }
    var selectedTipo by remember { mutableStateOf(novedad.tipo ?: "") }
    var selectedColor by remember { mutableStateOf(novedad.color) }
    var selectedIcono by remember { mutableStateOf(novedad.icono) }
    var esUrgente by remember { mutableStateOf(novedad.esUrgente) }
    var selectedMagister by remember {
        mutableStateOf(resources?.magisters?.find { it.id == novedad.magisterId })
    }
    var fechaExpiracion by remember { mutableStateOf(novedad.fechaExpiracion?.take(10) ?: "") }
    
    var showTipoMenu by remember { mutableStateOf(false) }
    var showColorMenu by remember { mutableStateOf(false) }
    var showMagisterMenu by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                fechaExpiracion = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }
    
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    val iconos = listOf("📰", "🎓", "📅", "🔔", "📢", "📋", "💡", "⭐", "🚨", "🎉", "📚", "🏆", "💼", "🔧", "📞", "📧", "🌐", "📱", "💻", "🎯")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Row(
                verticalAlignment = Alignment.CenterVertically,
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
                    "Editar Novedad",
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
                // Misma estructura que CreateNovedadDialog pero con valores iniciales de novedad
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mediumBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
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
                    
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título *") },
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
                    
                    OutlinedTextField(
                        value = contenido,
                        onValueChange = { contenido = it },
                        label = { Text("Contenido *") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 6,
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
                
                // Checkboxes urgente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Marcar como urgente", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = esUrgente,
                        onCheckedChange = { esUrgente = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFEF5350)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isNotBlank() && contenido.isNotBlank() && selectedTipo.isNotBlank()) {
                        onUpdate(
                            novedad.id,
                            titulo,
                            contenido,
                            selectedTipo,
                            selectedColor,
                            selectedIcono,
                            esUrgente,
                            selectedMagister?.id,
                            fechaExpiracion.ifBlank { null }
                        )
                        onDismiss()
                    }
                },
                enabled = titulo.isNotBlank() && contenido.isNotBlank() && selectedTipo.isNotBlank(),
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
 * Diálogo para eliminar novedad
 */
@Composable
fun DeleteNovedadDialog(
    novedad: Novedad,
    onDismiss: () -> Unit,
    onDelete: (Int) -> Unit
) {
    val errorRed = Color(0xFFDC2626)
    val primaryBlue = Color(0xFF005187)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        icon = {
            Icon(
                Icons.Default.Delete,
                contentDescription = null,
                tint = errorRed,
                modifier = Modifier.size(32.dp)
            )
        },
        title = { 
            Text(
                "Eliminar Novedad",
                color = primaryBlue,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "¿Estás seguro de que deseas eliminar la novedad \"${novedad.titulo}\"?",
                    style = MaterialTheme.typography.bodyMedium
                )
                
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
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = errorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Esta acción no se puede deshacer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = errorRed
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDelete(novedad.id)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = errorRed
                )
            ) {
                Text("Eliminar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}
