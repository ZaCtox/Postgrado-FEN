package com.example.postgradofen.domain.model

data class Event(
    val id: String,
    val title: String,
    val description: String?,
    val start: String,
    val end: String,
    val room: RoomBasic?,
    val magister: MagisterBasic?,
    val backgroundColor: String,
    val borderColor: String,
    val type: String?,
    val modality: String?,
    val editable: Boolean = false,
    val urlZoom: String? = null,
    val profesor: String? = null,
    val roomId: Int? = null,
    val sesionId: Int? = null,
    val bloqueTipo: String? = null,
    val tieneBloques: Boolean = false
)

data class RoomBasic(
    val id: Int,
    val name: String
)

data class MagisterBasic(
    val id: Int,
    val name: String
)

