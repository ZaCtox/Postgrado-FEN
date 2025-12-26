package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.IncidentUpdateRequest
import com.example.postgradofen.data.remote.dto.toDomain
import com.example.postgradofen.domain.model.Incident
import com.example.postgradofen.domain.model.IncidentEstado
import com.example.postgradofen.domain.model.IncidentStats
import com.example.postgradofen.domain.util.Result
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class IncidentRepository @Inject constructor(
    private val authApiService: AuthApiService
) {
    
    /**
     * Obtener lista de incidencias con filtros
     */
    suspend fun getIncidents(
        search: String? = null,
        estado: IncidentEstado? = null,
        roomId: Int? = null,
        anio: Int? = null,
        trimestre: Int? = null,
        anioIngreso: Int? = null,
        magisterId: Int? = null,
        historico: Boolean? = null
    ): Result<List<Incident>> {
        return try {
            val response = authApiService.getIncidents(
                search = search,
                estado = estado?.toApiString(),
                roomId = roomId,
                anio = anio,
                trimestre = trimestre,
                anioIngreso = anioIngreso,
                magisterId = magisterId,
                historico = historico
            )
            
            if (response.success) {
                val incidents = response.data.data.map { it.toDomain() }
                Result.Success(incidents)
            } else {
                Result.Error(response.message ?: "Error al obtener incidencias")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener una incidencia específica con sus logs
     */
    suspend fun getIncident(id: Int): Result<Incident> {
        return try {
            val incidentDto = authApiService.getIncident(id)
            Result.Success(incidentDto.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Crear nueva incidencia con imagen opcional
     */
    suspend fun createIncident(
        titulo: String,
        descripcion: String,
        roomId: Int,
        magisterId: Int?,
        nroTicket: String?,
        imagen: File?
    ): Result<Incident> {
        return try {
            // Preparar los RequestBody para texto
            val tituloBody = titulo.toRequestBody("text/plain".toMediaTypeOrNull())
            val descripcionBody = descripcion.toRequestBody("text/plain".toMediaTypeOrNull())
            val roomIdBody = roomId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val magisterIdBody = magisterId?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
            val nroTicketBody = nroTicket?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            // Preparar la imagen si existe
            val imagenPart = imagen?.let {
                val requestFile = it.asRequestBody("multipart/form-data".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("imagen", it.name, requestFile)
            }
            
            val response = authApiService.createIncident(
                tituloBody,
                descripcionBody,
                roomIdBody,
                magisterIdBody,
                nroTicketBody,
                imagenPart
            )
            
            val incident = response.incident ?: response.data
            if (incident != null) {
                Result.Success(incident.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear incidencia")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Actualizar incidencia (cambiar estado, agregar ticket, comentario)
     */
    suspend fun updateIncident(
        id: Int,
        estado: IncidentEstado,
        nroTicket: String?,
        comentario: String?
    ): Result<Incident> {
        return try {
            val request = IncidentUpdateRequest(
                estado = estado.toApiString(),
                nroTicket = nroTicket,
                comentario = comentario
            )
            
            val response = authApiService.updateIncident(id, request)
            
            val incident = response.incident ?: response.data
            if (incident != null) {
                Result.Success(incident.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar incidencia")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Eliminar incidencia
     */
    suspend fun deleteIncident(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteIncident(id)
            Result.Success(response.message ?: "Incidencia eliminada exitosamente")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener estadísticas de incidencias
     */
    suspend fun getIncidentStats(
        anio: Int? = null,
        roomId: Int? = null,
        estado: IncidentEstado? = null,
        trimestre: Int? = null,
        anioIngreso: Int? = null,
        magisterId: Int? = null,
        historico: Boolean? = null
    ): Result<IncidentStats> {
        return try {
            val response = authApiService.getIncidentStats(
                anio = anio,
                roomId = roomId,
                estado = estado?.toApiString(),
                trimestre = trimestre,
                anioIngreso = anioIngreso,
                magisterId = magisterId,
                historico = historico
            )
            
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener lista de salas para formularios
     */
    suspend fun getRoomsForIncidents(): Result<List<com.example.postgradofen.data.remote.dto.RoomBasicDto>> {
        return try {
            val response = authApiService.getRoomsForIncidents()
            val roomsBasic = response.data.map { room ->
                com.example.postgradofen.data.remote.dto.RoomBasicDto(
                    id = room.id,
                    name = room.name
                )
            }
            Result.Success(roomsBasic)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener lista de magisters para formularios
     */
    suspend fun getMagistersForIncidents(): Result<List<com.example.postgradofen.data.remote.dto.MagisterBasicDto>> {
        return try {
            val response = authApiService.getMagistersForIncidents()
            val magistersBasic = response.data.map { magister ->
                com.example.postgradofen.data.remote.dto.MagisterBasicDto(
                    id = magister.id,
                    name = magister.nombre
                )
            }
            Result.Success(magistersBasic)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
}

