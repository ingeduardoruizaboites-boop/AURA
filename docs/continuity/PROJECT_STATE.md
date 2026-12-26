# PROJECT_STATE — AURA

**Última actualización:** 2026-12-26
**Fase:** v0.1 · `MainAppRoot` creado (coexistente con `AppRoot`) — arranca 12B2b (activar nav + scan)

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `7b7faf0` (docs coherencia 12B2a); código 12B2a en `e1a4bb4`
- APK: `app/build/outputs/apk/debug/app-debug.apk` 13 MB (validada V-0001 en Cubot Android 16; **no regenerada en 12B2a**)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33; `:feature:library` 4/4 (total **79 unitarios verdes**; sin tests nuevos en 12B2a)
- Compilación: `:app` BUILD SUCCESSFUL con `MainAppRoot` (nav + feature + repository + Scaffold)
- Validación empírica: **V-0001** — 7/7 pruebas críticas OK en Cubot KingKong ES 5, Android 16 (via `AppRoot`, intacta)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. `api(project(":core:domain"))` + `api(media3-*)`.
- `:feature:library`: COMPLETO PARA 12B1 — design system glass + navegación + screens funcionales + ViewModel + 4 tests. Sin cambios en 12B2a.
- `app/`: **MainActivity setContent { AppRoot() } (app validada V-0001 intacta)**. **NUEVO 12B2a: `MainAppRoot.kt` (56 líneas)** — composable coexistente con `rememberNavController()` + `LibraryRepositoryImpl(AuraDatabase...)` + `Scaffold(bottomBar = { AuraBottomNav(...) })` + `AuraNavHost(navController, libraryRepository, modifier)`. `onNavigate` con patrón Compose Navigation estándar. **NO se renderiza aún** (MainActivity sigue con `AppRoot()`). Dep nueva `navigation-compose` en `:app/build.gradle.kts`. Sin `onTrackClick` en 12B2a (va en 12B2c). Diagnostics.kt intacto. Manifest sin cambios (LAUNCHER + 4 permisos). APK 13 MB.
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + Media3 1.5.0 + Compose BOM + foundation + navigation-compose + lifecycle-viewmodel-* + material-icons-core.
- `docs/`: producto, ADRs (0001-0011 + addendum), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16) — validado V-0001.

## Validación empírica V-0001 (Cubot KingKong ES 5, Android 16)
✅ App abre sin crash · ✅ Permiso runtime · ✅ 1000+ tracks cargan · ✅ Click en track suena · ✅ Notificación Media3 · ✅ Audio focus · ✅ Segundo plano
⏳ Bluetooth/auriculares pendiente (T-0003)

## Hitos conseguidos (18 hitos)
- B-0001 build verificado (s4)
- T-0001..T-0005 tests unitarios (s5-s10)
- C-0003..C-0010 config/código core + app (s7-s11B2)
- V-0001 validación empírica exitosa: reproducción en dispositivo real (s11C)
- C-0011 `:feature:library` design system glass (s12A)
- C-0012 `:feature:library` navegación + Home/Library funcionales + ViewModel + 4 tests (s12B1)
- **C-0013 `MainAppRoot` creado (coexistente con `AppRoot`) — prepara 12B2b (s12B2a)** ← NUEVO

## Total: 79 tests unitarios verdes + 1 APK validada (7/7 pruebas críticas) + feature:library completo compilando + MainAppRoot creado

## Bloqueos
- Ningún bloqueo crítico técnico.
- Warning Kotlin compile daemon: no bloquea, monitorizar.
- T-0003 (Bluetooth) pendiente — sesión 14.

## Tarea inmediata (sesión 12B2b — activar MainAppRoot + scan→save→load)
1. `:app/MainActivity.kt`:
   - Cambiar `setContent { MaterialTheme { Surface { AppRoot() } } }` → `setContent { MaterialTheme { MainAppRoot() } }` (eliminar el Surface externo — `MainAppRoot` ya tiene su Surface interno)
   - Mantener `AppRoot`, `LibraryScreen`, `TrackRow` de `:app` en el archivo (se eliminan en 12B2c cuando `MainAppRoot` esté completo)
2. `MainAppRoot.kt`:
   - Añadir estado de permiso (`hasPermission` + `rememberLauncherForActivityResult` + `LaunchedEffect` con `MediaStoreScanner.scan() → repo.saveTracks() → repo.getAllTracks()`)
   - El `libraryRepository` ya se construye en `MainAppRoot` — reusarlo en el `LaunchedEffect`
   - **Pendiente:** el `onTrackClick` callback sigue placeholder (12B2c)
   - **Pendiente:** `MediaController` + `PlaybackControllerImpl` (12B2c)
3. `./gradlew :app:compileDebugKotlin` 🎯
4. `./gradlew :app:assembleDebug` → APK nueva
5. **Verificar en dispositivo:** app muestra 3 tabs + Library con tracks (sin reproducción aún — 12B2c la restaura)
6. Sesión 12B2c: añadir `MediaController` + `PlaybackControllerImpl` + `onTrackClick` callback → reproducción completa. APK final + verificar V-0001 re-validada.
7. Sesión 12C: MiniPlayer + FullPlayer + transiciones.
8. Sesión 13: HomeViewModel completo + Search funcional + Favorites + Playlists.
9. Sesión 14: Artists/Albums/Folders + Repeat/Shuffle UI + Queue UI + Bluetooth + **P-0001 checkpoint v0.1 completo**.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19 (3 casos).
- Diagnostics log: ver ADR-0010.
- UI/UX vision: ver ADR-0011 + addendum (glass sin blur real v0.1).
- `@OptIn(ExperimentalCoroutinesApi::class)` para tests con StandardTestDispatcher.
