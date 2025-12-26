package com.example.postgradofen.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MagisterCreateRequest(
    @SerializedName("nombre")
    val nombre: String,
    
    @SerializedName("color")
    val color: String,
    
    @SerializedName("encargado")
    val encargado: String? = null,
    
    @SerializedName("asistente")
    val asistente: String? = null,
    
    @SerializedName("telefono")
    val telefono: String? = null,
    
    @SerializedName("anexo")
    val anexo: String? = null,
    
    @SerializedName("correo")
    val correo: String? = null
)

data class MagisterUpdateRequest(
    @SerializedName("nombre")
    val nombre: String? = null,
    
    @SerializedName("color")
    val color: String? = null,
    
    @SerializedName("encargado")
    val encargado: String? = null,
    
    @SerializedName("asistente")
    val asistente: String? = null,
    
    @SerializedName("telefono")
    val telefono: String? = null,
    
    @SerializedName("anexo")
    val anexo: String? = null,
    
    @SerializedName("correo")
    val correo: String? = null
)

data class MagisterCreateResponse(
    @SerializedName("message")
    val message: String?,
    
    @SerializedName("magister")
    val magister: MagisterDto
)

