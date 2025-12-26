package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Staff
import com.google.gson.annotations.SerializedName

// DTO para la vista admin (con todos los campos)
data class StaffAdminDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cargo") val cargo: String,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("anexo") val anexo: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("foto") val foto: String? = null,
    @SerializedName("avatar_color") val avatarColor: String? = null,
    @SerializedName("public_id") val publicId: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    fun toDomain(): Staff {
        return Staff(
            id = id,
            nombre = nombre,
            cargo = cargo,
            telefono = telefono,
            anexo = anexo,
            email = email,
            foto = foto,
            avatarColor = avatarColor,
            publicId = publicId,
            department = cargo // Usar cargo como department
        )
    }
}

// DTO para crear staff
data class StaffCreateRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cargo") val cargo: String,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("anexo") val anexo: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("foto") val foto: String? = null
)

// DTO para actualizar staff
data class StaffUpdateRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cargo") val cargo: String,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("anexo") val anexo: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("foto") val foto: String? = null
)

// DTO para respuesta de staff
data class StaffResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: PaginatedResponse<StaffAdminDto>? = null,
    @SerializedName("message") val message: String
)

// DTO para respuesta de staff individual
data class StaffSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: StaffAdminDto? = null,
    @SerializedName("message") val message: String
)
