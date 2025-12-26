package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.DailyReport
import com.example.postgradofen.domain.model.ReportEntry
import com.google.gson.annotations.SerializedName

data class DailyReportDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("report_date") val reportDate: String,
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("user") val user: UserSimpleDto? = null,
    @SerializedName("entries") val entries: List<ReportEntryDto> = emptyList(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    fun toDomain(): DailyReport {
        return DailyReport(
            id = id,
            title = title,
            reportDate = reportDate,
            summary = summary,
            userId = userId,
            userName = user?.name,
            entries = entries.map { it.toDomain() },
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

data class ReportEntryDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("daily_report_id") val dailyReportId: Int? = null,
    @SerializedName("location_type") val locationType: String,
    @SerializedName("room_id") val roomId: Int? = null,
    @SerializedName("room") val room: RoomSimpleDto? = null,
    @SerializedName("location_detail") val locationDetail: String? = null,
    @SerializedName("observation") val observation: String,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("hora") val hora: String,
    @SerializedName("escala") val escala: Int,
    @SerializedName("programa") val programa: String,
    @SerializedName("area") val area: String,
    @SerializedName("tarea") val tarea: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun toDomain(): ReportEntry {
        return ReportEntry(
            id = id ?: 0,
            dailyReportId = dailyReportId ?: 0,
            locationType = locationType,
            roomId = roomId,
            roomName = room?.name,
            locationDetail = locationDetail,
            observation = observation,
            photoUrl = photoUrl,
            hora = hora,
            escala = escala,
            programa = programa,
            area = area,
            tarea = tarea,
            createdAt = createdAt
        )
    }
}

data class UserSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String? = null
)

data class RoomSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)

data class DailyReportCreateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("report_date") val reportDate: String,
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("entries") val entries: List<ReportEntryCreateRequest>
)

data class ReportEntryCreateRequest(
    @SerializedName("location_type") val locationType: String,
    @SerializedName("room_id") val roomId: Int? = null,
    @SerializedName("location_detail") val locationDetail: String? = null,
    @SerializedName("observation") val observation: String,
    @SerializedName("photo") val photo: String? = null, // Base64 encoded image
    @SerializedName("hora") val hora: String,
    @SerializedName("escala") val escala: Int,
    @SerializedName("programa") val programa: String,
    @SerializedName("area") val area: String,
    @SerializedName("tarea") val tarea: String? = null
)

data class DailyReportUpdateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("report_date") val reportDate: String,
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("entries") val entries: List<ReportEntryCreateRequest>
)

data class DailyReportResourcesDto(
    @SerializedName("rooms") val rooms: List<RoomSimpleDto>,
    @SerializedName("magisters") val magisters: List<MagisterSimpleDto>
)

data class MagisterSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String
)
