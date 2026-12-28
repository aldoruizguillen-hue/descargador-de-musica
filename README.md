# SonidoLibre — Descargador y Reproductor de Música para Android

Aplicación nativa de Android desarrollada en **Kotlin** y **Jetpack Compose (Material 3)** para descargar archivos de audio desde enlaces directos o catálogos libres de derechos (Creative Commons / dominio público) y reproducirlos sin conexión.

## Opción rápida sin Android Studio (Compilar APK en la nube con GitHub Actions)

1. Crea un repositorio en GitHub y sube el contenido de esta carpeta `DescargadorMusicaAndroid`.
2. Abre la pestaña **Actions** en tu repositorio y ejecuta **Compilar APK de SonidoLibre**.
3. Al finalizar (~3 minutos), descarga el archivo **SonidoLibre-debug-apk** desde la sección *Artifacts* e instálalo directamente en tu teléfono Android.

### Para firmar un APK de lanzamiento (Release) en la nube
Agrega estos cuatro *Repository Secrets* en **Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64`: tu archivo `.jks` codificado en Base64 (`base64 -w 0 sonidolibre-release.jks`)
- `KEYSTORE_PASSWORD`: contraseña del almacén de claves
- `KEY_ALIAS`: alias de la clave (por ejemplo, `sonidolibre`)
- `KEY_PASSWORD`: contraseña de la clave

## Opción local con Android Studio

1. Abre la carpeta `DescargadorMusicaAndroid` en **Android Studio Ladybug (2024.2+)** con **JDK 17** y **Android SDK 35**.
2. Espera a que Gradle sincronice.
3. Para compilar firmado localmente, usa **Build → Generate Signed App Bundle or APK...** o copia `keystore.properties.example` a `keystore.properties`, completa tus datos y ejecuta `./gradlew assembleRelease`.
