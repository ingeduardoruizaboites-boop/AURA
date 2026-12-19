# ADR-0009 — :app con MediaController y mínimo viable (11B1 + 11B2)

- **Fecha:** 2026-12-19
- **Estado:** Aprobado por Eduardo (delegación 2026-12-19)
- **Decisores:** Eduardo, R2 (Arquitecto), R3 (Kotlin/Compose), R4 (Playback/MediaSession)

## Contexto

`MainActivity` necesita reproducir música usando `:core:playback`. Dos problemas:

1. **`PlaybackControllerImpl(player: Player)`** requiere un `Player` (Media3). El `ExoPlayer` real vive dentro de `AuraMediaSessionService`. Sin acceso al service, `MainActivity` no tiene `ExoPlayer`.
2. **`:app` es esqueleto sin código.** `dependencies {}` vacío, sin MainActivity, sin Compose configurado. Todo debe añadirse.

Necesitamos decidir:
- Cómo `MainActivity` accede al playback (`MediaController` vs `PlaybackControllerImpl` vs bind directo)
- Alcance de la app (ViewModel/Compose/permisos/UI) en 11B1 vs 11B2
- Estrategia de instalación del APK en dispositivo (Codespace → sideload)

## Decisión — MediaController (cliente Media3)

`MainActivity` crea un `MediaController` (cliente Media3) conectado al `AuraMediaSessionService`. `MediaController` implementa `Player`. Se construye:

    val sessionToken = SessionToken(context, ComponentName(context, AuraMediaSessionService::class.java))
    val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

Una vez conectado, `PlaybackControllerImpl(mediaController)` funciona porque `MediaController` es un `Player`. `MainActivity` puede:
- Llamar `setQueue(tracks, index)` + `play()` (a través de `PlaybackController`)
- Ver el estado del player (playing/paused/currentItem) via `mediaController.isPlaying` / `MediaController.Listener`

**Alternativas descartadas:**
- `PlaybackControllerImpl` directo: no viable (no hay acceso a `ExoPlayer` del service)
- Bind directo al service con método `getPlayer()`: requiere modificar el service, no idiomático

**Momento de aplicación:** ADR-0009 se aplica en 11B2 (cuando se integra reproducción). En 11B1 (solo lista, sin reproducción) NO se usa `MediaController` aún — se construye el esqueleto de :app.

## Decisión — Alcance 11B1 vs 11B2

**11B1 (esta sesión):** `:app` ejecutable con lista de biblioteca. **Sin reproducción todavía.**
- `app/build.gradle.kts`: deps Compose (activity-compose, compose-bom, material3, lifecycle-runtime-ktx) + `implementation(project(":core:data"))` + `implementation(project(":core:media"))`. NO `:core:playback` aún (se añade en 11B2).
- `AndroidManifest.xml`: `<activity android:name=".MainActivity" android:exported="true">` con intent-filter MAIN/LAUNCHER.
- `MainActivity.kt`: `ComponentActivity` + Compose. `setContent { AppRoot() }`.
  - `AppRoot`: `LazyColumn` con títulos + artistas. Botón "Escanear" arriba.
  - Permiso runtime via `ActivityResultContracts.RequestPermission`: `READ_MEDIA_AUDIO` en API 33+, `READ_EXTERNAL_STORAGE` en API ≤ 32.
  - Al conceder: `MediaStoreScanner(applicationContext.contentResolver).scan()` → `repo.saveTracks(tracks)` → `repo.getAllTracks()` → estado `List<Track>`.
  - `repo = LibraryRepositoryImpl(AuraDatabase.getInstance(context).trackDao())`.
  - No `ViewModel` — `remember` + `LaunchedEffect` + `mutableStateOf` (mínimo viable).

**11B2 (próxima sesión):** `:app` + reproducción + validación en dispositivo.
- Añadir `implementation(project(":core:playback"))` a `:app`.
- Añadir permisos `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` a manifest.
- `MainActivity` crea `MediaController` via `MediaController.Builder(context, sessionToken).buildAsync()`. `PlaybackControllerImpl(mediaController)`.
- Botón Play/Pause en cada fila (o Play global + click en fila para iniciar).
- Validar en dispositivo: instalar APK, permiso, lista carga, reproducción, notificación, audio focus, segundo plano.

## Decisiones técnicas

- **Sin ViewModel en 11B1.** `remember` + `LaunchedEffect` + `mutableStateOf` es suficiente para la mínima UI. ViewModel + StateFlow + Hilt se introducen en sesión 12 (`:feature:library` completo).
- **Sin `:feature:library` en 11B1.** Toda la UI va en `MainActivity.kt` de `:app`. La separación en `:feature:library` (con design tokens, componentes reutilizables) viene en sesión 12. En 11B1, `:app` es el consumidor de `:core:data` y `:core:media`.
- **Permisos runtime con `ActivityResultContracts.RequestPermission`** — API estándar de AndroidX Activity. Sin librerías extra.
- **`LaunchedEffect(hasPermission)`** — cuando el permiso se concede, ejecuta scan + save + load. `withContext(Dispatchers.IO)` para las suspend funs. Estado `List<Track>` se actualiza tras load.
- **No icono custom, no splash, no temas custom** — default Android (launcher default). Design tokens v0.1 van en sesión 12.

## Estrategia de instalación

1. `./gradlew :app:assembleDebug --no-daemon` → APK en `app/build/outputs/apk/debug/app-debug.apk`.
2. Descargar APK desde Codespace: click derecho en el archivo → Download (VS Code file explorer). O `gh codespace cp -e remote:app/build/outputs/apk/debug/app-debug.apk .` si gh CLI disponible.
3. Transferir APK a dispositivo: USB (MTP), email, Drive, o similar.
4. En dispositivo: `adb install app-debug.apk` (via USB) O abrir APK en file manager y sideload (permitir "instalar desde fuentes desconocidas").
5. Abrir app → pedir permiso → ver lista.

## Alternativas consideradas

1. **ViewModel + StateFlow en 11B1**: rechazado. Mínimo viable no lo necesita. Se introduce en 12 con `:feature:library`.
2. **`MainActivity` usa `PlaybackControllerImpl` directo**: rechazado. Sin acceso al `ExoPlayer` del service. Va con `MediaController` en 11B2.
3. **`adb install` desde Codespace**: rechazado. Sin USB forwarding, no funciona. Opción A (descargar APK) es la práctica.
4. **11B1 + 11B2 juntos en una sesión**: rechazado. Alto riesgo de fallo en cadena (Compose + permisos + MediaController + instalación). Dividir da punto intermedio de validación.
5. **`Hilt` para DI**: rechazado para v0.1. Se introduce en 12 si `:feature:library` lo necesita.

## Consecuencias

- `:app` gana deps Compose + project(:core:data) + project(:core:media) en 11B1. `:core:playback` se añade en 11B2.
- `:app` gana MainActivity funcional (la primera pantalla real).
- `:app` gana deps Compose (activity-compose, compose-bom, material3, lifecycle-runtime-ktx) — todas ya en `libs.versions.toml` desde sesión 3.
- `:app` gana `buildFeatures { compose = true }` en `app/build.gradle.kts`. El plugin `kotlin.compose` ya está en `:app/build.gradle.kts` (sesión 3).
- `:app` no tiene tests JVM (Compose UI + Activity no son testeables sin emulator/Robolectric; validación empírica en dispositivo en 11B2).
- La validación del flujo scan→save→load en dispositivo real es **hito clave** de 11B1. Si la lista carga en Xiaomi/Cubot, tenemos validación empírica de `:core:media` + `:core:data` + `:app` completos.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-19). MediaController (cliente Media3) aprobado para 11B2. Alcance dividido en 11B1 (lista) + 11B2 (reproducción + validación) aprobado. Estrategia de instalación (descargar APK del Codespace + sideload manual) aprobada.
