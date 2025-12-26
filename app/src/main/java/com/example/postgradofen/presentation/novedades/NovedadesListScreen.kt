package com.example.postgradofen.presentation.novedades

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.presentation.novedades.NovedadesState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovedadesListScreen(
    onNovedadClick: (Novedad) -> Unit,
    onBackClick: () -> Unit,
    viewModel: NovedadesSharedViewModel = hiltViewModel()
) {
    val novedades by viewModel.novedades.collectAsState()
    val uiState = NovedadesListUiState(
        isLoading = false,
        novedades = novedades,
        error = null
    )
    
    Scaffold(
        topBar = {
            // TopAppBar moderno con gradiente
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF005187),
                                    Color(0xFF1976D2)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Todas las Novedades",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Error al cargar novedades",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.error ?: "Error desconocido",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            uiState.novedades.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No hay novedades disponibles",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.novedades) { novedad ->
                        NovedadCard(
                            novedad = novedad,
                            onClick = { 
                                NovedadesState.setSelectedNovedad(novedad)
                                onNovedadClick(novedad) 
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NovedadCard(
    novedad: Novedad,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        border = if (novedad.esUrgente) {
            androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFD32F2F))
        } else {
            null
        },
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (novedad.esUrgente) 4.dp else 2.dp
        ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header con icono circular y badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Icono circular de la novedad
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = when (novedad.color) {
                        "blue" -> Color(0xFF1976D2)
                        "green" -> Color(0xFF2E7D32)
                        "yellow" -> Color(0xFFF57C00)
                        "red" -> Color(0xFFD32F2F)
                        "purple" -> Color(0xFF7B1FA2)
                        else -> Color(0xFF757575)
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (novedad.icono) {
                                "info" -> Icons.Default.Info
                                "warning" -> Icons.Default.Warning
                                "check" -> Icons.Default.CheckCircle
                                "calendar" -> Icons.Default.CalendarToday
                                "alert" -> Icons.Default.Error
                                else -> Icons.Default.Notifications
                            },
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = Color.White
                        )
                    }
                }
                
                // Badges de tipo y urgente
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Badge urgente (más prominente si es urgente)
                    if (novedad.esUrgente) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFD32F2F)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "URGENTE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    // Badge de tipo con emoji
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (novedad.tipo) {
                            "academica" -> Color(0xFFE3F2FD)
                            "evento" -> Color(0xFFE8F5E9)
                            "admision" -> Color(0xFFFFF3E0)
                            "institucional" -> Color(0xFFF3E5F5)
                            "administrativa" -> Color(0xFFFFEBEE)
                            "sistema" -> Color(0xFFE0F2F1)
                            "oportunidad" -> Color(0xFFFFF8E1)
                            "servicio" -> Color(0xFFE8EAF6)
                            "mantenimiento" -> Color(0xFFFCE4EC)
                            else -> Color(0xFFF5F5F5)
                        }
                    ) {
                        Text(
                            text = when (novedad.tipo) {
                                "academica" -> "📚 Académica"
                                "evento" -> "🎉 Evento"
                                "admision" -> "📝 Admisión"
                                "institucional" -> "🏛️ Institucional"
                                "administrativa" -> "📋 Administrativa"
                                "sistema" -> "⚙️ Sistema"
                                "oportunidad" -> "💡 Oportunidad"
                                "servicio" -> "🛎️ Servicio"
                                "mantenimiento" -> "🔧 Mantenimiento"
                                else -> "📢 General"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when (novedad.tipo) {
                                "academica" -> Color(0xFF1976D2)
                                "evento" -> Color(0xFF2E7D32)
                                "admision" -> Color(0xFFF57C00)
                                "institucional" -> Color(0xFF7B1FA2)
                                "administrativa" -> Color(0xFFD32F2F)
                                "sistema" -> Color(0xFF00695C)
                                "oportunidad" -> Color(0xFFF9A825)
                                "servicio" -> Color(0xFF3F51B5)
                                "mantenimiento" -> Color(0xFFE91E63)
                                else -> Color(0xFF757575)
                            },
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Título
            Text(
                text = novedad.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Contenido (truncado)
            Text(
                text = novedad.contenido,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.4
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Footer con fecha y acción
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Footer con información mejorado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Fecha de publicación con ícono
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1976D2).copy(alpha = 0.1f),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF1976D2)
                            )
                        }
                    }
                    Text(
                        text = formatDate(novedad.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Ver más con flecha
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Ver más",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF1976D2),
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF1976D2)
                    )
                }
            }
        }
    }
}

@Composable
private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e2: Exception) {
            dateString
        }
    }
}
