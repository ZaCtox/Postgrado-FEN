package com.example.postgradofen.presentation.rooms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.postgradofen.domain.model.Room
import com.example.postgradofen.presentation.common.components.AppCard
import com.example.postgradofen.presentation.common.components.LoadingIndicator
import com.example.postgradofen.presentation.common.components.ErrorMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailScreen(
    roomId: Int,
    viewModel: RoomViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val roomState by viewModel.roomState.collectAsState()
    
    LaunchedEffect(roomId) {
        viewModel.getRoomDetail(roomId)
    }

    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val lightBlue = Color(0xFF84B6F4)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Ficha Técnica de la Sala: ${roomState.selectedRoom?.name ?: "Cargando..."}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack, 
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryBlue,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                roomState.isLoading -> {
                    LoadingIndicator()
                }
                roomState.error != null -> {
                    ErrorMessage(
                        message = roomState.error ?: "Error desconocido",
                        onRetry = { viewModel.getRoomDetail(roomId) }
                    )
                }
                roomState.selectedRoom != null -> {
                    RoomDetailContent(room = roomState.selectedRoom!!)
                }
            }
        }
    }
}

@Composable
fun RoomDetailContent(room: Room) {
    // Colores de la web
    val primaryBlue = Color(0xFF005187)
    val veryLightBlue = Color(0xFFC4DAFA)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card de Información General con borde azul
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFCFFFF)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Barra azul vertical
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(IntrinsicSize.Min)
                        .fillMaxHeight()
                        .background(primaryBlue)
                )
                
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Ubicación
                    InfoRow(label = "Ubicación", value = room.location)
                    Spacer(Modifier.height(12.dp))
                    
                    // Capacidad
                    InfoRow(label = "Capacidad", value = room.capacity.toString())
                    Spacer(Modifier.height(12.dp))
                    
                    // Descripción
                    InfoRow(
                        label = "Descripción", 
                        value = room.description?.takeIf { it.isNotBlank() } ?: "Sin descripción"
                    )
                }
            }
        }
        
        // Características con header azul
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFCFFFF)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Barra azul vertical
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(IntrinsicSize.Min)
                        .fillMaxHeight()
                        .background(primaryBlue)
                )
                
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Header con fondo azul claro
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(veryLightBlue.copy(alpha = 0.3f))
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Características",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue
                        )
                    }
                    
                    // Grid de características
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoomCharacteristicsGrid(room = room)
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String
) {
    val primaryBlue = Color(0xFF005187)
    
    Column {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.DarkGray
        )
    }
}

@Composable
fun RoomCharacteristicsGrid(room: Room) {
    val characteristics = listOf(
        Pair("Calefacción", room.calefaccion),
        Pair("Energía eléctrica", room.energiaElectrica),
        Pair("Aseo disponible", room.existeAseo),
        Pair("Plumones", room.plumones),
        Pair("Borrador", room.borrador),
        Pair("Pizarra limpia", room.pizarraLimpia),
        Pair("Computador funcional", room.computadorFuncional),
        Pair("Cables para computador", room.cablesComputador),
        Pair("Control remoto de cámara", room.controlRemotoCamara),
        Pair("Televisor funcional", room.televisorFuncional)
    )
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        characteristics.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (label, isAvailable) ->
                    CharacteristicItem(
                        label = label,
                        isAvailable = isAvailable,
                        modifier = Modifier.weight(1f)
                    )
                }
                // Rellenar con espacios vacíos si hay menos de 3 elementos
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun CharacteristicItem(
    label: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    val veryLightBlue = Color(0xFFC4DAFA)
    val mediumBlue = Color(0xFF4D82BC)
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(veryLightBlue.copy(alpha = 0.4f))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.DarkGray,
                modifier = Modifier.weight(1f)
            )
            
            if (isAvailable) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Disponible",
                    tint = mediumBlue,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "❌",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}