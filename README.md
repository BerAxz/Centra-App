# 🎯 FocusColors

> **Toma el control de tu atención. Estudia más, distráete menos.**

FocusColors es una aplicación Android que te ayuda a mantener el foco durante sesiones de estudio o trabajo, a través de dos herramientas poderosas: eliminar los colores de la pantalla y bloquear las apps que más te distraen.

---

## ✨ Funcionalidades

### ⚫ Modo Blanco y Negro
Convierte toda la pantalla del teléfono a escala de grises con un solo toque.

- Las pantallas en color son visualmente estimulantes y generan más ganas de usarlas
- El modo blanco y negro hace el teléfono aburrido a propósito, reduciendo el tiempo que pasas en redes sociales y otras apps
- Se activa y desactiva instantáneamente desde la app
- Afecta a **todo el sistema** (no solo a las apps abiertas)

### 📚 Modo Estudio
Bloquea las apps que tú elijas. Cuando intentas abrirlas, en lugar de entrar aparece una pantalla de bloqueo.

- Tú decides qué apps bloquear desde la sección **"Elegir apps a bloquear"**
- Puedes buscar apps por nombre en la lista
- El bloqueo es activo y en tiempo real: el servicio revisa cada 500ms qué app está en primer plano
- Al intentar abrir una app bloqueada, aparece una pantalla con el mensaje **"App Bloqueada"** y un mensaje motivacional
- El botón de atrás del sistema **no puede esquivar el bloqueo**: siempre redirige al home

---

## 📱 Capturas de pantalla

| Pantalla principal | Selector de apps | Pantalla de bloqueo |
|---|---|---|
| Botones para activar B&N y Modo Estudio | Lista con búsqueda y checkboxes | Pantalla que aparece al abrir app bloqueada |

---

## 🏗️ Arquitectura

```
app/src/main/kotlin/com/focuscolors/app/
│
├── MainActivity.kt           # Pantalla principal con los dos modos
├── AppListActivity.kt        # Selector de apps a bloquear
├── BlockerOverlayActivity.kt # Pantalla de bloqueo (aparece sobre apps bloqueadas)
├── BlockerService.kt         # Servicio en segundo plano que monitorea apps activas
├── AppUtils.kt               # Detectar app en primer plano + listar apps instaladas
├── AppPreferences.kt         # Persistencia local (apps bloqueadas, estado del modo)
└── ui/theme/
    ├── Color.kt
    ├── Theme.kt
    └── Type.kt
```

### Stack tecnológico
- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Build:** Gradle con Kotlin DSL (`build.gradle.kts`)
- **Detección de apps:** `UsageEvents` API (tiempo real)
- **Servicio de bloqueo:** `ForegroundService` con `Handler` + polling cada 500ms
- **Persistencia:** `SharedPreferences`
- **SDK mínimo:** Android 8.0 (API 26)
- **SDK objetivo:** Android 15 (API 35)

---

## 🔐 Permisos requeridos

| Permiso | Para qué se usa | Cómo otorgarlo |
|---|---|---|
| `WRITE_SECURE_SETTINGS` | Activar escala de grises en todo el sistema | Requiere ADB (ver abajo) |
| `PACKAGE_USAGE_STATS` | Detectar qué app está en primer plano | Manualmente en Ajustes > Acceso de uso |
| `SYSTEM_ALERT_WINDOW` | Mostrar la pantalla de bloqueo sobre otras apps | Manualmente en Ajustes |
| `QUERY_ALL_PACKAGES` | Ver todas las apps instaladas en la lista | Automático al instalar |
| `FOREGROUND_SERVICE` | Mantener el servicio de bloqueo activo | Automático al instalar |
| `POST_NOTIFICATIONS` | Mostrar la notificación "Modo Estudio activo" | Se solicita en tiempo de ejecución |

---

## 🚀 Instalación y compilación

### Requisitos previos
- **Java 11+** (el proyecto usa Java 21 OpenJDK)
- **Android SDK** con `build-tools 34` y `platform-android-35`
- **ADB** disponible en el PATH (incluido en `platform-tools`)
- Dispositivo Android con **depuración USB activada**

### Compilar desde terminal

```bash
# 1. Clonar / navegar al proyecto
cd /ruta/a/AppFocusColors

# 2. Compilar el APK de debug
./gradlew assembleDebug

# El APK queda en:
# app/build/outputs/apk/debug/app-debug.apk
```

### Instalar en dispositivo

```bash
# Instalar APK
adb install -r app/build/outputs/apk/debug/app-debug.apk

# ⚠️ PASO OBLIGATORIO: otorgar permiso de escala de grises
# Este permiso NO se puede dar desde la interfaz, requiere ADB una sola vez
adb shell pm grant com.focuscolors.app android.permission.WRITE_SECURE_SETTINGS

# Lanzar la app
adb shell am start -n com.focuscolors.app/.MainActivity
```

### Compilar e instalar en un solo comando

```bash
ANDROID_HOME=/ruta/a/Android/Sdk ./gradlew assembleDebug && \
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## ⚙️ Configuración inicial (primera vez)

Después de instalar, sigue estos pasos en orden:

1. **Permiso de escala de grises** → ejecutar el comando ADB de arriba (solo una vez)
2. **Permiso de uso de apps** → abre FocusColors → toca "Activar Modo Estudio" → te llevará a *Ajustes > Acceso de uso* → actívalo para FocusColors
3. **Seleccionar apps a bloquear** → toca "Elegir apps a bloquear" → selecciona las apps → Guardar
4. **Activar Modo Estudio** → listo 🎓

---

## 🗺️ Roadmap

- [x] Modo Blanco y Negro (escala de grises del sistema)
- [x] Modo Estudio con bloqueo de apps seleccionadas
- [x] Lista de apps instaladas con búsqueda
- [x] Servicio en background con detección en tiempo real
- [x] Pantalla de bloqueo con mensaje motivacional
- [ ] Temporizador Pomodoro integrado
- [ ] Programar horarios de estudio (bloqueo automático a ciertas horas)
- [ ] Estadísticas de uso y sesiones completadas
- [ ] Contraseña o PIN para desactivar el Modo Estudio
- [ ] Widget en pantalla de inicio

---

## ⚠️ Notas importantes

> **WRITE_SECURE_SETTINGS** es un permiso de nivel de firma/sistema. No puede otorgarse desde la Play Store. Es necesario ejecutar el comando ADB **una única vez** después de instalar la app. El permiso persiste aunque desconectes el cable, pero se pierde si desinstalas la app.

> El **Modo Estudio** no es un bloqueo a nivel de sistema operativo. Un usuario muy determinado podría desinstalarlo o usar ADB para saltarlo. Está diseñado como una barrera de fricción psicológica, no como control parental.

---

## 📄 Licencia

Este proyecto es de uso personal. Todos los derechos reservados.
