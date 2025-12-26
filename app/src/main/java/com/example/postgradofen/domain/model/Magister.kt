package com.example.postgradofen.domain.model

data class Magister(
    val id: Int,
    val nombre: String,
    val color: String,
    val encargado: String?,
    val asistente: String?,
    val telefono: String?,
    val anexo: String?,
    val correo: String?,
    val courseCount: Int? = null,
    val courses: List<Course> = emptyList()
)

