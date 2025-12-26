package com.example.postgradofen.domain.model

data class Analytics(
    val usuarios: UserStats,
    val incidencias: IncidentStats,
    val cursos: CourseStats,
    val clases: ClaseStats,
    val reportesDiarios: DailyReportStats,
    val novedades: NovedadStats,
    val emergencias: EmergencyStats,
    val staff: StaffStats
)

data class UserStats(
    val total: Int,
    val porRol: Map<String, Int>,
    val esteMes: Int,
    val estaSemana: Int,
    val recientes: List<UserRecent>
)

data class UserRecent(
    val id: Int,
    val name: String,
    val email: String,
    val rol: String,
    val createdAt: String
)

data class IncidentByRoom(
    val sala: String,
    val count: Int
)

data class CourseStats(
    val total: Int,
    val porMagister: List<CourseByMagister>,
    val porAnioIngreso: List<CourseByYear>
)

data class CourseByMagister(
    val magister: String,
    val count: Int
)

data class CourseByYear(
    val anioIngreso: String,
    val count: Int
)

data class ClaseStats(
    val total: Int,
    val porModalidad: Map<String, Int>,
    val porSala: List<ClaseByRoom>
)

data class ClaseByRoom(
    val sala: String,
    val count: Int
)

data class DailyReportStats(
    val total: Int,
    val esteMes: Int,
    val estaSemana: Int,
    val porMagister: List<DailyReportByMagister>
)

data class DailyReportByMagister(
    val magister: String,
    val count: Int
)

data class NovedadStats(
    val total: Int,
    val urgentes: Int,
    val porTipo: Map<String, Int>,
    val publicas: Int
)

data class EmergencyStats(
    val total: Int,
    val activas: Int,
    val porTipo: Map<String, Int>
)

data class StaffStats(
    val total: Int,
    val porCargo: Map<String, Int>
)

data class PeriodStats(
    val periodo: Period,
    val cursos: Int,
    val clases: Int,
    val incidencias: Int
)
