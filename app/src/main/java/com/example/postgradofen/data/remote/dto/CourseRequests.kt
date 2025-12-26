package com.example.postgradofen.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CourseCreateRequest(
    @SerializedName("nombre")
    val nombre: String,
    
    @SerializedName("magister_id")
    val magisterId: Int,
    
    @SerializedName("period_id")
    val periodId: Int? = null,
    
    @SerializedName("sct")
    val sct: Int? = null,
    
    @SerializedName("credits")
    val credits: Int? = null,
    
    @SerializedName("requisitos")
    val requisitos: String? = null,
    
    @SerializedName("duration")
    val duration: String? = null
)

data class CourseUpdateRequest(
    @SerializedName("nombre")
    val nombre: String? = null,
    
    @SerializedName("magister_id")
    val magisterId: Int? = null,
    
    @SerializedName("period_id")
    val periodId: Int? = null,
    
    @SerializedName("sct")
    val sct: Int? = null,
    
    @SerializedName("credits")
    val credits: Int? = null,
    
    @SerializedName("requisitos")
    val requisitos: String? = null,
    
    @SerializedName("duration")
    val duration: String? = null
)

