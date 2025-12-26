package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.EmergencyCreateRequest
import com.example.postgradofen.data.remote.dto.EmergencyUpdateRequest
import com.example.postgradofen.data.remote.dto.toDomain
import com.example.postgradofen.domain.model.Emergency
import com.example.postgradofen.domain.util.Result
import javax.inject.Inject

class EmergencyRepository @Inject constructor(
    private val authApiService: AuthApiService
) {
    
    /**
     * Obtener lista de emergencias (paginadas)
     */
    suspend fun getEmergencies(): Result<List<Emergency>> {
        return try {
            val response = authApiService.getEmergencies()
            if (response.status == "success") {
                val emergencies = response.data.data.map { it.toDomain() }
                Result.Success(emergencies)
            } else {
                Result.Error("Error al obtener emergencias")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener la emergencia activa
     */
    suspend fun getActiveEmergency(): Result<Emergency?> {
        return try {
            val response = authApiService.getActiveEmergency()
            if (response.status == "success") {
                Result.Success(response.data?.toDomain())
            } else {
                Result.Error("Error al obtener emergencia activa")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Crear nueva emergencia
     * IMPORTANTE: Esto desactivará automáticamente todas las demás emergencias
     */
    suspend fun createEmergency(
        title: String,
        message: String
    ): Result<Emergency> {
        return try {
            val request = EmergencyCreateRequest(title, message)
            val response = authApiService.createEmergency(request)
            
            if (response.status == "success" && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear emergencia")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Actualizar emergencia
     */
    suspend fun updateEmergency(
        id: Int,
        title: String,
        message: String
    ): Result<Emergency> {
        return try {
            val request = EmergencyUpdateRequest(title, message)
            val response = authApiService.updateEmergency(id, request)
            
            if (response.status == "success" && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar emergencia")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Desactivar emergencia manualmente
     */
    suspend fun deactivateEmergency(id: Int): Result<Emergency> {
        return try {
            val response = authApiService.deactivateEmergency(id)
            
            if (response.status == "success" && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al desactivar emergencia")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Eliminar emergencia
     */
    suspend fun deleteEmergency(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteEmergency(id)
            
            if (response.status == "success") {
                Result.Success(response.message ?: "Emergencia eliminada exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar emergencia")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
}

