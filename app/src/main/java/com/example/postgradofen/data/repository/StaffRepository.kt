package com.example.postgradofen.data.repository

import android.net.Uri
import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.toDomain
import com.example.postgradofen.domain.model.Staff
import com.example.postgradofen.domain.util.Result
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class StaffRepository @Inject constructor(
    private val authApiService: AuthApiService
) {

    /**
     * Obtener lista de staff (Admin)
     */
    suspend fun getStaff(
        search: String? = null,
        cargo: String? = null,
        perPage: Int? = null
    ): Result<List<Staff>> {
        return try {
            val response = authApiService.getStaff()
            if (response.success == true && response.data != null) {
                val staff = response.data.data.map { it.toDomain() }
                Result.Success(staff)
            } else {
                Result.Error(response.message ?: "Error al obtener personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Obtener un miembro del staff específico
     */
    suspend fun getStaffMember(id: Int): Result<Staff> {
        return try {
            val response = authApiService.getStaffMember(id)
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Miembro no encontrado")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Crear nuevo miembro del staff con soporte para foto
     */
    suspend fun createStaffMember(
        nombre: String,
        cargo: String,
        telefono: String?,
        anexo: String?,
        email: String?,
        fotoFile: File?,
        avatarColor: String?
    ): Result<Staff> {
        return try {
            // Preparar partes del formulario
            val nombrePart = nombre.toRequestBody("text/plain".toMediaTypeOrNull())
            val cargoPart = cargo.toRequestBody("text/plain".toMediaTypeOrNull())
            val telefonoPart = telefono?.toRequestBody("text/plain".toMediaTypeOrNull())
            val anexoPart = anexo?.toRequestBody("text/plain".toMediaTypeOrNull())
            val emailPart = email?.toRequestBody("text/plain".toMediaTypeOrNull())
            val avatarColorPart = avatarColor?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            // Preparar archivo de foto si existe
            val fotoPart = fotoFile?.let { file ->
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("foto", file.name, requestFile)
            }
            
            val response = authApiService.createStaffMember(
                nombrePart,
                cargoPart,
                telefonoPart,
                anexoPart,
                emailPart,
                avatarColorPart,
                fotoPart
            )
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Actualizar miembro del staff con soporte para foto
     */
    suspend fun updateStaffMember(
        id: Int,
        nombre: String,
        cargo: String,
        telefono: String?,
        anexo: String?,
        email: String?,
        fotoFile: File?,
        avatarColor: String?
    ): Result<Staff> {
        return try {
            // Preparar partes del formulario
            val nombrePart = nombre.toRequestBody("text/plain".toMediaTypeOrNull())
            val cargoPart = cargo.toRequestBody("text/plain".toMediaTypeOrNull())
            val telefonoPart = telefono?.toRequestBody("text/plain".toMediaTypeOrNull())
            val anexoPart = anexo?.toRequestBody("text/plain".toMediaTypeOrNull())
            val emailPart = email?.toRequestBody("text/plain".toMediaTypeOrNull())
            val avatarColorPart = avatarColor?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            // Preparar archivo de foto si existe
            val fotoPart = fotoFile?.let { file ->
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("foto", file.name, requestFile)
            }
            
            val response = authApiService.updateStaffMember(
                id,
                nombrePart,
                cargoPart,
                telefonoPart,
                anexoPart,
                emailPart,
                avatarColorPart,
                fotoPart
            )
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    /**
     * Eliminar miembro del staff
     */
    suspend fun deleteStaffMember(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteStaffMember(id)
            
            if (response.success == true) {
                Result.Success(response.message ?: "Miembro del personal eliminado exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }
}
