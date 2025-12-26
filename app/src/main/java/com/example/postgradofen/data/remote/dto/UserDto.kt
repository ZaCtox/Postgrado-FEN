package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.User
import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("email")
    val email: String,
    
    @SerializedName("rol")
    val rol: String,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        rol = rol,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

