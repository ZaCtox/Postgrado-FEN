package com.example.postgradofen.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean? = null,
    
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("data")
    val data: T? = null,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("meta")
    val meta: MetaData? = null
)

data class MetaData(
    @SerializedName("total")
    val total: Int? = null,
    
    @SerializedName("max_events")
    val maxEvents: Int? = null,
    
    @SerializedName("range_start")
    val rangeStart: String? = null,
    
    @SerializedName("range_end")
    val rangeEnd: String? = null,
    
    @SerializedName("public_view")
    val publicView: Boolean? = null,
    
    @SerializedName("anio_ingreso_filter")
    val anioIngresoFilter: Int? = null,
    
    @SerializedName("magister_id")
    val magisterId: Int? = null,
    
    @SerializedName("current_page")
    val currentPage: Int? = null,
    
    @SerializedName("last_page")
    val lastPage: Int? = null,
    
    @SerializedName("per_page")
    val perPage: Int? = null,
    
    @SerializedName("has_more_pages")
    val hasMorePages: Boolean? = null
)

