# Fix: Error 401 en Emergencias Activas

## 🐛 Problema

La aplicación Android está recibiendo un **error 401 (Unauthenticated)** al intentar obtener emergencias activas:

```
<-- 401 https://webfen-production-e638.up.railway.app/api/emergencies/active
{"message":"Unauthenticated."}
```

## 🔍 Causa

El endpoint `/api/emergencies/active` está ubicado **dentro del middleware de autenticación** (`auth:sanctum`) en el archivo `routes/api.php`, cuando debería ser **público** para que la app pueda mostrar emergencias incluso sin login.

### Código ANTES (Incorrecto):

```php
Route::middleware(['auth:sanctum'])->group(function () {
    // ... otros endpoints protegidos ...
    
    // ❌ INCORRECTO: Endpoint dentro de auth
    Route::get('/emergencies/active', [EmergencyController::class, 'active'])
        ->name('emergencies.active');
});
```

## ✅ Solución

Mover el endpoint `/emergencies/active` **fuera** del middleware de autenticación, convirtiéndolo en un endpoint público.

### Código DESPUÉS (Correcto):

```php
Route::name('api.')->group(function () {

    // ===== RUTAS PÚBLICAS (SIN AUTENTICACIÓN) =====
    Route::prefix('public')->group(function () {
        // ... otros endpoints públicos ...
    });

    // ✅ CORRECTO: Emergencias activas - PÚBLICO
    Route::get('/emergencies/active', [EmergencyController::class, 'active'])
        ->name('emergencies.active.public');

    // 🔐 AUTENTICACIÓN
    Route::post('/login', [AuthController::class, 'login'])->name('login');

    // 🔹 RUTAS PROTEGIDAS CON SANCTUM
    Route::middleware(['auth:sanctum'])->group(function () {
        // ... endpoints que requieren autenticación ...
        
        // Gestión de emergencias (requiere auth)
        Route::get('/emergencies', [EmergencyController::class, 'index']);
        Route::post('/emergencies', [EmergencyController::class, 'store']);
        Route::put('/emergencies/{id}', [EmergencyController::class, 'update']);
        Route::delete('/emergencies/{id}', [EmergencyController::class, 'destroy']);
        Route::patch('/emergencies/{id}/deactivate', [EmergencyController::class, 'deactivate']);
    });
});
```

## 📋 Pasos para Aplicar la Corrección

1. **Abrir** el archivo `routes/api.php` en tu proyecto Laravel

2. **Buscar** la línea:
   ```php
   Route::get('/emergencies/active', [EmergencyController::class, 'active'])
   ```

3. **Mover** esta línea fuera del bloque `Route::middleware(['auth:sanctum'])`

4. **Colocarla** después del bloque `Route::prefix('public')` y antes de las rutas de autenticación

5. **Opcional:** Cambiar el nombre de la ruta a `'emergencies.active.public'` para diferenciarla

6. **Guardar** el archivo

7. **Probar** el endpoint públicamente:
   ```bash
   curl https://webfen-production-e638.up.railway.app/api/emergencies/active
   ```

## 🔒 Seguridad

### ¿Es seguro hacer este endpoint público?

**Sí**, es seguro porque:

1. ✅ Solo devuelve información de emergencias **activas** (información pública)
2. ✅ No expone datos sensibles de usuarios
3. ✅ Los endpoints de **gestión** (crear, editar, eliminar) siguen protegidos con autenticación
4. ✅ Es necesario para alertas en tiempo real sin login

### Endpoints de Emergencias - Resumen de Seguridad:

| Endpoint | Tipo | Auth Requerida | Propósito |
|----------|------|----------------|-----------|
| `GET /emergencies/active` | Público | ❌ No | Mostrar alerta activa a todos |
| `GET /emergencies` | Privado | ✅ Sí | Listar todas las emergencias (admin) |
| `POST /emergencies` | Privado | ✅ Sí | Crear emergencia (admin) |
| `PUT /emergencies/{id}` | Privado | ✅ Sí | Editar emergencia (admin) |
| `DELETE /emergencies/{id}` | Privado | ✅ Sí | Eliminar emergencia (admin) |
| `PATCH /emergencies/{id}/deactivate` | Privado | ✅ Sí | Desactivar emergencia (admin) |

## 📱 Verificación en Android

La app Android ya tiene el manejo correcto de este endpoint en `PublicRepositoryImpl.kt`:

```kotlin
override suspend fun getActiveEmergency(): Result<Emergency?> {
    return try {
        val response = publicApiService.getActiveEmergency()
        if (response.status == "success" && response.data != null) {
            Result.Success(response.data.toDomain())
        } else {
            Result.Success(null) // Sin emergencia activa
        }
    } catch (e: retrofit2.HttpException) {
        if (e.code() == 401 || e.code() == 404) {
            Result.Success(null) // ✅ Maneja 401 correctamente
        } else {
            Result.Success(null)
        }
    } catch (e: Exception) {
        Result.Success(null)
    }
}
```

**Después de aplicar el fix**, la app ya no recibirá el error 401 y podrá mostrar emergencias activas correctamente.

## 🎯 Resultado Esperado

### ANTES (con error):
```
401 Unauthenticated
{"message":"Unauthenticated."}
```

### DESPUÉS (sin error):
```
200 OK
{
  "status": "success",
  "data": {
    "id": 1,
    "titulo": "Alerta de Emergencia",
    "descripcion": "...",
    "tipo": "warning",
    "activa": true
  }
}
```

O si no hay emergencia activa:
```
200 OK
{
  "status": "success",
  "data": null,
  "message": "No hay emergencia activa"
}
```

## ⚡ Problema Adicional: Rendimiento

Los logs también muestran:

```
Skipped 63 frames! The application may be doing too much work on its main thread.
```

Esto indica que la app está haciendo operaciones pesadas en el hilo principal. Para optimizar:

### Recomendaciones:

1. **Verificar llamadas en el hilo principal:**
   - Todas las llamadas de red deben estar en coroutines
   - No hacer procesamiento pesado en `@Composable`

2. **Usar LazyColumn en lugar de Column para listas grandes**

3. **Implementar paginación** donde sea necesario

4. **Evitar recomposiciones innecesarias:**
   ```kotlin
   // ✅ Bueno
   val courses by viewModel.courses.collectAsState()
   
   // ❌ Malo - recompone demasiado
   val courses = viewModel.courses.value
   ```

---
**Archivo corregido:** `api_CORREGIDO.php`
**Fecha:** 2025-10-17












