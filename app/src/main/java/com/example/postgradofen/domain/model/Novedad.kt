package com.example.postgradofen.domain.model

data class Novedad(
    val id: Int,
    val titulo: String,
    val contenido: String,
    val tipo: String?,
    val color: String, // blue, green, yellow, red, purple
    val icono: String, // info, warning, check, calendar, alert
    val esUrgente: Boolean,
    val magisterId: Int?,
    val magisterNombre: String?,
    val fechaExpiracion: String?, // yyyy-MM-dd HH:mm:ss
    val acciones: String?, // JSON string
    val userName: String?,
    val createdAt: String,
    val updatedAt: String
)

