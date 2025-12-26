# 📱 Postgrado FEN - Aplicación Android

Aplicación Android nativa desarrollada con Kotlin y Jetpack Compose para el sistema de gestión del Postgrado de la Facultad de Economía y Negocios (FEN) de la Universidad de Talca.

## 📋 Tabla de Contenidos

- [Descripción](#-descripción)
- [Características](#-características)
- [Tecnologías](#-tecnologías)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación](#-instalación)
- [Configuración](#-configuración)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Arquitectura](#-arquitectura)
- [API y Endpoints](#-api-y-endpoints)
- [Uso de la Aplicación](#-uso-de-la-aplicación)
- [Desarrollo](#-desarrollo)
- [Documentación Adicional](#-documentación-adicional)

## 🎯 Descripción

Postgrado FEN es una aplicación móvil diseñada para gestionar y acceder a información relacionada con los programas de postgrado de la Facultad de Economía y Negocios. La aplicación permite a estudiantes, profesores y personal administrativo acceder a información académica, gestionar recursos y realizar seguimiento de actividades.

## ✨ Características

### 🔐 Autenticación y Usuarios
- Sistema de login con email y contraseña
- Gestión de sesión persistente con DataStore
- Perfil de usuario personalizado
- Gestión de usuarios (administradores)

### 📅 Calendario y Eventos
- Visualización de eventos académicos
- Calendario interactivo
- Filtros por fecha y tipo de evento

### 🏢 Recursos y Salas
- Listado de salas disponibles
- Información detallada de equipamiento
- Gestión de salas (administradores)
- Reservas y disponibilidad

### 👥 Personal y Staff
- Directorio del personal de la facultad
- Información de contacto
- Gestión de personal (administradores)

### 📚 Programas y Cursos
- Listado de programas de magíster
- Información de cursos por programa
- Detalles de cursos
- Gestión de módulos

### 📊 Dashboard y Reportes
- Dashboard con estadísticas
- Reportes diarios
- Indicadores de severidad
- Visualización de datos

### 🚨 Emergencias y Novedades
- Sistema de alertas de emergencia
- Banner de emergencias activas
- Gestión de novedades
- Notificaciones importantes

### ⚠️ Incidencias
- Registro de incidencias
- Seguimiento de incidencias
- Gestión completa (CRUD)

### 📝 Informes y Clases
- Generación de informes
- Gestión de clases
- Asistencia y seguimiento

### 📈 Analytics
- Estadísticas y análisis
- Visualización de datos
- Reportes avanzados

## 🛠️ Tecnologías

### Lenguaje y Framework
- **Kotlin** 2.0.21 - Lenguaje de programación
- **Jetpack Compose** - UI moderna y declarativa
- **Material Design 3** - Sistema de diseño

### Arquitectura y Patrones
- **MVVM** (Model-View-ViewModel) - Arquitectura de la aplicación
- **Clean Architecture** - Separación de capas
- **Repository Pattern** - Gestión de datos

### Inyección de Dependencias
- **Hilt** 2.52 - Inyección de dependencias

### Networking
- **Retrofit** 2.11.0 - Cliente HTTP
- **OkHttp** 4.12.0 - Interceptores y logging
- **Gson** - Serialización JSON

### Persistencia de Datos
- **Room** 2.6.1 - Base de datos local
- **DataStore** 1.1.1 - Preferencias del usuario

### Programación Asíncrona
- **Coroutines** 1.9.0 - Programación asíncrona
- **Flow** - Flujos de datos reactivos

### Utilidades
- **Coil** 2.7.0 - Carga de imágenes
- **Navigation Compose** 2.8.3 - Navegación entre pantallas
- **KSP** - Procesamiento de anotaciones

## 📋 Requisitos Previos

### Software Necesario
- **Android Studio** Iguana o superior
- **JDK 17** o superior ⚠️ (Requerido)
- **Android SDK** API 24+ (Android 7.0) como mínimo
- **Gradle** 8.10.1

### Configuración de Java

El proyecto requiere **Java 17** para compilar. Si estás usando Java 11 o anterior, necesitas actualizar:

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

## 🚀 Instalación

### 1. Clonar el Repositorio

```bash
git clone <url-del-repositorio>
cd PostgradoFEN
```

### 2. Abrir en Android Studio

1. Abre Android Studio
2. Selecciona "Open an existing Android Studio project"
3. Navega hasta la carpeta del proyecto y selecciónala

### 3. Sincronizar Dependencias

Android Studio automáticamente sincronizará Gradle al abrir el proyecto. Si no lo hace:

1. Haz clic en `File` → `Sync Project with Gradle Files`
2. Espera a que termine la sincronización

### 4. Configurar el Proyecto

Asegúrate de tener configurado:
- ✅ Java 17 en Gradle settings
- ✅ Android SDK actualizado
- ✅ Permisos de Internet en el dispositivo/emulador

### 5. Ejecutar la Aplicación

1. Conecta un dispositivo Android o inicia un emulador
2. Haz clic en el botón "Run" (▶️) o presiona `Shift + F10`
3. Espera a que la aplicación se compile e instale

## ⚙️ Configuración

### Configuración de la API

La aplicación se conecta a la API de Laravel. La URL base está configurada en:

```
app/src/main/java/com/example/postgradofen/di/NetworkModule.kt
```

URL base actual:
```
https://webfen-production-e638.up.railway.app/api
```

Para cambiar la URL de la API, modifica el archivo `NetworkModule.kt`:

```kotlin
private const val BASE_URL = "https://tu-api-url.com/api"
```

### Permisos

La aplicación requiere los siguientes permisos (ya configurados en `AndroidManifest.xml`):
- `INTERNET` - Para realizar peticiones HTTP
- `ACCESS_NETWORK_STATE` - Para verificar conectividad

## 📁 Estructura del Proyecto

```
PostgradoFEN/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/postgradofen/
│   │   │   │   ├── data/                    # Capa de datos
│   │   │   │   │   ├── local/               # Persistencia local
│   │   │   │   │   ├── remote/              # API y networking
│   │   │   │   │   │   ├── api/             # Servicios API
│   │   │   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   │   │   └── AuthInterceptor.kt
│   │   │   │   │   └── repository/          # Implementaciones de repositorios
│   │   │   │   ├── domain/                  # Capa de dominio
│   │   │   │   │   ├── model/               # Modelos de dominio
│   │   │   │   │   ├── repository/          # Interfaces de repositorios
│   │   │   │   │   └── util/                # Utilidades
│   │   │   │   ├── presentation/            # Capa de presentación
│   │   │   │   │   ├── auth/                # Autenticación
│   │   │   │   │   ├── calendar/            # Calendario
│   │   │   │   │   ├── dashboard/           # Dashboard
│   │   │   │   │   ├── dailyreports/        # Reportes diarios
│   │   │   │   │   ├── emergencies/         # Emergencias
│   │   │   │   │   ├── incidents/           # Incidencias
│   │   │   │   │   ├── rooms/               # Salas
│   │   │   │   │   ├── staff/               # Personal
│   │   │   │   │   ├── magisters/           # Programas
│   │   │   │   │   ├── courses/             # Cursos
│   │   │   │   │   ├── informes/            # Informes
│   │   │   │   │   ├── clases/              # Clases
│   │   │   │   │   ├── novedades/           # Novedades
│   │   │   │   │   ├── analytics/           # Analytics
│   │   │   │   │   ├── navigation/          # Navegación
│   │   │   │   │   ├── common/              # Componentes comunes
│   │   │   │   │   └── theme/               # Tema y estilos
│   │   │   │   ├── di/                      # Inyección de dependencias
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── PostgradoFenApplication.kt
│   │   │   ├── res/                         # Recursos (imágenes, layouts, etc.)
│   │   │   └── AndroidManifest.xml
│   │   └── test/                            # Tests
│   └── build.gradle.kts
├── docs/                                     # Documentación adicional
├── gradle/
│   └── libs.versions.toml                   # Versiones de dependencias
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 🏗️ Arquitectura

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)** con **Clean Architecture**, organizada en tres capas principales:

### Capa de Presentación (`presentation/`)
- **Screens**: Pantallas de la UI (Jetpack Compose)
- **ViewModels**: Lógica de presentación y estado
- **Components**: Componentes reutilizables de UI
- **Navigation**: Configuración de navegación

### Capa de Dominio (`domain/`)
- **Models**: Modelos de negocio puros
- **Repository Interfaces**: Contratos de repositorios
- **Use Cases**: Lógica de negocio (si aplica)

### Capa de Datos (`data/`)
- **Remote**: Servicios API y DTOs
- **Local**: Persistencia local (Room, DataStore)
- **Repository Implementations**: Implementaciones concretas

### Flujo de Datos

```
UI (Compose) → ViewModel → Repository → API/Local DB
                ↓
            State (Flow)
                ↓
            UI Updates
```

## 🌐 API y Endpoints

### Base URL
```
https://webfen-production-e638.up.railway.app/api
```

### Endpoints Principales

#### Autenticación
- `POST /login` - Iniciar sesión
- `GET /user` - Obtener usuario actual
- `POST /logout` - Cerrar sesión

#### Endpoints Públicos
- `GET /public/events` - Eventos del calendario
- `GET /public/rooms` - Salas disponibles
- `GET /public/staff` - Personal de la facultad
- `GET /public/magisters-with-course-count` - Programas de magíster
- `GET /public/courses/magister/{id}` - Cursos por programa
- `GET /emergencies/active` - Emergencia activa

#### Endpoints Autenticados
- `GET /dashboard/stats` - Estadísticas del dashboard
- `POST /daily-reports` - Crear reporte diario
- `GET /incidents` - Listar incidencias
- `POST /incidents` - Crear incidencia
- Y muchos más...

### Autenticación

Todas las peticiones autenticadas requieren un Bearer token en el header:
```
Authorization: Bearer {token}
```

El token se guarda automáticamente después del login y se incluye en todas las peticiones mediante `AuthInterceptor`.

## 📱 Uso de la Aplicación

### Primer Inicio

1. Al abrir la aplicación, verás la pantalla de inicio con accesos rápidos
2. Puedes navegar por las diferentes secciones usando la barra de navegación inferior
3. Para acceder a funcionalidades autenticadas, ve a "Perfil" y haz login

### Navegación

La aplicación cuenta con:
- **Bottom Navigation**: Navegación principal entre secciones
- **Navigation Drawer**: Menú lateral (si está habilitado)
- **Navegación entre pantallas**: Navegación fluida entre detalles y listas

### Funcionalidades por Rol

#### Usuario Público
- Ver calendario de eventos
- Ver salas disponibles
- Ver personal de la facultad
- Ver programas de magíster
- Ver cursos

#### Usuario Autenticado
- Todas las funcionalidades públicas
- Dashboard personalizado
- Crear reportes diarios
- Ver y crear incidencias
- Ver informes

#### Administrador
- Todas las funcionalidades anteriores
- Gestión completa de recursos (CRUD)
- Gestión de usuarios
- Gestión de emergencias y novedades
- Analytics avanzados

## 💻 Desarrollo

### Compilar el Proyecto

```bash
# Limpiar el proyecto
./gradlew clean

# Compilar
./gradlew build

# Ejecutar tests
./gradlew test
```

### Estructura de Commits

Se recomienda seguir convenciones de commits:
- `feat:` Nueva funcionalidad
- `fix:` Corrección de bugs
- `docs:` Documentación
- `style:` Formato de código
- `refactor:` Refactorización
- `test:` Tests
- `chore:` Tareas de mantenimiento

### Agregar una Nueva Pantalla

1. Crear el ViewModel en `presentation/{feature}/`
2. Crear la Screen en `presentation/{feature}/`
3. Agregar la ruta en `presentation/navigation/NavGraph.kt`
4. Agregar el repositorio si es necesario
5. Configurar la inyección de dependencias en `di/`

### Tema y Estilos

El tema de la aplicación está definido en:
- `presentation/theme/Color.kt` - Colores
- `presentation/theme/Type.kt` - Tipografía
- `presentation/theme/Theme.kt` - Tema principal

## 📚 Documentación Adicional

En la carpeta `docs/` encontrarás documentación detallada:

- `README.md` - Documentación técnica detallada
- `ESTADO_ACTUAL.md` - Estado actual de la aplicación
- `IMPLEMENTACION_FASE_1A.md` - Detalles de implementación
- `MEJORAS_CALENDARIO_COMPLETAS.md` - Mejoras del calendario
- `OPTIMIZACIONES_RENDIMIENTO.md` - Optimizaciones realizadas
- Y más...

## 🐛 Solución de Problemas

### Error: "Unsupported class file major version"
**Solución**: Asegúrate de estar usando Java 17. Ver sección de [Configuración de Java](#configuración-de-java).

### Error: "Failed to resolve dependency"
**Solución**: 
1. Sincroniza Gradle: `File` → `Sync Project with Gradle Files`
2. Limpia el proyecto: `Build` → `Clean Project`
3. Reconstruye: `Build` → `Rebuild Project`

### La aplicación no se conecta a la API
**Solución**:
1. Verifica tu conexión a Internet
2. Verifica que la URL de la API sea correcta
3. Revisa los logs en Logcat para ver errores específicos

### Error 401 (Unauthorized)
**Solución**: 
- El token de autenticación ha expirado o es inválido
- Cierra sesión y vuelve a iniciar sesión

## 📄 Licencia

[Agregar información de licencia aquí]

## 👥 Contribuidores

[Agregar información de contribuidores aquí]

## 📞 Contacto y Soporte

Para reportar problemas o sugerencias:
- [Crear un issue en el repositorio]
- [Contacto del equipo de desarrollo]

---

**Desarrollado con ❤️ para Postgrado FEN - Universidad de Talca**

