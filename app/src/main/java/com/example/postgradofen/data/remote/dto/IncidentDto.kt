package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Incident
import com.example.postgradofen.domain.model.IncidentEstado
import com.example.postgradofen.domain.model.IncidentLog
import com.example.postgradofen.domain.model.IncidentStats
import com.google.gson.annotations.SerializedName

data class IncidentDto(
    @SerializedName("id") val id: Int,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("room_id") val roomId: Int,
    @SerializedName("magister_id") val magisterId: Int? = null,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("imagen") val imagen: String? = null,
    @SerializedName("public_id") val publicId: String? = null,
    @SerializedName("nro_ticket") val nroTicket: String? = null,
    @SerializedName("resuelta_en") val resueltaEn: String? = null,
    @SerializedName("resolved_by") val resolvedBy: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("room") val room: RoomBasicDto? = null,
    @SerializedName("user") val user: UserBasicDto? = null,
    @SerializedName("magister") val magister: MagisterBasicDto? = null,
    @SerializedName("logs") val logs: List<IncidentLogDto>? = null
) {
    fun toDomain(): Incident {
        return Incident(
            id = id,
            titulo = titulo,
            descripcion = descripcion,
            estado = IncidentEstado.fromString(estado),
            roomId = roomId,
            roomName = room?.name,
            magisterId = magisterId,
            magisterName = magister?.name,
            userId = userId,
            userName = user?.name,
            imagen = imagen,
            publicId = publicId,
            nroTicket = nroTicket,
            resueltaEn = resueltaEn,
            resolvedBy = resolvedBy,
            createdAt = createdAt ?: "",
            updatedAt = updatedAt ?: "",
            logs = logs?.map { it.toDomain() } ?: emptyList()
        )
    }
}

data class IncidentLogDto(
    @SerializedName("id") val id: Int,
    @SerializedName("incident_id") val incidentId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("estado") val estado: String,
    @SerializedName("comentario") val comentario: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("user") val user: UserBasicDto? = null
) {
    fun toDomain(): IncidentLog {
        return IncidentLog(
            id = id,
            incidentId = incidentId,
            userId = userId,
            userName = user?.name,
            estado = IncidentEstado.fromString(estado),
            comentario = comentario,
            createdAt = createdAt ?: ""
        )
    }
}

/**
 * Request para actualizar una incidencia
 */
data class IncidentUpdateRequest(
    @SerializedName("estado") val estado: String,
    @SerializedName("nro_ticket") val nroTicket: String? = null,
    @SerializedName("comentario") val comentario: String? = null
)

/**
 * Response estructura del backend
 */
data class IncidentResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("incident") val incident: IncidentDto? = null,
    @SerializedName("data") val data: IncidentDto? = null
)

/**
 * Response para lista paginada
 */
data class IncidentsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: IncidentPaginatedData,
    @SerializedName("message") val message: String? = null
)

data class IncidentPaginatedData(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("data") val data: List<IncidentDto>,
    @SerializedName("first_page_url") val firstPageUrl: String?,
    @SerializedName("from") val from: Int?,
    @SerializedName("last_page") val lastPage: Int,
    @SerializedName("last_page_url") val lastPageUrl: String?,
    @SerializedName("next_page_url") val nextPageUrl: String?,
    @SerializedName("path") val path: String?,
    @SerializedName("per_page") val perPage: Int,
    @SerializedName("prev_page_url") val prevPageUrl: String?,
    @SerializedName("to") val to: Int?,
    @SerializedName("total") val total: Int
)

/**
 * Response de estadísticas
 */
data class IncidentStatsResponse(
    @SerializedName("porSala") val porSala: Map<String, Int>,
    @SerializedName("porEstado") val porEstado: Map<String, Int>,
    @SerializedName("porTrimestre") val porTrimestre: Map<String, Int>
) {
    fun toDomain(): IncidentStats {
        return IncidentStats(
            porSala = porSala,
            porEstado = porEstado,
            porTrimestre = porTrimestre
        )
    }
}

