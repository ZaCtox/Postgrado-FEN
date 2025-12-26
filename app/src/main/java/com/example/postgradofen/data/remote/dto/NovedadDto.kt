package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Novedad
import com.google.gson.annotations.SerializedName

data class NovedadDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("titulo")
    val titulo: String,
    
    @SerializedName("contenido")
    val contenido: String,
    
    @SerializedName("tipo")
    val tipo: String? = null,
    
    @SerializedName("color")
    val color: String,
    
    @SerializedName("icono")
    val icono: String,
    
    @SerializedName("es_urgente")
    val esUrgente: Boolean = false,
    
    @SerializedName("magister_id")
    val magisterId: Int? = null,
    
    @SerializedName("fecha_expiracion")
    val fechaExpiracion: String? = null,
    
    @SerializedName("acciones")
    val acciones: String? = null,
    
    @SerializedName("user")
    val user: UserBasicDto? = null,
    
    @SerializedName("magister")
    val magister: MagisterBasicDto? = null,
    
    @SerializedName("created_at")
    val createdAt: String,
    
    @SerializedName("updated_at")
    val updatedAt: String
)

data class UserBasicDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String
)


fun NovedadDto.toDomain(): Novedad {
    return Novedad(
        id = id,
        titulo = titulo,
        contenido = contenido,
        tipo = tipo,
        color = color,
        icono = icono,
        esUrgente = esUrgente,
        magisterId = magisterId,
        magisterNombre = magister?.name,
        fechaExpiracion = fechaExpiracion,
        acciones = acciones,
        userName = user?.name,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * Request para crear una novedad
 */
data class NovedadCreateRequest(
    @SerializedName("titulo") val titulo: String,
    @SerializedName("contenido") val contenido: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("color") val color: String,
    @SerializedName("icono") val icono: String,
    @SerializedName("es_urgente") val esUrgente: Boolean = false,
    @SerializedName("magister_id") val magisterId: Int? = null,
    @SerializedName("fecha_expiracion") val fechaExpiracion: String? = null,
    @SerializedName("acciones") val acciones: String? = null
)

/**
 * Request para actualizar una novedad
 */
data class NovedadUpdateRequest(
    @SerializedName("titulo") val titulo: String,
    @SerializedName("contenido") val contenido: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("color") val color: String,
    @SerializedName("icono") val icono: String,
    @SerializedName("es_urgente") val esUrgente: Boolean = false,
    @SerializedName("magister_id") val magisterId: Int? = null,
    @SerializedName("fecha_expiracion") val fechaExpiracion: String? = null,
    @SerializedName("acciones") val acciones: String? = null
)

/**
 * Response de recursos para formularios
 */
data class NovedadResourcesResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: NovedadResourcesData,
    @SerializedName("message") val message: String
)

data class NovedadResourcesData(
    @SerializedName("magisters") val magisters: List<MagisterBasicDto>,
    @SerializedName("tipos") val tipos: List<String>,
    @SerializedName("colores") val colores: List<ColorOption>,
    @SerializedName("iconos") val iconos: List<IconOption>
)

data class ColorOption(
    @SerializedName("value") val value: String,
    @SerializedName("label") val label: String,
    @SerializedName("hex") val hex: String
)

data class IconOption(
    @SerializedName("value") val value: String,
    @SerializedName("label") val label: String
)

/**
 * DTO de estadísticas de novedades
 */
data class NovedadStatsDto(
    @SerializedName("total") val total: Int,
    @SerializedName("active") val active: Int,
    @SerializedName("urgent") val urgent: Int,
    @SerializedName("by_type") val byType: Map<String, Int>,
    @SerializedName("by_color") val byColor: Map<String, Int>,
    @SerializedName("recent") val recent: List<NovedadDto>,
    @SerializedName("this_month") val thisMonth: Int,
    @SerializedName("this_week") val thisWeek: Int
)

