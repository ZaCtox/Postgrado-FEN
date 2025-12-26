package com.example.postgradofen.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val rol: String,
    val foto: String? = null,
    val avatarColor: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val lastLoginAt: String? = null
)

