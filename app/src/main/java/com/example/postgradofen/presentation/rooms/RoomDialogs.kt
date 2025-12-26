package com.example.postgradofen.presentation.rooms

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.postgradofen.data.remote.dto.RoomCreateRequest
import com.example.postgradofen.data.remote.dto.RoomUpdateRequest
import com.example.postgradofen.domain.model.Room

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoomDialog(
    onDismiss: () -> Unit,
    onCreate: (RoomCreateRequest) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    
    // Características booleanas
    var calefaccion by remember { mutableStateOf(false) }
    var energiaElectrica by remember { mutableStateOf(false) }
    var existeAseo by remember { mutableStateOf(false) }
    var plumones by remember { mutableStateOf(false) }
    var borrador by remember { mutableStateOf(false) }
    var pizarraLimpia by remember { mutableStateOf(false) }
    var computadorFuncional by remember { mutableStateOf(false) }
    var cablesComputador by remember { mutableStateOf(false) }
    var controlRemotoCamara by remember { mutableStateOf(false) }
    var televisorFuncional by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Nueva Sala") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Información básica
                Text(
                    text = "Información Básica",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la sala *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Ubicación *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = capacity,
                    onValueChange = { capacity = it.filter { char -> char.isDigit() } },
                    label = { Text("Capacidad (personas) *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                
                // Características
                Text(
                    text = "Características y Equipamiento",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                RoomFeaturesCheckboxes(
                    calefaccion = calefaccion,
                    onCalefaccionChange = { calefaccion = it },
                    energiaElectrica = energiaElectrica,
                    onEnergiaElectricaChange = { energiaElectrica = it },
                    existeAseo = existeAseo,
                    onExisteAseoChange = { existeAseo = it },
                    plumones = plumones,
                    onPlumonesChange = { plumones = it },
                    borrador = borrador,
                    onBorradorChange = { borrador = it },
                    pizarraLimpia = pizarraLimpia,
                    onPizarraLimpiaChange = { pizarraLimpia = it },
                    computadorFuncional = computadorFuncional,
                    onComputadorFuncionalChange = { computadorFuncional = it },
                    cablesComputador = cablesComputador,
                    onCablesComputadorChange = { cablesComputador = it },
                    controlRemotoCamara = controlRemotoCamara,
                    onControlRemotoCamaraChange = { controlRemotoCamara = it },
                    televisorFuncional = televisorFuncional,
                    onTelevisorFuncionalChange = { televisorFuncional = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && location.isNotBlank() && capacity.isNotBlank()) {
                        onCreate(
                            RoomCreateRequest(
                                name = name,
                                location = location,
                                capacity = capacity.toIntOrNull() ?: 0,
                                description = description.takeIf { it.isNotBlank() },
                                calefaccion = calefaccion,
                                energiaElectrica = energiaElectrica,
                                existeAseo = existeAseo,
                                plumones = plumones,
                                borrador = borrador,
                                pizarraLimpia = pizarraLimpia,
                                computadorFuncional = computadorFuncional,
                                cablesComputador = cablesComputador,
                                controlRemotoCamara = controlRemotoCamara,
                                televisorFuncional = televisorFuncional
                            )
                        )
                    }
                },
                enabled = name.isNotBlank() && location.isNotBlank() && capacity.isNotBlank()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRoomDialog(
    room: Room,
    onDismiss: () -> Unit,
    onUpdate: (RoomUpdateRequest) -> Unit
) {
    var name by remember { mutableStateOf(room.name) }
    var location by remember { mutableStateOf(room.location) }
    var capacity by remember { mutableStateOf(room.capacity.toString()) }
    var description by remember { mutableStateOf(room.description ?: "") }
    
    // Características booleanas
    var calefaccion by remember { mutableStateOf(room.calefaccion) }
    var energiaElectrica by remember { mutableStateOf(room.energiaElectrica) }
    var existeAseo by remember { mutableStateOf(room.existeAseo) }
    var plumones by remember { mutableStateOf(room.plumones) }
    var borrador by remember { mutableStateOf(room.borrador) }
    var pizarraLimpia by remember { mutableStateOf(room.pizarraLimpia) }
    var computadorFuncional by remember { mutableStateOf(room.computadorFuncional) }
    var cablesComputador by remember { mutableStateOf(room.cablesComputador) }
    var controlRemotoCamara by remember { mutableStateOf(room.controlRemotoCamara) }
    var televisorFuncional by remember { mutableStateOf(room.televisorFuncional) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Sala") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Información básica
                Text(
                    text = "Información Básica",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la sala *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Ubicación *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = capacity,
                    onValueChange = { capacity = it.filter { char -> char.isDigit() } },
                    label = { Text("Capacidad (personas) *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                
                // Características
                Text(
                    text = "Características y Equipamiento",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                RoomFeaturesCheckboxes(
                    calefaccion = calefaccion,
                    onCalefaccionChange = { calefaccion = it },
                    energiaElectrica = energiaElectrica,
                    onEnergiaElectricaChange = { energiaElectrica = it },
                    existeAseo = existeAseo,
                    onExisteAseoChange = { existeAseo = it },
                    plumones = plumones,
                    onPlumonesChange = { plumones = it },
                    borrador = borrador,
                    onBorradorChange = { borrador = it },
                    pizarraLimpia = pizarraLimpia,
                    onPizarraLimpiaChange = { pizarraLimpia = it },
                    computadorFuncional = computadorFuncional,
                    onComputadorFuncionalChange = { computadorFuncional = it },
                    cablesComputador = cablesComputador,
                    onCablesComputadorChange = { cablesComputador = it },
                    controlRemotoCamara = controlRemotoCamara,
                    onControlRemotoCamaraChange = { controlRemotoCamara = it },
                    televisorFuncional = televisorFuncional,
                    onTelevisorFuncionalChange = { televisorFuncional = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && location.isNotBlank() && capacity.isNotBlank()) {
                        onUpdate(
                            RoomUpdateRequest(
                                name = name,
                                location = location,
                                capacity = capacity.toIntOrNull() ?: 0,
                                description = description.takeIf { it.isNotBlank() },
                                calefaccion = calefaccion,
                                energiaElectrica = energiaElectrica,
                                existeAseo = existeAseo,
                                plumones = plumones,
                                borrador = borrador,
                                pizarraLimpia = pizarraLimpia,
                                computadorFuncional = computadorFuncional,
                                cablesComputador = cablesComputador,
                                controlRemotoCamara = controlRemotoCamara,
                                televisorFuncional = televisorFuncional
                            )
                        )
                    }
                },
                enabled = name.isNotBlank() && location.isNotBlank() && capacity.isNotBlank()
            ) {
                Text("Actualizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DeleteRoomDialog(
    room: Room,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar Sala") },
        text = { 
            Text("¿Estás seguro de que quieres eliminar la sala \"${room.name}\"? Esta acción no se puede deshacer.")
        },
        confirmButton = {
            TextButton(
                onClick = onDelete,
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

@Composable
fun RoomFeaturesCheckboxes(
    calefaccion: Boolean,
    onCalefaccionChange: (Boolean) -> Unit,
    energiaElectrica: Boolean,
    onEnergiaElectricaChange: (Boolean) -> Unit,
    existeAseo: Boolean,
    onExisteAseoChange: (Boolean) -> Unit,
    plumones: Boolean,
    onPlumonesChange: (Boolean) -> Unit,
    borrador: Boolean,
    onBorradorChange: (Boolean) -> Unit,
    pizarraLimpia: Boolean,
    onPizarraLimpiaChange: (Boolean) -> Unit,
    computadorFuncional: Boolean,
    onComputadorFuncionalChange: (Boolean) -> Unit,
    cablesComputador: Boolean,
    onCablesComputadorChange: (Boolean) -> Unit,
    controlRemotoCamara: Boolean,
    onControlRemotoCamaraChange: (Boolean) -> Unit,
    televisorFuncional: Boolean,
    onTelevisorFuncionalChange: (Boolean) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RoomFeatureCheckbox(
            icon = "🔥",
            label = "Calefacción",
            checked = calefaccion,
            onCheckedChange = onCalefaccionChange
        )
        
        RoomFeatureCheckbox(
            icon = "⚡",
            label = "Energía eléctrica",
            checked = energiaElectrica,
            onCheckedChange = onEnergiaElectricaChange
        )
        
        RoomFeatureCheckbox(
            icon = "🧹",
            label = "Aseo disponible",
            checked = existeAseo,
            onCheckedChange = onExisteAseoChange
        )
        
        RoomFeatureCheckbox(
            icon = "🖊️",
            label = "Plumones",
            checked = plumones,
            onCheckedChange = onPlumonesChange
        )
        
        RoomFeatureCheckbox(
            icon = "🧽",
            label = "Borrador",
            checked = borrador,
            onCheckedChange = onBorradorChange
        )
        
        RoomFeatureCheckbox(
            icon = "📋",
            label = "Pizarra limpia",
            checked = pizarraLimpia,
            onCheckedChange = onPizarraLimpiaChange
        )
        
        RoomFeatureCheckbox(
            icon = "💻",
            label = "Computador funcional",
            checked = computadorFuncional,
            onCheckedChange = onComputadorFuncionalChange
        )
        
        RoomFeatureCheckbox(
            icon = "🔌",
            label = "Cables para computador",
            checked = cablesComputador,
            onCheckedChange = onCablesComputadorChange
        )
        
        RoomFeatureCheckbox(
            icon = "📹",
            label = "Control remoto de cámara",
            checked = controlRemotoCamara,
            onCheckedChange = onControlRemotoCamaraChange
        )
        
        RoomFeatureCheckbox(
            icon = "📺",
            label = "Televisor funcional",
            checked = televisorFuncional,
            onCheckedChange = onTelevisorFuncionalChange
        )
    }
}

@Composable
fun RoomFeatureCheckbox(
    icon: String,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = icon,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
