package com.example.postgradofen.presentation.clases

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.postgradofen.domain.model.Clase
import com.example.postgradofen.presentation.common.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateClaseDialog(
    resources: com.example.postgradofen.data.remote.dto.ClaseResourcesDto?,
    onDismiss: () -> Unit,
    onCreate: (Int, String, Int, Int?, String?, String?) -> Unit,
    isLoading: Boolean = false
) {
    var courseId by remember { mutableStateOf(0) }
    var tipo by remember { mutableStateOf("") }
    var periodId by remember { mutableStateOf(0) }
    var roomId by remember { mutableStateOf<Int?>(null) }
    var urlZoom by remember { mutableStateOf("") }
    var encargado by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Nueva Clase") },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(courseId, tipo, periodId, roomId, urlZoom.takeIf { it.isNotBlank() }, encargado.takeIf { it.isNotBlank() })
                },
                enabled = courseId > 0 && tipo.isNotBlank() && periodId > 0 && !isLoading
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar")
            }
        },
        text = {
            Column(modifier = Modifier.padding(16.dp)) {
                // Curso
                var expandedCourse by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedCourse,
                    onExpandedChange = { expandedCourse = !expandedCourse },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = resources?.courses?.find { it.id == courseId }?.nombre ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Curso *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCourse) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCourse,
                        onDismissRequest = { expandedCourse = false }
                    ) {
                        resources?.courses?.forEach { course ->
                            DropdownMenuItem(
                                text = { Text(course.nombre) },
                                onClick = {
                                    courseId = course.id
                                    expandedCourse = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Tipo
                OutlinedTextField(
                    value = tipo,
                    onValueChange = { tipo = it },
                    label = { Text("Tipo de Clase *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Período
                var expandedPeriod by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedPeriod,
                    onExpandedChange = { expandedPeriod = !expandedPeriod },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = resources?.periods?.find { it.id == periodId }?.let { "${it.numero} - ${it.anio}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Período *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPeriod) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPeriod,
                        onDismissRequest = { expandedPeriod = false }
                    ) {
                        resources?.periods?.forEach { period ->
                            DropdownMenuItem(
                                text = { Text("${period.numero} - ${period.anio}") },
                                onClick = {
                                    periodId = period.id
                                    expandedPeriod = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Sala
                var expandedRoom by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedRoom,
                    onExpandedChange = { expandedRoom = !expandedRoom },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = roomId?.let { id -> resources?.rooms?.find { it.id == id }?.name } ?: "Sin sala",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sala (Opcional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoom) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedRoom,
                        onDismissRequest = { expandedRoom = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Sin sala") },
                            onClick = {
                                roomId = null
                                expandedRoom = false
                            }
                        )
                        resources?.rooms?.forEach { room ->
                            DropdownMenuItem(
                                text = { Text(room.name) },
                                onClick = {
                                    roomId = room.id
                                    expandedRoom = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // URL Zoom
                OutlinedTextField(
                    value = urlZoom,
                    onValueChange = { urlZoom = it },
                    label = { Text("URL de Zoom (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Encargado
                OutlinedTextField(
                    value = encargado,
                    onValueChange = { encargado = it },
                    label = { Text("Encargado (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditClaseDialog(
    clase: Clase,
    resources: com.example.postgradofen.data.remote.dto.ClaseResourcesDto?,
    onDismiss: () -> Unit,
    onUpdate: (Int, Int, String, Int, Int?, String?, String?) -> Unit,
    isLoading: Boolean = false
) {
    var courseId by remember { mutableStateOf(clase.courseId) }
    var tipo by remember { mutableStateOf(clase.tipo) }
    var periodId by remember { mutableStateOf(clase.periodId) }
    var roomId by remember { mutableStateOf(clase.roomId) }
    var urlZoom by remember { mutableStateOf(clase.urlZoom ?: "") }
    var encargado by remember { mutableStateOf(clase.encargado ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Clase") },
        confirmButton = {
            Button(
                onClick = {
                    onUpdate(clase.id, courseId, tipo, periodId, roomId, urlZoom.takeIf { it.isNotBlank() }, encargado.takeIf { it.isNotBlank() })
                },
                enabled = courseId > 0 && tipo.isNotBlank() && periodId > 0 && !isLoading
            ) {
                Text("Actualizar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar")
            }
        },
        text = {
            Column(modifier = Modifier.padding(16.dp)) {
                // Curso
                var expandedCourse by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedCourse,
                    onExpandedChange = { expandedCourse = !expandedCourse },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = resources?.courses?.find { it.id == courseId }?.nombre ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Curso *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCourse) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCourse,
                        onDismissRequest = { expandedCourse = false }
                    ) {
                        resources?.courses?.forEach { course ->
                            DropdownMenuItem(
                                text = { Text(course.nombre) },
                                onClick = {
                                    courseId = course.id
                                    expandedCourse = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Tipo
                OutlinedTextField(
                    value = tipo,
                    onValueChange = { tipo = it },
                    label = { Text("Tipo de Clase *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Período
                var expandedPeriod by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedPeriod,
                    onExpandedChange = { expandedPeriod = !expandedPeriod },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = resources?.periods?.find { it.id == periodId }?.let { "${it.numero} - ${it.anio}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Período *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPeriod) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPeriod,
                        onDismissRequest = { expandedPeriod = false }
                    ) {
                        resources?.periods?.forEach { period ->
                            DropdownMenuItem(
                                text = { Text("${period.numero} - ${period.anio}") },
                                onClick = {
                                    periodId = period.id
                                    expandedPeriod = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Sala
                var expandedRoom by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedRoom,
                    onExpandedChange = { expandedRoom = !expandedRoom },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = roomId?.let { id -> resources?.rooms?.find { it.id == id }?.name } ?: "Sin sala",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sala (Opcional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoom) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedRoom,
                        onDismissRequest = { expandedRoom = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Sin sala") },
                            onClick = {
                                roomId = null
                                expandedRoom = false
                            }
                        )
                        resources?.rooms?.forEach { room ->
                            DropdownMenuItem(
                                text = { Text(room.name) },
                                onClick = {
                                    roomId = room.id
                                    expandedRoom = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // URL Zoom
                OutlinedTextField(
                    value = urlZoom,
                    onValueChange = { urlZoom = it },
                    label = { Text("URL de Zoom (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Encargado
                OutlinedTextField(
                    value = encargado,
                    onValueChange = { encargado = it },
                    label = { Text("Encargado (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    )
}

@Composable
fun DeleteClaseDialog(
    clase: Clase,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isLoading: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar Clase") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar")
            }
        },
        text = {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("¿Estás seguro de que quieres eliminar esta clase?")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${clase.tipo} - ${clase.courseName}",
                    fontWeight = FontWeight.Bold
                )
                Text("Esta acción no se puede deshacer.")
                if (isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    )
}
