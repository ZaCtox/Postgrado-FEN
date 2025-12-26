package com.example.postgradofen.presentation.modulos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Course
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.presentation.common.components.EmptyState
import com.example.postgradofen.presentation.common.components.ErrorMessage
import com.example.postgradofen.presentation.common.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicModulosScreen(
    viewModel: ModulosViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val modulosState by viewModel.modulosState.collectAsState()
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var showDetailDialog by remember { mutableStateOf(false) }
    
    // Obtener todos los cursos de todos los magisters
    val allCourses = remember(modulosState.magisters) {
        modulosState.magisters.flatMap { it.courses }
    }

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
                                    Color(0xFF005187),
                                    Color(0xFF1976D2)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Módulos por Programa",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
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
                            PublicMagisterAccordion(
                                magister = magister,
                                isExpanded = modulosState.expandedMagisters.contains(magister.id),
                                onToggleExpansion = { viewModel.toggleMagisterExpansion(magister.id) },
                                onCourseClick = { course ->
                                    selectedCourse = course
                                    showDetailDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Diálogo de detalle del curso
    if (showDetailDialog && selectedCourse != null) {
        PublicCourseDetailDialog(
            course = selectedCourse!!,
            allCourses = allCourses,
            onDismiss = {
                showDetailDialog = false
                selectedCourse = null
            }
        )
    }
}

// ============= COMPONENTES PÚBLICOS (SIN CRUD) =============

@Composable
fun PublicMagisterAccordion(
    magister: Magister,
    isExpanded: Boolean,
    onToggleExpansion: () -> Unit,
    onCourseClick: (Course) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Encabezado del acordeón
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = magister.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${magister.courses.size} módulos • ${magister.courses.sumOf { it.sct ?: 0 }} SCT total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(onClick = onToggleExpansion) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Contraer" else "Expandir",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Contenido expandible
            if (isExpanded) {
                Divider()
                
                if (magister.courses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "No hay módulos para este año",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Agrupar por año (orden ascendente: año 1, año 2)
                        val coursesByYear = magister.courses
                            .mapNotNull { course ->
                                course.period?.let { period ->
                                    period.anio?.let { year ->
                                        Triple(year, period, course)
                                    }
                                }
                            }
                            .groupBy { it.first }
                            .toSortedMap() // Orden normal: año 1, año 2

                        coursesByYear.forEach { (year, triples) ->
                            PublicYearSection(
                                year = year,
                                coursesWithPeriods = triples.map { it.second to it.third },
                                onCourseClick = onCourseClick
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PublicYearSection(
    year: Int,
    coursesWithPeriods: List<Pair<com.example.postgradofen.domain.model.Period, Course>>,
    onCourseClick: (Course) -> Unit
) {
    Column {
        // Header del año
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Año $year",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // Agrupar por trimestre (Año 1: T1-T3, Año 2: T4-T6)
        val coursesByTrimester = coursesWithPeriods
            .mapNotNull { pair ->
                pair.first.numero?.let { numero ->
                    Triple(numero, pair.first, pair.second)
                }
            }
            .filter { (trimesterNum, _, _) ->
                when (year) {
                    1 -> trimesterNum in 1..3  // Año 1: solo T1, T2, T3
                    2 -> trimesterNum in 4..6  // Año 2: solo T4, T5, T6
                    else -> true  // Otros años: mostrar todos
                }
            }
            .groupBy { it.first }
            .toSortedMap()

        coursesByTrimester.forEach { (trimester, triples) ->
            PublicTrimesterSection(
                trimester = trimester,
                courses = triples.map { it.third },
                onCourseClick = onCourseClick
            )
        }
    }
}

@Composable
fun PublicTrimesterSection(
    trimester: Int,
    courses: List<Course>,
    onCourseClick: (Course) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header del trimestre
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = "T$trimester",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${courses.size} módulo${if (courses.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lista de cursos (solo nombre y SCT)
            courses.forEach { course ->
                PublicCourseCard(
                    course = course,
                    onClick = { onCourseClick(course) }
                )
            }
        }
    }
}

@Composable
fun PublicCourseCard(
    course: Course,
    onClick: () -> Unit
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
            // Nombre del módulo
            Text(
                text = course.nombre,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                overflow = TextOverflow.Ellipsis
            )
            
            // Solo SCT
            if (course.sct != null && course.sct > 0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "${course.sct} SCT",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

// ============= DIÁLOGO DE DETALLE =============

@Composable
fun PublicCourseDetailDialog(
    course: Course,
    allCourses: List<Course>,
    onDismiss: () -> Unit
) {
    // Función para obtener nombres de requisitos
    val requisitosText = remember(course.requisitos, allCourses) {
        when {
            course.requisitos.isNullOrBlank() -> null
            course.requisitos == "ingreso" -> "Ingreso al programa"
            else -> {
                val ids = course.requisitos.split(",").mapNotNull { it.trim().toIntOrNull() }
                if (ids.isEmpty()) {
                    course.requisitos
                } else {
                    val courseNames = ids.mapNotNull { id ->
                        allCourses.find { it.id == id }?.nombre
                    }
                    courseNames.joinToString(", ").ifEmpty { course.requisitos }
                }
            }
        }
    }
    
    val magisterColor = course.magister?.color?.let { 
        Color(android.graphics.Color.parseColor(it))
    } ?: Color(0xFF1976D2)
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header con gradiente
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    magisterColor,
                                    magisterColor.copy(alpha = 0.7f)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = course.nombre,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (course.sct != null && course.sct > 0) {
                                    Text(
                                        text = "${course.sct} SCT",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White
                            )
                        }
                    }
                }
                
                // Contenido scrollable
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Programa
                    course.magister?.let { magister ->
                        ModernCourseInfoCard(
                            icon = Icons.Default.School,
                            label = "Programa",
                            value = magister.nombre,
                            color = magisterColor
                        )
                    }
                    
                    // Período
                    course.period?.let { period ->
                        ModernCourseInfoCard(
                            icon = Icons.Default.CalendarMonth,
                            label = "Período",
                            value = "Año ${period.anio} - Trimestre ${period.numero}",
                            color = Color(0xFF1976D2)
                        )
                    }
                    
                    // Requisitos
                    if (requisitosText != null) {
                        ModernCourseInfoCard(
                            icon = Icons.Default.CheckCircle,
                            label = "Requisitos",
                            value = requisitosText,
                            color = Color(0xFF005187)
                        )
                    }
                    
                    // Modalidad
                    course.modality?.let { modality ->
                        ModernCourseInfoCard(
                            icon = Icons.Default.Group,
                            label = "Modalidad",
                            value = modality,
                            color = Color(0xFF0277BD)
                        )
                    }
                    
                    // Estado
                    course.status?.let { status ->
                        if (status.isNotBlank()) {
                            ModernCourseInfoCard(
                                icon = Icons.Default.Info,
                                label = "Estado",
                                value = status.capitalize(),
                                color = Color(0xFF42A5F5)
                            )
                        }
                    }
                    
                    HorizontalDivider()
                    
                    // Botón de cerrar
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = magisterColor
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Cerrar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModernCourseInfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = color,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}




