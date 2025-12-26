package com.example.postgradofen.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DashboardStatsDto(
    @SerializedName("incidencias_pendientes")
    val incidenciasPendientes: Int,
    
    @SerializedName("incidencias_totales")
    val incidenciasTotales: Int,
    
    @SerializedName("emergencias_activas")
    val emergenciasActivas: Int,
    
    @SerializedName("emergencias_totales")
    val emergenciasTotales: Int,
    
    @SerializedName("salas_totales")
    val salasTotales: Int,
    
    @SerializedName("usuarios_totales")
    val usuariosTotales: Int
)

fun DashboardStatsDto.toDomain(): com.example.postgradofen.domain.model.DashboardStats {
    return com.example.postgradofen.domain.model.DashboardStats(
        incidenciasPendientes = incidenciasPendientes,
        incidenciasTotales = incidenciasTotales,
        emergenciasActivas = emergenciasActivas,
        emergenciasTotales = emergenciasTotales,
        salasTotales = salasTotales,
        usuariosTotales = usuariosTotales
    )
}