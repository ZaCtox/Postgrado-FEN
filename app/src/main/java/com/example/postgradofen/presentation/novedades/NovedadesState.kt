package com.example.postgradofen.presentation.novedades

import com.example.postgradofen.domain.model.Novedad

object NovedadesState {
    private var _selectedNovedad: Novedad? = null
    
    fun setSelectedNovedad(novedad: Novedad) {
        _selectedNovedad = novedad
    }
    
    fun getSelectedNovedad(): Novedad? = _selectedNovedad
    
    fun clearSelection() {
        _selectedNovedad = null
    }
}
