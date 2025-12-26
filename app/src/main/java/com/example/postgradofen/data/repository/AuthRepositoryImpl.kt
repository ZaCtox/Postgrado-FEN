package com.example.postgradofen.data.repository

import com.example.postgradofen.data.local.TokenManager
import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.*
import com.example.postgradofen.domain.model.*
import com.example.postgradofen.domain.repository.AuthRepository
import com.example.postgradofen.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val tokenManager: TokenManager
) : AuthRepository {
    
    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = authApiService.login(LoginRequest(email, password))
            val user = response.user.toDomain()
            
            // Save token and user info
            tokenManager.saveToken(response.token)
            tokenManager.saveUserInfo(user.id, user.name, user.email, user.rol)
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al iniciar sesión", e)
        }
    }
    
    override suspend fun logout(): Result<Unit> {
        return try {
            authApiService.logout()
            tokenManager.clearToken()
            Result.Success(Unit)
        } catch (e: Exception) {
            // Even if the API call fails, clear local token
            tokenManager.clearToken()
            Result.Error(e.message ?: "Error al cerrar sesión", e)
        }
    }
    
    override suspend fun getUser(): Result<User> {
        return try {
            val response = authApiService.getUser()
            // Check both "success" and "status" fields
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al obtener usuario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener usuario", e)
        }
    }
    
    override fun getToken(): Flow<String?> {
        return tokenManager.getToken()
    }
    
    override fun isLoggedIn(): Flow<Boolean> {
        return tokenManager.getToken().map { it != null }
    }
    
    override suspend fun saveToken(token: String) {
        tokenManager.saveToken(token)
    }
    
    override suspend fun saveUserInfo(user: User) {
        tokenManager.saveUserInfo(user.id, user.name, user.email, user.rol)
    }
    
    override suspend fun clearSession() {
        tokenManager.clearToken()
    }
    
    override suspend fun getDashboardStats(): Result<com.example.postgradofen.domain.model.DashboardStats> {
        return try {
            val response = authApiService.getAdminDashboard()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al obtener estadísticas del dashboard")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener estadísticas del dashboard", e)
        }
    }
    
    // ==================== ANALYTICS ====================
    // Deprecated: Analytics now called directly from ViewModel using AuthApiService
    // These methods are kept for backwards compatibility but not used
    override suspend fun getAnalytics(): Result<com.example.postgradofen.domain.model.Analytics> {
        return Result.Error("Analytics deprecated. Use AnalyticsViewModel instead.")
    }
    
    override suspend fun getPeriodStats(anioIngreso: Int, anio: Int, trimestre: Int): Result<com.example.postgradofen.domain.model.PeriodStats> {
        return Result.Error("PeriodStats deprecated. Use AnalyticsViewModel instead.")
    }
    
    // ==================== MAGÍSTERES ====================
    override suspend fun getMagisters(anioIngreso: Int?): Result<List<Magister>> {
        return try {
            val response = authApiService.getMagisters(anioIngreso)
            // La respuesta es directamente PaginatedResponse, extraer los datos
            Result.Success(response.data.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener magísteres", e)
        }
    }
    
    override suspend fun getAvailableYears(): Result<List<Int>> {
        return try {
            val response = authApiService.getAvailableYears()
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
    
    override suspend fun getMagister(id: Int, anioIngreso: Int?): Result<Magister> {
        return try {
            // La API devuelve directamente el MagisterDto, sin wrapper
            // El backend ya filtra los cursos por anio_ingreso si se proporciona
            val magisterDto = authApiService.getMagister(id, anioIngreso)
            val magister = magisterDto.toDomain()
            
            Result.Success(magister)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepoImpl", "getMagister exception", e)
            Result.Error(e.message ?: "Error al obtener magíster", e)
        }
    }
    
    override suspend fun createMagister(
        nombre: String,
        color: String,
        encargado: String?,
        asistente: String?,
        telefono: String?,
        anexo: String?,
        correo: String?
    ): Result<Magister> {
        return try {
            val request = MagisterCreateRequest(
                nombre = nombre,
                color = color,
                encargado = encargado,
                asistente = asistente,
                telefono = telefono,
                anexo = anexo,
                correo = correo
            )
            val response = authApiService.createMagister(request)
            // La respuesta tiene estructura {message, magister}
            Result.Success(response.magister.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al crear magíster", e)
        }
    }
    
    override suspend fun updateMagister(
        id: Int,
        nombre: String?,
        color: String?,
        encargado: String?,
        asistente: String?,
        telefono: String?,
        anexo: String?,
        correo: String?
    ): Result<Magister> {
        return try {
            val request = MagisterUpdateRequest(
                nombre = nombre,
                color = color,
                encargado = encargado,
                asistente = asistente,
                telefono = telefono,
                anexo = anexo,
                correo = correo
            )
            val response = authApiService.updateMagister(id, request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar magíster")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al actualizar magíster", e)
        }
    }
    
    override suspend fun deleteMagister(id: Int): Result<Unit> {
        return try {
            val response = authApiService.deleteMagister(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess) {
                Result.Success(Unit)
            } else {
                Result.Error(response.message ?: "Error al eliminar magíster")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al eliminar magíster", e)
        }
    }
    
    // ==================== CURSOS ====================
    override suspend fun getCourses(): Result<List<Course>> {
        return try {
            val response = authApiService.getCourses()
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
    
    override suspend fun getCourse(id: Int): Result<Course> {
        return try {
            val response = authApiService.getCourse(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al obtener curso")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener curso", e)
        }
    }
    
    override suspend fun createCourse(
        nombre: String,
        magisterId: Int,
        periodId: Int?,
        sct: Int?,
        credits: Int?,
        requisitos: String?,
        duration: String?
    ): Result<Course> {
        return try {
            val request = CourseCreateRequest(
                nombre = nombre,
                magisterId = magisterId,
                periodId = periodId,
                sct = sct,
                credits = credits,
                requisitos = requisitos,
                duration = duration
            )
            val response = authApiService.createCourse(request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear curso")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al crear curso", e)
        }
    }
    
    override suspend fun updateCourse(
        id: Int,
        nombre: String?,
        magisterId: Int?,
        periodId: Int?,
        sct: Int?,
        credits: Int?,
        requisitos: String?,
        duration: String?
    ): Result<Course> {
        return try {
            val request = CourseUpdateRequest(
                nombre = nombre,
                magisterId = magisterId,
                periodId = periodId,
                sct = sct,
                credits = credits,
                requisitos = requisitos,
                duration = duration
            )
            val response = authApiService.updateCourse(id, request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar curso")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al actualizar curso", e)
        }
    }
    
    override suspend fun deleteCourse(id: Int): Result<Unit> {
        return try {
            val response = authApiService.deleteCourse(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess) {
                Result.Success(Unit)
            } else {
                Result.Error(response.message ?: "Error al eliminar curso")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al eliminar curso", e)
        }
    }
    
    // ==================== SALAS ====================
    override suspend fun getRooms(): Result<List<Room>> {
        return try {
            val response = authApiService.getRooms()
            val rooms = response.data.map { it.toDomain() }
            Result.Success(rooms)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener salas", e)
        }
    }
    
    override suspend fun getRoom(id: Int): Result<Room> {
        return try {
            val roomDto = authApiService.getRoom(id)
            Result.Success(roomDto.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener sala", e)
        }
    }
    
    override suspend fun createRoom(name: String, capacity: Int?, features: String?, location: String?): Result<Room> {
        return try {
            val request = RoomCreateRequest(
                name = name,
                location = location ?: "",
                capacity = capacity ?: 0,
                description = features
            )
            val response = authApiService.createRoom(request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear sala")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al crear sala", e)
        }
    }
    
    override suspend fun updateRoom(id: Int, name: String?, capacity: Int?, features: String?, location: String?): Result<Room> {
        return try {
            val request = RoomUpdateRequest(
                name = name ?: "",
                location = location ?: "",
                capacity = capacity ?: 0,
                description = features
            )
            val response = authApiService.updateRoom(id, request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar sala")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al actualizar sala", e)
        }
    }
    
    override suspend fun deleteRoom(id: Int): Result<Unit> {
        return try {
            val response = authApiService.deleteRoom(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess) {
                Result.Success(Unit)
            } else {
                Result.Error(response.message ?: "Error al eliminar sala")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al eliminar sala", e)
        }
    }
    
    // ==================== PERSONAL ====================
    override suspend fun getStaff(): Result<List<Staff>> {
        return try {
            val response = authApiService.getStaff()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener personal", e)
        }
    }
    
    override suspend fun getStaffMember(id: Int): Result<Staff> {
        return try {
            val response = authApiService.getStaffMember(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al obtener miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener miembro del personal", e)
        }
    }
    
    override suspend fun createStaffMember(name: String, position: String, email: String?, phone: String?, office: String?, bio: String?, photoUrl: String?): Result<Staff> {
        return try {
            // DEPRECATED: Use StaffRepository for file uploads
            // This uses multipart but without file support (only for backwards compatibility)
            val nombrePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
            val cargoPart = position.toRequestBody("text/plain".toMediaTypeOrNull())
            val emailPart = email?.toRequestBody("text/plain".toMediaTypeOrNull())
            val phonePart = phone?.toRequestBody("text/plain".toMediaTypeOrNull())
            val officePart = office?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            val response = authApiService.createStaffMember(
                nombrePart,
                cargoPart,
                phonePart,
                officePart,
                emailPart,
                null, // avatar_color
                null  // foto
            )
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al crear miembro del personal", e)
        }
    }
    
    override suspend fun updateStaffMember(id: Int, name: String?, position: String?, email: String?, phone: String?, office: String?, bio: String?, photoUrl: String?): Result<Staff> {
        return try {
            // DEPRECATED: Use StaffRepository for file uploads
            // This uses multipart but without file support (only for backwards compatibility)
            val nombrePart = (name ?: "").toRequestBody("text/plain".toMediaTypeOrNull())
            val cargoPart = (position ?: "").toRequestBody("text/plain".toMediaTypeOrNull())
            val emailPart = email?.toRequestBody("text/plain".toMediaTypeOrNull())
            val phonePart = phone?.toRequestBody("text/plain".toMediaTypeOrNull())
            val officePart = office?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            val response = authApiService.updateStaffMember(
                id,
                nombrePart,
                cargoPart,
                phonePart,
                officePart,
                emailPart,
                null, // avatar_color
                null  // foto
            )
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al actualizar miembro del personal", e)
        }
    }
    
    override suspend fun deleteStaffMember(id: Int): Result<Unit> {
        return try {
            val response = authApiService.deleteStaffMember(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess) {
                Result.Success(Unit)
            } else {
                Result.Error(response.message ?: "Error al eliminar miembro del personal")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al eliminar miembro del personal", e)
        }
    }
    
    // ==================== NOVEDADES ====================
    override suspend fun getNovedadesCrud(): Result<List<Novedad>> {
        return try {
            val response = authApiService.getNovedades()
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener novedades")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener novedades", e)
        }
    }
    
    override suspend fun getNovedadCrud(id: Int): Result<Novedad> {
        return try {
            val response = authApiService.getNovedad(id)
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
    
    override suspend fun createNovedad(titulo: String, contenido: String, tipo: String?, color: String, icono: String, esUrgente: Boolean, magisterId: Int?, fechaExpiracion: String?, acciones: String?): Result<Novedad> {
        return try {
            val request = NovedadCreateRequest(
                titulo = titulo,
                contenido = contenido,
                tipo = tipo ?: "Información General",
                color = color,
                icono = icono,
                esUrgente = esUrgente,
                magisterId = magisterId,
                fechaExpiracion = fechaExpiracion,
                acciones = acciones
            )
            val response = authApiService.createNovedad(request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al crear novedad", e)
        }
    }
    
    override suspend fun updateNovedad(id: Int, titulo: String?, contenido: String?, tipo: String?, color: String?, icono: String?, esUrgente: Boolean?, magisterId: Int?, fechaExpiracion: String?, acciones: String?): Result<Novedad> {
        return try {
            val request = NovedadUpdateRequest(
                titulo = titulo ?: "",
                contenido = contenido ?: "",
                tipo = tipo ?: "Información General",
                color = color ?: "blue",
                icono = icono ?: "info",
                esUrgente = esUrgente ?: false,
                magisterId = magisterId,
                fechaExpiracion = fechaExpiracion,
                acciones = acciones
            )
            val response = authApiService.updateNovedad(id, request)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al actualizar novedad", e)
        }
    }
    
    override suspend fun deleteNovedadCrud(id: Int): Result<Unit> {
        return try {
            val response = authApiService.deleteNovedad(id)
            val isSuccess = response.success == true || response.status == "success"
            if (isSuccess) {
                Result.Success(Unit)
            } else {
                Result.Error(response.message ?: "Error al eliminar novedad")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al eliminar novedad", e)
        }
    }
    
    // ==================== PERIODS ====================
    override suspend fun findOrCreatePeriod(anio: Int, numero: Int, anioIngreso: Int): Result<Int> {
        return try {
            // Primero buscar si existe
            val searchResponse = authApiService.getPeriods(anio = anio, numero = numero, anioIngreso = anioIngreso)
            val isSuccess = searchResponse.success == true || searchResponse.status == "success"
            
            if (isSuccess && searchResponse.data != null) {
                val existingPeriods = searchResponse.data.data
                if (existingPeriods.isNotEmpty()) {
                    // Ya existe, devolver el ID del primero
                    return Result.Success(existingPeriods.first().id)
                }
            }
            
            // No existe, crear uno nuevo
            // Calcular fechas aproximadas (esto es temporal, podrías mejorarlo)
            val year = anioIngreso + (anio - 1)
            val trimesterStartMonth = when (numero) {
                1 -> "03" // Marzo
                2 -> "06" // Junio
                3 -> "09" // Septiembre
                4 -> "12" // Diciembre
                else -> "01"
            }
            val trimesterEndMonth = when (numero) {
                1 -> "05"
                2 -> "08"
                3 -> "11"
                4 -> "02"
                else -> "03"
            }
            val endYear = if (numero == 4) year + 1 else year
            
            val createRequest = PeriodCreateRequest(
                anio = anio,
                numero = numero,
                fechaInicio = "$year-$trimesterStartMonth-01",
                fechaFin = "$endYear-$trimesterEndMonth-28",
                anioIngreso = anioIngreso
            )
            
            val createResponse = authApiService.createPeriod(createRequest)
            val createSuccess = createResponse.success == true || createResponse.status == "success"
            
            if (createSuccess && createResponse.data != null) {
                Result.Success(createResponse.data.id)
            } else {
                Result.Error(createResponse.message ?: "Error al crear período")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al buscar o crear período", e)
        }
    }
    
    // ==================== PERÍODOS CRUD ====================
    override suspend fun getPeriods(): Result<List<Period>> {
        return try {
            val response = authApiService.getPeriods()
            val isSuccess = response.success == true || response.status == "success"
            
            if (isSuccess && response.data != null) {
                Result.Success(response.data.data.map { it.toDomain() })
            } else {
                Result.Error(response.message ?: "Error al obtener períodos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener períodos", e)
        }
    }
    
    override suspend fun getPeriod(id: Int): Result<Period> {
        return try {
            val response = authApiService.getPeriod(id)
            val isSuccess = response.success == true || response.status == "success"
            
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al obtener período")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al obtener período", e)
        }
    }
    
    override suspend fun createPeriod(
        anio: Int,
        numero: Int,
        fechaInicio: String,
        fechaFin: String,
        anioIngreso: Int?,
        magisterId: Int?
    ): Result<Period> {
        return try {
            val request = PeriodCreateRequest(
                anio = anio,
                numero = numero,
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                anioIngreso = anioIngreso,
                magisterId = magisterId
            )
            
            val response = authApiService.createPeriod(request)
            val isSuccess = response.success == true || response.status == "success"
            
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear período")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al crear período", e)
        }
    }
    
    override suspend fun updatePeriod(
        id: Int,
        anio: Int,
        numero: Int,
        fechaInicio: String,
        fechaFin: String,
        anioIngreso: Int?,
        magisterId: Int?
    ): Result<Period> {
        return try {
            val request = PeriodUpdateRequest(
                anio = anio,
                numero = numero,
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                anioIngreso = anioIngreso,
                magisterId = magisterId
            )
            
            val response = authApiService.updatePeriod(id, request)
            val isSuccess = response.success == true || response.status == "success"
            
            if (isSuccess && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar período")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al actualizar período", e)
        }
    }
    
    override suspend fun deletePeriod(id: Int): Result<Unit> {
        return try {
            val response = authApiService.deletePeriod(id)
            val isSuccess = response.success == true || response.status == "success"
            
            if (isSuccess) {
                Result.Success(Unit)
            } else {
                Result.Error(response.message ?: "Error al eliminar período")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al eliminar período", e)
        }
    }
}



