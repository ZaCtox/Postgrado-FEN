@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.postgradofen.presentation.clases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaseWizardScreen(
    claseId: Int?,
    onFinishSuccess: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: ClaseWizardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(claseId) { viewModel.load(claseId) }

    var step by remember { mutableStateOf(1) }
    val totalSteps = if (claseId == null) 4 else 2

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (claseId == null) "Crear Clase" else "Editar Clase") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LinearProgressIndicator(
                progress = step / totalSteps.toFloat(),
                modifier = Modifier.fillMaxWidth()
            )

            when (step) {
                1 -> StepGeneral(state = state, onState = viewModel)
                2 -> if (claseId == null) StepConfigSesiones(state = state, onState = viewModel) else StepResumen(state)
                3 -> StepDetalleSesiones(state = state, onState = viewModel)
                4 -> StepResumen(state)
            }

            if (state.error != null) {
                Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = { if (step > 1) step -= 1 }, enabled = step > 1) {
                    Text("Atrás")
                }
                if (step < totalSteps) {
                    Button(onClick = {
                        val canProceed = when (step) {
                            1 -> viewModel.validateGeneral()
                            2 -> {
                                val ok = viewModel.validateConfig()
                                if (ok) viewModel.generateSesionesFromConfig()
                                ok
                            }
                            3 -> viewModel.validateSesiones()
                            else -> true
                        }
                        if (canProceed) step += 1
                    }, enabled = !state.isLoading) {
                        Text("Siguiente")
                    }
                } else {
                    Button(
                        onClick = { viewModel.submit(onFinishSuccess) },
                        enabled = !state.isSubmitting,
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (claseId == null) "Crear" else "Guardar")
                    }
                }
            }
        }
    }
}

@Composable
private fun StepGeneral(state: ClaseWizardUiState, onState: ClaseWizardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val courses = state.resources?.courses ?: emptyList()
        val magisters = courses.mapNotNull { it.magister?.nombre }.distinct().sorted()

        var expandedMagister by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expandedMagister, onExpandedChange = { expandedMagister = !expandedMagister }) {
            OutlinedTextField(
                value = state.selectedMagister ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Programa *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMagister) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedMagister, onDismissRequest = { expandedMagister = false }) {
                magisters.forEach { name ->
                    DropdownMenuItem(text = { Text(name) }, onClick = {
                        onState.setSelectedMagister(name)
                        onState.setCourseId(null)
                        expandedMagister = false
                    })
                }
            }
        }

        val filteredCourses = courses.filter { it.magister?.nombre == state.selectedMagister }
        var expandedCourse by remember(state.selectedMagister) { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expandedCourse, onExpandedChange = { expandedCourse = !expandedCourse }) {
            OutlinedTextField(
                value = filteredCourses.find { it.id == state.selectedCourseId }?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Asignatura *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCourse) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedCourse, onDismissRequest = { expandedCourse = false }) {
                filteredCourses.forEach { course ->
                    DropdownMenuItem(text = { Text(course.nombre) }, onClick = {
                        onState.setCourseId(course.id)
                        expandedCourse = false
                    })
                }
            }
        }

        val periods = state.resources?.periods ?: emptyList()
        var expandedPeriod by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expandedPeriod, onExpandedChange = { expandedPeriod = !expandedPeriod }) {
            OutlinedTextField(
                value = periods.find { it.id == state.selectedPeriodId }?.let { "${it.numero} - ${it.anio}" } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Período *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPeriod) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedPeriod, onDismissRequest = { expandedPeriod = false }) {
                periods.forEach { period ->
                    DropdownMenuItem(text = { Text("${period.numero} - ${period.anio}") }, onClick = {
                        onState.setPeriodId(period.id)
                        expandedPeriod = false
                    })
                }
            }
        }

        var encargado by remember(state.encargado) { mutableStateOf(state.encargado) }
        OutlinedTextField(
            value = encargado,
            onValueChange = { encargado = it; onState.setEncargado(it) },
            label = { Text("Encargado (Profesor) *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        val rooms = state.resources?.rooms ?: emptyList()
        var expandedRoom by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expandedRoom, onExpandedChange = { expandedRoom = !expandedRoom }) {
            OutlinedTextField(
                value = state.roomId?.let { id -> rooms.find { it.id == id }?.name } ?: "Sin sala",
                onValueChange = {},
                readOnly = true,
                label = { Text("Sala (Opcional)") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoom) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedRoom, onDismissRequest = { expandedRoom = false }) {
                DropdownMenuItem(text = { Text("Sin sala") }, onClick = { onState.setRoomId(null); expandedRoom = false })
                rooms.forEach { room ->
                    DropdownMenuItem(text = { Text(room.name) }, onClick = { onState.setRoomId(room.id); expandedRoom = false })
                }
            }
        }

        var urlZoom by remember(state.urlZoom) { mutableStateOf(state.urlZoom) }
        OutlinedTextField(
            value = urlZoom,
            onValueChange = { urlZoom = it; onState.setUrlZoom(it) },
            label = { Text("URL de Zoom (Opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StepConfigSesiones(state: ClaseWizardUiState, onState: ClaseWizardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        var num by remember(state.numSesiones) { mutableStateOf(state.numSesiones.toString()) }
        OutlinedTextField(
            value = num,
            onValueChange = { value ->
                num = value.filter { it.isDigit() }
                onState.setNumSesiones(num.toIntOrNull() ?: 0)
            },
            label = { Text("Número de Sesiones") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        var fecha by remember(state.fechaInicio) { mutableStateOf(state.fechaInicio) }
        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it; onState.setFechaInicio(it) },
            label = { Text("Fecha de Inicio (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        val dias = listOf("Viernes", "Sábado")
        val seleccionados = remember(state.diasSemana) { mutableStateOf(state.diasSemana) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Días de la Semana")
            dias.forEach { dia ->
                val checked = seleccionados.value.contains(dia)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = {
                        val next = if (checked) seleccionados.value - dia else seleccionados.value + dia
                        seleccionados.value = next
                        onState.setDiasSemana(next)
                    })
                    Text(dia)
                }
            }
        }
    }
}

@Composable
private fun StepDetalleSesiones(state: ClaseWizardUiState, onState: ClaseWizardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val list = remember(state.sesiones) { state.sesiones.toMutableList() }
        if (list.isEmpty() && state.numSesiones > 0) {
            repeat(state.numSesiones) { list.add(SessionDraft()) }
            onState.setSesiones(list)
        }
        list.forEachIndexed { index, sesion ->
            Card {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sesión ${index + 1}", style = MaterialTheme.typography.titleSmall)
                    var fecha by remember(sesion.fecha) { mutableStateOf(sesion.fecha) }
                    OutlinedTextField(value = fecha, onValueChange = {
                        fecha = it
                        list[index] = list[index].copy(fecha = it)
                        onState.setSesiones(list)
                    }, label = { Text("Fecha (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    var inicio by remember(sesion.horaInicio) { mutableStateOf(sesion.horaInicio) }
                    OutlinedTextField(value = inicio, onValueChange = {
                        inicio = it
                        list[index] = list[index].copy(horaInicio = it)
                        onState.setSesiones(list)
                    }, label = { Text("Hora Inicio (HH:MM)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    var fin by remember(sesion.horaFin) { mutableStateOf(sesion.horaFin) }
                    OutlinedTextField(value = fin, onValueChange = {
                        fin = it
                        list[index] = list[index].copy(horaFin = it)
                        onState.setSesiones(list)
                    }, label = { Text("Hora Fin (HH:MM)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    // Modalidad selector
                    val modalidades = listOf("online", "hibrida", "presencial")
                    var expandedMod by remember(index, sesion.tipoSesion) { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expandedMod, onExpandedChange = { expandedMod = !expandedMod }) {
                        OutlinedTextField(
                            value = sesion.tipoSesion ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Modalidad") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMod) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expandedMod, onDismissRequest = { expandedMod = false }) {
                            modalidades.forEach { m ->
                                DropdownMenuItem(text = { Text(m.replaceFirstChar { it.uppercase() }) }, onClick = {
                                    list[index] = list[index].copy(tipoSesion = m)
                                    onState.setSesiones(list)
                                    expandedMod = false
                                })
                            }
                        }
                    }

                    // Sala (opcional) y Zoom según modalidad
                    val rooms = state.resources?.rooms ?: emptyList()
                    var expandedRoom by remember(index, sesion.roomId) { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expandedRoom, onExpandedChange = { expandedRoom = !expandedRoom }) {
                        OutlinedTextField(
                            value = sesion.roomId?.let { id -> rooms.find { it.id == id }?.name } ?: "Sin sala",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sala (según modalidad)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoom) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expandedRoom, onDismissRequest = { expandedRoom = false }) {
                            DropdownMenuItem(text = { Text("Sin sala") }, onClick = {
                                list[index] = list[index].copy(roomId = null)
                                onState.setSesiones(list)
                                expandedRoom = false
                            })
                            rooms.forEach { r ->
                                DropdownMenuItem(text = { Text(r.name) }, onClick = {
                                    list[index] = list[index].copy(roomId = r.id)
                                    onState.setSesiones(list)
                                    expandedRoom = false
                                })
                            }
                        }
                    }

                    var zoom by remember(sesion.grabacionUrl) { mutableStateOf(sesion.grabacionUrl ?: "") }
                    OutlinedTextField(value = zoom, onValueChange = {
                        zoom = it
                        list[index] = list[index].copy(grabacionUrl = it.ifBlank { null })
                        onState.setSesiones(list)
                    }, label = { Text("URL Zoom (según modalidad)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    var obs by remember(sesion.observaciones) { mutableStateOf(sesion.observaciones ?: "") }
                    OutlinedTextField(value = obs, onValueChange = {
                        obs = it
                        list[index] = list[index].copy(observaciones = it.ifBlank { null })
                        onState.setSesiones(list)
                    }, label = { Text("Observaciones (Opcional)") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun StepResumen(state: ClaseWizardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryItem("Programa", state.selectedMagister ?: "—")
        SummaryItem("Asignatura", state.resources?.courses?.find { it.id == state.selectedCourseId }?.nombre ?: "—")
        SummaryItem("Período", state.resources?.periods?.find { it.id == state.selectedPeriodId }?.let { "${it.numero} - ${it.anio}" } ?: "—")
        SummaryItem("Encargado", state.encargado.ifBlank { "—" })
        SummaryItem("Sala", state.resources?.rooms?.find { it.id == state.roomId }?.name ?: "—")
        SummaryItem("Zoom", state.urlZoom.ifBlank { "—" })

        if (state.sesiones.isNotEmpty()) {
            Text("Sesiones Configuradas (${state.sesiones.size})", style = MaterialTheme.typography.titleMedium)
            state.sesiones.forEachIndexed { i, s ->
                SummaryItem("Sesión ${i + 1}", listOfNotNull(
                    listOfNotNull(s.dia, s.fecha.takeIf { it.isNotBlank() }).joinToString(" "),
                    listOf(s.horaInicio, s.horaFin).filter { it.isNotBlank() }.joinToString(" - ").takeIf { it.isNotBlank() },
                    s.tipoSesion?.replaceFirstChar { it.uppercase() },
                    s.roomId?.let { id -> state.resources?.rooms?.find { it.id == id }?.name },
                    s.grabacionUrl
                ).joinToString(" | ").ifBlank { "—" })
            }
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String) {
    Surface(tonalElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}


