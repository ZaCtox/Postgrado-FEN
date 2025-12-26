package com.example.postgradofen.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.postgradofen.domain.model.Novedad

@Composable
fun NovedadBanner(
    novedad: Novedad,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, iconColor, icon) = getNovedadStyle(novedad)
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (novedad.esUrgente) 8.dp else 4.dp
        ),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick ?: {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconColor.copy(alpha = 0.2f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = novedad.tipo,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Contenido
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Badge de urgente si aplica
                if (novedad.esUrgente) {
                    Surface(
                        color = Color(0xFFDC2626),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "🚨 URGENTE",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                
                // Título
                Text(
                    text = novedad.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Tipo y magister
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = novedad.tipo ?: "General",
                        style = MaterialTheme.typography.bodySmall,
                        color = iconColor,
                        fontWeight = FontWeight.Medium
                    )
                    
                    novedad.magisterNombre?.let { magister ->
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = magister,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Contenido (preview)
                Text(
                    text = novedad.contenido,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            
            // Flecha
            if (onClick != null) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Ver más",
                    tint = iconColor
                )
            }
        }
    }
}

@Composable
private fun getNovedadStyle(novedad: Novedad): Triple<Color, Color, ImageVector> {
    val icon = when (novedad.icono) {
        "info" -> Icons.Default.Info
        "warning" -> Icons.Default.Warning
        "check" -> Icons.Default.CheckCircle
        "calendar" -> Icons.Default.CalendarToday
        "alert" -> Icons.Default.Error
        else -> Icons.Default.Notifications
    }
    
    // Si es urgente, siempre usar color rojo
    if (novedad.esUrgente) {
        return Triple(
            Color(0xFFFFEBEE), // Fondo rojo claro
            Color(0xFFD32F2F), // Icono rojo
            Icons.Default.Warning // Icono de advertencia para urgentes
        )
    }
    
    return when (novedad.color) {
        "blue" -> Triple(
            Color(0xFFE3F2FD), // Fondo azul claro
            Color(0xFF1976D2), // Icono azul
            icon
        )
        "green" -> Triple(
            Color(0xFFE8F5E9), // Fondo verde claro
            Color(0xFF2E7D32), // Icono verde
            icon
        )
        "yellow" -> Triple(
            Color(0xFFFFF9C4), // Fondo amarillo claro
            Color(0xFFF57C00), // Icono naranja
            icon
        )
        "red" -> Triple(
            Color(0xFFFFEBEE), // Fondo rojo claro
            Color(0xFFD32F2F), // Icono rojo
            icon
        )
        "purple" -> Triple(
            Color(0xFFF3E5F5), // Fondo morado claro
            Color(0xFF7B1FA2), // Icono morado
            icon
        )
        else -> Triple(
            Color(0xFFF5F5F5), // Fondo gris claro
            Color(0xFF757575), // Icono gris
            icon
        )
    }
}

