package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Event
import com.example.postgradofen.domain.model.MagisterBasic
import com.example.postgradofen.domain.model.RoomBasic
import com.google.gson.annotations.SerializedName

data class EventDto(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("start")
    val start: String,
    
    @SerializedName("end")
    val end: String,
    
    @SerializedName("room")
    val room: RoomBasicDto?,
    
    @SerializedName("magister")
    val magister: MagisterBasicDto?,
    
    @SerializedName("backgroundColor")
    val backgroundColor: String,
    
    @SerializedName("borderColor")
    val borderColor: String,
    
    @SerializedName("type")
    val type: String?,
    
    @SerializedName("modality")
    val modality: String?,
    
    @SerializedName("editable")
    val editable: Boolean? = false,
    
    @SerializedName("url_zoom")
    val urlZoom: String? = null,
    
    @SerializedName("profesor")
    val profesor: String? = null,
    
    @SerializedName("room_id")
    val roomId: Int? = null,
    
    @SerializedName("sesion_id")
    val sesionId: Int? = null,
    
    @SerializedName("bloque_tipo")
    val bloqueTipo: String? = null,
    
    @SerializedName("tiene_bloques")
    val tieneBloques: Boolean? = false
)

data class RoomBasicDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String
)

data class MagisterBasicDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")  // El API usa "name", no "nombre"
    val name: String
)

fun EventDto.toDomain(): Event {
    return Event(
        id = id,
        title = title,
        description = description,
        start = start,
        end = end,
        room = room?.let { RoomBasic(it.id, it.name) },
        magister = magister?.let { MagisterBasic(it.id, it.name) },
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        type = type,
        modality = modality,
        editable = editable ?: false,
        urlZoom = urlZoom,
        profesor = profesor,
        roomId = roomId,
        sesionId = sesionId,
        bloqueTipo = bloqueTipo,
        tieneBloques = tieneBloques ?: false
    )
}

