package com.example.postgradofen.domain.model

data class Clase(
    val id: Int,
    val courseId: Int,
    val tipo: String,
    val periodId: Int,
    val roomId: Int? = null,
    val urlZoom: String? = null,
    val encargado: String? = null,
    // Relaciones (nombres para mostrar)
    val courseName: String? = null,
    val magisterName: String? = null,
    val magisterColor: String? = null,
    val periodNumber: Int? = null,
    val periodYear: Int? = null,
    val roomName: String? = null,
    val roomLocation: String? = null,
    val roomCapacity: Int? = null,
    val sesiones: List<Sesion> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class Sesion(
    val id: Int,
    val claseId: Int,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val tipoSesion: String? = null,
    val grabacionUrl: String? = null,
    val observaciones: String? = null,
    val createdAt: String? = null
)
