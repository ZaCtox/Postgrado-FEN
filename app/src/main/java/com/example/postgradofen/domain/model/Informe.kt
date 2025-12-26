package com.example.postgradofen.domain.model

import java.util.Date

data class Informe(
    val id: Int,
    val titulo: String,
    val descripcion: String? = null,
    val tipo: String,
    val archivo: String?,
    val url: String? = null,
    val fechaCreacion: String,
    val fechaActualizacion: String,
    val magisterId: Int? = null,
    val magisterNombre: String? = null,
    val publicView: Boolean = true
) {
    // Helper function to get file extension
    fun getFileExtension(): String {
        return archivo?.substringAfterLast('.', "") ?: ""
    }
    
    // Helper function to check if it's a PDF
    fun isPdf(): Boolean = getFileExtension().lowercase() == "pdf"
    
    // Helper function to check if it's a document
    fun isDocument(): Boolean {
        val ext = getFileExtension().lowercase()
        return ext in listOf("doc", "docx", "pdf", "txt")
    }
    
    // Helper function to get file size (if available)
    fun getFileSize(): String? = null // Could be added later if API provides it
}
