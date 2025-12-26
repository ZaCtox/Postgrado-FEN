package com.example.postgradofen.domain.repository

import com.example.postgradofen.domain.model.*
import com.example.postgradofen.domain.util.Result

interface PublicRepository {
    suspend fun getPublicEvents(start: String? = null, end: String? = null): Result<List<Event>>
    suspend fun getPublicRooms(): Result<List<Room>>
    suspend fun getPublicStaff(): Result<List<Staff>>
    suspend fun getPublicMagisters(): Result<List<Magister>>
    suspend fun getMagistersWithCourseCount(anioIngreso: Int? = null): Result<List<Magister>>
    suspend fun getMagistersWithCourses(anioIngreso: Int? = null): Result<List<Magister>>
    suspend fun getAvailableYears(): Result<List<Int>>
    suspend fun getMagisterAvailableYears(): Result<List<Int>>
    suspend fun getPublicCourses(anioIngreso: Int? = null): Result<List<Course>>
    suspend fun getCoursesByMagister(magisterId: Int, anioIngreso: Int? = null): Result<List<Course>>
    suspend fun getCoursesByMagisterPaginated(magisterId: Int, anioIngreso: Int? = null, perPage: Int = 10, page: Int = 1): Result<List<Course>>
    suspend fun getActiveEmergency(): Result<Emergency?>
    suspend fun getPublicInformes(tipo: String? = null): Result<List<Informe>>
    suspend fun getPublicInforme(id: Int): Result<Informe>
    suspend fun downloadInforme(id: Int): Result<ByteArray>
    suspend fun getPublicNovedades(search: String? = null, tipo: String? = null, magisterId: Int? = null): Result<List<Novedad>>
    suspend fun getPublicNovedad(id: Int): Result<Novedad>
}

