package com.example.postgradofen.domain.model

data class Staff(
    val id: Int,
    val nombre: String,
    val cargo: String,
    val telefono: String?,
    val anexo: String?,
    val email: String?,
    val foto: String? = null,
    val avatarColor: String? = null,
    val publicId: String? = null,
    val department: String? = null
) {
    // Generar URL de avatar si no hay foto
    fun getAvatarUrl(): String {
        return foto ?: generateAvatarUrl()
    }
    
    private fun generateAvatarUrl(): String {
        val initials = nombre.split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull() }
            .joinToString("")
            .uppercase()
        
        // Si no hay avatar_color, generar uno automáticamente basado en el nombre
        val color = avatarColor?.replace("#", "") ?: generateColorFromName()
        
        return "https://ui-avatars.com/api/" +
                "?name=${initials}" +
                "&background=${color}" +
                "&color=ffffff" +
                "&size=300" +
                "&bold=true" +
                "&font-size=0.4"
    }
    
    private fun generateColorFromName(): String {
        // Paleta de colores corporativos y profesionales
        val colors = listOf(
            "005187", // Azul oscuro FEN
            "1976D2", // Azul claro
            "0288D1", // Azul medio
            "00ACC1", // Cyan
            "00897B", // Teal
            "43A047", // Verde
            "7CB342", // Verde lima
            "FDD835", // Amarillo
            "FFB300", // Ámbar
            "FB8C00", // Naranja
            "F4511E", // Naranja oscuro
            "E53935", // Rojo
            "D81B60", // Rosa
            "8E24AA", // Púrpura
            "5E35B1", // Morado
            "3949AB", // Índigo
            "546E7A"  // Gris azulado
        )
        
        // Generar un índice basado en el hash del nombre
        val hash = nombre.hashCode()
        val index = kotlin.math.abs(hash) % colors.size
        
        return colors[index]
    }
}

