package com.example.postgradofen.data.repository

import com.example.postgradofen.data.remote.api.AuthApiService
import com.example.postgradofen.data.remote.dto.RoomCreateRequest
import com.example.postgradofen.data.remote.dto.RoomDto
import com.example.postgradofen.data.remote.dto.RoomUpdateRequest
import com.example.postgradofen.domain.model.Room
import com.example.postgradofen.domain.util.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRepository @Inject constructor(
    private val authApiService: AuthApiService
) {
    
    suspend fun getRooms(search: String? = null, location: String? = null): Result<List<Room>> {
        return try {
            val response = authApiService.getRooms(search, location)
            val rooms = response.data.map { it.toDomain() }
            Result.Success(rooms)
        } catch (e: Exception) {
            Result.Error("Error al obtener salas: ${e.message}")
        }
    }
    
    suspend fun getRoom(id: Int): Result<Room> {
        return try {
            val roomDto = authApiService.getRoom(id)
            Result.Success(roomDto.toDomain())
        } catch (e: Exception) {
            Result.Error("Error al obtener sala: ${e.message}")
        }
    }
    
    suspend fun createRoom(room: RoomCreateRequest): Result<Room> {
        return try {
            val response = authApiService.createRoom(room)
            if (response.success == true) {
                Result.Success(response.data?.toDomain() ?: throw Exception("Error al crear sala"))
            } else {
                Result.Error(response.message ?: "Error al crear sala")
            }
        } catch (e: Exception) {
            Result.Error("Error al crear sala: ${e.message}")
        }
    }
    
    suspend fun updateRoom(id: Int, room: RoomUpdateRequest): Result<Room> {
        return try {
            val response = authApiService.updateRoom(id, room)
            if (response.success == true) {
                Result.Success(response.data?.toDomain() ?: throw Exception("Error al actualizar sala"))
            } else {
                Result.Error(response.message ?: "Error al actualizar sala")
            }
        } catch (e: Exception) {
            Result.Error("Error al actualizar sala: ${e.message}")
        }
    }
    
    suspend fun deleteRoom(id: Int): Result<String> {
        return try {
            val response = authApiService.deleteRoom(id)
            if (response.success == true) {
                Result.Success(response.data ?: "Sala eliminada correctamente")
            } else {
                Result.Error(response.message ?: "Error al eliminar sala")
            }
        } catch (e: Exception) {
            Result.Error("Error al eliminar sala: ${e.message}")
        }
    }
}
