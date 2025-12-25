# Protocolo Análisis - Mobile App

📱 **WebView Wrapper** para Android usando Capacitor.

## Descripción

Esta app móvil es un wrapper nativo que carga el sitio web [protocoloanalisis.protocolosidie.pe](https://protocoloanalisis.protocolosidie.pe) en un WebView de Android, añadiendo funcionalidades nativas:

- ✅ Descarga de PDFs con manejo de sesión autenticada
- ✅ Corrección de CSS para sidebar móvil
- ✅ Manejo nativo del botón atrás
- ✅ Soporte para notch/status bar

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

## Requisitos

- Node.js 18+
- Android Studio
- JDK 17+

## Desarrollo

```bash
# Instalar dependencias
npm install

# Abrir en Android Studio
npx cap open android

# Sincronizar cambios
npx cap sync android
```

## Build APK

1. Abrir el proyecto en Android Studio
2. Build > Build Bundle(s) / APK(s) > Build APK(s)

## Tecnologías

- [Capacitor](https://capacitorjs.com/) - Bridge nativo
- Android WebView - Renderizado web
- Java - Código nativo Android
