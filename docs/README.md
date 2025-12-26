# Postgrado FEN - Aplicación Android

Aplicación Android nativa desarrollada con Kotlin y Jetpack Compose para el sistema de gestión del Postgrado FEN.

## 📱 Fase 1 - Implementación Actual

La aplicación actualmente implementa la **Fase 1** que incluye:

### ✅ Funcionalidades Implementadas

1. **Sistema de Autenticación** 🔐
   - Login con email y contraseña
   - Persistencia de sesión con DataStore
   - Logout
   - Interceptor automático para Bearer token

2. **Vistas Públicas (Sin autenticación requerida)** 🌐
   - **Calendario de Eventos**: Visualización de eventos académicos públicos
   - **Lista de Salas**: Información de salas disponibles con equipamiento
   - **Personal de la Facultad**: Directorio del staff con contactos
   - **Programas de Magíster**: Lista de programas con conteo de cursos

3. **Navegación** 🧭
   - Bottom Navigation con 3 tabs: Inicio, Calendario, Perfil
   - Navegación entre pantallas
   - Accesos rápidos desde la pantalla principal

4. **Pantalla de Perfil** 👤
   - Muestra información del usuario si está logueado
   - Muestra botón de login si no está autenticado
   - Opción de cerrar sesión

## 🏗️ Arquitectura

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)** con las siguientes capas:

### Estructura de Carpetas

```
app/src/main/java/com/example/postgradofen/
├── data/
│   ├── local/
│   │   └── TokenManager.kt              # Gestión del token con DataStore
│   ├── remote/
│   │   ├── api/
│   │   │   ├── AuthApiService.kt        # API de autenticación
│   │   │   └── PublicApiService.kt      # API pública
│   │   ├── dto/                         # Data Transfer Objects
│   │   └── AuthInterceptor.kt           # Interceptor para Bearer token
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       └── PublicRepositoryImpl.kt
├── domain/
│   ├── model/                           # Modelos de dominio
│   │   ├── User.kt
│   │   ├── Event.kt
│   │   ├── Room.kt
│   │   ├── Staff.kt
│   │   ├── Magister.kt
│   │   ├── Course.kt
│   │   └── Emergency.kt
│   ├── repository/                      # Interfaces de repositorios
│   └── util/
│       └── Result.kt                    # Sealed class para estados
├── presentation/
│   ├── auth/
│   │   ├── AuthViewModel.kt
│   │   └── LoginScreen.kt
│   ├── home/
│   │   ├── HomeViewModel.kt
│   │   └── PublicHomeScreen.kt
│   ├── calendar/
│   │   ├── CalendarViewModel.kt
│   │   └── PublicCalendarScreen.kt
│   ├── rooms/
│   │   ├── RoomsViewModel.kt
│   │   └── PublicRoomsScreen.kt
│   ├── staff/
│   │   ├── StaffViewModel.kt
│   │   └── PublicStaffScreen.kt
│   ├── magisters/
│   │   ├── MagistersViewModel.kt
│   │   └── PublicMagistersScreen.kt
│   ├── profile/
│   │   └── ProfileScreen.kt
│   ├── navigation/
│   │   ├── Screen.kt
│   │   ├── BottomNavItem.kt
│   │   ├── NavGraph.kt
│   │   └── MainScreen.kt
│   ├── common/
│   │   └── components/                  # Componentes reutilizables
│   │       ├── LoadingIndicator.kt
│   │       ├── ErrorMessage.kt
│   │       ├── EmptyState.kt
│   │       ├── AppCard.kt
│   │       ├── AppButton.kt
│   │       ├── AppTextField.kt
│   │       └── EmergencyBanner.kt
│   └── theme/
│       ├── Color.kt
│       ├── Type.kt
│       └── Theme.kt
├── di/                                  # Inyección de dependencias (Hilt)
│   ├── AppModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
├── PostgradoFenApplication.kt
└── MainActivity.kt
```

## 🛠️ Tecnologías Utilizadas

- **Kotlin** - Lenguaje de programación
- **Jetpack Compose** - UI moderna y declarativa
- **Material Design 3** - Sistema de diseño
- **Hilt** - Inyección de dependencias
- **Retrofit** - Cliente HTTP
- **OkHttp** - Interceptores y logging
- **Coroutines & Flow** - Programación asíncrona
- **DataStore** - Persistencia de preferencias
- **Coil** - Carga de imágenes
- **Navigation Compose** - Navegación entre pantallas

## 🎨 Diseño

La aplicación utiliza una paleta de colores personalizada basada en la web de FEN:

- **Primary**: Azul oscuro (#0F172A)
- **Secondary**: Azul brillante (#3B82F6)
- **Accent**: Verde (#10B981)
- **Background**: Gris muy claro (#F8FAFC)

## 🔧 Requisitos Previos

- **Android Studio**: Iguana o superior
- **JDK**: Java 17 o superior ⚠️
- **Android SDK**: API 24+ (Android 7.0) como mínimo
- **Gradle**: 8.10.1

### ⚠️ Configuración Importante de Java

El proyecto requiere **Java 17** para compilar. Si estás usando Java 11, necesitas actualizar:

#### Opción 1: En Android Studio
1. Ve a `File` → `Settings` (o `Android Studio` → `Preferences` en Mac)
2. Navega a `Build, Execution, Deployment` → `Build Tools` → `Gradle`
3. En "Gradle JDK", selecciona Java 17 o superior

#### Opción 2: Variable de entorno
```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17

# Mac/Linux
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
```

#### Opción 3: gradle.properties
Agrega esta línea en `gradle.properties`:
```properties
org.gradle.java.home=C:\\Program Files\\Java\\jdk-17
```

## 📡 Configuración de la API

La aplicación se conecta a la API de Laravel desplegada en:

```
https://webfen-production-e638.up.railway.app/api
```

### Endpoints Utilizados (Fase 1)

#### Autenticación
- `POST /login` - Iniciar sesión
- `GET /user` - Obtener usuario actual (requiere auth)
- `POST /logout` - Cerrar sesión (requiere auth)

#### Endpoints Públicos (sin autenticación)
- `GET /public/events` - Eventos del calendario
- `GET /public/rooms` - Salas disponibles
- `GET /public/staff` - Personal de la facultad
- `GET /public/magisters-with-course-count` - Programas de magíster
- `GET /public/courses/magister/{id}` - Cursos por programa
- `GET /emergencies/active` - Emergencia activa (si existe)

## 🚀 Instalación y Ejecución

1. **Clonar el repositorio** (si aplica)
   ```bash
   git clone <url-del-repositorio>
   cd PostgradoFEN
   ```

2. **Abrir en Android Studio**
   - Abre Android Studio
   - Selecciona "Open an existing Android Studio project"
   - Navega hasta la carpeta del proyecto

3. **Sincronizar dependencias**
   - Android Studio automáticamente sincronizará Gradle
   - Espera a que termine la sincronización

4. **Ejecutar la aplicación**
   - Conecta un dispositivo Android o inicia un emulador
   - Haz clic en el botón "Run" (▶️) o presiona `Shift + F10`

## 📱 Uso de la Aplicación

### Primer Inicio (Sin Login)

Al abrir la aplicación por primera vez, verás:

1. **Pantalla de Inicio**: Con accesos rápidos a:
   - Calendario de eventos
   - Salas disponibles
   - Personal de la facultad
   - Programas de magíster

2. **Navegación Inferior**:
   - **Inicio**: Página principal con accesos rápidos
   - **Calendario**: Ver eventos académicos
   - **Perfil**: Login o información del usuario

3. **Banner de Emergencia**: Si hay una emergencia activa, se mostrará en la parte superior

### Con Login

Para probar con login (si tienes credenciales):

1. Ve a la pestaña "Perfil"
2. Haz clic en "Iniciar Sesión"
3. Ingresa tu email y contraseña
4. Una vez logueado, verás tu información en el perfil

## 🔐 Seguridad

- El token de autenticación se guarda de forma segura en DataStore
- Todas las peticiones autenticadas incluyen automáticamente el Bearer token
- El token persiste entre sesiones
- Si el token es inválido (401), la sesión se cierra automáticamente

## 📋 Próximas Fases

### Fase 2: Dashboard y Reportes Diarios (No implementado aún)
- Dashboard con estadísticas
- Crear/editar reportes diarios
- Indicador de severidad (1-10)
- Visualización de estadísticas

### Fase 3: Incidencias y Admin (No implementado aún)
- Gestión de incidencias
- Funcionalidades de administrador
- Estadísticas avanzadas

## 🐛 Problemas Conocidos

1. **Java 11 vs Java 17**: El proyecto requiere Java 17. Ver sección de configuración arriba.
2. **Primera compilación lenta**: La primera vez que compiles, Gradle descargará todas las dependencias.

## 📞 Contacto / Soporte

Si tienes problemas con la aplicación:

1. Verifica que estás usando Java 17
2. Sincroniza Gradle (`File` → `Sync Project with Gradle Files`)
3. Limpia el proyecto (`Build` → `Clean Project`)
4. Reconstruye el proyecto (`Build` → `Rebuild Project`)

## 📄 Licencia

[Agrega tu licencia aquí]

---

**Desarrollado con ❤️ para Postgrado FEN**

