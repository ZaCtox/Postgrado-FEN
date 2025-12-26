package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Clase
import com.example.postgradofen.domain.model.Sesion
import com.google.gson.annotations.SerializedName

data class ClaseDto(
    @SerializedName("id") val id: Int,
    @SerializedName("course_id") val courseId: Int,
    @SerializedName("tipo") val tipo: String? = null,
    @SerializedName("period_id") val periodId: Int,
    @SerializedName("room_id") val roomId: Int? = null,
    @SerializedName("url_zoom") val urlZoom: String? = null,
    @SerializedName("encargado") val encargado: String? = null,
    @SerializedName("course") val course: CourseSimpleDto? = null,
    @SerializedName("period") val period: PeriodSimpleDto? = null,
    @SerializedName("room") val room: ClaseRoomSimpleDto? = null,
    @SerializedName("sesiones") val sesiones: List<SesionDto> = emptyList(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    fun toDomain(): Clase {
        return Clase(
            id = id,
            courseId = courseId,
            tipo = tipo ?: "Sin tipo",
            periodId = periodId,
            roomId = roomId,
            urlZoom = urlZoom,
            encargado = encargado,
            courseName = course?.nombre,
            magisterName = course?.magister?.nombre,
            magisterColor = course?.magister?.color,
            periodNumber = period?.numero,
            periodYear = period?.anio,
            roomName = room?.name,
            roomLocation = room?.location,
            roomCapacity = room?.capacity,
            sesiones = sesiones.map { it.toDomain() },
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

data class CourseSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("magister") val magister: ClaseMagisterSimpleDto? = null
)

data class ClaseMagisterSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("color") val color: String? = null
)

data class ClaseRoomSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("location") val location: String? = null,
    @SerializedName("capacity") val capacity: Int? = null
)


data class PeriodSimpleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("numero") val numero: Int,
    @SerializedName("anio") val anio: Int
)

data class SesionDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("clase_id") val claseId: Int? = null,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("hora_inicio") val horaInicio: String,
    @SerializedName("hora_fin") val horaFin: String,
    @SerializedName("tipo_sesion") val tipoSesion: String? = null,
    @SerializedName("grabacion_url") val grabacionUrl: String? = null,
    @SerializedName("observaciones") val observaciones: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun toDomain(): Sesion {
        return Sesion(
            id = id ?: 0,
            claseId = claseId ?: 0,
            fecha = fecha,
            horaInicio = horaInicio,
            horaFin = horaFin,
            tipoSesion = tipoSesion,
            grabacionUrl = grabacionUrl,
            observaciones = observaciones,
            createdAt = createdAt
        )
    }
}

data class ClaseCreateRequest(
    @SerializedName("course_id") val courseId: Int,
    @SerializedName("tipo") val tipo: String? = null,
    @SerializedName("period_id") val periodId: Int,
    @SerializedName("room_id") val roomId: Int? = null,
    @SerializedName("url_zoom") val urlZoom: String? = null,
    @SerializedName("encargado") val encargado: String? = null
)

data class ClaseUpdateRequest(
    @SerializedName("course_id") val courseId: Int,
    @SerializedName("tipo") val tipo: String? = null,
    @SerializedName("period_id") val periodId: Int,
    @SerializedName("room_id") val roomId: Int? = null,
    @SerializedName("url_zoom") val urlZoom: String? = null,
    @SerializedName("encargado") val encargado: String? = null
)

data class ClaseResourcesDto(
    @SerializedName("courses") val courses: List<CourseSimpleDto>,
    @SerializedName("periods") val periods: List<PeriodSimpleDto>,
    @SerializedName("rooms") val rooms: List<ClaseRoomSimpleDto>
)

data class ClaseSimpleResponse(
    @SerializedName("data") val data: List<ClaseDto>,
    @SerializedName("pagination") val pagination: ClasePaginationDto
)

data class ClasePaginationDto(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("per_page") val perPage: Int,
    @SerializedName("total") val total: Int,
    @SerializedName("last_page") val lastPage: Int,
    @SerializedName("has_more_pages") val hasMorePages: Boolean,
    @SerializedName("from") val from: Int,
    @SerializedName("to") val to: Int
)
