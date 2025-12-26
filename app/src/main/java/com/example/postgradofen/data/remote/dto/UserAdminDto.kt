package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.User
import com.google.gson.annotations.SerializedName

// DTO para la vista admin de usuarios
data class UserAdminDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("foto") val foto: String? = null,
    @SerializedName("avatar_color") val avatarColor: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("last_login_at") val lastLoginAt: String? = null
) {
    fun toDomain(): User {
        return User(
            id = id,
            name = name,
            email = email,
            rol = rol,
            foto = foto,
            avatarColor = avatarColor,
            createdAt = createdAt,
            lastLoginAt = lastLoginAt
        )
    }
}

// DTO para crear usuario
data class UserCreateRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("avatar_color") val avatarColor: String? = null
)

// DTO para actualizar usuario
data class UserUpdateRequest(
    @SerializedName("name") val name: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("password") val password: String? = null,
    @SerializedName("password_confirmation") val passwordConfirmation: String? = null,
    @SerializedName("rol") val rol: String? = null,
    @SerializedName("avatar_color") val avatarColor: String? = null
)

// DTO para respuesta de usuarios
data class UsersResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: PaginatedResponse<UserAdminDto>? = null,
    @SerializedName("message") val message: String
)

// DTO para respuesta de usuario individual
data class UserSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: UserAdminDto? = null,
    @SerializedName("message") val message: String
)

// DTO para estadísticas de usuarios
data class UserStatsDto(
    @SerializedName("total") val total: Int,
    @SerializedName("by_role") val byRole: Map<String, Int>,
    @SerializedName("recent_users") val recentUsers: List<UserAdminDto>,
    @SerializedName("this_month") val thisMonth: Int,
    @SerializedName("this_week") val thisWeek: Int
)
