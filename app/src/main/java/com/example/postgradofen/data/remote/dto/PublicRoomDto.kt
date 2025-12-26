package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Room
import com.google.gson.annotations.SerializedName

data class PublicRoomDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("location")
    val location: String,

    @SerializedName("capacity")
    val capacity: Int,

    @SerializedName("equipment")
    val equipment: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("public_view")
    val publicView: Boolean? = null
) {
    fun toDomain(): Room {
        return Room(
            id = id,
            name = name,
            location = location,
            capacity = capacity,
            description = equipment,
            // Las características individuales no están disponibles en la API pública
            // Se establecen como false por defecto
            calefaccion = false,
            energiaElectrica = false,
            existeAseo = false,
            plumones = false,
            borrador = false,
            pizarraLimpia = false,
            computadorFuncional = false,
            cablesComputador = false,
            controlRemotoCamara = false,
            televisorFuncional = false,
            createdAt = null,
            updatedAt = null
        )
    }
}
