package com.example.postgradofen.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class DrawerMenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val description: String? = null,
    val badge: String? = null,
    val badgeColor: androidx.compose.ui.graphics.Color? = null,
    val requiredRoles: List<String> = emptyList() // Si está vacío, visible para todos
)

data class DrawerSection(
    val title: String,
    val items: List<DrawerMenuItem>,
    val requiredRoles: List<String> = emptyList()
)

// Función para obtener secciones del menú según el rol del usuario
fun getDrawerSections(userRole: String): List<DrawerSection> {
    // ===== PERMISOS POR ROL SEGÚN ESPECIFICACIONES =====
    
    // 🎓 DECANO: Solo lectura a todo el sistema
    val isDecano = userRole == "decano"
    
    // 👨‍💼 DIRECTOR ADMINISTRATIVO: Control total del sistema
    val isDirectorAdmin = userRole == "director_administrativo"
    
    // 🎯 DIRECTOR PROGRAMA: Gestión académica y soporte básico
    val isDirectorPrograma = userRole == "director_programa"
    
    // 📋 ASISTENTE PROGRAMA: Gestión académica y soporte
    val isAsistentePrograma = userRole == "asistente_programa"
    
    // 📊 ASISTENTE POSTGRADO: Soporte y administración básica
    val isAsistentePostgrado = userRole == "asistente_postgrado"
    
    // 👨‍🏫 DOCENTE: Solo calendario y clases
    val isDocente = userRole == "docente"
    
    // 🔧 TÉCNICO: Solo incidencias
    val isTecnico = userRole == "técnico"
    
    // 🛠️ AUXILIAR: Solo incidencias
    val isAuxiliar = userRole == "auxiliar"
    
    // ===== PERMISOS ACADÉMICOS (según matriz actualizada) =====
    val canClases = userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado", "docente")
    val canCourses = userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa")
    val canPeriods = userRole in listOf("director_administrativo", "decano")
    val canRooms = userRole in listOf("director_administrativo", "decano", "asistente_programa")
    val canMagisters = userRole in listOf("director_administrativo", "decano")
    val showAcademica = canClases || canCourses || canPeriods || canRooms || canMagisters

    // ===== PERMISOS DE SOPORTE =====
    val canIncidencias = userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado", "técnico", "auxiliar")
    val canInformes = userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado")
    val canEmergencias = userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado")
    val showSoporte = canIncidencias || canInformes || canEmergencias

    // ===== PERMISOS ADMINISTRATIVOS =====
    val canUsuarios = userRole in listOf("director_administrativo", "decano")
    val canStaff = userRole in listOf("director_administrativo", "decano")
    val canNovedades = userRole in listOf("director_administrativo", "decano", "asistente_postgrado")
    val canDailyReports = userRole in listOf("asistente_postgrado", "decano")
    val canAnalytics = userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_postgrado")
    val showAdmin = canUsuarios || canStaff || canNovedades

    val sections = mutableListOf<DrawerSection>()

    // ===== SECCIÓN PRINCIPAL =====
    sections.add(DrawerSection(
        title = "Principal",
        items = listOf(
            DrawerMenuItem(
                title = "Dashboard",
                icon = Icons.Default.Dashboard,
                route = Screen.Dashboard.route
            ),
            DrawerMenuItem(
                title = "Calendario",
                icon = Icons.Default.CalendarToday,
                route = Screen.Calendar.route
            )
        )
    ))

    // ===== GESTIÓN ACADÉMICA =====
    // Todos ven esta sección (excepto roles que no tienen ningún permiso académico)
    val academicItems = mutableListOf<DrawerMenuItem>()
    
    // Clases: director_administrativo, decano, director_programa, asistente_programa, asistente_postgrado, docente, técnico, auxiliar VEN
    if (userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado", "docente", "técnico", "auxiliar")) {
        academicItems.add(DrawerMenuItem(
            title = "Clases",
            icon = Icons.Default.Class,
            route = Screen.ClasesAdmin.route
        ))
    }
    
    // Programas (Magísteres): TODOS pueden VER
    academicItems.add(DrawerMenuItem(
        title = "Programas",
        icon = Icons.Default.School,
        route = Screen.MagistersList.route
    ))
    
    // Módulos (Courses): TODOS pueden VER
    academicItems.add(DrawerMenuItem(
        title = "Módulos",
        icon = Icons.Default.MenuBook,
        route = Screen.Modulos.route
    ))
    
    // Períodos: TODOS pueden VER
    academicItems.add(DrawerMenuItem(
        title = "Períodos",
        icon = Icons.Default.DateRange,
        route = Screen.Periods.route
    ))
    
    // Salas: TODOS pueden VER
    academicItems.add(DrawerMenuItem(
        title = "Salas",
        icon = Icons.Default.MeetingRoom,
        route = Screen.RoomsAdmin.route
    ))
    
    if (academicItems.isNotEmpty()) {
        sections.add(DrawerSection(
            title = "Gestión Académica",
            items = academicItems
        ))
    }

    // ===== SOPORTE =====
    // Todos pueden VER incidencias, informes y emergencias según matriz
    val soporteItems = mutableListOf<DrawerMenuItem>()
    
    // Incidencias: TODOS los roles pueden VER
    soporteItems.add(DrawerMenuItem(
        title = "Incidencias",
        icon = Icons.Default.ReportProblem,
        route = Screen.Incidents.route,
        badge = "0", // TODO: Cargar contador real
        badgeColor = Color(0xFFDC2626)
    ))
    
    // Informes: director_administrativo, decano, director_programa, asistente_programa, asistente_postgrado, docente, técnico, auxiliar VEN
    if (userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado", "docente", "técnico", "auxiliar")) {
        soporteItems.add(DrawerMenuItem(
            title = "Registros",
            icon = Icons.Default.Description,
            route = Screen.InformesAdmin.route
        ))
    }
    
    // Emergencias: TODOS los roles pueden VER
    soporteItems.add(DrawerMenuItem(
        title = "Emergencias",
        icon = Icons.Default.Warning,
        route = Screen.Emergencies.route
    ))
    
    if (soporteItems.isNotEmpty()) {
        sections.add(DrawerSection(
            title = "Soporte",
            items = soporteItems
        ))
    }

    // ===== ADMINISTRACIÓN =====
    val adminItems = mutableListOf<DrawerMenuItem>()
    
    // Novedades: director_administrativo, decano, asistente_postgrado VEN; otros también pueden ver pero sin editar
    if (userRole in listOf("director_administrativo", "decano", "director_programa", "asistente_programa", "asistente_postgrado", "docente", "técnico", "auxiliar")) {
        adminItems.add(DrawerMenuItem(
            title = "Novedades",
            icon = Icons.Default.Notifications,
            route = Screen.NovedadesAdmin.route
        ))
    }
    
    // Staff: TODOS pueden VER
    adminItems.add(DrawerMenuItem(
        title = "Nuestro Equipo",
        icon = Icons.Default.People,
        route = Screen.StaffAdmin.route
    ))
    
    // Usuarios: solo director_administrativo y decano
    if (canUsuarios) {
        adminItems.add(DrawerMenuItem(
            title = "Usuarios",
            icon = Icons.Default.SupervisedUserCircle,
            route = Screen.UsersAdmin.route
        ))
    }
    
    if (adminItems.isNotEmpty()) {
        sections.add(DrawerSection(
            title = "Administración",
            items = adminItems
        ))
    }
    
    // ===== REPORTES DIARIOS =====
    // Solo para asistente_postgrado y decano
    if (canDailyReports) {
        val sectionTitle = if (userRole == "decano") "Supervisión" else "Postgrado"
        sections.add(DrawerSection(
            title = sectionTitle,
            items = listOf(
                DrawerMenuItem(
                    title = "Reportes Diarios",
                    icon = Icons.Default.Assignment,
                    route = Screen.DailyReports.route,
                    description = if (userRole == "decano") "Supervisión de reportes diarios" else "Gestión de reportes diarios"
                )
            )
        ))
    }
    
    // ===== ANALYTICS / ESTADÍSTICAS =====
    // director_administrativo, decano, director_programa, asistente_postgrado
    if (canAnalytics) {
        sections.add(DrawerSection(
            title = "Estadísticas",
            items = listOf(
                DrawerMenuItem(
                    title = "Análisis",
                    icon = Icons.Default.Analytics,
                    route = "analytics",
                    description = "Estadísticas y métricas del sistema"
                )
            )
        ))
    }

    return sections
}

@Composable
fun AppNavigationDrawer(
    currentRoute: String?,
    userName: String,
    userEmail: String,
    userRole: String,
    onItemClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalDrawerSheet(
        modifier = modifier.width(320.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Header with user info and quick actions
            DrawerHeader(
                userName = userName,
                userEmail = userEmail,
                userRole = userRole,
                onProfileClick = onProfileClick,
                onLogoutClick = onLogoutClick
            )
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            // Menu items con scroll
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val sections = getDrawerSections(userRole)
                
                sections.forEach { section ->
                    DrawerExpandableSection(
                        section = section,
                        currentRoute = currentRoute,
                        onItemClick = onItemClick
                    )
                }
            }
            
            // Footer
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            DrawerFooter()
        }
    }
}

@Composable
private fun DrawerExpandableSection(
    section: DrawerSection,
    currentRoute: String?,
    onItemClick: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) } // Colapsado por defecto
    
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Header de la sección (clickeable)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = section.title.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Colapsar" else "Expandir",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        // Items de la sección (solo si está expandida)
        if (isExpanded) {
            section.items.forEach { item ->
                DrawerItem(
                    item = item,
                    selected = currentRoute == item.route,
                    onClick = { onItemClick(item.route) }
                )
            }
        }
        
        // Separador entre secciones
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun DrawerHeader(
    userName: String,
    userEmail: String,
    userRole: String,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(20.dp)
    ) {
        // User info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Usuario",
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            
            // Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
                
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = userRole.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Quick action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Perfil button
            OutlinedButton(
                onClick = onProfileClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Perfil",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Perfil", style = MaterialTheme.typography.labelMedium)
            }
            
            // Logout button
            FilledTonalButton(
                onClick = onLogoutClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Salir",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Salir", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun DrawerItem(
    item: DrawerMenuItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        icon = {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title
            )
        },
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                
                // Badge si existe
                item.badge?.let { badgeText ->
                    if (badgeText != "0") {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = item.badgeColor ?: MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedContainerColor = Color.Transparent,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun DrawerFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Divider(color = MaterialTheme.colorScheme.outlineVariant)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Postgrado FEN",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        
        Text(
            text = "Versión 1.0.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}


