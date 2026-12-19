# PROJECT_STATE — AURA

**Última actualización:** 2026-12-19
**Fase:** v0.1 · Primera APK instalable — lista para validar en dispositivo

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `bb3cdd3` (feat(app): primera APK instalable; cierre sesión 11B1)
- Builds: `:app:assembleDebug` → BUILD SUCCESSFUL (APK 8.5 MB, C-0009)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33 (total 75 verdes)
- Compilación: `:app:compileDebugKotlin` BUILD SUCCESSFUL (post-fix `api`)
- Módulos cerrados: ninguno (v0.1 sin validación en dispositivo)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 compilando — PlaybackControllerImpl + AuraMediaSessionService. No incluido en APK de 11B1 (sin dep de `:app`).
- `app/`: **PRIMERA APP EJECUTABLE** — MainActivity + Compose. Permiso runtime. LaunchedEffect scan→save→load. LibraryScreen (LazyColumn + TrackRow + botón rescan). Manifest con MainActivity LAUNCHER + theme builtin. `buildFeatures { compose = true }`. APK debug 8.5 MB.
- `:feature:library`: esqueleto sin código (UI en :app de momento).
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + Media3 1.5.0 + Compose BOM.
- `docs/`: producto, ADRs (0001-0009), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).
- **APK generada:** `app/build/outputs/apk/debug/app-debug.apk` (8.5 MB). Descargar del Codespace → sideload manual en dispositivo.

## Hitos conseguidos
- **B-0001**: build verificado (`2eed05b`, sesión 4)
- **T-0001**: primer test verde 3/3 (`e44f69b`, sesión 5)
- **T-0002**: 10 tests verdes `:core:domain` (`43c9a0c`, sesión 6)
- **C-0003**: config `:core:media` (`62e1927`, sesión 7)
- **T-0003**: 32 tests verdes `:core:media` (`3e53c42`, sesión 8)
- **C-0004**: KSP + Room configurados (`b0152b2`, sesión 9A)
- **C-0005**: Room genera código real (`acbcf0b` + `77ac1ce`, sesión 9B1)
- **T-0004**: 12 tests verdes `:core:data` (`72aad23`, sesión 9B2)
- **C-0006**: `:core:data` completo (`72aad23`, sesión 9B2)
- **T-0005**: 33 tests verdes `:core:data` (`d7874b8`, sesión 10)
- **C-0007**: integración scan→save→load (`d7874b8`, sesión 10)
- **C-0008**: `:core:playback` compilando con Media3 (`597fb14`, sesión 11A)
- **C-0009**: primera APK instalable (sesión 11B1)

## Total tests verdes: 75 (10 domain + 32 media + 33 data)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Validación real en dispositivo: pendiente (instalar APK, permiso, lista carga, reproducción — sesión 11B2).
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 11B2)
1. Añadir `implementation(project(":core:playback"))` a `:app`.
2. Añadir permisos `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` a manifest.
3. `MainActivity`: crear `MediaController` (Media3) via `SessionToken` + `MediaController.Builder(context, sessionToken).buildAsync()`. `PlaybackControllerImpl(mediaController)`.
4. Botones Play/Pause + click en track para reproducir.
5. **Validar en dispositivo real (Xiaomi o Cubot):** descargar APK del Codespace → sideload → abrir app → permiso → lista carga → reproducir → notificación → audio focus → segundo plano.
6. Actualizar `TEST_MATRIX` T-0001..T-0007 con resultados.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19.
