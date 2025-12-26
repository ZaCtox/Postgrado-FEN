# 📸 Guía para Subir Imágenes a la App

## 📁 Estructura de Directorios

Las imágenes deben colocarse en los siguientes directorios según su resolución:

```
app/src/main/res/
├── drawable/           # Imágenes base (72 DPI)
├── drawable-hdpi/      # Imágenes alta densidad (240 DPI)
├── drawable-xhdpi/     # Imágenes extra alta densidad (320 DPI)
├── drawable-xxhdpi/    # Imágenes extra extra alta densidad (480 DPI)
└── drawable-xxxhdpi/   # Imágenes extra extra extra alta densidad (640 DPI)
```

## 🖼️ Imágenes Necesarias

### 1. Logo FEN
- **Archivo:** `fen_logo.png`
- **Tamaños recomendados:**
  - `drawable/`: 72x72 px
  - `drawable-hdpi/`: 144x144 px
  - `drawable-xhdpi/`: 192x192 px
  - `drawable-xxhdpi/`: 288x288 px
  - `drawable-xxxhdpi/`: 384x384 px

### 2. Iconos de la App
- **Archivo:** `app_icon.png`
- **Tamaños recomendados:**
  - `drawable/`: 48x48 px
  - `drawable-hdpi/`: 72x72 px
  - `drawable-xhdpi/`: 96x96 px
  - `drawable-xxhdpi/`: 144x144 px
  - `drawable-xxxhdpi/`: 192x192 px

### 3. Imágenes de Fondo
- **Archivo:** `background_login.png`
- **Tamaños recomendados:**
  - `drawable/`: 360x640 px
  - `drawable-hdpi/`: 720x1280 px
  - `drawable-xhdpi/`: 960x1706 px
  - `drawable-xxhdpi/`: 1440x2560 px
  - `drawable-xxxhdpi/`: 1920x3413 px

## 📋 Instrucciones de Subida

### Paso 1: Preparar las Imágenes
1. **Formato:** Usar PNG con transparencia
2. **Calidad:** Máxima calidad sin compresión excesiva
3. **Nombres:** Usar nombres en minúsculas con guiones bajos

### Paso 2: Subir a los Directorios
1. Copiar cada imagen a su directorio correspondiente
2. Mantener el mismo nombre en todos los directorios
3. Verificar que las imágenes se vean bien en diferentes densidades

### Paso 3: Verificar en la App
1. Compilar la app: `.\gradlew.bat assembleDebug`
2. Instalar en el dispositivo
3. Verificar que las imágenes se muestren correctamente

## 🎨 Especificaciones Técnicas

### Logo FEN
- **Colores:** Púrpura (#2E1065) y Naranja (#FF6B35)
- **Fondo:** Transparente
- **Estilo:** Vectorial o PNG de alta calidad

### Iconos
- **Estilo:** Material Design
- **Fondo:** Transparente
- **Colores:** Según el tema (oscuro/claro)

### Imágenes de Fondo
- **Estilo:** Sutil, no debe interferir con el texto
- **Colores:** Tonos neutros o colores FEN
- **Opacidad:** 0.1-0.3 para no interferir con el contenido

## 🔧 Uso en el Código

Las imágenes se referencian en el código así:

```kotlin
// En Compose
Image(
    painter = painterResource(R.drawable.fen_logo),
    contentDescription = "Logo FEN"
)

// En XML
<ImageView
    android:src="@drawable/fen_logo"
    android:contentDescription="Logo FEN" />
```

## ⚠️ Notas Importantes

1. **Nombres de archivo:** Solo usar letras minúsculas, números y guiones bajos
2. **Tamaños:** Respetar las proporciones en todos los tamaños
3. **Optimización:** Comprimir las imágenes sin perder calidad
4. **Pruebas:** Probar en diferentes dispositivos y densidades de pantalla

## 📱 Dispositivos de Prueba Recomendados

- **Teléfono pequeño:** 320x568 px (iPhone 5)
- **Teléfono medio:** 375x667 px (iPhone 6/7/8)
- **Teléfono grande:** 414x896 px (iPhone 11)
- **Tablet:** 768x1024 px (iPad)

¡Sube las imágenes y la app se verá profesional! 🚀
