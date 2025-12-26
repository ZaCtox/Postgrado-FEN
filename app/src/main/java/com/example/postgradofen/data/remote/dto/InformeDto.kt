package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Informe
import com.google.gson.annotations.SerializedName

/**
 * DTO para la API de Informes (Admin)
 */
data class InformeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("archivo") val archivo: String?,
    @SerializedName("mime") val mime: String? = null,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("magister_id") val magisterId: Int? = null,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("user") val user: UserBasicDto? = null,
    @SerializedName("magister") val magister: MagisterBasicDto? = null
) {
    fun toDomain(): Informe {
        return Informe(
            id = id,
            titulo = nombre,
            tipo = tipo,
            archivo = archivo,
            fechaCreacion = createdAt ?: "",
            fechaActualizacion = updatedAt ?: "",
            magisterId = magisterId,
            magisterNombre = magister?.name,
            publicView = true
        )
    }
}

/**
 * DTO para la API Pública de Informes
 */
data class PublicInformeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("archivo") val archivo: String?,
    @SerializedName("fechaCreacion") val fechaCreacion: String,
    @SerializedName("fechaActualizacion") val fechaActualizacion: String,
    @SerializedName("magisterId") val magisterId: Int? = null,
    @SerializedName("magisterNombre") val magisterNombre: String? = null,
    @SerializedName("publicView") val publicView: Boolean? = null
) {
    fun toDomain(): Informe {
        return Informe(
            id = id,
            titulo = titulo,
            tipo = tipo,
            archivo = archivo,
            fechaCreacion = fechaCreacion,
            fechaActualizacion = fechaActualizacion,
            magisterId = magisterId,
            magisterNombre = magisterNombre,
            publicView = publicView ?: true
        )
    }
}

/**
 * Request para crear un informe (con archivo)
 * Nota: Para subir archivos usaremos Multipart
 */
data class InformeCreateRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("magister_id") val magisterId: Int?
    // El archivo se enviará como Multipart
)

/**
 * Request para actualizar un informe (sin archivo obligatorio)
 */
data class InformeUpdateRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("magister_id") val magisterId: Int?
    // El archivo se enviará como Multipart opcional
)

/**
 * Response para recursos (magisters, tipos, etc.)
 */
data class InformeResourcesDto(
    @SerializedName("magisters") val magisters: List<MagisterBasicDto>,
    @SerializedName("users") val users: List<UserBasicDto>,
    @SerializedName("tipos") val tipos: List<String>
)

/**
 * Response para la lista pública de informes (estructura del backend)
 */
data class PublicInformesResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: PublicInformesData,
    @SerializedName("message") val message: String
)

data class PublicInformesData(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("data") val data: List<PublicInformeDto>,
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
 * Response para un informe público individual
 */
data class PublicInformeResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: PublicInformeDto,
    @SerializedName("message") val message: String
)
