package com.example.postgradofen.domain.model

data class Incident(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val estado: IncidentEstado,
    val roomId: Int,
    val roomName: String? = null,
    val magisterId: Int? = null,
    val magisterName: String? = null,
    val userId: Int,
    val userName: String? = null,
    val imagen: String? = null,
    val publicId: String? = null,
    val nroTicket: String? = null,
    val resueltaEn: String? = null,
    val resolvedBy: Int? = null,
    val createdAt: String,
    val updatedAt: String,
    val logs: List<IncidentLog> = emptyList()
)

enum class IncidentEstado(val displayName: String) {
    PENDIENTE("Pendiente"),
    EN_REVISION("En Revisión"),
    RESUELTA("Resuelta"),
    NO_RESUELTA("No Resuelta");
    
    companion object {
        fun fromString(value: String): IncidentEstado {
            return when (value.lowercase()) {
                "pendiente" -> PENDIENTE
                "en_revision" -> EN_REVISION
                "resuelta" -> RESUELTA
                "no_resuelta" -> NO_RESUELTA
                else -> PENDIENTE
            }
        }
    }
    
    fun toApiString(): String {
        return when (this) {
            PENDIENTE -> "pendiente"
            EN_REVISION -> "en_revision"
            RESUELTA -> "resuelta"
            NO_RESUELTA -> "no_resuelta"
        }
    }
}

data class IncidentLog(
    val id: Int,
    val incidentId: Int,
    val userId: Int,
    val userName: String? = null,
    val estado: IncidentEstado,
    val comentario: String? = null,
    val createdAt: String
)

data class IncidentStats(
    val porSala: Map<String, Int>,
    val porEstado: Map<String, Int>,
    val porTrimestre: Map<String, Int>
)

