package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.UserAdminDto
import com.example.postgradofen.data.remote.dto.UserCreateRequest
import com.example.postgradofen.data.remote.dto.UserStatsDto
import com.example.postgradofen.data.remote.dto.UserUpdateRequest
import com.example.postgradofen.data.remote.dto.toDomain
import com.example.postgradofen.domain.model.User
import com.example.postgradofen.domain.util.Result
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val authApiService: AuthApiService
) {

    /**
     * Obtener lista de usuarios (Admin)
     */
    suspend fun getUsers(
        search: String? = null,
        rol: String? = null,
        perPage: Int? = null
    ): Result<List<User>> {
        return try {
            val response = authApiService.getUsers(search, rol, perPage)
            if (response.success == true && response.data != null) {
                val users = response.data.data.map { it.toDomain() }
                Result.Success(users)
            } else {
                Result.Error(response.message ?: "Error al obtener usuarios")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Obtener un usuario específico
     */
    suspend fun getUser(id: Int): Result<User> {
        return try {
            val response = authApiService.getUser(id)
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Usuario no encontrado")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Crear nuevo usuario
     */
    suspend fun createUser(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        rol: String,
        avatarColor: String?
    ): Result<User> {
        return try {
            val request = UserCreateRequest(
                name = name,
                email = email,
                password = password,
                passwordConfirmation = passwordConfirmation,
                rol = rol,
                avatarColor = avatarColor
            )
            
            val response = authApiService.createUser(request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear usuario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Actualizar usuario
     */
    suspend fun updateUser(
        id: Int,
        name: String?,
        email: String?,
        password: String?,
        passwordConfirmation: String?,
        rol: String?,
        avatarColor: String?
    ): Result<User> {
        return try {
            val request = UserUpdateRequest(
                name = name,
                email = email,
                password = password,
                passwordConfirmation = passwordConfirmation,
                rol = rol,
                avatarColor = avatarColor
            )
            
            val response = authApiService.updateUser(id, request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar usuario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Eliminar usuario
     */
    suspend fun deleteUser(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteUser(id)
            
            if (response.success == true) {
                Result.Success(response.message ?: "Usuario eliminado exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar usuario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

}
