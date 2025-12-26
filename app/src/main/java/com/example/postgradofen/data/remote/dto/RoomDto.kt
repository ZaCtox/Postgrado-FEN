package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Room
import com.google.gson.annotations.SerializedName

data class RoomDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("capacity")
    val capacity: Int,
    
    @SerializedName("description")
    val description: String? = null,
    
    // Características booleanas (backend envía 0/1, convertimos a Boolean)
    @SerializedName("calefaccion")
    val calefaccion: Int = 0,
    
    @SerializedName("energia_electrica")
    val energiaElectrica: Int = 0,
    
    @SerializedName("existe_aseo")
    val existeAseo: Int = 0,
    
    @SerializedName("plumones")
    val plumones: Int = 0,
    
    @SerializedName("borrador")
    val borrador: Int = 0,
    
    @SerializedName("pizarra_limpia")
    val pizarraLimpia: Int = 0,
    
    @SerializedName("computador_funcional")
    val computadorFuncional: Int = 0,
    
    @SerializedName("cables_computador")
    val cablesComputador: Int = 0,
    
    @SerializedName("control_remoto_camara")
    val controlRemotoCamara: Int = 0,
    
    @SerializedName("televisor_funcional")
    val televisorFuncional: Int = 0,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
) {
    fun toDomain(): Room {
        return Room(
            id = id,
            name = name,
            location = location,
            capacity = capacity,
            description = description,
            calefaccion = calefaccion == 1,
            energiaElectrica = energiaElectrica == 1,
            existeAseo = existeAseo == 1,
            plumones = plumones == 1,
            borrador = borrador == 1,
            pizarraLimpia = pizarraLimpia == 1,
            computadorFuncional = computadorFuncional == 1,
            cablesComputador = cablesComputador == 1,
            controlRemotoCamara = controlRemotoCamara == 1,
            televisorFuncional = televisorFuncional == 1,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

data class RoomCreateRequest(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("capacity")
    val capacity: Int,
    
    @SerializedName("description")
    val description: String? = null,
    
    // Características booleanas
    @SerializedName("calefaccion")
    val calefaccion: Boolean = false,
    
    @SerializedName("energia_electrica")
    val energiaElectrica: Boolean = false,
    
    @SerializedName("existe_aseo")
    val existeAseo: Boolean = false,
    
    @SerializedName("plumones")
    val plumones: Boolean = false,
    
    @SerializedName("borrador")
    val borrador: Boolean = false,
    
    @SerializedName("pizarra_limpia")
    val pizarraLimpia: Boolean = false,
    
    @SerializedName("computador_funcional")
    val computadorFuncional: Boolean = false,
    
    @SerializedName("cables_computador")
    val cablesComputador: Boolean = false,
    
    @SerializedName("control_remoto_camara")
    val controlRemotoCamara: Boolean = false,
    
    @SerializedName("televisor_funcional")
    val televisorFuncional: Boolean = false
)

data class RoomUpdateRequest(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("capacity")
    val capacity: Int,
    
    @SerializedName("description")
    val description: String? = null,
    
    // Características booleanas
    @SerializedName("calefaccion")
    val calefaccion: Boolean = false,
    
    @SerializedName("energia_electrica")
    val energiaElectrica: Boolean = false,
    
    @SerializedName("existe_aseo")
    val existeAseo: Boolean = false,
    
    @SerializedName("plumones")
    val plumones: Boolean = false,
    
    @SerializedName("borrador")
    val borrador: Boolean = false,
    
    @SerializedName("pizarra_limpia")
    val pizarraLimpia: Boolean = false,
    
    @SerializedName("computador_funcional")
    val computadorFuncional: Boolean = false,
    
    @SerializedName("cables_computador")
    val cablesComputador: Boolean = false,
    
    @SerializedName("control_remoto_camara")
    val controlRemotoCamara: Boolean = false,
    
    @SerializedName("televisor_funcional")
    val televisorFuncional: Boolean = false
)