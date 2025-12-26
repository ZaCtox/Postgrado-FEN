package com.example.postgradofen.domain.model

data class Course(
    val id: Int,
    val nombre: String,
    val magisterId: Int?,
    val magisterName: String? = null,
    val periodId: Int?,
    val sct: Int? = null,
    val credits: Int? = null,
    val requisitos: String? = null,
    val duration: String? = null,
    val modality: String? = null,
    val status: String? = null,
    val publicView: Boolean? = null,
    val magister: Magister? = null,
    val period: Period? = null
)

data class Period(
    val id: Int,
    val anio: Int,
    val numero: Int,
    val fechaInicio: String,
    val fechaFin: String,
    val anioIngreso: Int? = null,
    val magisterId: Int? = null,
    val activo: Boolean = true
) {
    val nombreCompleto: String
        get() = "Año $anio - Trimestre $numero"
    
    val nombreCorto: String
        get() = "Año $anio - T$numero"
}

