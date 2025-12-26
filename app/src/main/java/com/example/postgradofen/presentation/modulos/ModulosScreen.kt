package com.example.postgradofen.presentation.modulos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Course
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.presentation.common.components.AppCard
import com.example.postgradofen.presentation.common.components.EmptyState
import com.example.postgradofen.presentation.common.components.ErrorMessage
import com.example.postgradofen.presentation.common.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModulosScreen(
    viewModel: ModulosViewModel = hiltViewModel(),
    coursesViewModel: com.example.postgradofen.presentation.courses.CoursesViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onNavigateToMagisters: () -> Unit = {}
) {
    val modulosState by viewModel.modulosState.collectAsState()
    val coursesState by coursesViewModel.coursesState.collectAsState()
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDetailDialog by remember { mutableStateOf(false) }
    var selectedMagisterId by remember { mutableStateOf<Int?>(null) }

    // Obtener el padding de la barra de estado
    val view = LocalView.current
    val statusBarHeight = remember {
        ViewCompat.getRootWindowInsets(view)
            ?.getInsets(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
    }

    Scaffold(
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
                            text = "Módulos por Programa",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Selector de Año
            YearSelector(
                availableYears = modulosState.availableYears,
                selectedYear = modulosState.selectedYear,
                onYearSelected = viewModel::onYearSelected,
                modifier = Modifier.padding(16.dp)
            )

            when {
                modulosState.isLoading -> LoadingIndicator()
                modulosState.error != null -> ErrorMessage(
                    message = modulosState.error ?: "Error desconocido",
                    onRetry = { viewModel.refresh() }
                )
                modulosState.magisters.isEmpty() -> EmptyState(
                    message = "No hay programas de magíster registrados",
                    icon = Icons.Default.School
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(modulosState.magisters) { magister ->
                            MagisterAccordion(
                                magister = magister,
                                isExpanded = modulosState.expandedMagisters.contains(magister.id),
                                onToggleExpansion = { viewModel.toggleMagisterExpansion(magister.id) },
                                onCreateCourse = {
                                    selectedMagisterId = magister.id
                                    showCreateDialog = true
                                },
                                onCourseClick = { course ->
                                    coursesViewModel.selectCourse(course)
                                    showDetailDialog = true
                                },
                                onEditCourse = { course ->
                                    coursesViewModel.selectCourse(course)
                                    showEditDialog = true
                                },
                                onDeleteCourse = { course ->
                                    coursesViewModel.selectCourse(course)
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Diálogo de detalle del curso
    if (showDetailDialog && coursesState.selectedCourse != null) {
        AlertDialog(
            onDismissRequest = {
                showDetailDialog = false
                coursesViewModel.clearSelection()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                com.example.postgradofen.presentation.courses.CourseDetailScreen(
                    course = coursesState.selectedCourse!!,
                    onBackClick = {
                        showDetailDialog = false
                        coursesViewModel.clearSelection()
                    },
                    onEditClick = {
                        showDetailDialog = false
                        showEditDialog = true
                    },
                    onDeleteClick = {
                        showDetailDialog = false
                        showDeleteDialog = true
                    }
                )
            }
        }
    }
    
    // Diálogo para crear curso
    if (showCreateDialog && selectedMagisterId != null) {
        CreateCourseDialog(
            magisterId = selectedMagisterId!!,
            availableYears = modulosState.availableYears,
            currentYear = modulosState.selectedYear,
            onDismiss = { showCreateDialog = false },
            onCreate = { nombre, anio, numero, anioIngreso, sct, requisitos ->
                coursesViewModel.createCourse(
                    nombre = nombre,
                    magisterId = selectedMagisterId!!,
                    anio = anio,
                    numero = numero,
                    anioIngreso = anioIngreso,
                    sct = sct,
                    requisitos = requisitos
                )
                showCreateDialog = false
                viewModel.refresh()
            }
        )
    }
    
    // Diálogo para editar curso
    if (showEditDialog && coursesState.selectedCourse != null) {
        EditCourseDialog(
            course = coursesState.selectedCourse!!,
            availableYears = modulosState.availableYears,
            onDismiss = { 
                showEditDialog = false
                coursesViewModel.clearSelection()
            },
            onUpdate = { nombre, anio, numero, anioIngreso, sct, requisitos ->
                coursesViewModel.updateCourse(
                    id = coursesState.selectedCourse!!.id,
                    nombre = nombre,
                    magisterId = null,
                    anio = anio,
                    numero = numero,
                    anioIngreso = anioIngreso,
                    sct = sct,
                    requisitos = requisitos
                )
                showEditDialog = false
                viewModel.refresh()
            }
        )
    }
    
    // Diálogo para eliminar curso
    if (showDeleteDialog && coursesState.selectedCourse != null) {
        DeleteCourseDialog(
            courseName = coursesState.selectedCourse!!.nombre,
            onDismiss = {
                showDeleteDialog = false
                coursesViewModel.clearSelection()
            },
            onConfirm = {
                coursesViewModel.deleteCourse(coursesState.selectedCourse!!.id)
                showDeleteDialog = false
                viewModel.refresh()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearSelector(
    availableYears: List<Int>,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Año de Ingreso:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedYear.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleccionar año") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    availableYears.forEach { year ->
                        DropdownMenuItem(
                            text = { Text(year.toString()) },
                            onClick = {
                                onYearSelected(year)
                                expanded = false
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
                            text = "Estás visualizando módulos del año de ingreso $selectedYear (período pasado)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MagisterAccordion(
    magister: Magister,
    isExpanded: Boolean,
    onToggleExpansion: () -> Unit,
    onCreateCourse: () -> Unit = {},
    onCourseClick: (Course) -> Unit = {},
    onEditCourse: (Course) -> Unit = {},
    onDeleteCourse: (Course) -> Unit = {}
) {
    AppCard {
        Column {
            // Header clickeable
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpansion() },
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Magíster en ${magister.nombre}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        lineHeight = MaterialTheme.typography.titleMedium.lineHeight
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total SCT
                        val totalSct = magister.courses.sumOf { it.sct ?: 0 }
                        if (totalSct > 0) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Total SCT:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text(
                                            text = totalSct.toString(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        // Icono de expansión
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Contraer" else "Expandir",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Contenido expandible
            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Botón para crear curso
                    Button(
                        onClick = onCreateCourse,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Agregar Módulo")
                    }
                    
                    if (magister.courses.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Text(
                                text = "Este magíster aún no tiene módulos registrados.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    } else {
                        // Agrupar cursos por año y trimestre
                        val groupedCourses = magister.courses.groupBy { course ->
                            course.period?.anio?.toString() ?: "Sin año"
                        }.mapValues { (_, courses) ->
                            courses.groupBy { course ->
                                course.period?.numero?.toString() ?: "Sin trimestre"
                            }
                        }

                        groupedCourses.forEach { (year, byTrimester) ->
                            YearSection(
                                year = year,
                                coursesByTrimester = byTrimester,
                                onCourseClick = onCourseClick,
                                onEditCourse = onEditCourse,
                                onDeleteCourse = onDeleteCourse
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YearSection(
    year: String,
    coursesByTrimester: Map<String, List<Course>>,
    onCourseClick: (Course) -> Unit = {},
    onEditCourse: (Course) -> Unit = {},
    onDeleteCourse: (Course) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Año $year",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            coursesByTrimester.forEach { (trimester, courses) ->
                TrimesterSection(
                    trimester = trimester,
                    courses = courses,
                    onCourseClick = onCourseClick,
                    onEditCourse = onEditCourse,
                    onDeleteCourse = onDeleteCourse
                )
            }
        }
    }
}

@Composable
fun TrimesterSection(
    trimester: String,
    courses: List<Course>,
    onCourseClick: (Course) -> Unit = {},
    onEditCourse: (Course) -> Unit = {},
    onDeleteCourse: (Course) -> Unit = {}
) {
    val romanNumerals = mapOf(
        "1" to "I", "2" to "II", "3" to "III", 
        "4" to "IV", "5" to "V", "6" to "VI"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Trimestre ${romanNumerals[trimester] ?: trimester}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // Header simplificado
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Módulo",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                
                Text(
                    text = "Acciones",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(100.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Cursos
        courses.forEach { course ->
            CourseCard(
                course = course,
                onClick = { onCourseClick(course) },
                onEdit = { onEditCourse(course) },
                onDelete = { onDeleteCourse(course) }
            )
        }
    }
}

@Composable
fun CourseCard(
    course: Course,
    onClick: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Solo el nombre del módulo
            Text(
                text = course.nombre,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                overflow = TextOverflow.Ellipsis
            )

            // Botones de acción
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón Editar
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar módulo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Botón Eliminar
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar módulo",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}


// ============= DIÁLOGOS CRUD =============

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCourseDialog(
    magisterId: Int,
    availableYears: List<Int>,
    currentYear: Int,
    onDismiss: () -> Unit,
    onCreate: (nombre: String, anio: Int, numero: Int, anioIngreso: Int, sct: Int?, requisitos: String?) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var sct by remember { mutableStateOf("") }
    var requisitos by remember { mutableStateOf("") }
    var selectedAnio by remember { mutableStateOf(1) }
    var selectedTrimestre by remember { mutableStateOf(1) }
    var selectedAnioIngreso by remember { mutableStateOf(currentYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Nuevo Módulo") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Módulo *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3
                )
                
                // Selector de Año de Ingreso
                var expandedAnioIngreso by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAnioIngreso,
                    onExpandedChange = { expandedAnioIngreso = it }
                ) {
                    OutlinedTextField(
                        value = selectedAnioIngreso.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Año de Ingreso *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnioIngreso) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAnioIngreso,
                        onDismissRequest = { expandedAnioIngreso = false }
                    ) {
                        availableYears.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    selectedAnioIngreso = year
                                    expandedAnioIngreso = false
                                }
                            )
                        }
                    }
                }
                
                // Selector de Año del Curso
                var expandedAnio by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAnio,
                    onExpandedChange = { expandedAnio = it }
                ) {
                    OutlinedTextField(
                        value = "Año $selectedAnio",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Año del Programa *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnio) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAnio,
                        onDismissRequest = { expandedAnio = false }
                    ) {
                        (1..2).forEach { year ->
                            DropdownMenuItem(
                                text = { Text("Año $year") },
                                onClick = {
                                    selectedAnio = year
                                    expandedAnio = false
                                }
                            )
                        }
                    }
                }
                
                // Selector de Trimestre
                var expandedTrimestre by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedTrimestre,
                    onExpandedChange = { expandedTrimestre = it }
                ) {
                    OutlinedTextField(
                        value = "Trimestre $selectedTrimestre",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Trimestre *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimestre) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTrimestre,
                        onDismissRequest = { expandedTrimestre = false }
                    ) {
                        (1..4).forEach { trim ->
                            DropdownMenuItem(
                                text = { Text("Trimestre $trim") },
                                onClick = {
                                    selectedTrimestre = trim
                                    expandedTrimestre = false
                                }
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = sct,
                    onValueChange = { sct = it.filter { char -> char.isDigit() } },
                    label = { Text("SCT (Créditos)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = requisitos,
                    onValueChange = { requisitos = it },
                    label = { Text("Requisitos") },
                    placeholder = { Text("Ej: ingreso, 1, 2") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nombre.isNotBlank()) {
                        onCreate(
                            nombre.trim(),
                            selectedAnio,
                            selectedTrimestre,
                            selectedAnioIngreso,
                            sct.toIntOrNull(),
                            requisitos.takeIf { it.isNotBlank() }
                        )
                    }
                },
                enabled = nombre.isNotBlank()
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCourseDialog(
    course: Course,
    availableYears: List<Int>,
    onDismiss: () -> Unit,
    onUpdate: (nombre: String, anio: Int?, numero: Int?, anioIngreso: Int?, sct: Int?, requisitos: String?) -> Unit
) {
    var nombre by remember { mutableStateOf(course.nombre) }
    var sct by remember { mutableStateOf(course.sct?.toString() ?: "") }
    var requisitos by remember { mutableStateOf(course.requisitos ?: "") }
    var selectedAnio by remember { mutableStateOf(course.period?.anio ?: 1) }
    var selectedTrimestre by remember { mutableStateOf(course.period?.numero ?: 1) }
    var selectedAnioIngreso by remember { mutableStateOf(course.period?.anioIngreso ?: 2025) }
    
    // Verificar si los valores del período han cambiado
    val periodChanged = remember(selectedAnio, selectedTrimestre, selectedAnioIngreso) {
        selectedAnio != course.period?.anio || 
        selectedTrimestre != course.period?.numero || 
        selectedAnioIngreso != course.period?.anioIngreso
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Módulo") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Módulo *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3
                )
                
                // Selector de Año de Ingreso
                var expandedAnioIngreso by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAnioIngreso,
                    onExpandedChange = { expandedAnioIngreso = it }
                ) {
                    OutlinedTextField(
                        value = selectedAnioIngreso.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Año de Ingreso *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnioIngreso) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAnioIngreso,
                        onDismissRequest = { expandedAnioIngreso = false }
                    ) {
                        availableYears.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    selectedAnioIngreso = year
                                    expandedAnioIngreso = false
                                }
                            )
                        }
                    }
                }
                
                // Selector de Año del Curso
                var expandedAnio by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAnio,
                    onExpandedChange = { expandedAnio = it }
                ) {
                    OutlinedTextField(
                        value = "Año $selectedAnio",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Año del Programa *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnio) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAnio,
                        onDismissRequest = { expandedAnio = false }
                    ) {
                        (1..2).forEach { year ->
                            DropdownMenuItem(
                                text = { Text("Año $year") },
                                onClick = {
                                    selectedAnio = year
                                    expandedAnio = false
                                }
                            )
                        }
                    }
                }
                
                // Selector de Trimestre
                var expandedTrimestre by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedTrimestre,
                    onExpandedChange = { expandedTrimestre = it }
                ) {
                    OutlinedTextField(
                        value = "Trimestre $selectedTrimestre",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Trimestre *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimestre) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTrimestre,
                        onDismissRequest = { expandedTrimestre = false }
                    ) {
                        (1..4).forEach { trim ->
                            DropdownMenuItem(
                                text = { Text("Trimestre $trim") },
                                onClick = {
                                    selectedTrimestre = trim
                                    expandedTrimestre = false
                                }
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = sct,
                    onValueChange = { sct = it.filter { char -> char.isDigit() } },
                    label = { Text("SCT (Créditos)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = requisitos,
                    onValueChange = { requisitos = it },
                    label = { Text("Requisitos") },
                    placeholder = { Text("Ej: ingreso, 1, 2") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                if (periodChanged) {
                    Text(
                        text = "Se actualizará el período",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nombre.isNotBlank()) {
                        onUpdate(
                            nombre.trim(),
                            if (periodChanged) selectedAnio else null,
                            if (periodChanged) selectedTrimestre else null,
                            if (periodChanged) selectedAnioIngreso else null,
                            sct.toIntOrNull(),
                            requisitos.takeIf { it.isNotBlank() }
                        )
                    }
                },
                enabled = nombre.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DeleteCourseDialog(
    courseName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Eliminar Módulo") },
        text = {
            Text("¿Estás seguro de que deseas eliminar el módulo \"$courseName\"? Esta acción no se puede deshacer.")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}


