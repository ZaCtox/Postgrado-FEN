package com.example.postgradofen.presentation.staff

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import coil.compose.AsyncImage
import com.example.postgradofen.domain.model.Staff
import com.example.postgradofen.presentation.common.components.LoadingIndicator
import java.io.File
import java.io.FileOutputStream

/**
 * Diálogo para crear nuevo miembro del personal con diseño wizard
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStaffDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String?, String?, String?, File?, String?) -> Unit,
    isLoading: Boolean = false
) {
    var nombre by remember { mutableStateOf("") }
    var cargo by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var anexo by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageFile by remember { mutableStateOf<File?>(null) }
    var selectedAvatarColor by remember { mutableStateOf("4d82bc") }
    
    val context = LocalContext.current
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            // Convert URI to File
            selectedImageFile = uriToFile(context, it)
        }
    }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    // Colores de avatar disponibles
    val avatarColors = mapOf(
        "005187" to "Azul oscuro",
        "4d82bc" to "Azul medio",
        "84b6f4" to "Azul claro",
        "00acc1" to "Cyan",
        "66bb6a" to "Verde",
        "ffa726" to "Naranja",
        "ef5350" to "Rojo",
        "ffca28" to "Amarillo",
        "ab47bc" to "Morado",
        "78909c" to "Gris"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Nuevo Miembro del Equipo",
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
                // Sección 1: Información Personal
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
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Información Personal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre Completo *") },
                        placeholder = { Text("Ej: Juan Pérez González") },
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
                        value = cargo,
                        onValueChange = { cargo = it },
                        label = { Text("Cargo *") },
                        placeholder = { Text("Ej: Coordinador de Postgrado y Magísteres") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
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
                
                // Sección 2: Foto de Perfil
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
                            "Foto de Perfil",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    // Preview de la foto
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0))
                            .border(4.dp, lightBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedImageUri != null) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            // Mostrar avatar generado
                            val initials = nombre.split(" ")
                                .take(2)
                                .mapNotNull { it.firstOrNull() }
                                .joinToString("")
                                .uppercase()
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(android.graphics.Color.parseColor("#$selectedAvatarColor"))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials.ifBlank { "?" },
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    // Botón para seleccionar foto
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedImageUri != null) Color(0xFF66BB6A) else mediumBlue
                        )
                    ) {
                        Icon(
                            if (selectedImageUri != null) Icons.Default.CheckCircle else Icons.Default.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (selectedImageUri != null) "Foto seleccionada" else "Seleccionar Foto",
                            color = Color.White
                        )
                    }
                    
                    if (selectedImageUri != null) {
                        TextButton(
                            onClick = {
                                selectedImageUri = null
                                selectedImageFile = null
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quitar foto", color = Color.Red)
                        }
                    }
                    
                    // Selector de color de avatar (solo si no hay foto)
                    if (selectedImageUri == null) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Color del Avatar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = primaryBlue
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Grid de colores (2 filas de 5)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                avatarColors.entries.chunked(5).forEach { row ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        row.forEach { (colorCode, colorName) ->
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .then(
                                                        if (selectedAvatarColor == colorCode) {
                                                            Modifier.border(
                                                                width = 3.dp,
                                                                color = Color.Black,
                                                                shape = CircleShape
                                                            )
                                                        } else Modifier
                                                    )
                                                    .clip(CircleShape)
                                                    .background(
                                                        Color(android.graphics.Color.parseColor("#$colorCode"))
                                                    )
                                                    .clickable { selectedAvatarColor = colorCode },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selectedAvatarColor == colorCode) {
                                                    Icon(
                                                        Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            
                            Text(
                                "💡 Si no subes una foto, se generará un avatar con las iniciales usando este color",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
                
                // Sección 3: Información de Contacto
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
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Información de Contacto",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Institucional *") },
                        placeholder = { Text("ejemplo@utalca.cl") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue
                        ),
                        supportingText = {
                            Text(
                                "💡 Debe ser un correo institucional @utalca.cl",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    )
                    
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono *") },
                        placeholder = { Text("+56 9 1234 5678") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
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
                    
                    OutlinedTextField(
                        value = anexo,
                        onValueChange = { anexo = it },
                        label = { Text("Anexo (opcional)") },
                        placeholder = { Text("Ej: 1234") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue
                        ),
                        supportingText = {
                            Text(
                                "💡 Número interno de la universidad",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    )
                }
                
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && cargo.isNotBlank()) {
                        onCreate(
                            nombre,
                            cargo,
                            telefono.takeIf { it.isNotBlank() },
                            anexo.takeIf { it.isNotBlank() },
                            email.takeIf { it.isNotBlank() },
                            selectedImageFile,
                            selectedAvatarColor
                        )
                    }
                },
                enabled = nombre.isNotBlank() && cargo.isNotBlank() && !isLoading,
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
                Text("Crear Miembro", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

/**
 * Diálogo para editar miembro del personal
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStaffDialog(
    staff: Staff,
    onDismiss: () -> Unit,
    onUpdate: (Int, String, String, String?, String?, String?, File?, String?) -> Unit,
    isLoading: Boolean = false
) {
    var nombre by remember { mutableStateOf(staff.nombre) }
    var cargo by remember { mutableStateOf(staff.cargo) }
    var email by remember { mutableStateOf(staff.email ?: "") }
    var telefono by remember { mutableStateOf(staff.telefono ?: "") }
    var anexo by remember { mutableStateOf(staff.anexo ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageFile by remember { mutableStateOf<File?>(null) }
    var selectedAvatarColor by remember { mutableStateOf(staff.avatarColor ?: "4d82bc") }
    
    val context = LocalContext.current
    
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            selectedImageFile = uriToFile(context, it)
        }
    }
    
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    val avatarColors = mapOf(
        "005187" to "Azul oscuro",
        "4d82bc" to "Azul medio",
        "84b6f4" to "Azul claro",
        "00acc1" to "Cyan",
        "66bb6a" to "Verde",
        "ffa726" to "Naranja",
        "ef5350" to "Rojo",
        "ffca28" to "Amarillo",
        "ab47bc" to "Morado",
        "78909c" to "Gris"
    )
    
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
                    "Editar Miembro del Equipo",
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
                // Sección 1: Información Personal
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
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Información Personal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre Completo *") },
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
                        value = cargo,
                        onValueChange = { cargo = it },
                        label = { Text("Cargo *") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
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
                
                // Sección 2: Foto de Perfil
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
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Foto de Perfil",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0))
                            .border(4.dp, lightBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            selectedImageUri != null -> {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            staff.foto != null -> {
                                AsyncImage(
                                    model = staff.foto,
                                    contentDescription = "Foto actual",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            else -> {
                                val initials = nombre.split(" ")
                                    .take(2)
                                    .mapNotNull { it.firstOrNull() }
                                    .joinToString("")
                                    .uppercase()
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(android.graphics.Color.parseColor("#$selectedAvatarColor"))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials.ifBlank { "?" },
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedImageUri != null) Color(0xFF66BB6A) else mediumBlue
                        )
                    ) {
                        Icon(
                            if (selectedImageUri != null) Icons.Default.CheckCircle else Icons.Default.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (selectedImageUri != null) "Nueva foto seleccionada" else "Cambiar Foto",
                            color = Color.White
                        )
                    }
                    
                    if (selectedImageUri != null) {
                        TextButton(
                            onClick = {
                                selectedImageUri = null
                                selectedImageFile = null
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quitar foto nueva", color = Color.Red)
                        }
                    }
                    
                    // Selector de color de avatar
                    if (selectedImageUri == null && staff.foto == null) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Color del Avatar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = primaryBlue
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                avatarColors.entries.chunked(5).forEach { row ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        row.forEach { (colorCode, _) ->
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .then(
                                                        if (selectedAvatarColor == colorCode) {
                                                            Modifier.border(
                                                                width = 3.dp,
                                                                color = Color.Black,
                                                                shape = CircleShape
                                                            )
                                                        } else Modifier
                                                    )
                                                    .clip(CircleShape)
                                                    .background(
                                                        Color(android.graphics.Color.parseColor("#$colorCode"))
                                                    )
                                                    .clickable { selectedAvatarColor = colorCode },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selectedAvatarColor == colorCode) {
                                                    Icon(
                                                        Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Sección 3: Información de Contacto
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
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Información de Contacto",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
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
                    
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = null,
                                tint = mediumBlue,
                                modifier = Modifier.size(20.dp)
                            )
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
                    
                    OutlinedTextField(
                        value = anexo,
                        onValueChange = { anexo = it },
                        label = { Text("Anexo") },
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
                }
                
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && cargo.isNotBlank()) {
                        onUpdate(
                            staff.id,
                            nombre,
                            cargo,
                            telefono.takeIf { it.isNotBlank() },
                            anexo.takeIf { it.isNotBlank() },
                            email.takeIf { it.isNotBlank() },
                            selectedImageFile,
                            selectedAvatarColor
                        )
                    }
                },
                enabled = nombre.isNotBlank() && cargo.isNotBlank() && !isLoading,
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
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

/**
 * Diálogo para eliminar miembro del personal
 */
@Composable
fun DeleteStaffDialog(
    staff: Staff,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isLoading: Boolean = false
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
                "Eliminar Miembro del Equipo",
                color = primaryBlue,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "¿Estás seguro de que deseas eliminar a ${staff.nombre}?",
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
                
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = errorRed
                )
            ) {
                Text("Eliminar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

/**
 * Función helper para convertir URI a File
 */
private fun uriToFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val tempFile = File.createTempFile("staff_photo", ".jpg", context.cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        tempFile
    } catch (e: Exception) {
        android.util.Log.e("StaffDialogs", "Error converting URI to File", e)
        null
    }
}
