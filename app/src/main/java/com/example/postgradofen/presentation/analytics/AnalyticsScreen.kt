package com.example.postgradofen.presentation.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import java.util.Calendar

// Colores consistentes
private val primaryBlue = Color(0xFF005187)
private val mediumBlue = Color(0xFF4D82BC)
private val lightBlue = Color(0xFF84B6F4)
private val lightBlueBg = Color(0xFFC4DAFA)
private val whiteBlue = Color(0xFFFCFFFF)
private val greenColor = Color(0xFF4CAF50)
private val purpleColor = Color(0xFF9C27B0)
private val orangeColor = Color(0xFFFF9800)
private val errorRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    onBackClick: () -> Unit,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "📊 Estadísticas Generales",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryBlue
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = mediumBlue
                )
            } else if (uiState.error != null) {
                ErrorView(
                    error = uiState.error ?: "Error desconocido",
                    onRetry = { viewModel.loadAnalytics() }
                )
            } else {
                AnalyticsContent(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    uiState: AnalyticsUiState,
    viewModel: AnalyticsViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filtros
        FiltersSection(
            selectedMonth = uiState.selectedMonth,
            selectedYear = uiState.selectedYear,
            onMonthChange = { viewModel.setMonth(it) },
            onYearChange = { viewModel.setYear(it) },
            onClearFilters = { viewModel.clearFilters() }
        )
        
        // KPIs principales
        uiState.data?.kpis?.let { kpis ->
            KPISection(kpis = kpis)
        }
        
        // Accesos al calendario
        uiState.data?.accesos?.let { accesos ->
            CalendarAccessSection(accesos = accesos)
        }
        
        // Top páginas visitadas
        uiState.data?.accesos?.topPaginas?.let { topPaginas ->
            TopPagesSection(topPaginas = topPaginas)
        }
        
        // Tipo de usuarios
        uiState.data?.accesos?.let { accesos ->
            UserTypesSection(accesos = accesos)
        }
        
        // Estadísticas adicionales
        uiState.data?.let { data ->
            AdditionalStatsSection(data = data)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltersSection(
    selectedMonth: Int,
    selectedYear: Int,
    onMonthChange: (Int) -> Unit,
    onYearChange: (Int) -> Unit,
    onClearFilters: () -> Unit
) {
    val months = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )
    
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = (currentYear - 3..currentYear + 1).toList()
    
    var expandedMonth by remember { mutableStateOf(false) }
    var expandedYear by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = whiteBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Filtros",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mes
                ExposedDropdownMenuBox(
                    expanded = expandedMonth,
                    onExpandedChange = { expandedMonth = !expandedMonth },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = months[selectedMonth - 1],
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("📅 Mes") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonth) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            focusedLabelColor = mediumBlue
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedMonth,
                        onDismissRequest = { expandedMonth = false }
                    ) {
                        months.forEachIndexed { index, month ->
                            DropdownMenuItem(
                                text = { Text(month) },
                                onClick = {
                                    onMonthChange(index + 1)
                                    expandedMonth = false
                                }
                            )
                        }
                    }
                }
                
                // Año
                ExposedDropdownMenuBox(
                    expanded = expandedYear,
                    onExpandedChange = { expandedYear = !expandedYear },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedYear.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("📆 Año") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mediumBlue,
                            focusedLabelColor = mediumBlue
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedYear,
                        onDismissRequest = { expandedYear = false }
                    ) {
                        years.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    onYearChange(year)
                                    expandedYear = false
                                }
                            )
                        }
                    }
                }
                
                // Botón limpiar
                IconButton(
                    onClick = onClearFilters,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(mediumBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterAlt,
                        contentDescription = "Limpiar filtros",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun KPISection(kpis: com.example.postgradofen.data.remote.dto.KPIStats) {
    Text(
        text = "Métricas Principales",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = primaryBlue
    )
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tiempo promedio de respuesta
        GradientCard(
            title = "⏱️ Tiempo Promedio de Respuesta",
            value = "${String.format("%.1f", kpis.tiempoPromedioRespuesta)}h",
            subtitle = "A incidencias (resueltas)",
            icon = "⚡",
            gradientColors = listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)),
            borderColor = Color(0xFF2196F3),
            valueColor = Color(0xFF1976D2)
        )
        
        // Utilización del calendario
        GradientCard(
            title = "📅 Utilización del Calendario",
            value = "${String.format("%.1f", kpis.porcentajeUtilizacionCalendario)}%",
            subtitle = "${kpis.diasConClases} de ${kpis.totalDiasHabiles} días hábiles",
            icon = "📊",
            gradientColors = listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9)),
            borderColor = Color(0xFF4CAF50),
            valueColor = Color(0xFF388E3C)
        )
        
        // Accesos mensuales (del objeto accesos, no KPI)
    }
}

@Composable
private fun GradientCard(
    title: String,
    value: String,
    subtitle: String,
    icon: String,
    gradientColors: List<Color>,
    borderColor: Color,
    valueColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(4.dp, borderColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(gradientColors)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                    Text(
                        text = value,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = valueColor,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    text = icon,
                    fontSize = 48.sp
                )
            }
        }
    }
}

@Composable
private fun CalendarAccessSection(accesos: com.example.postgradofen.data.remote.dto.AccesosStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = whiteBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "📅 Accesos al Calendario Académico",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Calendario Público",
                    subtitle = "(Visitantes sin login)",
                    value = accesos.calendarioPublico.toString(),
                    backgroundColor = Color(0xFFE3F2FD),
                    valueColor = Color(0xFF1976D2)
                )
                
                AccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Calendario Autenticado",
                    subtitle = "(Usuarios con sesión)",
                    value = accesos.calendarioAutenticado.toString(),
                    backgroundColor = Color(0xFFE8EAF6),
                    valueColor = Color(0xFF3F51B5)
                )
            }
        }
    }
}

@Composable
private fun AccessCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    value: String,
    backgroundColor: Color,
    valueColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun TopPagesSection(topPaginas: List<com.example.postgradofen.data.remote.dto.TopPagina>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = whiteBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📊 Top Páginas Más Visitadas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Página",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Visitas",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.width(80.dp)
                )
            }
            
            HorizontalDivider(color = lightBlueBg)
            
            // Filas
            topPaginas.take(10).forEach { pagina ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pagina.pagina.replace("_", " ").capitalize(),
                        fontSize = 14.sp,
                        color = primaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = pagina.visitas.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = mediumBlue,
                        modifier = Modifier.width(80.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserTypesSection(accesos: com.example.postgradofen.data.remote.dto.AccesosStats) {
    val totalAccesos = accesos.accesosMensuales.toFloat()
    val porcentajeRegistrados = if (totalAccesos > 0) (accesos.registrados / totalAccesos * 100).toInt() else 0
    val porcentajeAnonimos = if (totalAccesos > 0) (accesos.anonimos / totalAccesos * 100).toInt() else 0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = whiteBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "👤 Tipo de Usuarios",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Usuarios Registrados",
                    subtitle = "$porcentajeRegistrados% del total",
                    value = accesos.registrados.toString(),
                    backgroundColor = Color(0xFFE8F5E9),
                    valueColor = Color(0xFF388E3C)
                )
                
                AccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Visitantes Anónimos",
                    subtitle = "$porcentajeAnonimos% del total",
                    value = accesos.anonimos.toString(),
                    backgroundColor = Color(0xFFFFF3E0),
                    valueColor = Color(0xFFF57C00)
                )
            }
        }
    }
}

@Composable
private fun AdditionalStatsSection(data: com.example.postgradofen.data.remote.dto.AnalyticsData) {
    Text(
        text = "Estadísticas Adicionales",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = primaryBlue
    )
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        data.usuarios?.let {
            MiniStatCard(
                modifier = Modifier.weight(1f),
                title = "Usuarios",
                value = it.total.toString(),
                icon = Icons.Default.People,
                color = mediumBlue
            )
        }
        
        data.incidencias?.let {
            MiniStatCard(
                modifier = Modifier.weight(1f),
                title = "Incidencias",
                value = it.total.toString(),
                icon = Icons.Default.ReportProblem,
                color = orangeColor
            )
        }
    }
    
    Spacer(modifier = Modifier.height(4.dp))
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        data.novedades?.let {
            MiniStatCard(
                modifier = Modifier.weight(1f),
                title = "Novedades",
                value = it.total.toString(),
                icon = Icons.Default.Campaign,
                color = purpleColor
            )
        }
        
        data.emergencias?.let {
            MiniStatCard(
                modifier = Modifier.weight(1f),
                title = "Emergencias",
                value = it.activas.toString(),
                icon = Icons.Default.Warning,
                color = errorRed
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = whiteBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = color
            )
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun ErrorView(
    error: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = errorRed
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Error al cargar estadísticas",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )
        Text(
            text = error,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = mediumBlue)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reintentar")
        }
    }
}
