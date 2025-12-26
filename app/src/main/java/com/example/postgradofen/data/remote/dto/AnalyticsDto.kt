package com.example.postgradofen.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AnalyticsResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: AnalyticsData,
    @SerializedName("message") val message: String
)

data class AnalyticsData(
    @SerializedName("usuarios") val usuarios: UsuariosStats?,
    @SerializedName("incidencias") val incidencias: IncidenciasStats?,
    @SerializedName("cursos") val cursos: CursosStats?,
    @SerializedName("clases") val clases: ClasesStats?,
    @SerializedName("reportes_diarios") val reportesDiarios: ReportesDiariosStats?,
    @SerializedName("novedades") val novedades: NovedadesStats?,
    @SerializedName("emergencias") val emergencias: EmergenciasStats?,
    @SerializedName("staff") val staff: StaffStats?,
    @SerializedName("kpis") val kpis: KPIStats?,
    @SerializedName("accesos") val accesos: AccesosStats?
)

data class UsuariosStats(
    @SerializedName("total") val total: Int,
    @SerializedName("por_rol") val porRol: Map<String, Int>?,
    @SerializedName("este_mes") val esteMes: Int,
    @SerializedName("esta_semana") val estaSemana: Int
)

data class IncidenciasStats(
    @SerializedName("total") val total: Int,
    @SerializedName("por_estado") val porEstado: Map<String, Int>?,
    @SerializedName("este_mes") val esteMes: Int,
    @SerializedName("pendientes") val pendientes: Int
)

data class CursosStats(
    @SerializedName("total") val total: Int
)

data class ClasesStats(
    @SerializedName("total") val total: Int,
    @SerializedName("por_modalidad") val porModalidad: Map<String, Int>?
)

data class ReportesDiariosStats(
    @SerializedName("total") val total: Int,
    @SerializedName("este_mes") val esteMes: Int,
    @SerializedName("esta_semana") val estaSemana: Int
)

data class NovedadesStats(
    @SerializedName("total") val total: Int,
    @SerializedName("urgentes") val urgentes: Int,
    @SerializedName("por_tipo") val porTipo: Map<String, Int>?,
    @SerializedName("publicas") val publicas: Int
)

data class EmergenciasStats(
    @SerializedName("total") val total: Int,
    @SerializedName("activas") val activas: Int
)

data class StaffStats(
    @SerializedName("total") val total: Int,
    @SerializedName("por_cargo") val porCargo: Map<String, Int>?
)

data class KPIStats(
    @SerializedName("tiempo_promedio_respuesta") val tiempoPromedioRespuesta: Double,
    @SerializedName("porcentaje_utilizacion_calendario") val porcentajeUtilizacionCalendario: Double,
    @SerializedName("dias_con_clases") val diasConClases: Int,
    @SerializedName("total_dias_habiles") val totalDiasHabiles: Int
)

data class AccesosStats(
    @SerializedName("accesos_mensuales") val accesosMensuales: Int,
    @SerializedName("sesiones_unicas") val sesionesUnicas: Int,
    @SerializedName("calendario_publico") val calendarioPublico: Int,
    @SerializedName("calendario_autenticado") val calendarioAutenticado: Int,
    @SerializedName("registrados") val registrados: Int,
    @SerializedName("anonimos") val anonimos: Int,
    @SerializedName("top_paginas") val topPaginas: List<TopPagina>?,
    @SerializedName("accesos_por_mes") val accesosPorMes: Map<String, Int>?
)

data class TopPagina(
    @SerializedName("pagina") val pagina: String,
    @SerializedName("visitas") val visitas: Int
)
