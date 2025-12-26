package com.example.postgradofen.presentation.periods

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.domain.model.Period
import com.example.postgradofen.presentation.common.components.AppCard
import com.example.postgradofen.presentation.common.components.EmptyState
import com.example.postgradofen.presentation.common.components.ErrorMessage
import com.example.postgradofen.presentation.common.components.LoadingIndicator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodsScreen(
    viewModel: PeriodsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val periodsState by viewModel.periodsState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDetailDialog by remember { mutableStateOf(false) }
    
    // Verificar si ya hay 6 períodos
    val canCreateMorePeriods = periodsState.periods.size < 6

    // Mostrar mensaje cuando intenta crear con 6 períodos
    LaunchedEffect(Unit) {
        // Este efecto solo sirve para tener acceso a coroutineScope
    }
    val coroutineScope = rememberCoroutineScope()

    // Obtener el padding de la barra de estado
    val view = LocalView.current
    val statusBarHeight = remember {
        ViewCompat.getRootWindowInsets(view)
            ?.getInsets(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            // TopAppBar moderno con gradiente
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp + (statusBarHeight / LocalView.current.resources.displayMetrics.density).dp),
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
                        .padding(top = (statusBarHeight / LocalView.current.resources.displayMetrics.density).dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "Períodos Académicos",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { 
                            if (canCreateMorePeriods) {
                                showCreateDialog = true
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Ya existen 6 períodos para este año de ingreso. No se pueden agregar más.",
                                        actionLabel = "OK",
                                        duration = SnackbarDuration.Indefinite
                                    )
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Agregar Período",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    if (canCreateMorePeriods) {
                        showCreateDialog = true
                    } else {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Ya existen 6 períodos para este año de ingreso. No se pueden agregar más.",
                                actionLabel = "OK",
                                duration = SnackbarDuration.Indefinite
                            )
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Período")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filtros de Año de Ingreso y Programa
            FiltersSection(
                availableYears = periodsState.availableYears,
                selectedYear = periodsState.selectedYear,
                onYearSelected = viewModel::setYearFilter,
                magisters = periodsState.magisters,
                selectedMagisterId = periodsState.selectedMagisterId,
                onMagisterSelected = viewModel::setMagisterFilter,
                modifier = Modifier.padding(16.dp)
            )
            
            when {
                periodsState.isLoading -> LoadingIndicator()
                periodsState.error != null -> ErrorMessage(
                    message = periodsState.error ?: "Error desconocido",
                    onRetry = { viewModel.refresh() }
                )
                periodsState.periods.isEmpty() -> EmptyState(
                    message = "No hay períodos académicos para el año de ingreso ${periodsState.selectedYear}.",
                    icon = Icons.Default.DateRange
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Agrupar períodos por año académico
                        val groupedPeriods = periodsState.periods.groupBy { period ->
                            when {
                                period.numero <= 3 -> 1 // Trimestres 1-3 = Año 1
                                period.numero <= 6 -> 2 // Trimestres 4-6 = Año 2
                                else -> 3 // Trimestres 7+ = Año 3+
                            }
                        }.toSortedMap() // Ordenar por año académico (1, 2, 3, ...)

                        groupedPeriods.forEach { (academicYear, periods) ->
                            item {
                                AcademicYearSection(
                                    academicYear = academicYear,
                                    periods = periods.sortedBy { it.numero },
                                    onPeriodClick = { period ->
                                        viewModel.selectPeriod(period)
                                        showDetailDialog = true
                                    },
                                    onEditPeriod = { period ->
                                        viewModel.selectPeriod(period)
                                        showEditDialog = true
                                    },
                                    onDeletePeriod = { period ->
                                        viewModel.selectPeriod(period)
                                        showDeleteDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Diálogo de detalle del período
    if (showDetailDialog && periodsState.selectedPeriod != null) {
        PeriodDetailDialog(
            period = periodsState.selectedPeriod!!,
            onDismiss = {
                showDetailDialog = false
                viewModel.clearSelection()
            },
            onEdit = {
                showDetailDialog = false
                showEditDialog = true
            },
            onDelete = {
                showDetailDialog = false
                showDeleteDialog = true
            }
        )
    }
    
    // Diálogo para crear período
    if (showCreateDialog) {
        CreatePeriodDialog(
            magisters = periodsState.magisters,
            onDismiss = { showCreateDialog = false },
            onCreate = { anio, numero, fechaInicio, fechaFin, anioIngreso, magisterId ->
                viewModel.createPeriod(
                    anio = anio,
                    numero = numero,
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin,
                    anioIngreso = anioIngreso,
                    magisterId = magisterId
                )
                showCreateDialog = false
            }
        )
    }
    
    // Diálogo para editar período
    if (showEditDialog && periodsState.selectedPeriod != null) {
        EditPeriodDialog(
            period = periodsState.selectedPeriod!!,
            magisters = periodsState.magisters,
            onDismiss = { 
                showEditDialog = false
                viewModel.clearSelection()
            },
            onUpdate = { anio, numero, fechaInicio, fechaFin, anioIngreso, magisterId ->
                viewModel.updatePeriod(
                    id = periodsState.selectedPeriod!!.id,
                    anio = anio,
                    numero = numero,
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin,
                    anioIngreso = anioIngreso,
                    magisterId = magisterId
                )
                showEditDialog = false
            }
        )
    }
    
    // Diálogo para eliminar período
    if (showDeleteDialog && periodsState.selectedPeriod != null) {
        DeletePeriodDialog(
            periodName = periodsState.selectedPeriod!!.nombreCompleto,
            onDismiss = {
                showDeleteDialog = false
                viewModel.clearSelection()
            },
            onConfirm = {
                viewModel.deletePeriod(periodsState.selectedPeriod!!.id)
                showDeleteDialog = false
            }
        )
    }
}

@Composable
fun AcademicYearSection(
    academicYear: Int,
    periods: List<Period>,
    onPeriodClick: (Period) -> Unit = {},
    onEditPeriod: (Period) -> Unit = {},
    onDeletePeriod: (Period) -> Unit = {}
) {
    // Colores personalizados de la web
    val primaryBlue = Color(0xFF005187)
    val lightBlue = Color(0xFF84B6F4)
    val veryLightBlue = Color(0xFFC4DAFA)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Barra azul vertical a la izquierda
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(primaryBlue)
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(0.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Header del año académico con fondo azul claro
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(veryLightBlue.copy(alpha = 0.3f))
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Año $academicYear",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                }

                // Lista de períodos
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    periods.forEach { period ->
                        PeriodCard(
                            period = period,
                            onClick = { onPeriodClick(period) },
                            onEdit = { onEditPeriod(period) },
                            onDelete = { onDeletePeriod(period) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PeriodCard(
    period: Period,
    onClick: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val romanNumerals = mapOf(
        1 to "I", 2 to "II", 3 to "III", 
        4 to "IV", 5 to "V", 6 to "VI"
    )
    
    // Colores personalizados de la web
    val primaryBlue = Color(0xFF005187)
    val mediumBlue = Color(0xFF4D82BC)
    val lightBlue = Color(0xFF84B6F4)
    val softRed = Color(0xFFE57373)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Trimestre ${romanNumerals[period.numero] ?: period.numero}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Inicio",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = formatDate(period.fechaInicio),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Término",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = formatDate(period.fechaFin),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            // Botones de acción
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Botón Editar
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(lightBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar período",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Botón Eliminar
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(softRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar período",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersSection(
    availableYears: List<Int>,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit,
    magisters: List<Magister>,
    selectedMagisterId: Int?,
    onMagisterSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedYear by remember { mutableStateOf(false) }
    var expandedMagister by remember { mutableStateOf(false) }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Filtros de Períodos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Filtro de Programa
            Text(
                text = "Programa:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            ExposedDropdownMenuBox(
                expanded = expandedMagister,
                onExpandedChange = { expandedMagister = !expandedMagister },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = magisters.find { it.id == selectedMagisterId }?.nombre ?: "Todos los Programas",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleccionar programa") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMagister) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                ExposedDropdownMenu(
                    expanded = expandedMagister,
                    onDismissRequest = { expandedMagister = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Todos los Programas") },
                        onClick = {
                            onMagisterSelected(null)
                            expandedMagister = false
                        }
                    )
                    magisters.forEach { magister ->
                        DropdownMenuItem(
                            text = { Text(magister.nombre) },
                            onClick = {
                                onMagisterSelected(magister.id)
                                expandedMagister = false
                            }
                        )
                    }
                }
            }

            // Filtro de Año de Ingreso
            Text(
                text = "Año de Ingreso:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            ExposedDropdownMenuBox(
                expanded = expandedYear,
                onExpandedChange = { expandedYear = !expandedYear },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedYear.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleccionar año") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                ExposedDropdownMenu(
                    expanded = expandedYear,
                    onDismissRequest = { expandedYear = false }
                ) {
                    availableYears.forEach { year ->
                        DropdownMenuItem(
                            text = { Text(year.toString()) },
                            onClick = {
                                onYearSelected(year)
                                expandedYear = false
                            }
                        )
                    }
                }
            }

            // Indicador de año pasado
            if (selectedYear != availableYears.firstOrNull()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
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
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Estás visualizando períodos del año de ingreso $selectedYear (período pasado)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}


