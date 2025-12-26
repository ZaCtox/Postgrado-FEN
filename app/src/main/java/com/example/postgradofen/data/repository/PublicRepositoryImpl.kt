package com.example.postgradofen.data.repository

import android.util.Log
import com.example.postgradofen.data.remote.api.PublicApiService
import com.example.postgradofen.data.remote.dto.*
import com.example.postgradofen.domain.model.*
import com.example.postgradofen.domain.repository.PublicRepository
import com.example.postgradofen.domain.util.Result
import retrofit2.Response
import okhttp3.ResponseBody
import javax.inject.Inject

class PublicRepositoryImpl @Inject constructor(
    private val publicApiService: PublicApiService
) : PublicRepository {
    
    override suspend fun getPublicEvents(start: String?, end: String?): Result<List<Event>> {
        return try {
            Log.d("PublicRepository", "🌐 ===== LLAMANDO API /public/events =====")
            Log.d("PublicRepository", "🌐 Params - start: $start, end: $end")
            
            val response = publicApiService.getPublicEvents(start, end)
            
            Log.d("PublicRepository", "📦 Respuesta recibida:")
            Log.d("PublicRepository", "  - success: ${response.success}")
            Log.d("PublicRepository", "  - status: ${response.status}")
            Log.d("PublicRepository", "  - data: ${if (response.data != null) "${response.data.size} eventos" else "null"}")
            Log.d("PublicRepository", "  - message: ${response.message}")
            
            // Check both "success" and "status" fields
            val isSuccess = response.success == true || response.status == "success"
            Log.d("PublicRepository", "✅ isSuccess: $isSuccess")
            
            if (isSuccess && response.data != null) {
                val events = response.data.map { it.toDomain() }
                Log.d("PublicRepository", "✅ ${events.size} eventos mapeados correctamente")
                if (events.isNotEmpty()) {
                    Log.d("PublicRepository", "📋 Primeros 3 eventos:")
                    events.take(3).forEachIndexed { index, event ->
                        Log.d("PublicRepository", "  [$index] ${event.title} - ${event.start}")
                    }
                }
                Result.Success(events)
            } else {
                val errorMsg = response.message ?: "Error al obtener eventos"
                Log.e("PublicRepository", "❌ Error: $errorMsg")
                Result.Error(errorMsg)
            }
        } catch (e: Exception) {
            Log.e("PublicRepository", "💥 Excepción al obtener eventos: ${e.message}", e)
            Result.Error(e.message ?: "Error al obtener eventos", e)
        }
    }
    
    override suspend fun getPublicRooms(): Result<List<Room>> {
        return try {
            val response = publicApiService.getPublicRooms()
            // Check both "success" and "status" fields
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener salas")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener salas", e)
        }
    }
    
    override suspend fun getPublicStaff(): Result<List<Staff>> {
        return try {
            val response = publicApiService.getPublicStaff()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener personal", e)
        }
    }
    
    override suspend fun getPublicMagisters(): Result<List<Magister>> {
        return try {
            val response = publicApiService.getPublicMagisters()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener magisters")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener magisters", e)
        }
    }
    
    override suspend fun getMagistersWithCourseCount(anioIngreso: Int?): Result<List<Magister>> {
        return try {
            val response = publicApiService.getMagistersWithCourseCount(anioIngreso)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener magisters")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener magisters", e)
        }
    }
    
    override suspend fun getMagistersWithCourses(anioIngreso: Int?): Result<List<Magister>> {
        return try {
            val response = publicApiService.getMagistersWithCourses(anioIngreso)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener magisters con cursos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener magisters con cursos", e)
        }
    }

    override suspend fun getAvailableYears(): Result<List<Int>> {
        return try {
            val response = publicApiService.getAvailableYears()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data)
            } else {
                Result.Error(response.message ?: "Error al obtener años disponibles")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener años disponibles", e)
        }
    }
    
    override suspend fun getMagisterAvailableYears(): Result<List<Int>> {
        return try {
            val response = publicApiService.getMagisterAvailableYears()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data)
            } else {
                Result.Error(response.message ?: "Error al obtener años de ingreso")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener años de ingreso", e)
        }
    }
    
    override suspend fun getPublicCourses(anioIngreso: Int?): Result<List<Course>> {
        return try {
            val response = publicApiService.getPublicCourses(anioIngreso)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener cursos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener cursos", e)
        }
    }
    
    override suspend fun getCoursesByMagister(magisterId: Int, anioIngreso: Int?): Result<List<Course>> {
        return try {
            val response = publicApiService.getCoursesByMagister(magisterId, anioIngreso)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener cursos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener cursos", e)
        }
    }
    
    override suspend fun getCoursesByMagisterPaginated(magisterId: Int, anioIngreso: Int?, perPage: Int, page: Int): Result<List<Course>> {
        return try {
            val response = publicApiService.getCoursesByMagisterPaginated(magisterId, anioIngreso, perPage, page)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener cursos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener cursos", e)
        }
    }
    
    override suspend fun getActiveEmergency(): Result<Emergency?> {
        return try {
            val response = publicApiService.getActiveEmergency()
            if (response.status == "success" && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                // No active emergency is not an error
                Result.Success(null)
            }
        } catch (e: retrofit2.HttpException) {
            // 401 or 404 means no emergency or not authenticated - treat as no emergency
            if (e.code() == 401 || e.code() == 404) {
                Result.Success(null)
            } else {
                Result.Success(null)
            }
        } catch (e: Exception) {
            // Any error with emergencies should return success with null
            Result.Success(null)
        }
    }
    
            override suspend fun getPublicInformes(tipo: String?): Result<List<Informe>> {
                return try {
                    val response = publicApiService.getPublicInformes(tipo = tipo)
                    if (response.status == "success") {
                        Result.Success(response.data.data.map { it.toDomain() })
                    } else {
                        Result.Error(response.message)
                    }
                } catch (e: Exception) {
                    Result.Error(e.message ?: "Error al obtener informes", e)
                }
            }
    
    override suspend fun getPublicInforme(id: Int): Result<Informe> {
        return try {
            val response = publicApiService.getPublicInforme(id)
            if (response.status == "success") {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener informe", e)
        }
    }
    
    override suspend fun downloadInforme(id: Int): Result<ByteArray> {
        return try {
            val response = publicApiService.downloadPublicInforme(id)
            Result.Success(response.bytes())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al descargar el archivo", e)
        }
    }
    
    override suspend fun getPublicNovedades(search: String?, tipo: String?, magisterId: Int?): Result<List<Novedad>> {
        return try {
            val response = publicApiService.getPublicNovedades(search, tipo, magisterId)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener novedades")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener novedades", e)
        }
    }
    
    override suspend fun getPublicNovedad(id: Int): Result<Novedad> {
        return try {
            val response = publicApiService.getPublicNovedad(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al obtener novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener novedad", e)
        }
    }
}

