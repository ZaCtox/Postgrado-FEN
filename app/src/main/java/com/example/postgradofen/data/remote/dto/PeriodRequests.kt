package com.example.postgradofen.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PeriodCreateRequest(
    @SerializedName("anio")
    val anio: Int,

    @SerializedName("numero")
    val numero: Int,

    @SerializedName("fecha_inicio")
    val fechaInicio: String, // Formato: "YYYY-MM-DD"

    @SerializedName("fecha_fin")
    val fechaFin: String, // Formato: "YYYY-MM-DD"

    @SerializedName("anio_ingreso")
    val anioIngreso: Int? = null,

    @SerializedName("magister_id")
    val magisterId: Int? = null
)

data class PeriodUpdateRequest(
    @SerializedName("anio")
    val anio: Int,

    @SerializedName("numero")
    val numero: Int,

    @SerializedName("fecha_inicio")
    val fechaInicio: String,

    @SerializedName("fecha_fin")
    val fechaFin: String,

    @SerializedName("anio_ingreso")
    val anioIngreso: Int? = null,

    @SerializedName("magister_id")
    val magisterId: Int? = null
)