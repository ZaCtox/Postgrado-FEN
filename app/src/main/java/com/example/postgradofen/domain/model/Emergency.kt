package com.example.postgradofen.domain.model

data class Emergency(
    val id: Int,
    val title: String,
    val message: String,
    val active: Boolean,
    val expiresAt: String?
)

