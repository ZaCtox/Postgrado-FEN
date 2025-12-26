package com.example.postgradofen.presentation.theme

import androidx.compose.ui.graphics.Color

// Primarios
val Primary = Color(0xFF0F172A)        // Azul oscuro (fondo principal)
val PrimaryLight = Color(0xFF1E293B)   // Azul oscuro claro
val Secondary = Color(0xFF3B82F6)      // Azul brillante (botones, enlaces)
val Accent = Color(0xFF10B981)         // Verde (éxito)

// Superficie y fondo
val Background = Color(0xFFF8FAFC)     // Gris muy claro
val Surface = Color(0xFFFFFFFF)        // Blanco
val SurfaceDark = Color(0xFF0F172A)    // Fondo oscuro

// Texto
val TextPrimary = Color(0xFF1E293B)    // Texto principal
val TextSecondary = Color(0xFF64748B)  // Texto secundario
val TextWhite = Color(0xFFFFFFFF)      // Texto en fondos oscuros

// Estados
val Success = Color(0xFF10B981)        // Verde
val Warning = Color(0xFFF59E0B)        // Amarillo/Naranja
val Error = Color(0xFFEF4444)          // Rojo
val Info = Color(0xFF3B82F6)           // Azul

// Bordes y divisores
val Border = Color(0xFFE2E8F0)
val Divider = Color(0xFFCBD5E1)

// Colores del Indicador de Severidad (1-10)
object SeverityColors {
    // Normal (1-2) - Verde azulado
    val Level1 = Color(0xFF4DBCC6)
    val Level2 = Color(0xFF3C9EAA)
    
    // Leve (3-4) - Amarillo oscuro
    val Level3 = Color(0xFF8B8232)
    val Level4 = Color(0xFFB4A53C)
    
    // Moderado (5-6) - Naranja
    val Level5 = Color(0xFFFFCC00)
    val Level6 = Color(0xFFFF9900)
    
    // Fuerte (7-8) - Naranja rojizo
    val Level7 = Color(0xFFFF6600)
    val Level8 = Color(0xFFFF3300)
    
    // Crítico (9-10) - Rojo
    val Level9 = Color(0xFFFF0000)
    val Level10 = Color(0xFFCC0000)
    
    fun getColor(level: Int): Color {
        return when (level) {
            1 -> Level1
            2 -> Level2
            3 -> Level3
            4 -> Level4
            5 -> Level5
            6 -> Level6
            7 -> Level7
            8 -> Level8
            9 -> Level9
            10 -> Level10
            else -> Level5
        }
    }
    
    fun getLabel(level: Int): String {
        return when (level) {
            in 1..2 -> "Normal"
            in 3..4 -> "Leve"
            in 5..6 -> "Moderado"
            in 7..8 -> "Fuerte"
            in 9..10 -> "Crítico"
            else -> "Moderado"
        }
    }
}

