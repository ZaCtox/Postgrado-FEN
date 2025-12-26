package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Staff
import com.google.gson.annotations.SerializedName

data class StaffDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("role")
    val role: String,
    
    @SerializedName("phone")
    val phone: String?,
    
    @SerializedName("anexo")
    val anexo: String?,
    
    @SerializedName("email")
    val email: String?,
    
    @SerializedName("department")
    val department: String?,
    
    @SerializedName("foto")
    val foto: String? = null,
    
    @SerializedName("avatar_color")
    val avatarColor: String? = null,
    
    @SerializedName("public_id")
    val publicId: String? = null,
    
    @SerializedName("public_view")
    val publicView: Boolean? = null
)

fun StaffDto.toDomain(): Staff {
    return Staff(
        id = id,
        nombre = name,
        cargo = role,
        telefono = phone,
        anexo = anexo,
        email = email,
        foto = foto,
        avatarColor = avatarColor,
        publicId = publicId,
        department = department
    )
}

