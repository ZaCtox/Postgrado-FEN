package com.example.postgradofen.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Colores FEN basados en el logo
object FenColors {
    // Colores principales del logo
    val PurpleDark = Color(0xFF2E1065)      // Púrpura oscuro del "FEN" y "UTALCA"
    val OrangeVibrant = Color(0xFFFF6B35)   // Naranja de "FACULTAD ECONOMÍA Y NEGOCIOS"
    
    // Colores adicionales
    val PurpleLight = Color(0xFF4A148C)     // Púrpura más claro
    val OrangeLight = Color(0xFFFF8A65)     // Naranja más claro
    val GrayLight = Color(0xFFF5F5F5)       // Gris claro
    val GrayDark = Color(0xFF1A1A1A)        // Gris oscuro
}

// Tema FEN1 (Oscuro)
val Fen1DarkColorScheme = darkColorScheme(
    primary = FenColors.OrangeVibrant,
    onPrimary = Color.White,
    primaryContainer = FenColors.OrangeLight,
    onPrimaryContainer = FenColors.PurpleDark,
    
    secondary = FenColors.PurpleLight,
    onSecondary = Color.White,
    secondaryContainer = FenColors.PurpleDark,
    onSecondaryContainer = FenColors.OrangeVibrant,
    
    tertiary = FenColors.OrangeLight,
    onTertiary = FenColors.PurpleDark,
    
    background = FenColors.GrayDark,
    onBackground = Color.White,
    surface = Color(0xFF2A2A2A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF3A3A3A),
    onSurfaceVariant = Color(0xFFCCCCCC),
    
    error = Color(0xFFFF5252),
    onError = Color.White,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    
    outline = FenColors.OrangeVibrant,
    outlineVariant = Color(0xFF4A4A4A),
    scrim = Color.Black.copy(alpha = 0.5f)
)

// Tema FEN2 (Claro)
val Fen2LightColorScheme = lightColorScheme(
    primary = FenColors.PurpleDark,
    onPrimary = Color.White,
    primaryContainer = FenColors.PurpleLight,
    onPrimaryContainer = FenColors.OrangeVibrant,
    
    secondary = FenColors.OrangeVibrant,
    onSecondary = Color.White,
    secondaryContainer = FenColors.OrangeLight,
    onSecondaryContainer = FenColors.PurpleDark,
    
    tertiary = FenColors.PurpleLight,
    onTertiary = Color.White,
    
    background = Color.White,
    onBackground = FenColors.PurpleDark,
    surface = Color.White,
    onSurface = FenColors.PurpleDark,
    surfaceVariant = FenColors.GrayLight,
    onSurfaceVariant = Color(0xFF4A4A4A),
    
    error = Color(0xFFD32F2F),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    
    outline = FenColors.PurpleDark,
    outlineVariant = Color(0xFFCCCCCC),
    scrim = Color.Black.copy(alpha = 0.5f)
)

@Composable
fun FenTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (isDarkTheme) {
        Fen1DarkColorScheme
    } else {
        Fen2LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as android.app.Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            window.navigationBarColor = Color.White.toArgb() // Barra de navegación blanca
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true // Iconos oscuros en barra blanca
        }
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FenTypography,
        content = content
    )
}

// Tipografía FEN
val FenTypography = Typography(
    displayLarge = Typography().displayLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    displayMedium = Typography().displayMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    displaySmall = Typography().displaySmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    headlineLarge = Typography().headlineLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    headlineMedium = Typography().headlineMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    headlineSmall = Typography().headlineSmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    titleLarge = Typography().titleLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    titleMedium = Typography().titleMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
    ),
    titleSmall = Typography().titleSmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
    ),
    bodyLarge = Typography().bodyLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    ),
    bodyMedium = Typography().bodyMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    ),
    bodySmall = Typography().bodySmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    ),
    labelLarge = Typography().labelLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    ),
    labelMedium = Typography().labelMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    ),
    labelSmall = Typography().labelSmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    )
)
