package com.example.postgradofen.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.presentation.common.components.AppCard
import com.example.postgradofen.presentation.common.components.EmergencyBanner
import com.example.postgradofen.presentation.common.components.LoadingIndicator
import com.example.postgradofen.presentation.common.components.NovedadBanner
import com.example.postgradofen.presentation.novedades.NovedadesState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicHomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToCalendar: () -> Unit,
    onNavigateToRooms: () -> Unit,
    onNavigateToStaff: () -> Unit,
    onNavigateToMagisters: () -> Unit,
    onNavigateToModulos: () -> Unit,
    onNavigateToInformes: () -> Unit,
    onNavigateToNovedadesList: () -> Unit,
    onNavigateToNovedadDetail: (Int) -> Unit
) {
    val homeState by viewModel.homeState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            PublicDrawerContent(
                onNavigateToCalendar = {
                    scope.launch { drawerState.close() }
                    onNavigateToCalendar()
                },
                onNavigateToRooms = {
                    scope.launch { drawerState.close() }
                    onNavigateToRooms()
                },
                onNavigateToStaff = {
                    scope.launch { drawerState.close() }
                    onNavigateToStaff()
                },
                onNavigateToMagisters = {
                    scope.launch { drawerState.close() }
                    onNavigateToMagisters()
                },
                onNavigateToModulos = {
                    scope.launch { drawerState.close() }
                    onNavigateToModulos()
                },
                onNavigateToInformes = {
                    scope.launch { drawerState.close() }
                    onNavigateToInformes()
                },
                onNavigateToNovedadesList = {
                    scope.launch { drawerState.close() }
                    onNavigateToNovedadesList()
                }
            )
        }
    ) {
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
                                        Color(0xFF005187), // Azul FEN oscuro
                                        Color(0xFF1976D2)  // Azul más claro
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Menú",
                                    tint = Color.White
                                )
                            }
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Postgrado FEN",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                )
                            }
                            
                            // Spacer for balance
                            Spacer(modifier = Modifier.width(48.dp))
                        }
                    }
                }
            }
        ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (homeState.isLoading && homeState.activeEmergency == null) {
                LoadingIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Emergency banner if exists
                    homeState.activeEmergency?.let { emergency ->
                        item {
                            EmergencyBanner(emergency = emergency)
                        }
                    }
                    
                    // Welcome banner
                    item {
                        WelcomeBanner()
                    }
                    
                    // Novedades urgentes (versión compacta)
                    val novedadesUrgentes = homeState.novedades.filter { it.esUrgente }
                    if (novedadesUrgentes.isNotEmpty()) {
                        item {
                            Text(
                                text = "🚨 Anuncios Importantes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        
                        items(novedadesUrgentes.take(3)) { novedad ->
                            CompactNovedadItem(
                                novedad = novedad,
                                onClick = { 
                                    NovedadesState.setSelectedNovedad(novedad)
                                    onNavigateToNovedadDetail(novedad.id) 
                                }
                            )
                        }
                    }
                    
                    // Novedades normales (versión compacta)
                    val novedadesNormales = homeState.novedades.filter { !it.esUrgente }
                    if (novedadesNormales.isNotEmpty()) {
                        item {
                            Text(
                                text = "📰 Noticias",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                            )
                        }
                        
                        items(novedadesNormales.take(3)) { novedad ->
                            CompactNovedadItem(
                                novedad = novedad,
                                onClick = { 
                                    NovedadesState.setSelectedNovedad(novedad)
                                    onNavigateToNovedadDetail(novedad.id) 
                                }
                            )
                        }
                    }
                    
                    // Botón "Ver todas las novedades"
                    if (homeState.novedades.isNotEmpty() && homeState.novedades.size > 3) {
                        item {
                            TextButton(
                                onClick = onNavigateToNovedadesList,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Text("Ver todas las novedades (${homeState.novedades.size})")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    
                    // Quick access grid
                    item {
                        Text(
                            text = "Accesos Rápidos",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuickAccessCard(
                                title = "Calendario",
                                icon = Icons.Default.CalendarToday,
                                onClick = onNavigateToCalendar,
                                modifier = Modifier.weight(1f)
                            )
                            QuickAccessCard(
                                title = "Salas",
                                icon = Icons.Default.MeetingRoom,
                                onClick = onNavigateToRooms,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuickAccessCard(
                                title = "Personal",
                                icon = Icons.Default.People,
                                onClick = onNavigateToStaff,
                                modifier = Modifier.weight(1f)
                            )
                            QuickAccessCard(
                                title = "Módulos",
                                icon = Icons.Default.MenuBook,
                                onClick = onNavigateToModulos,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuickAccessCard(
                                title = "Registros",
                                icon = Icons.Default.Description,
                                onClick = onNavigateToInformes,
                                modifier = Modifier.weight(1f)
                            )
                            // Espaciador para mantener el diseño
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    
                    // Footer
                    item {
                        FooterSection()
                    }
                    
                    // Espacio adicional al final para evitar que se corte
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
        }
    }
}

@Composable
fun PublicDrawerContent(
    onNavigateToCalendar: () -> Unit,
    onNavigateToRooms: () -> Unit,
    onNavigateToStaff: () -> Unit,
    onNavigateToMagisters: () -> Unit,
    onNavigateToModulos: () -> Unit,
    onNavigateToInformes: () -> Unit,
    onNavigateToNovedadesList: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp)
    ) {
        // Header del drawer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF005187),
                            Color(0xFF1976D2)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Postgrado FEN",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Menú de Navegación",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        HorizontalDivider()
        
        // Sección Principal
        Text(
            text = "Principal",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
            label = { Text("Calendario") },
            selected = false,
            onClick = onNavigateToCalendar,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            label = { Text("Novedades") },
            selected = false,
            onClick = onNavigateToNovedadesList,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        
        // Sección Académica
        Text(
            text = "Académico",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.School, contentDescription = null) },
            label = { Text("Programas") },
            selected = false,
            onClick = onNavigateToMagisters,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
            label = { Text("Módulos") },
            selected = false,
            onClick = onNavigateToModulos,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        
        // Sección Recursos
        Text(
            text = "Recursos",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.MeetingRoom, contentDescription = null) },
            label = { Text("Salas") },
            selected = false,
            onClick = onNavigateToRooms,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.People, contentDescription = null) },
            label = { Text("Nuestro Equipo") },
            selected = false,
            onClick = onNavigateToStaff,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Description, contentDescription = null) },
            label = { Text("Registros") },
            selected = false,
            onClick = onNavigateToInformes,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

@Composable
fun CompactNovedadItem(
    novedad: com.example.postgradofen.domain.model.Novedad,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = if (novedad.esUrgente) {
            androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFD32F2F))
        } else {
            null
        },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = novedad.titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (novedad.esUrgente) {
                    androidx.compose.ui.text.font.FontWeight.Bold
                } else {
                    androidx.compose.ui.text.font.FontWeight.Normal
                },
                modifier = Modifier.weight(1f),
                maxLines = 2
            )
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Ver detalles",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun WelcomeBanner() {
    val colors = listOf(Color(0xFF005187), Color(0xFF4d82bc))
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(colors = colors)
                )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "¡Bienvenid@s a la Escuela de Postgrados FEN!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "🌟 Plataforma Académica",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = getCurrentDateForBanner(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                
                Text(
                    text = "👋",
                    style = MaterialTheme.typography.displayMedium
                )
            }
        }
    }
}

@Composable
private fun getCurrentDateForBanner(): String {
    val dateFormat = java.text.SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", java.util.Locale("es", "ES"))
    return dateFormat.format(java.util.Date())
}

@Composable
fun FooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        Divider(
            modifier = Modifier.padding(vertical = 16.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Logo e información
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📚",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Escuela de Postgrados FEN",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    )
                    Text(
                        text = "Universidad de Talca",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Campus Lircay, Av. Lircay s/n",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Talca, Región del Maule",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ContactInfo(
                    icon = Icons.Default.Phone,
                    text = "71 220 0200"
                )
                ContactInfo(
                    icon = Icons.Default.Email,
                    text = "contactofen@utalca.cl"
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Divider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            Text(
                text = "© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} Facultad de Economía y Negocios - Universidad de Talca",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ContactInfo(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun QuickAccessCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Colores personalizados según el tipo de card
    val (backgroundColor, iconColor) = when (title) {
        "Calendario" -> Pair(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary
        )
        "Salas" -> Pair(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.secondary
        )
        "Personal" -> Pair(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.tertiary
        )
        "Módulos" -> Pair(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.primary
        )
        "Registros" -> Pair(
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.secondary
        )
        else -> Pair(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp,
            hoveredElevation = 6.dp
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Contenedor del icono con fondo circular
            Surface(
                modifier = Modifier.size(64.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = iconColor.copy(alpha = 0.2f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
            )
        }
    }
}

