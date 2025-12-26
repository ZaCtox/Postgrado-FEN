package com.example.postgradofen.presentation.users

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.postgradofen.domain.model.User
import com.example.postgradofen.presentation.common.components.LoadingIndicator
import java.io.File

// Lista de roles disponibles
val USER_ROLES = listOf(
    "director_administrativo",
    "decano",
    "director_programa",
    "asistente_programa",
    "docente",
    "técnico",
    "auxiliar",
    "asistente_postgrado"
)

/**
 * Diálogo para crear nuevo usuario con diseño wizard
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateUserDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String?) -> Unit,
    isLoading: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }
    var selectedRol by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAvatarColor by remember { mutableStateOf("4d82bc") }
    var showRolMenu by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showPasswordConfirm by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedImageUri = it }
    }
    
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val lightBlueBg = Color(0xFFC4DAFA).copy(alpha = 0.3f)
    val whiteBlue = Color(0xFFFCFFFF)
    
    // Colores de avatar de la web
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
                    "Nuevo Usuario",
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
                // Sección 1: Información del Usuario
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
                            "Información del Usuario",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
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
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo Electrónico *") },
                        placeholder = { Text("ejemplo@utalca.cl") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = mediumBlue)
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
                                "💡 Dirección de correo electrónico válida",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    )
                    
                    // Dropdown de rol
                    ExposedDropdownMenuBox(
                        expanded = showRolMenu,
                        onExpandedChange = { showRolMenu = !showRolMenu }
                    ) {
                        OutlinedTextField(
                            value = if (selectedRol.isBlank()) "Seleccionar rol" else selectedRol.replace("_", " ").replaceFirstChar { it.uppercase() },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Rol del Usuario *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showRolMenu) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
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
                                    "💡 Selecciona el rol que tendrá el usuario en el sistema",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showRolMenu,
                            onDismissRequest = { showRolMenu = false }
                        ) {
                            USER_ROLES.forEach { rol ->
                                DropdownMenuItem(
                                    text = { Text(rol.replace("_", " ").replaceFirstChar { it.uppercase() }) },
                                    onClick = {
                                        selectedRol = rol
                                        showRolMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (showPassword) "Ocultar" else "Mostrar",
                                    tint = mediumBlue
                                )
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
                    
                    OutlinedTextField(
                        value = passwordConfirmation,
                        onValueChange = { passwordConfirmation = it },
                        label = { Text("Confirmar Contraseña *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showPasswordConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPasswordConfirm = !showPasswordConfirm }) {
                                Icon(
                                    if (showPasswordConfirm) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (showPasswordConfirm) "Ocultar" else "Mostrar",
                                    tint = mediumBlue
                                )
                            }
                        },
                        isError = passwordConfirmation.isNotBlank() && password != passwordConfirmation,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            unfocusedBorderColor = lightBlue,
                            cursorColor = mediumBlue,
                            focusedLabelColor = mediumBlue,
                            unfocusedContainerColor = whiteBlue,
                            focusedContainerColor = whiteBlue,
                            errorBorderColor = Color(0xFFEF5350)
                        )
                    )
                    
                    if (passwordConfirmation.isNotBlank() && password != passwordConfirmation) {
                        Text(
                            text = "⚠️ Las contraseñas no coinciden",
                            color = Color(0xFFEF5350),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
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
                    
                    // Preview del avatar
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
                            // Avatar generado
                            val initials = name.split(" ")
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
                            onClick = { selectedImageUri = null },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quitar foto", color = Color.Red)
                        }
                    }
                    
                    // Selector de color (solo si no hay foto)
                    if (selectedImageUri == null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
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
                            
                            Text(
                                "💡 Si no subes una foto, se generará un avatar con las iniciales usando este color",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
                
                // Sección 3: Notificación de Correo
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE3F2FD) // Azul claro
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = mediumBlue,
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                "📧 Notificación por Correo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = primaryBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Se enviará un correo a ${email.ifBlank { "(email)" }} con las credenciales de acceso.",
                                style = MaterialTheme.typography.bodySmall,
                                color = mediumBlue
                            )
                        }
                    }
                }
                
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && password == passwordConfirmation && selectedRol.isNotBlank()) {
                        onCreate(name, email, password, passwordConfirmation, selectedRol, selectedAvatarColor)
                    }
                },
                enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && 
                         passwordConfirmation.isNotBlank() && password == passwordConfirmation && 
                         selectedRol.isNotBlank() && !isLoading,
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
                Text("Crear Usuario", color = Color.White)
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
 * Diálogo para editar usuario
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUserDialog(
    user: User,
    onDismiss: () -> Unit,
    onUpdate: (Int, String?, String?, String?, String?, String?, String?) -> Unit,
    isLoading: Boolean = false
) {
    var name by remember { mutableStateOf(user.name) }
    var email by remember { mutableStateOf(user.email) }
    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }
    var selectedRol by remember { mutableStateOf(user.rol) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAvatarColor by remember { mutableStateOf(user.avatarColor?.replace("#", "") ?: "4d82bc") }
    var showRolMenu by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showPasswordConfirm by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedImageUri = it }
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
                    "Editar Usuario",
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
                // Sección 1: Información del Usuario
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
                            "Información del Usuario",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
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
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo Electrónico *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = mediumBlue)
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
                    
                    ExposedDropdownMenuBox(
                        expanded = showRolMenu,
                        onExpandedChange = { showRolMenu = !showRolMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedRol.replace("_", " ").replaceFirstChar { it.uppercase() },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Rol *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showRolMenu) },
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
                            expanded = showRolMenu,
                            onDismissRequest = { showRolMenu = false }
                        ) {
                            USER_ROLES.forEach { rol ->
                                DropdownMenuItem(
                                    text = { Text(rol.replace("_", " ").replaceFirstChar { it.uppercase() }) },
                                    onClick = {
                                        selectedRol = rol
                                        showRolMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Text(
                        "💡 Cambiar Contraseña (opcional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryBlue,
                        fontWeight = FontWeight.Medium
                    )
                    
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Nueva Contraseña (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = mediumBlue
                                )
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
                    
                    if (password.isNotBlank()) {
                        OutlinedTextField(
                            value = passwordConfirmation,
                            onValueChange = { passwordConfirmation = it },
                            label = { Text("Confirmar Nueva Contraseña") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = if (showPasswordConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPasswordConfirm = !showPasswordConfirm }) {
                                    Icon(
                                        if (showPasswordConfirm) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = mediumBlue
                                    )
                                }
                            },
                            isError = passwordConfirmation.isNotBlank() && password != passwordConfirmation,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = mediumBlue,
                                unfocusedBorderColor = lightBlue,
                                cursorColor = mediumBlue,
                                focusedLabelColor = mediumBlue,
                                unfocusedContainerColor = whiteBlue,
                                focusedContainerColor = whiteBlue,
                                errorBorderColor = Color(0xFFEF5350)
                            )
                        )
                        
                        if (passwordConfirmation.isNotBlank() && password != passwordConfirmation) {
                            Text(
                                text = "⚠️ Las contraseñas no coinciden",
                                color = Color(0xFFEF5350),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                
                // Sección 2: Foto (similar a crear pero sin la notificación)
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
                            user.foto != null -> {
                                AsyncImage(
                                    model = user.foto,
                                    contentDescription = "Foto actual",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            else -> {
                                val initials = name.split(" ")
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
                            onClick = { selectedImageUri = null },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quitar foto nueva", color = Color.Red)
                        }
                    }
                    
                    // Selector de color (solo si no hay foto)
                    if (selectedImageUri == null && user.foto == null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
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
                
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && email.isNotBlank() && 
                        (password.isEmpty() || password == passwordConfirmation)) {
                        onUpdate(
                            user.id,
                            name,
                            email,
                            password.takeIf { it.isNotBlank() },
                            passwordConfirmation.takeIf { it.isNotBlank() },
                            selectedRol,
                            selectedAvatarColor
                        )
                    }
                },
                enabled = name.isNotBlank() && email.isNotBlank() && 
                         (password.isEmpty() || password == passwordConfirmation) && !isLoading,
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
 * Diálogo para eliminar usuario
 */
@Composable
fun DeleteUserDialog(
    user: User,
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
                "Eliminar Usuario",
                color = primaryBlue,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "¿Estás seguro de que deseas eliminar a ${user.name}?",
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
                
                if (user.rol == "director_administrativo" || user.rol == "decano") {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFF3E0) // Naranja claro
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Este usuario tiene permisos elevados. Asegúrate de no eliminar el último administrador.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE65100)
                            )
                        }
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
