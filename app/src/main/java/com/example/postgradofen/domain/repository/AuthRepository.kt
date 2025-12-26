package com.example.postgradofen.domain.repository

import com.example.postgradofen.domain.model.*
import com.example.postgradofen.domain.util.Result
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun getUser(): Result<User>
    fun getToken(): Flow<String?>
    fun isLoggedIn(): Flow<Boolean>
    suspend fun saveToken(token: String)
    suspend fun saveUserInfo(user: User)
    suspend fun clearSession()
    suspend fun getDashboardStats(): Result<DashboardStats>
    
    // ==================== ANALYTICS ====================
    suspend fun getAnalytics(): Result<Analytics>
    suspend fun getPeriodStats(anioIngreso: Int, anio: Int, trimestre: Int): Result<PeriodStats>
    
    // ==================== MAGÍSTERES ====================
    suspend fun getMagisters(anioIngreso: Int?): Result<List<Magister>>
    suspend fun getAvailableYears(): Result<List<Int>>
    
    // ==================== PERÍODOS ====================
    suspend fun getPeriods(): Result<List<Period>>
    suspend fun getPeriod(id: Int): Result<Period>
    suspend fun createPeriod(
        anio: Int,
        numero: Int,
        fechaInicio: String,
        fechaFin: String,
        anioIngreso: Int? = null,
        magisterId: Int? = null
    ): Result<Period>
    suspend fun updatePeriod(
        id: Int,
        anio: Int,
        numero: Int,
        fechaInicio: String,
        fechaFin: String,
        anioIngreso: Int? = null,
        magisterId: Int? = null
    ): Result<Period>
    suspend fun deletePeriod(id: Int): Result<Unit>
    
    // Periods (para cursos)
    suspend fun findOrCreatePeriod(anio: Int, numero: Int, anioIngreso: Int): Result<Int>
    
    suspend fun getMagister(id: Int, anioIngreso: Int? = null): Result<Magister>
    suspend fun createMagister(
        nombre: String,
        color: String,
        encargado: String? = null,
        asistente: String? = null,
        telefono: String? = null,
        anexo: String? = null,
        correo: String? = null
    ): Result<Magister>
    suspend fun updateMagister(
        id: Int,
        nombre: String? = null,
        color: String? = null,
        encargado: String? = null,
        asistente: String? = null,
        telefono: String? = null,
        anexo: String? = null,
        correo: String? = null
    ): Result<Magister>
    suspend fun deleteMagister(id: Int): Result<Unit>
    
    // ==================== CURSOS ====================
    suspend fun getCourses(): Result<List<Course>>
    suspend fun getCourse(id: Int): Result<Course>
    suspend fun createCourse(
        nombre: String,
        magisterId: Int,
        periodId: Int? = null,
        sct: Int? = null,
        credits: Int? = null,
        requisitos: String? = null,
        duration: String? = null
    ): Result<Course>
    suspend fun updateCourse(
        id: Int,
        nombre: String? = null,
        magisterId: Int? = null,
        periodId: Int? = null,
        sct: Int? = null,
        credits: Int? = null,
        requisitos: String? = null,
        duration: String? = null
    ): Result<Course>
    suspend fun deleteCourse(id: Int): Result<Unit>
    
    // ==================== SALAS ====================
    suspend fun getRooms(): Result<List<Room>>
    suspend fun getRoom(id: Int): Result<Room>
    suspend fun createRoom(
        name: String,
        capacity: Int? = null,
        features: String? = null,
        location: String? = null
    ): Result<Room>
    suspend fun updateRoom(
        id: Int,
        name: String? = null,
        capacity: Int? = null,
        features: String? = null,
        location: String? = null
    ): Result<Room>
    suspend fun deleteRoom(id: Int): Result<Unit>
    
    // ==================== PERSONAL ====================
    suspend fun getStaff(): Result<List<Staff>>
    suspend fun getStaffMember(id: Int): Result<Staff>
    suspend fun createStaffMember(
        name: String,
        position: String,
        email: String? = null,
        phone: String? = null,
        office: String? = null,
        bio: String? = null,
        photoUrl: String? = null
    ): Result<Staff>
    suspend fun updateStaffMember(
        id: Int,
        name: String? = null,
        position: String? = null,
        email: String? = null,
        phone: String? = null,
        office: String? = null,
        bio: String? = null,
        photoUrl: String? = null
    ): Result<Staff>
    suspend fun deleteStaffMember(id: Int): Result<Unit>
    
    // ==================== NOVEDADES ====================
    suspend fun getNovedadesCrud(): Result<List<Novedad>>
    suspend fun getNovedadCrud(id: Int): Result<Novedad>
    suspend fun createNovedad(
        titulo: String,
        contenido: String,
        tipo: String? = null,
        color: String,
        icono: String,
        esUrgente: Boolean = false,
        magisterId: Int? = null,
        fechaExpiracion: String? = null,
        acciones: String? = null
    ): Result<Novedad>
    suspend fun updateNovedad(
        id: Int,
        titulo: String? = null,
        contenido: String? = null,
        tipo: String? = null,
        color: String? = null,
        icono: String? = null,
        esUrgente: Boolean? = null,
        magisterId: Int? = null,
        fechaExpiracion: String? = null,
        acciones: String? = null
    ): Result<Novedad>
    suspend fun deleteNovedadCrud(id: Int): Result<Unit>
}


