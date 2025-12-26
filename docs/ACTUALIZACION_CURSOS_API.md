# Actualización de API de Cursos - Android

## 📋 Resumen de Cambios

Se actualizó la aplicación Android para sincronizarse con los nuevos cambios en el backend de Laravel para los endpoints públicos de cursos.

## ✅ Cambios Realizados en Android

### 1. **CourseDto** (`data/remote/dto/CourseDto.kt`)
**Nuevos campos agregados:**
- `magisterName: String?` - Nombre del magíster asociado
- `credits: Int?` - Créditos del curso
- `duration: String?` - Duración del curso
- `modality: String?` - Modalidad (ej: "Presencial")
- `status: String?` - Estado del curso (ej: "activo")
- `publicView: Boolean?` - Indica si es vista pública

### 2. **Course Model** (`domain/model/Course.kt`)
**Nuevos campos agregados:**
Mismos campos que CourseDto para mantener consistencia en el modelo de dominio.

### 3. **PublicApiService** (`data/remote/api/PublicApiService.kt`)
**Endpoints actualizados:**

```kotlin
// ✅ Agregado parámetro anio_ingreso
@GET("public/courses")
suspend fun getPublicCourses(
    @Query("anio_ingreso") anioIngreso: Int? = null
): ApiResponse<List<CourseDto>>

// ✅ Agregado parámetro anio_ingreso  
@GET("public/courses/magister/{magisterId}")
suspend fun getCoursesByMagister(
    @Path("magisterId") magisterId: Int,
    @Query("anio_ingreso") anioIngreso: Int? = null
): ApiResponse<List<CourseDto>>

// ✅ NUEVO endpoint paginado
@GET("public/courses/magister/{magisterId}/paginated")
suspend fun getCoursesByMagisterPaginated(
    @Path("magisterId") magisterId: Int,
    @Query("anio_ingreso") anioIngreso: Int? = null,
    @Query("per_page") perPage: Int? = 10,
    @Query("page") page: Int? = 1
): ApiResponse<List<CourseDto>>
```

### 4. **PublicRepository** (`domain/repository/PublicRepository.kt`)
**Métodos actualizados:**

```kotlin
suspend fun getPublicCourses(anioIngreso: Int? = null): Result<List<Course>>
suspend fun getCoursesByMagister(magisterId: Int, anioIngreso: Int? = null): Result<List<Course>>
suspend fun getCoursesByMagisterPaginated(magisterId: Int, anioIngreso: Int? = null, perPage: Int = 10, page: Int = 1): Result<List<Course>>
```

### 5. **PublicRepositoryImpl** (`data/repository/PublicRepositoryImpl.kt`)
**Implementaciones actualizadas** para pasar los nuevos parámetros a las llamadas de API.

### 6. **MetaData** (`data/remote/dto/ApiResponse.kt`)
**Nuevos campos agregados:**
- `anioIngresoFilter: Int?` - Filtro de año de ingreso aplicado
- `magisterId: Int?` - ID del magíster filtrado
- `currentPage: Int?` - Página actual (paginación)
- `lastPage: Int?` - Última página disponible
- `perPage: Int?` - Elementos por página
- `hasMorePages: Boolean?` - Indica si hay más páginas

## 🔄 Compatibilidad con Backend

### Backend PHP (CourseController)

El backend envía los siguientes datos en las respuestas públicas:

```php
[
    'id' => $course->id,
    'nombre' => $course->nombre,
    'magister_id' => $course->magister_id,
    'magister_name' => $course->magister->nombre, // ✅ Nuevo
    'period_id' => $course->period_id,
    'period' => [...],
    'credits' => 0, // ✅ Nuevo (valor por defecto)
    'duration' => null, // ✅ Nuevo
    'modality' => 'Presencial', // ✅ Nuevo
    'status' => 'activo', // ✅ Nuevo
    'public_view' => true, // ✅ Nuevo
]
```

### Endpoints del Backend Soportados

✅ `GET /api/public/courses?anio_ingreso={year}`
✅ `GET /api/public/courses/magister/{id}?anio_ingreso={year}`
✅ `GET /api/public/courses/magister/{id}/paginated?anio_ingreso={year}&per_page=10&page=1`
✅ `GET /api/public/courses/years` - Obtener años disponibles
✅ `GET /api/public/magisters-with-course-count?anio_ingreso={year}`

## 📱 Uso en la Aplicación

### Ejemplo: Filtrar cursos por año de ingreso

```kotlin
// En un ViewModel
viewModelScope.launch {
    when (val result = publicRepository.getPublicCourses(anioIngreso = 2024)) {
        is Result.Success -> {
            // result.data contiene los cursos filtrados
            courses.value = result.data
        }
        is Result.Error -> {
            error.value = result.message
        }
    }
}
```

### Ejemplo: Obtener cursos de un magíster con paginación

```kotlin
viewModelScope.launch {
    when (val result = publicRepository.getCoursesByMagisterPaginated(
        magisterId = 1,
        anioIngreso = 2024,
        perPage = 10,
        page = 1
    )) {
        is Result.Success -> {
            courses.value = result.data
        }
        is Result.Error -> {
            error.value = result.message
        }
    }
}
```

## 🔍 Verificación

### ✅ Tests Pasados
- Sin errores de linting
- Todos los modelos actualizados correctamente
- Compatibilidad con código existente mantenida (parámetros opcionales)

### ✅ Retrocompatibilidad
Los cambios son **completamente retrocompatibles**:
- Todos los nuevos parámetros tienen valores por defecto
- El código existente seguirá funcionando sin modificaciones
- Los nuevos campos en los DTOs son opcionales (nullable)

## 🚀 Próximos Pasos (Opcionales)

Para aprovechar al máximo las nuevas funcionalidades:

1. **Agregar filtro de año de ingreso en UI**
   - Dropdown o selector en `PublicMagistersScreen`
   - Persistir selección del usuario

2. **Implementar paginación**
   - Usar `getCoursesByMagisterPaginated` para listas grandes
   - Agregar "Load More" o scroll infinito

3. **Mostrar información adicional**
   - Usar `magisterName` para evitar navegación innecesaria
   - Mostrar `modality`, `credits` en las tarjetas de cursos

4. **Usar metadatos de respuesta**
   - Mostrar "Filtrado por año: 2024" cuando `anioIngresoFilter` está presente
   - Implementar paginación con `currentPage`, `lastPage`, etc.

## 📝 Notas

- Todos los cambios son **no-destructivos**
- No se eliminaron campos existentes
- Los valores por defecto aseguran compatibilidad
- El backend maneja correctamente valores `null` en filtros

---
**Fecha de actualización:** 2025-10-17
**Versión:** 1.1.0







