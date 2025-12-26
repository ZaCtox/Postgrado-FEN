package com.example.postgradofen.data.remote.dto

import com.example.postgradofen.domain.model.Course
import com.example.postgradofen.domain.model.Period
import com.google.gson.annotations.SerializedName

data class CourseDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("nombre")
    val nombre: String,
    
    @SerializedName("magister_id")
    val magisterId: Int?,
    
    @SerializedName("magister_name")
    val magisterName: String? = null,
    
    @SerializedName("period_id")
    val periodId: Int?,
    
    @SerializedName("sct")
    val sct: Int? = null,
    
    @SerializedName("credits")
    val credits: Int? = null,
    
    @SerializedName("requisitos")
    val requisitos: String? = null,
    
    @SerializedName("duration")
    val duration: String? = null,
    
    @SerializedName("modality")
    val modality: String? = null,
    
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("public_view")
    val publicView: Boolean? = null,
    
    @SerializedName("magister")
    val magister: MagisterDto? = null,
    
    @SerializedName("period")
    val period: PeriodDto? = null
)

data class PeriodDto(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("anio")
    val anio: Int,
    
    @SerializedName("numero")
    val numero: Int,
    
    @SerializedName("fecha_inicio")
    val fechaInicio: String?,
    
    @SerializedName("fecha_fin")
    val fechaFin: String?,
    
    @SerializedName("anio_ingreso")
    val anioIngreso: Int? = null,
    
    @SerializedName("magister_id")
    val magisterId: Int? = null,
    
    @SerializedName("activo")
    val activo: Boolean? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

fun CourseDto.toDomain(): Course {
    return Course(
        id = id,
        nombre = nombre,
        magisterId = magisterId,
        magisterName = magisterName,
        periodId = periodId,
        sct = sct,
        credits = credits,
        requisitos = requisitos,
        duration = duration,
        modality = modality,
        status = status,
        publicView = publicView,
        magister = magister?.toDomain(),
        period = period?.toDomain()
    )
}

fun PeriodDto.toDomain(): Period {
    return Period(
        id = id,
        anio = anio,
        numero = numero,
        fechaInicio = fechaInicio ?: "",
        fechaFin = fechaFin ?: "",
        anioIngreso = anioIngreso,
        magisterId = magisterId,
        activo = activo ?: true
    )
}

