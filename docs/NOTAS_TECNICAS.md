# 📝 Notas Técnicas - Postgrado FEN Android App

## 🎯 Resumen de la Implementación

Has completado exitosamente la **Fase 1** de la aplicación Android para Postgrado FEN. Esta fase implementa:

✅ **Sistema de autenticación completo**
✅ **Vistas públicas funcionales**
✅ **Navegación con Bottom Navigation**
✅ **Arquitectura MVVM limpia y escalable**
✅ **Inyección de dependencias con Hilt**
✅ **Tema personalizado con Material Design 3**

## 🏗️ Decisiones de Arquitectura

### 1. MVVM con Repository Pattern

La aplicación separa claramente las responsabilidades en tres capas:

- **Data Layer**: Manejo de datos (API, DataStore)
- **Domain Layer**: Lógica de negocio y modelos
- **Presentation Layer**: UI y ViewModels

### 2. Uso de Sealed Class para Estados

En lugar de múltiples variables booleanas, se usa `Result<T>`:

```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}
```

### 3. Flow para Datos Reactivos

- `StateFlow` en ViewModels para estados de UI
- DataStore usa `Flow` para observar cambios en el token
- Los repositorios devuelven `Result` directamente, no `Flow`

### 4. Interceptor para Bearer Token

El `AuthInterceptor` agrega automáticamente el token a todas las peticiones:

```kotlin
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.getToken().firstOrNull() }
        val newRequest = if (token != null) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(newRequest)
    }
}
```

## 🎨 Sistema de Diseño

### Colores Personalizados

Los colores están definidos en `presentation/theme/Color.kt`:

- **Primary**: `#0F172A` - Azul oscuro
- **Secondary**: `#3B82F6` - Azul brillante
- **Accent**: `#10B981` - Verde
- **Background**: `#F8FAFC` - Gris muy claro

### Componentes Reutilizables

Todos en `presentation/common/components/`:

1. **LoadingIndicator**: Indicador de carga centralizado
2. **ErrorMessage**: Mensajes de error con opción de reintentar
3. **EmptyState**: Estado vacío con icono y mensaje
4. **AppCard**: Card personalizada con elevación
5. **AppButton**: Botón con estilo consistente
6. **AppTextField**: TextField con colores personalizados
7. **EmergencyBanner**: Banner rojo para emergencias

## 🔧 Configuración de Hilt

### Módulos Creados

1. **AppModule**: Provee Context y TokenManager
2. **NetworkModule**: Provee Retrofit, OkHttp, y ApiServices
3. **RepositoryModule**: Vincula interfaces con implementaciones

### Anotaciones Importantes

- `@HiltAndroidApp` en `PostgradoFenApplication`
- `@AndroidEntryPoint` en `MainActivity`
- `@HiltViewModel` en todos los ViewModels
- `@Inject constructor()` en repositorios y ViewModels

## 📡 Manejo de la API

### Formato de Respuesta Estándar

La API usa dos formatos:

**Formato 1** (para la mayoría de endpoints):
```json
{
  "success": true,
  "data": [...],
  "message": "Mensaje"
}
```

**Formato 2** (para eventos):
```json
{
  "status": "success",
  "data": [...],
  "meta": {...}
}
```

### DTOs y Mapeo a Domain

Cada DTO tiene una función de extensión `toDomain()`:

```kotlin
fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        rol = rol
    )
}
```

## 🔐 Seguridad y Autenticación

### Flujo de Login

1. Usuario ingresa credenciales
2. `AuthViewModel.login()` llama al repositorio
3. Repositorio hace `POST /api/login`
4. Si es exitoso, guarda token y datos del usuario en DataStore
5. `AuthState.isLoggedIn` se actualiza a `true`
6. UI navega automáticamente al home

### Persistencia de Sesión

- Token guardado en DataStore (encriptado por el sistema)
- Al abrir la app, `AuthViewModel.init` verifica si hay token
- Si hay token válido, obtiene datos del usuario con `GET /api/user`
- Si el token es inválido (401), cierra sesión automáticamente

## 📱 Navegación

### Estructura de Navegación

```
MainScreen (Scaffold con Bottom Navigation)
  └─ NavGraph
       ├─ LoginScreen
       ├─ PublicHomeScreen
       │    ├─ → CalendarScreen
       │    ├─ → RoomsScreen
       │    ├─ → StaffScreen
       │    └─ → MagistersScreen
       ├─ PublicCalendarScreen
       └─ ProfileScreen
            └─ → LoginScreen
```

### Bottom Navigation

Solo se muestra en 3 pantallas:
- Home
- Calendar
- Profile

Las demás pantallas (Rooms, Staff, Magisters, Login) no muestran bottom nav.

## 🧪 Testing (Para Implementar Después)

### Sugerencias para Testing

1. **Unit Tests para ViewModels**:
   ```kotlin
   @Test
   fun `login con credenciales válidas debe actualizar estado`() {
       // Given
       val email = "test@example.com"
       val password = "password"
       
       // When
       viewModel.login(email, password)
       
       // Then
       assertTrue(viewModel.authState.value.isLoggedIn)
   }
   ```

2. **Integration Tests para Repositories**:
   - Mock del API service
   - Verificar que mapeo de DTOs sea correcto

3. **UI Tests con Compose**:
   ```kotlin
   @Test
   fun loginScreen_ingresarCredenciales_navegaAHome() {
       composeTestRule.setContent {
           LoginScreen(...)
       }
       
       composeTestRule.onNodeWithText("Email").performTextInput("test@test.com")
       // ...
   }
   ```

## 🚀 Próximos Pasos (Fase 2)

Cuando estés listo para implementar la Fase 2, necesitarás:

### 1. Nuevos Modelos
- `DailyReport`
- `ReportEntry`
- `Period`

### 2. Nuevos ViewModels
- `DailyReportsViewModel`
- `DashboardViewModel`

### 3. Nuevas Pantallas
- `DashboardScreen`
- `DailyReportsListScreen`
- `CreateReportScreen`
- `ReportDetailScreen`

### 4. Componente Especial: Indicador de Severidad

El indicador de severidad es complejo y requiere:

- 10 bloques de colores en fila
- Interactividad (selección)
- Mostrar label según el nivel (Normal, Leve, Moderado, Fuerte, Crítico)
- Los colores están ya definidos en `SeverityColors` en `Color.kt`

## ⚠️ Problemas Comunes y Soluciones

### 1. Error de Compilación por Java 11

**Problema**: "Android Gradle plugin requires Java 17"

**Solución**:
1. Instala JDK 17 si no lo tienes
2. En Android Studio: File → Settings → Build Tools → Gradle
3. Cambia "Gradle JDK" a JDK 17

### 2. Error de Red en Emulador

**Problema**: No puede conectarse a la API

**Solución**:
- El emulador puede tener problemas con URLs https
- Verifica que la URL de la API esté bien escrita
- Prueba en dispositivo físico

### 3. Token Inválido después de tiempo

**Problema**: El token expira y la app se queda en loop

**Solución**:
- Laravel Sanctum tokens no expiran por defecto
- Si implementas expiración, debes manejar refresh token
- Por ahora, si hay 401, se cierra sesión automáticamente

### 4. Imagenes no cargan (Coil)

**Problema**: Las fotos del staff no se muestran

**Solución**:
- Verifica que tienes permiso de INTERNET en AndroidManifest ✅ (ya está)
- Coil necesita URLs https válidas
- Puedes agregar placeholder mientras carga:

```kotlin
AsyncImage(
    model = ImageRequest.Builder(LocalContext.current)
        .data(staff.foto)
        .crossfade(true)
        .build(),
    placeholder = painterResource(R.drawable.placeholder),
    contentDescription = staff.nombre
)
```

## 📚 Recursos Útiles

### Documentación Oficial
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- [Retrofit](https://square.github.io/retrofit/)
- [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### Tutoriales Recomendados
- [Modern Android App Architecture](https://developer.android.com/topic/architecture)
- [State in Jetpack Compose](https://developer.android.com/jetpack/compose/state)
- [Navigation in Compose](https://developer.android.com/jetpack/compose/navigation)

## 🎓 Conceptos Clave Implementados

1. **State Hoisting**: Los estados se elevan a los ViewModels
2. **Unidirectional Data Flow**: Los datos fluyen en una sola dirección
3. **Single Source of Truth**: DataStore como única fuente de verdad para el token
4. **Separation of Concerns**: Cada capa tiene una responsabilidad clara
5. **Dependency Inversion**: Las capas superiores no conocen implementaciones

## ✅ Checklist de Verificación

Antes de considerar la Fase 1 completa, verifica:

- [ ] La app compila sin errores
- [ ] Puedes navegar entre todas las pantallas
- [ ] El Bottom Navigation funciona correctamente
- [ ] Las vistas públicas cargan datos de la API
- [ ] Puedes hacer login con credenciales válidas
- [ ] El token se persiste entre reinicios de la app
- [ ] Puedes hacer logout
- [ ] El tema se aplica correctamente en toda la app
- [ ] Los estados de carga, error y vacío se muestran correctamente
- [ ] No hay memory leaks en los ViewModels

## 💡 Tips de Desarrollo

1. **Usa Android Studio Profiler** para detectar memory leaks
2. **Habilita StrictMode** en desarrollo para detectar problemas
3. **Usa Timber** para logging (considera agregarlo)
4. **Implementa Crashlytics** para producción (Firebase)
5. **Usa LeakCanary** para detectar fugas de memoria

## 🎉 Conclusión

Has creado una base sólida para la aplicación de Postgrado FEN. La arquitectura es escalable y permite agregar fácilmente las Fases 2 y 3.

**Lo que funciona ahora**:
- ✅ Login y autenticación
- ✅ Vistas públicas de calendario, salas, personal y programas
- ✅ Navegación completa
- ✅ Tema personalizado
- ✅ Manejo de estados de carga, error y vacío

**Lo que falta (Fases 2 y 3)**:
- ❌ Dashboard con estadísticas
- ❌ Crear/editar reportes diarios
- ❌ Gestión de incidencias
- ❌ Funcionalidades de administrador

¡Buen trabajo! 🚀

---

**Última actualización**: Octubre 2025

