package com.example.postgradofen.domain.model

data class Room(
    val id: Int,
    val name: String,
    val location: String,
    val capacity: Int,
    val description: String? = null,
    
    // Características booleanas
    val calefaccion: Boolean = false,
    val energiaElectrica: Boolean = false,
    val existeAseo: Boolean = false,
    val plumones: Boolean = false,
    val borrador: Boolean = false,
    val pizarraLimpia: Boolean = false,
    val computadorFuncional: Boolean = false,
    val cablesComputador: Boolean = false,
    val controlRemotoCamara: Boolean = false,
    val televisorFuncional: Boolean = false,
    
    val createdAt: String? = null,
    val updatedAt: String? = null
)