# Protocolo Análisis - Mobile App

📱 **WebView Wrapper** para Android usando Capacitor.

## Descripción

Esta app móvil es un wrapper nativo que carga el sitio web [protocoloanalisis.protocolosidie.pe](https://protocoloanalisis.protocolosidie.pe) en un WebView de Android, añadiendo funcionalidades nativas:

- ✅ Descarga de PDFs con manejo de sesión autenticada
- ✅ Corrección de CSS para sidebar móvil
- ✅ Manejo nativo del botón atrás
- ✅ Soporte para notch/status bar

## Requisitos

- Node.js 18+
- Android Studio
- JDK 17+

## Instalación y Compilación

### 1. Instalar dependencias

```bash
npm install
```

### 2. Sincronizar Capacitor con Android

```bash
npx cap sync android
```

### 3. Compilar APK Debug

```bash
cd android
./gradlew assembleDebug
```

El APK se generará en:
```
android/app/build/outputs/apk/debug/app-debug.apk
```

### 4. Compilar APK Release (Producción)

```bash
cd android
./gradlew assembleRelease
```

## Desarrollo

```bash
# Abrir proyecto en Android Studio
npx cap open android

# Sincronizar cambios después de modificar capacitor.config.json
npx cap sync android
```

## Estructura del Proyecto

```
├── android/                    # Proyecto Android nativo
│   └── app/src/main/java/pe/protocolosidie/app/
│       └── MainActivity.java   # Lógica nativa principal
├── capacitor.config.json       # Configuración de Capacitor
├── package.json                # Dependencias
└── dist/                       # Build de assets
```

## Configuración

La app carga la URL configurada en `capacitor.config.json`:

```json
{
  "server": {
    "url": "https://protocoloanalisis.protocolosidie.pe"
  }
}
```

## Tecnologías

- [Capacitor](https://capacitorjs.com/) - Bridge nativo
- Android WebView - Renderizado web
- Java - Código nativo Android
