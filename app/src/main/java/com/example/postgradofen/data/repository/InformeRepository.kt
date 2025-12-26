package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.api.PublicApiService
import com.example.postgradofen.domain.model.Informe
import com.example.postgradofen.domain.util.Result
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class InformeRepository @Inject constructor(
    private val authApiService: AuthApiService,
    private val publicApiService: PublicApiService
) {
    
    /**
     * Obtener lista de informes (Admin)
     */
    suspend fun getInformes(
        search: String? = null,
        tipo: String? = null,
        magisterId: Int? = null,
        userId: Int? = null,
        perPage: Int? = null
    ): Result<List<Informe>> {
        return try {
            val response = authApiService.getInformes(search, tipo, magisterId, userId, perPage)
            if (response.success == true && response.data != null) {
                val informes = response.data.data.map { it.toDomain() }
                Result.Success(informes)
            } else {
                Result.Error(response.message ?: "Error al obtener informes")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener lista de informes públicos
     */
    suspend fun getPublicInformes(
        search: String? = null,
        tipo: String? = null,
        magisterId: Int? = null,
        userId: Int? = null,
        perPage: Int? = null
    ): Result<List<Informe>> {
        return try {
            val response = publicApiService.getPublicInformes(search, tipo, magisterId, userId, perPage)
            if (response.status == "success") {
                val informes = response.data.data.map { it.toDomain() }
                Result.Success(informes)
            } else {
                Result.Error(response.message)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener un informe específico (Admin)
     */
    suspend fun getInforme(id: Int): Result<Informe> {
        return try {
            val response = authApiService.getInforme(id)
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Informe no encontrado")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Obtener un informe público específico
     */
    suspend fun getPublicInforme(id: Int): Result<Informe> {
        return try {
            val response = publicApiService.getPublicInforme(id)
            if (response.status == "success") {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Crear nuevo informe con archivo
     */
    suspend fun createInforme(
        nombre: String,
        tipo: String,
        magisterId: Int?,
        archivo: File
    ): Result<Informe> {
        return try {
            // Preparar los RequestBody para texto
            val nombreBody = nombre.toRequestBody("text/plain".toMediaTypeOrNull())
            val tipoBody = tipo.toRequestBody("text/plain".toMediaTypeOrNull())
            val magisterIdBody = magisterId?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            // Preparar el archivo
            val requestFile = archivo.asRequestBody("multipart/form-data".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("archivo", archivo.name, requestFile)
            
            val response = authApiService.createInforme(nombreBody, tipoBody, magisterIdBody, filePart)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear informe")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Actualizar informe (con archivo opcional)
     */
    suspend fun updateInforme(
        id: Int,
        nombre: String,
        tipo: String,
        magisterId: Int?,
        archivo: File?
    ): Result<Informe> {
        return try {
            // Preparar los RequestBody para texto
            val nombreBody = nombre.toRequestBody("text/plain".toMediaTypeOrNull())
            val tipoBody = tipo.toRequestBody("text/plain".toMediaTypeOrNull())
            val magisterIdBody = magisterId?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            // Preparar el archivo si existe
            val filePart = archivo?.let {
                val requestFile = it.asRequestBody("multipart/form-data".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("archivo", it.name, requestFile)
            }
            
            val response = authApiService.updateInforme(id, nombreBody, tipoBody, magisterIdBody, filePart)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar informe")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Eliminar informe
     */
    suspend fun deleteInforme(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteInforme(id)
            if (response.success == true) {
                Result.Success(response.message ?: "Informe eliminado exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar informe")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
    
    /**
     * Descargar informe (Admin)
     */
    suspend fun downloadInforme(id: Int): Result<ByteArray> {
        return try {
            val response = authApiService.downloadInforme(id)
            Result.Success(response.bytes())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al descargar archivo", e)
        }
    }
    
    /**
     * Descargar informe público
     */
    suspend fun downloadPublicInforme(id: Int): Result<ByteArray> {
        return try {
            val response = publicApiService.downloadPublicInforme(id)
            Result.Success(response.bytes())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al descargar archivo", e)
        }
    }
    
    /**
     * Obtener recursos para formularios (magisters, tipos, etc.)
     */
    suspend fun getInformeResources(): Result<com.example.postgradofen.data.remote.dto.InformeResourcesDto> {
        return try {
            val response = authApiService.getInformeResources()
            // El endpoint ahora devuelve directamente los recursos sin wrapper
            Result.Success(response)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
}

