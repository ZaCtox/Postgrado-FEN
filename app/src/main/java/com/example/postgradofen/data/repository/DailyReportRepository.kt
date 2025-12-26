package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.DailyReportCreateRequest
import com.example.postgradofen.data.remote.dto.DailyReportResourcesDto
import com.example.postgradofen.data.remote.dto.DailyReportUpdateRequest
import com.example.postgradofen.domain.model.DailyReport
import com.example.postgradofen.domain.util.Result
import javax.inject.Inject

class DailyReportRepository @Inject constructor(
    private val authApiService: AuthApiService
) {

    suspend fun getDailyReports(
        fechaDesde: String? = null,
        fechaHasta: String? = null,
        usuario: Int? = null,
        escalaMin: Int? = null,
        escalaMax: Int? = null,
        programa: String? = null,
        area: String? = null,
        perPage: Int? = null
    ): Result<List<DailyReport>> {
        return try {
            val response = authApiService.getDailyReports(
                fechaDesde, fechaHasta, usuario, escalaMin, escalaMax, programa, area, perPage
            )
            
            if (response.success == true && response.data != null) {
                val reports = response.data.data.map { it.toDomain() }
                Result.Success(reports)
            } else {
                Result.Error(response.message ?: "Error al obtener reportes diarios")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun getDailyReport(id: Int): Result<DailyReport> {
        return try {
            val response = authApiService.getDailyReport(id)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Reporte diario no encontrado")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun createDailyReport(request: DailyReportCreateRequest): Result<DailyReport> {
        return try {
            val response = authApiService.createDailyReport(request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al crear reporte diario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun updateDailyReport(id: Int, request: DailyReportUpdateRequest): Result<DailyReport> {
        return try {
            val response = authApiService.updateDailyReport(id, request)
            
            if (response.success == true && response.data != null) {
                Result.Success(response.data.toDomain())
            } else {
                Result.Error(response.message ?: "Error al actualizar reporte diario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun deleteDailyReport(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteDailyReport(id)
            
            if (response.success == true) {
                Result.Success(response.message ?: "Reporte diario eliminado exitosamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar reporte diario")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido", e)
        }
    }

    suspend fun getResources(): Result<DailyReportResourcesDto> {
        return try {
            val response = authApiService.getDailyReportResources()
            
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
