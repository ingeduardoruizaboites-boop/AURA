# PROJECT_STATE — AURA

**Última actualización:** 2026-12-26
**Fase:** v0.1 · `MainAppRoot` activado (UI glass visible) — reproducción temporalmente rota; arranca 12B2c para restaurar

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `8fb7899` (docs coherencia 12B2b); código 12B2b en `f932c10`
- APK: `app/build/outputs/apk/debug/app-debug.apk` 12 MB (UI glass; **reproducción NO funciona en este estado intermedio**)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33; `:feature:library` 4/4 (total **79 unitarios verdes**; sin tests nuevos en 12B2b)
- Compilación: `:app` BUILD SUCCESSFUL con `MainAppRoot` renderizando UI glass
- Validación empírica: **V-0001** — válido para APK 12B1 (versión anterior con reproducción). **No aplica a 12B2b** (regresión temporal esperada)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. `api(project(":core:domain"))` + `api(media3-*)`.
- `:feature:library`: COMPLETO — design system glass + navegación + screens funcionales + ViewModel + 4 tests. Sin cambios en 12B2b.
- `app/`: **UI GLASS ACTIVA — reproducción temporalmente rota**.
  - `MainActivity.setContent { MaterialTheme { MainAppRoot() } }` — `MainAppRoot` es la UI activa
  - `MainAppRoot.kt` (164 líneas): permission state + `LaunchedEffect(hasPermission)` con `MediaStoreScanner.scan() → libraryRepository.saveTracks()` + `initialScanDone` state + `when` (PermissionRequestScreen / LoadingScreen / Scaffold+AuraBottomNav+AuraNavHost) + sub-composables `PermissionRequestScreen` + `LoadingScreen`
  - **`AppRoot`, `LibraryScreen`, `TrackRow` de `:app` son dead code** (definidos, no renderizados, warnings esperados) — se eliminan en 12B2c
  - **Reproducción NO funciona** — `MainAppRoot` no tiene MediaController ni onTrackClick aún
  - App muestra: 3 tabs glass + Home count + Library tracks + Search placeholder
  - APK 12 MB. Dep `navigation-compose` en `:app/build.gradle.kts`. Diagnostics.kt intacto. Manifest sin cambios
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + Media3 1.5.0 + Compose BOM + foundation + navigation-compose + lifecycle-viewmodel-* + material-icons-core.
- `docs/`: producto, ADRs (0001-0011 + addendum), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).

## Validación empírica V-0001 (Cubot KingKong ES 5, Android 16)
**Válido para APK 12B1** (versión anterior con reproducción):
✅ App abre sin crash · ✅ Permiso runtime · ✅ 1000+ tracks cargan · ✅ Click en track suena · ✅ Notificación Media3 · ✅ Audio focus · ✅ Segundo plano
⏳ Bluetooth/auriculares pendiente (T-0003)
**No aplica a APK 12B2b** — reproducción temporalmente rota

## Hitos conseguidos (19 hitos)
- B-0001 build verificado (s4)
- T-0001..T-0005 tests unitarios (s5-s10)
- C-0003..C-0010 config/código core + app (s7-s11B2)
- V-0001 validación empírica exitosa: reproducción en dispositivo real (s11C)
- C-0011 `:feature:library` design system glass (s12A)
- C-0012 `:feature:library` navegación + Home/Library funcionales + ViewModel + 4 tests (s12B1)
- C-0013 `MainAppRoot` creado (coexistente con `AppRoot`) (s12B2a)
- **C-0014 `MainAppRoot` activado: UI glass renderizada (reproducción temporalmente rota) (s12B2b)** ← NUEVO

## Total: 79 tests unitarios verdes + UI glass renderizada + reproducción temporalmente rota (restaura 12B2c)

## Bloqueos
- **REGRESIÓN TEMPORAL**: reproducción rota en 12B2b. Restaura en 12B2c.
- Warning Kotlin compile daemon: no bloquea, monitorizar.
- T-0003 (Bluetooth) pendiente — sesión 14.
- Dead code en `:app` (`AppRoot`, `LibraryScreen`, `TrackRow`) — warnings esperados, se eliminan en 12B2c.

## Tarea inmediata (sesión 12B2c — restaurar reproducción + limpiar dead code)
1. **`AuraNavHost.kt` (feature)**: añadir param `onTrackClick: (List<Track>, Int) -> Unit`. Pasarlo a `LibraryScreen` (solo `HomeScreen`/`SearchScreen` no lo necesitan).
2. **`LibraryScreen.kt` (feature)**: añadir param `onTrackClick: (List<Track>, Int) -> Unit`. Pasarlo a `LibraryContent` → `TrackItem.onClick`.
3. **`MainAppRoot.kt` (`:app`)**:
   - Añadir `MediaController` (async con `SessionToken + buildAsync + ListenableFuture + MoreExecutors.directExecutor`, como en `AppRoot` actual)
   - Añadir `PlaybackControllerImpl(mediaController)` + `Player.Listener.onIsPlayingChanged`
   - Añadir `onTrackClick: (List<Track>, Int) -> Unit` que llama `scope.launch { playbackController.setQueue(tracks, index); playbackController.play() }` (con Diagnostics logs)
   - Pasar `onTrackClick` a `AuraNavHost`
   - `DisposableEffect` para release
4. **`MainActivity.kt` (`:app`)**: eliminar `AppRoot`, `LibraryScreen`, `TrackRow` (dead code). Limpiar el `Surface` wrapper en `setContent` si aplica.
5. Compile `:feature:library` + `:app` 🎯
6. `:app:assembleDebug` → APK 12B2c
7. **Verificar en dispositivo (Cubot):** UI glass + 3 tabs + Home count + Library tracks + **reproducción funciona** (V-0001 re-validado) + notificación + audio focus + segundo plano
8. Sesión 12C: MiniPlayer + FullPlayer + transiciones.
9. Sesión 13: HomeViewModel completo + Search funcional + Favorites + Playlists.
10. Sesión 14: Artists/Albums/Folders + Repeat/Shuffle UI + Queue UI + Bluetooth + **P-0001 checkpoint v0.1 completo**.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19 (3 casos).
- Diagnostics log: ver ADR-0010.
- UI/UX vision: ver ADR-0011 + addendum.
- `@OptIn(ExperimentalCoroutinesApi::class)` para tests con StandardTestDispatcher.
- **12B2b es estado intermedio con regresión temporal de reproducción** — NO es checkpoint de producto. V-0001 se re-valida en 12B2c.
