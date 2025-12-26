package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.NovedadCreateRequest
import com.example.postgradofen.data.remote.dto.NovedadResourcesData
import com.example.postgradofen.data.remote.dto.NovedadStatsDto
import com.example.postgradofen.data.remote.dto.NovedadUpdateRequest
import com.example.postgradofen.data.remote.dto.toDomain
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.domain.util.Result
import javax.inject.Inject

class NovedadRepository @Inject constructor(
    private val authApiService: AuthApiService
) {
    
    /**
     * Obtener lista de novedades con filtros (Admin)
     */
    suspend fun getNovedades(
        search: String? = null,
        tipo: String? = null,
        color: String? = null,
        magisterId: Int? = null,
        esUrgente: Boolean? = null,
        estado: String? = null,
        visibilidad: String? = null,
        onlyActive: Boolean = false,
        perPage: Int? = null
    ): Result<List<Novedad>> {
        return try {
            val response = authApiService.getNovedades()
            if (response.success == true && response.data != null) {
                val novedades = response.data.data.map { dto -> 
                    dto.toDomain()
                }
                Result.Success(novedades)
            } else {
                Result.Error(response.message ?: "Error al obtener novedades")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener una novedad específica
     */
    suspend fun getNovedad(id: Int): Result<Novedad> {
        return try {
            val response = authApiService.getNovedad(id)
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Novedad no encontrada")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Crear nueva novedad
     */
    suspend fun createNovedad(
        titulo: String,
        contenido: String,
        tipo: String,
        color: String,
        icono: String,
        esUrgente: Boolean,
        magisterId: Int?,
        fechaExpiracion: String?,
        acciones: String?
    ): Result<Novedad> {
        return try {
            val request = NovedadCreateRequest(
                titulo = titulo,
                contenido = contenido,
                tipo = tipo,
                color = color,
                icono = icono,
                esUrgente = esUrgente,
                magisterId = magisterId,
                fechaExpiracion = fechaExpiracion,
                acciones = acciones
            )
            
            val response = authApiService.createNovedad(request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Actualizar novedad
     */
    suspend fun updateNovedad(
        id: Int,
        titulo: String,
        contenido: String,
        tipo: String,
        color: String,
        icono: String,
        esUrgente: Boolean,
        magisterId: Int?,
        fechaExpiracion: String?,
        acciones: String?
    ): Result<Novedad> {
        return try {
            val request = NovedadUpdateRequest(
                titulo = titulo,
                contenido = contenido,
                tipo = tipo,
                color = color,
                icono = icono,
                esUrgente = esUrgente,
                magisterId = magisterId,
                fechaExpiracion = fechaExpiracion,
                acciones = acciones
            )
            
            val response = authApiService.updateNovedad(id, request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Eliminar novedad
     */
    suspend fun deleteNovedad(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteNovedad(id)
            
            if (response.success == true) {
                Result.Success(response.message ?: "Novedad eliminada exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener recursos para formularios (magisters, tipos, colores, iconos)
     */
    suspend fun getNovedadResources(): Result<NovedadResourcesData> {
        return try {
            val response = authApiService.getNovedadResources()
            
            if (response.success) {
                Result.Success(response.data)
            } else {
                Result.Error(response.message)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener estadísticas de novedades
     */
    suspend fun getNovedadStatistics(): Result<NovedadStatsDto> {
        return try {
            val response = authApiService.getNovedadStatistics()
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data)
            } else {
                Result.Error(response.message ?: "Error al obtener estadísticas")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
}

