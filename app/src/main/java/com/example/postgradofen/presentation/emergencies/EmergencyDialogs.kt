package com.example.postgradofen.presentation.emergencies

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.postgradofen.domain.model.Emergency

/**
 * Diálogo para crear una nueva emergencia
 */
@Composable
fun CreateEmergencyDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, message: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    val errorRed = Color(0xFFDC2626)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        icon = {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = errorRed,
                modifier = Modifier.size(32.dp)
            )
        },
        title = { 
            Text(
                "Nueva Emergencia",
                color = primaryBlue,
                fontWeight = FontWeight.Bold
            ) 
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Advertencia importante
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
                            text = "Al crear una emergencia, todas las demás serán desactivadas automáticamente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = errorRed
                        )
                    }
                }
                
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
                                imageVector = Icons.Default.Warning,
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
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título de la Emergencia *") },
                        placeholder = { Text("Ej: Mantenimiento programado del sistema") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        maxLines = 1,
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
                
                // Sección 2: Mensaje Detallado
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
                            "Detalles del Mensaje",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Mensaje de Emergencia *") },
                        placeholder = { Text("Describe detalladamente la situación de emergencia...") },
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
                    
                    Text(
                        text = "⏰ La emergencia expirará automáticamente en 24 horas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && message.isNotBlank()) {
                        onCreate(title, message)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank() && message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = errorRed,
                    disabledContainerColor = errorRed.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Crear Emergencia", color = Color.White)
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
 * Diálogo para editar una emergencia
 */
@Composable
fun EditEmergencyDialog(
    emergency: Emergency,
    onDismiss: () -> Unit,
    onUpdate: (id: Int, title: String, message: String) -> Unit
) {
    var title by remember { mutableStateOf(emergency.title) }
    var message by remember { mutableStateOf(emergency.message) }
    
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
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Editar Emergencia",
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
                                imageVector = Icons.Default.Warning,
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
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título de la Emergencia *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        maxLines = 1,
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
                
                // Sección 2: Mensaje Detallado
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
                            "Detalles del Mensaje",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Mensaje de Emergencia *") },
                        placeholder = { Text("Describe detalladamente la situación...") },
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && message.isNotBlank()) {
                        onUpdate(emergency.id, title, message)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank() && message.isNotBlank(),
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
 * Diálogo para desactivar una emergencia
 */
@Composable
fun DeactivateEmergencyDialog(
    emergency: Emergency,
    onDismiss: () -> Unit,
    onDeactivate: (Int) -> Unit
) {
    val errorRed = Color(0xFFDC2626)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        icon = {
            Icon(
                Icons.Default.Block,
                contentDescription = null,
                tint = errorRed,
                modifier = Modifier.size(32.dp)
            )
        },
        title = { 
            Text(
                "Desactivar Emergencia",
                color = Color(0xFF005187),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "¿Estás seguro de que deseas desactivar la emergencia \"${emergency.title}\"?",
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
                            text = "Esta acción no puede deshacerse.",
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
                    onDeactivate(emergency.id)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = errorRed
                )
            ) {
                Text("Desactivar", color = Color.White)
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
 * Diálogo para confirmar eliminación de emergencia
 */
@Composable
fun DeleteEmergencyDialog(
    emergency: Emergency,
    onDismiss: () -> Unit,
    onDelete: (Int) -> Unit
) {
    val errorRed = Color(0xFFDC2626)
    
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
                "Eliminar Emergencia",
                color = Color(0xFF005187),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "¿Estás seguro de que deseas eliminar permanentemente la emergencia \"${emergency.title}\"?",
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
                    onDelete(emergency.id)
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

