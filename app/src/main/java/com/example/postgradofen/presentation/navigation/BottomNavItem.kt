package com.example.postgradofen.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val screen: Screen
)

// Bottom nav items for unauthenticated users
val publicBottomNavItems = listOf(
    BottomNavItem(
        title = "Inicio",
        icon = Icons.Default.Home,
        screen = Screen.Home
    ),
    BottomNavItem(
        title = "Calendario",
        icon = Icons.Default.CalendarToday,
        screen = Screen.Calendar
    ),
    BottomNavItem(
        title = "Registros",
        icon = Icons.Default.Description,
        screen = Screen.Informes
    ),
    BottomNavItem(
        title = "Perfil",
        icon = Icons.Default.Person,
        screen = Screen.Profile
    )
)

// Bottom nav items for authenticated users
val authenticatedBottomNavItems = listOf(
    BottomNavItem(
        title = "Dashboard",
        icon = Icons.Default.Dashboard,
        screen = Screen.Dashboard
    ),
    BottomNavItem(
        title = "Calendario",
        icon = Icons.Default.CalendarToday,
        screen = Screen.Calendar
    ),
    BottomNavItem(
        title = "Registros",
        icon = Icons.Default.Description,
        screen = Screen.Informes
    ),
    BottomNavItem(
        title = "Perfil",
        icon = Icons.Default.Person,
        screen = Screen.Profile
    )
)

