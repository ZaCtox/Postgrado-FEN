package com.example.postgradofen.presentation.periods

import android.app.DatePickerDialog
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.postgradofen.domain.model.Period
import com.example.postgradofen.domain.model.Magister
import java.text.SimpleDateFormat
import java.util.*

// ============= DIÁLOGO DE DETALLE =============

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodDetailDialog(
    period: Period,
    onDismiss: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detalle del Período",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Información del período
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailInfoRow(
                            label = "Trimestre",
                            value = "Trimestre ${getRomanNumeral(period.numero)}"
                        )
                        
                        DetailInfoRow(
                            label = "Año Académico",
                            value = "Año ${period.anio}"
                        )
                        
                        DetailInfoRow(
                            label = "Fecha de Inicio",
                            value = formatDate(period.fechaInicio)
                        )
                        
                        DetailInfoRow(
                            label = "Fecha de Término",
                            value = formatDate(period.fechaFin)
                        )
                        
                        if (period.anioIngreso != null) {
                            DetailInfoRow(
                                label = "Año de Ingreso",
                                value = period.anioIngreso.toString()
                            )
                        }
                        
                        DetailInfoRow(
                            label = "Estado",
                            value = if (period.activo) "Activo" else "Inactivo"
                        )
                    }
                }

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cerrar")
                    }
                    
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Editar")
                    }
                }
            }
        }
    }
}

// ============= DIÁLOGO DE CREAR =============

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePeriodDialog(
    magisters: List<Magister>,
    onDismiss: () -> Unit,
    onCreate: (anio: Int, numero: Int, fechaInicio: String, fechaFin: String, anioIngreso: Int?, magisterId: Int?) -> Unit
) {
    var anio by remember { mutableStateOf(1) }
    var numero by remember { mutableStateOf(1) }
    var fechaInicio by remember { mutableStateOf("") }
    var fechaFin by remember { mutableStateOf("") }
    var anioIngreso by remember { mutableStateOf("") }
    var selectedMagisterId by remember { mutableStateOf<Int?>(null) }
    
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Nuevo Período") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selector de Año Académico
                var expandedAnio by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAnio,
                    onExpandedChange = { expandedAnio = it }
                ) {
                    OutlinedTextField(
                        value = "Año $anio",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Año Académico *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnio) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAnio,
                        onDismissRequest = { expandedAnio = false }
                    ) {
                        (1..3).forEach { year ->
                            DropdownMenuItem(
                                text = { Text("Año $year") },
                                onClick = {
                                    anio = year
                                    expandedAnio = false
                                }
                            )
                        }
                    }
                }
                
                // Selector de Trimestre
                var expandedTrimestre by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedTrimestre,
                    onExpandedChange = { expandedTrimestre = it }
                ) {
                    OutlinedTextField(
                        value = "Trimestre $numero",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Trimestre *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimestre) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTrimestre,
                        onDismissRequest = { expandedTrimestre = false }
                    ) {
                        (1..6).forEach { trim ->
                            DropdownMenuItem(
                                text = { Text("Trimestre $trim") },
                                onClick = {
                                    numero = trim
                                    expandedTrimestre = false
                                }
                            )
                        }
                    }
                }
                
                // Fecha de Inicio con DatePicker
                val startDatePicker = remember {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            fechaInicio = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                }

                OutlinedTextField(
                    value = fechaInicio,
                    onValueChange = { },
                    label = { Text("Fecha de Inicio *") },
                    placeholder = { Text("YYYY-MM-DD") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { startDatePicker.show() },
                    trailingIcon = {
                        IconButton(onClick = { startDatePicker.show() }) {
                            Icon(Icons.Default.DateRange, "Seleccionar fecha")
                        }
                    }
                )
                
                // Fecha de Término con DatePicker
                val endDatePicker = remember {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            fechaFin = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                }

                OutlinedTextField(
                    value = fechaFin,
                    onValueChange = { },
                    label = { Text("Fecha de Término *") },
                    placeholder = { Text("YYYY-MM-DD") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { endDatePicker.show() },
                    trailingIcon = {
                        IconButton(onClick = { endDatePicker.show() }) {
                            Icon(Icons.Default.DateRange, "Seleccionar fecha")
                        }
                    }
                )
                
                // Año de Ingreso (opcional) - OBLIGATORIO
                OutlinedTextField(
                    value = anioIngreso,
                    onValueChange = { anioIngreso = it.filter { char -> char.isDigit() } },
                    label = { Text("Año de Ingreso *") },
                    placeholder = { Text("2025") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // Selector de Magíster (opcional)
                if (magisters.isNotEmpty()) {
                    var expandedMagister by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedMagister,
                        onExpandedChange = { expandedMagister = it }
                    ) {
                        OutlinedTextField(
                            value = magisters.find { it.id == selectedMagisterId }?.nombre ?: "Seleccionar programa",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Programa (opcional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMagister) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedMagister,
                            onDismissRequest = { expandedMagister = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sin programa") },
                                onClick = {
                                    selectedMagisterId = null
                                    expandedMagister = false
                                }
                            )
                            magisters.forEach { magister ->
                                DropdownMenuItem(
                                    text = { Text(magister.nombre) },
                                    onClick = {
                                        selectedMagisterId = magister.id
                                        expandedMagister = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (fechaInicio.isNotBlank() && fechaFin.isNotBlank() && anioIngreso.isNotBlank()) {
                        onCreate(
                            anio,
                            numero,
                            fechaInicio,
                            fechaFin,
                            anioIngreso.toIntOrNull(),
                            selectedMagisterId
                        )
                    }
                },
                enabled = fechaInicio.isNotBlank() && fechaFin.isNotBlank() && anioIngreso.isNotBlank()
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

// ============= DIÁLOGO DE EDITAR =============

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPeriodDialog(
    period: Period,
    magisters: List<Magister>,
    onDismiss: () -> Unit,
    onUpdate: (anio: Int, numero: Int, fechaInicio: String, fechaFin: String, anioIngreso: Int?, magisterId: Int?) -> Unit
) {
    var anio by remember { mutableStateOf(period.anio) }
    var numero by remember { mutableStateOf(period.numero) }
    var fechaInicio by remember { mutableStateOf(period.fechaInicio) }
    var fechaFin by remember { mutableStateOf(period.fechaFin) }
    var anioIngreso by remember { mutableStateOf(period.anioIngreso?.toString() ?: "") }
    var selectedMagisterId by remember { mutableStateOf(period.magisterId) }
    
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Período") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selector de Año Académico
                var expandedAnio by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAnio,
                    onExpandedChange = { expandedAnio = it }
                ) {
                    OutlinedTextField(
                        value = "Año $anio",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Año Académico *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnio) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAnio,
                        onDismissRequest = { expandedAnio = false }
                    ) {
                        (1..3).forEach { year ->
                            DropdownMenuItem(
                                text = { Text("Año $year") },
                                onClick = {
                                    anio = year
                                    expandedAnio = false
                                }
                            )
                        }
                    }
                }
                
                // Selector de Trimestre
                var expandedTrimestre by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedTrimestre,
                    onExpandedChange = { expandedTrimestre = it }
                ) {
                    OutlinedTextField(
                        value = "Trimestre $numero",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Trimestre *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimestre) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTrimestre,
                        onDismissRequest = { expandedTrimestre = false }
                    ) {
                        (1..6).forEach { trim ->
                            DropdownMenuItem(
                                text = { Text("Trimestre $trim") },
                                onClick = {
                                    numero = trim
                                    expandedTrimestre = false
                                }
                            )
                        }
                    }
                }
                
                // Fecha de Inicio con DatePicker
                val startDatePicker = remember {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            fechaInicio = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                }

                OutlinedTextField(
                    value = fechaInicio,
                    onValueChange = { },
                    label = { Text("Fecha de Inicio *") },
                    placeholder = { Text("YYYY-MM-DD") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { startDatePicker.show() },
                    trailingIcon = {
                        IconButton(onClick = { startDatePicker.show() }) {
                            Icon(Icons.Default.DateRange, "Seleccionar fecha")
                        }
                    }
                )
                
                // Fecha de Término con DatePicker
                val endDatePicker = remember {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            fechaFin = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                }

                OutlinedTextField(
                    value = fechaFin,
                    onValueChange = { },
                    label = { Text("Fecha de Término *") },
                    placeholder = { Text("YYYY-MM-DD") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { endDatePicker.show() },
                    trailingIcon = {
                        IconButton(onClick = { endDatePicker.show() }) {
                            Icon(Icons.Default.DateRange, "Seleccionar fecha")
                        }
                    }
                )
                
                // Año de Ingreso (opcional) - OBLIGATORIO
                OutlinedTextField(
                    value = anioIngreso,
                    onValueChange = { anioIngreso = it.filter { char -> char.isDigit() } },
                    label = { Text("Año de Ingreso *") },
                    placeholder = { Text("2025") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // Selector de Magíster (opcional)
                if (magisters.isNotEmpty()) {
                    var expandedMagister by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedMagister,
                        onExpandedChange = { expandedMagister = it }
                    ) {
                        OutlinedTextField(
                            value = magisters.find { it.id == selectedMagisterId }?.nombre ?: "Sin programa",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Programa (opcional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMagister) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedMagister,
                            onDismissRequest = { expandedMagister = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sin programa") },
                                onClick = {
                                    selectedMagisterId = null
                                    expandedMagister = false
                                }
                            )
                            magisters.forEach { magister ->
                                DropdownMenuItem(
                                    text = { Text(magister.nombre) },
                                    onClick = {
                                        selectedMagisterId = magister.id
                                        expandedMagister = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (fechaInicio.isNotBlank() && fechaFin.isNotBlank() && anioIngreso.isNotBlank()) {
                        onUpdate(
                            anio,
                            numero,
                            fechaInicio,
                            fechaFin,
                            anioIngreso.toIntOrNull(),
                            selectedMagisterId
                        )
                    }
                },
                enabled = fechaInicio.isNotBlank() && fechaFin.isNotBlank() && anioIngreso.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

// ============= DIÁLOGO DE ELIMINAR =============

@Composable
fun DeletePeriodDialog(
    periodName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Eliminar Período") },
        text = {
            Text("¿Estás seguro de que deseas eliminar el período \"$periodName\"? Esta acción no se puede deshacer.")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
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

// ============= COMPONENTES AUXILIARES =============

@Composable
fun DetailInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun getRomanNumeral(numero: Int): String {
    return when (numero) {
        1 -> "I"
        2 -> "II"
        3 -> "III"
        4 -> "IV"
        5 -> "V"
        6 -> "VI"
        else -> numero.toString()
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}
