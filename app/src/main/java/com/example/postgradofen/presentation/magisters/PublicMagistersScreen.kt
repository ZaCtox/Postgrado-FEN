package com.example.postgradofen.presentation.magisters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Magister
import com.example.postgradofen.presentation.common.components.AppCard
import com.example.postgradofen.presentation.common.components.EmptyState
import com.example.postgradofen.presentation.common.components.ErrorMessage
import com.example.postgradofen.presentation.common.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicMagistersScreen(
    viewModel: PublicMagistersViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val magistersState by viewModel.magistersState.collectAsState()
    
    // Show courses dialog when a magister is selected
    magistersState.selectedMagister?.let { magister ->
        CoursesDialog(
            magister = magister,
            courses = magistersState.courses,
            isLoading = magistersState.isLoadingCourses,
            selectedYearFromFilter = magistersState.selectedYear,
            onDismiss = { viewModel.clearSelectedMagister() }
        )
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
                            text = "Programas",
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
            // Filtro de año de ingreso
            YearFilterSection(
                availableYears = magistersState.availableYears,
                selectedYear = magistersState.selectedYear,
                onYearSelected = { viewModel.setYearFilter(it) }
            )
            
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    magistersState.isLoading -> LoadingIndicator()
                    magistersState.error != null -> ErrorMessage(
                        message = magistersState.error ?: "Error desconocido",
                        onRetry = { viewModel.refresh() }
                    )
                    magistersState.magisters.isEmpty() -> EmptyState(
                        message = if (magistersState.selectedYear != null) {
                            "No hay programas para el año ${magistersState.selectedYear}"
                        } else {
                            "No se encontraron programas"
                        },
                        icon = Icons.Default.School
                    )
                    else -> {
                        LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = magistersState.magisters,
                            key = { it.id } // ✅ Key para mejor rendimiento
                        ) { magister ->
                            MagisterCard(
                                magister = magister,
                                onClick = { viewModel.loadCoursesByMagister(magister) }
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

@Composable
fun YearFilterSection(
    availableYears: List<Int>,
    selectedYear: Int?,
    onYearSelected: (Int?) -> Unit
) {
    if (availableYears.isEmpty()) return
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Filtrar por año de ingreso:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Chip "Todos"
                FilterChip(
                    selected = selectedYear == null,
                    onClick = { onYearSelected(null) },
                    label = { Text("Todos los años") },
                    leadingIcon = if (selectedYear == null) {
                        { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF1976D2),
                        selectedLabelColor = Color.White
                    )
                )
                
                // Chips por año
                availableYears.forEach { year ->
                    FilterChip(
                        selected = selectedYear == year,
                        onClick = { onYearSelected(year) },
                        label = { Text(year.toString()) },
                        leadingIcon = if (selectedYear == year) {
                            { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1976D2),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            
            // Mostrar contador de resultados
            if (selectedYear != null) {
                Text(
                    text = "📊 Mostrando programas para el año $selectedYear",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun MagisterCard(
    magister: Magister,
    onClick: () -> Unit
) {
    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Color indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(60.dp)
                    .background(
                        try {
                            Color(magister.color.toColorInt())
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        },
                        RoundedCornerShape(2.dp)
                    )
            )
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = magister.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                magister.encargado?.let { encargado ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Encargado",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = encargado,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    magister.courseCount?.let { count ->
                        AssistChip(
                            onClick = { },
                            label = { Text("$count cursos") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Class,
                                    contentDescription = "Cursos",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ver más",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

