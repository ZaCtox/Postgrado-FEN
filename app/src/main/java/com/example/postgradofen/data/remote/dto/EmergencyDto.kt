package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Emergency
import com.google.gson.annotations.SerializedName

data class EmergencyDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("active")
    val active: Boolean,
    
    @SerializedName("expires_at")
    val expiresAt: String?,
    
    @SerializedName("created_by")
    val createdBy: Int? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

fun EmergencyDto.toDomain(): Emergency {
    return Emergency(
        id = id,
        title = title,
        message = message,
        active = active,
        expiresAt = expiresAt
    )
}

/**
 * Request para crear una nueva emergencia
 */
data class EmergencyCreateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String
)

/**
 * Request para actualizar una emergencia
 */
data class EmergencyUpdateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String
)

/**
 * Response estructura del backend
 */
data class EmergencyResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: EmergencyDto? = null
)

/**
 * Response para lista paginada
 */
data class EmergenciesResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: EmergencyPaginatedData
)

data class EmergencyPaginatedData(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("data") val data: List<EmergencyDto>,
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

