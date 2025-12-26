package com.example.postgradofen.domain.model

data class DashboardStats(
    val incidenciasPendientes: Int,
    val incidenciasTotales: Int,
    val emergenciasActivas: Int,
    val emergenciasTotales: Int,
    val salasTotales: Int,
    val usuariosTotales: Int
)
