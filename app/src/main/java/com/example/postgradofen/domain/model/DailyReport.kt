package com.example.postgradofen.domain.model

data class DailyReport(
    val id: Int,
    val title: String,
    val reportDate: String,
    val summary: String? = null,
    val userId: Int,
    val userName: String? = null,
    val entries: List<ReportEntry> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class ReportEntry(
    val id: Int,
    val dailyReportId: Int,
    val locationType: String, // "Sala" o "Otra"
    val roomId: Int? = null,
    val roomName: String? = null,
    val locationDetail: String? = null,
    val observation: String,
    val photoUrl: String? = null,
    val hora: String,
    val escala: Int, // 1-10
    val programa: String,
    val area: String,
    val tarea: String? = null,
    val createdAt: String? = null
)
