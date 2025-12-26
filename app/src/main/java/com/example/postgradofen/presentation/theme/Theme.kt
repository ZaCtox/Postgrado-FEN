package com.example.postgradofen.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Secondary,
    onPrimary = TextWhite,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = TextWhite,
    secondary = Accent,
    onSecondary = TextWhite,
    tertiary = Warning,
    onTertiary = TextWhite,
    background = SurfaceDark,
    onBackground = TextWhite,
    surface = PrimaryLight,
    onSurface = TextWhite,
    surfaceVariant = Primary,
    onSurfaceVariant = TextSecondary,
    error = Error,
    onError = TextWhite,
    outline = Border,
    outlineVariant = Divider
)

private val LightColorScheme = lightColorScheme(
    primary = Secondary,
    onPrimary = TextWhite,
    primaryContainer = Color(0xFFEFF6FF),
    onPrimaryContainer = Primary,
    secondary = Accent,
    onSecondary = TextWhite,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = Warning,
    onTertiary = TextWhite,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    error = Error,
    onError = TextWhite,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
    outline = Border,
    outlineVariant = Divider
)

@Composable
fun PostgradoFENTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            window.navigationBarColor = Color.White.toArgb() // Barra de navegación blanca
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true // Iconos oscuros en barra blanca
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

