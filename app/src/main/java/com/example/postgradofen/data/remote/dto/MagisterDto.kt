package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Magister
import com.google.gson.annotations.SerializedName

data class MagisterDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("nombre")
    val nombre: String,
    
    @SerializedName("color")
    val color: String,
    
    @SerializedName("encargado")
    val encargado: String?,
    
    @SerializedName("asistente")
    val asistente: String?,
    
    @SerializedName("telefono")
    val telefono: String?,
    
    @SerializedName("anexo")
    val anexo: String?,
    
    @SerializedName("correo")
    val correo: String?,
    
    @SerializedName("course_count")
    val courseCount: Int? = null,
    
    @SerializedName("courses_count")
    val coursesCount: Int? = null,
    
    @SerializedName("courses")
    val courses: List<CourseDto>? = null
)

fun MagisterDto.toDomain(): Magister {
    return Magister(
        id = id,
        nombre = nombre,
        color = color,
        encargado = encargado,
        asistente = asistente,
        telefono = telefono,
        anexo = anexo,
        correo = correo,
        courseCount = coursesCount ?: courseCount,
        courses = courses?.map { it.toDomain() } ?: emptyList()
    )
}

