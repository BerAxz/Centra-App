# Centra — Plan Técnico de Implementación

> Fase PLANNING completada. Este documento es el plan de referencia para la fase BUILD.

Decisiones tomadas:
- **Paquete:** renombrar `com.focuscolors.app` → `com.centra.app`.
- **Focus UI:** restilizar al tema Centra (light/neutral), preservando 100% la lógica de bloqueo/grayscale.

---

## A. Diagnóstico del estado actual

### 1. Arquitectura actual
- Monolito simple: 6 archivos Kotlin en `com.focuscolors.app` + 3 de tema.
- Sin capas (`data/domain/presentation`), sin ViewModels, sin repositorios, sin navegación declarativa, sin DI.
- `MainActivity` mezcla lógica de negocio + UI (toggle grayscale, toggle study mode, checks de permisos, `setContent`).
- Comunicación entre pantallas vía `Intent` (`startActivity`), no Navigation Compose.
- `AppUtils` y `AppPreferences` son `object` (singletons) con acceso a `Context`.

### 2. Dependencias actuales
| Categoría | Detalle |
|---|---|
| Kotlin | 2.1.0 |
| AGP / Gradle | 8.7.3 / 8.10.2 |
| Compose | BOM 2025.06.01, Material3, icons-extended |
| AndroidX | core-ktx 1.16.0, lifecycle-runtime-ktx 2.9.1, activity-compose 1.10.1 |
| Test | junit 4.13.2, androidx junit, espresso, compose-ui-test (declaradas, sin tests) |
| SDK | minSdk 26, compile/target 35, JVM 11 |

Faltan (a añadir en fases posteriores): Room, DataStore, Navigation Compose, lifecycle-viewmodel-compose, KSP, kotlinx-coroutines-android (explícito).

### 3. Sistema de persistencia actual
- Solo `SharedPreferences` en `AppPreferences.kt`: archivo `"focus_colors_prefs"` con `blocked_apps` (`Set<String>`) y `study_mode_active` (`Boolean`).

### 4. Arquitectura de FocusColors (subsistema estable)
- `MainActivity` → toggles grayscale (`Settings.Secure.putString`) y Modo Estudio; abre `AppListActivity`.
- `AppListActivity` → listado/guardado de apps bloqueadas (Compose).
- `BlockerOverlayActivity` → overlay de bloqueo con `goHome()` + `killBlockedApp()`; intercepta `onBackPressed` y `onUserLeaveHint`.
- `BlockerService` → `ForegroundService` (`specialUse`) con `Handler` + polling (`monitorRunnable` ~200ms, `persistentCheckRunnable` 1s); detecta app foreground con `UsageEvents`; excluye `packageName` y launchers; lanza overlay.
- `AppUtils` → `getInstalledUserApps()` y `getForegroundApp()`.
- `AppPreferences` → `SharedPreferences`.

### 5. Puntos que deben permanecer intactos
1. `BlockerService` — polling, exclusiones, `launchBlocker`, `goHome`, `killBackgroundApp`, `START_STICKY`, canal de notificación, `startForeground`.
2. `BlockerOverlayActivity` — `goHome`/`killBlockedApp`, `onBackPressed`, `onUserLeaveHint`, flags de intent, `taskAffinity`, `excludeFromRecents`.
3. `AppUtils.getForegroundApp()` — mecanismo `UsageEvents` exacto.
4. `AppUtils.getInstalledUserApps()` — lógica de listado.
5. `AppPreferences` — claves y tipo de datos.
6. Mecanismo grayscale vía `Settings.Secure` — no sustituir.
7. Todos los permisos del manifest.

### 6. Riesgos de introducir Room
- KSP + Kotlin 2.1.0 → KSP `2.1.0-1.0.29`.
- Room `2.6.1` (estable, KSP, `@Upsert`).
- `exportSchema = true` + `room.schemaLocation` desde el inicio.
- Fechas: `String` ISO para `LocalDate`/`LocalTime`.
- Foreign keys `ON DELETE CASCADE` solo para hijos; nunca cascada a hábitos/eventos ajenos.

### 7. Riesgos de cambiar navegación
- `BlockerService` y `BlockerOverlayActivity` siguen siendo componentes Android reales.
- `AppListActivity` se mantiene como Activity independiente invocada por `Intent`.
- `MainActivity` sigue siendo launcher y host del NavHost.

### 8. Riesgos para BlockerService
- Hardcode `"com.focuscolors.app"` en `BlockerService.kt:50` y `MainActivity.kt:72` — actualizar al renombrar.

### 9. Riesgos para WRITE_SECURE_SETTINGS
- Grant ligado a applicationId; re-ejecutar: `adb shell pm grant com.centra.app android.permission.WRITE_SECURE_SETTINGS`.
- Actualizar toast de error y README.

### 10. Estrategia de migración
1. Fase 0 (auditoría) — completada.
2. Fase 1 (Foundation) — renombrado + NavHost + tema Centra + Focus a destino. Verificar regresión antes de continuar.
3. Fases 2-9 — capas (Room → Categorías → Hábitos → Eventos → Calendario → Lista → Notificaciones → Pomodoro).
4. Fase 10 (Focus Integration) — checklist de regresión.
5. Fases 11-12 — UX + testing final.

Dependencias a añadir (libs.versions.toml):
- KSP `2.1.0-1.0.29`
- Room runtime/ktx/compiler `2.6.1`
- DataStore preferences `1.1.1`
- navigation-compose `2.8.5`
- lifecycle-viewmodel-compose `2.9.1`
- kotlinx-coroutines-android `1.9.0`

---

## B. Plan por fases

### Fase 1 — Foundation
1. Renombrar `com/focuscolors/app` → `com/centra/app`.
2. `namespace`/`applicationId` → `com.centra.app`.
3. `AndroidManifest.xml`: rutas + `taskAffinity="com.centra.app.blocker"`.
4. `strings.xml` (app_name = "Centra") y `themes.xml`.
5. Hardcodes: `BlockerService.kt:50`, `MainActivity.kt:72`.
6. Tema Centra (light/neutral).
7. Estructura de paquetes.
8. `MainActivity` → NavHost + BottomNav (Agenda/Pomodoro/Focus); Agenda default.
9. Lógica Focus a `feature/focus/` con `FocusViewModel` (restyle visual, lógica idéntica).
10. Mover focus files sin cambios de lógica.
Verificar: `./gradlew assembleDebug` + checklist Focus.

### Fase 2 — Room
1. Dependencias Room + KSP + `ksp` arg schemaLocation.
2. Entidades: `Habit`, `HabitCategory`, `HabitSchedule`, `HabitCompletion`, `FixedEvent`, `FixedEventSchedule`.
3. DAOs + `@Transaction`.
4. `CentraDatabase` con FK, índices, unique `HabitCompletion(habitId, date)`.
5. Repositorios + `AppContainer`.
6. TypeConverters `String` ISO.
7. Tests DAO in-memory + migración.
8. Semilla de categorías (Fase 3).

### Fase 3 — Categories
1. 7 categorías por defecto (`isDefault=true`).
2. CRUD custom; no borrar defaults.
3. Borrado seguro (reasignar a `Otros`).
4. `CategoryRepository` + `CategoryViewModel` + pantalla.
5. Tests.

### Fase 4 — Habits
1. Lógica de dominio sobre entidades de Fase 2.
2. Formulario con validación + prefill.
3. `HabitCompletion` por fecha.
4. Eliminación sin afectar datos ajenos.
5. `HabitRepository` + `HabitViewModel`.
6. Tests (scheduling, completion, validación).

### Fase 5 — Fixed Events
1. `FixedEvent` + `FixedEventSchedule` CRUD (sin completion).
2. Formulario similar a hábitos.
3. `EventRepository` + `EventViewModel`.
4. Tests.

### Fase 6 — Calendar
1. Vista semanal L-D; semana actual; énfasis día actual; centrar día actual.
2. Scroll horizontal (días) + vertical (horas).
3. Calcular ocurrencias → `CalendarItem(type, title, start, end, category, completed)`.
4. Tap slot vacío → añadir hábito/evento con prefill.
5. Tap bloque → hábito: completar/editar/eliminar/cancelar; evento: editar/eliminar/cancelar.
6. Feedback sutil de completado.
7. `AgendaViewModel` + `CalendarMapper`.
8. Tests de mapeo.

### Fase 7 — List View
1. Overflow: calendario/lista.
2. Lista agrupada por día, cronológica, énfasis día actual.
3. Mismo `CalendarItem`.

### Fase 8 — Notifications
1. Lead time (0/5/10/15/30/60) + deshabilitar.
2. `AlarmManager` + `BroadcastReceiver` (no coroutines UI).
3. `POST_NOTIFICATIONS` runtime (13+).
4. Reprogramar en CRUD.
5. Tests.

### Fase 9 — Pomodoro
1. Config en DataStore.
2. Automático/Manual; máquina de estados.
3. Timestamps (`targetTime - now`), no decremento.
4. Precisión background + sonido/vibración/notificación.
5. UI circular + tiempo + fase + controles.
6. `PomodoroViewModel` + `PomodoroEngine`.
7. Tests.

### Fase 10 — Focus Integration
1. Consolidar destino Focus; checklist `docs/focus-module.md` (10 puntos).
2. No tocar lógica de bloqueo/grayscale/permisos.

### Fase 11 — UX Refinement
1. Tema Centra consistente.
2. Restyle final Focus.
3. Tipografía, espaciado, estados vacíos, accesibilidad, énfasis día actual.

### Fase 12 — Testing
1. Unit: repositorios, ViewModels, DAOs, scheduling, completion, calendar mapping, Pomodoro state.
2. Instrumentado/regresión: persistencia, Focus, permisos, FGS.
3. `./gradlew test` + `./gradlew assembleDebug`.

---

## C. Decisiones pendientes de confirmar (no bloqueantes)

1. Versión exacta de Room (2.6.1 vs 2.7.x) y KSP 2.1.0-1.0.29.
2. Fechas: `String` ISO (propuesto).
3. Notificaciones: `AlarmManager` + `BroadcastReceiver` (propuesto).
4. DI: contenedor manual `AppContainer` (propuesto); Hilt solo si aporta valor real.
