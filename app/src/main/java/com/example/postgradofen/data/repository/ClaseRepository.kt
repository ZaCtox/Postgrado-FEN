package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.ClaseCreateRequest
import com.example.postgradofen.data.remote.dto.ClaseResourcesDto
import com.example.postgradofen.data.remote.dto.ClaseUpdateRequest
import com.example.postgradofen.domain.model.Clase
import com.example.postgradofen.domain.util.Result
import javax.inject.Inject

class ClaseRepository @Inject constructor(
    private val authApiService: AuthApiService
) {

    suspend fun getClases(
        anioIngreso: Int? = null,
        anio: Int? = null,
        trimestre: Int? = null,
        magister: String? = null,
        roomId: Int? = null,
        perPage: Int? = null
    ): Result<List<Clase>> {
        return try {
            val response = authApiService.getClases(
                anioIngreso, anio, trimestre, magister, roomId, perPage
            )
            
            if (response.success == true && response.data != null) {
                val clases = response.data.data.map { it.toDomain() }
                Result.Success(clases)
            } else {
                Result.Error(response.message ?: "Error al obtener clases")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun getClasesSimple(
        page: Int? = null,
        perPage: Int? = null
    ): Result<List<Clase>> {
        return try {
            val response = authApiService.getClasesSimple(page, perPage)
            
            if (response.success == true && response.data != null) {
                val clases = response.data.data.map { it.toDomain() }
                Result.Success(clases)
            } else {
                Result.Error(response.message ?: "Error al obtener clases")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun getClase(id: Int): Result<Clase> {
        return try {
            val response = authApiService.getClase(id)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Clase no encontrada")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun createClase(request: ClaseCreateRequest): Result<Clase> {
        return try {
            val response = authApiService.createClase(request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear clase")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun updateClase(id: Int, request: ClaseUpdateRequest): Result<Clase> {
        return try {
            val response = authApiService.updateClase(id, request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar clase")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun deleteClase(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteClase(id)
            
            if (response.success == true) {
                Result.Success(response.message ?: "Clase eliminada exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar clase")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun getResources(): Result<ClaseResourcesDto> {
        return try {
            val response = authApiService.getClaseResources()
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data)
            } else {
                Result.Error(response.message ?: "Error al obtener recursos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
}
