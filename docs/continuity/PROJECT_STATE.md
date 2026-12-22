# PROJECT_STATE — AURA

**Última actualización:** 2026-12-19
**Fase:** v0.1 · APK con reproducción + Diagnostics — lista para validación empírica en dispositivo

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `27f6f9e` (docs coherencia 11B2); código 11B2 en `59e3c99`
- APK: `app/build/outputs/apk/debug/app-debug.apk` 13 MB (con reproducción + Diagnostics)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33 (total 75 verdes)
- Compilación: `:app:compileDebugKotlin` BUILD SUCCESSFUL (post-fix api en :core:playback)
- Módulos cerrados: ninguno (v0.1 sin validación en dispositivo)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. `api(project(":core:domain"))` + `api(media3-*)` (fix api 3er caso).
- `app/`: **APP EJECUTABLE CON REPRODUCCIÓN** — MainActivity + Compose. Permiso runtime. scan→save→load. LibraryScreen (LazyColumn + TrackRow clickable + Play/Pausa). MediaController async (SessionToken + buildAsync + ListenableFuture). PlaybackControllerImpl(mediaController). Player.Listener. Diagnostics.kt (ADR-0010): session log exportable. Manifest: LAUNCHER + 4 permisos + theme builtin. APK 13 MB.
- `:feature:library`: esqueleto sin código (UI en :app; migración en sesión 12).
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + Media3 1.5.0 + Compose BOM.
- `docs/`: producto, ADRs (0001-0010), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).
- **APK generada:** `app/build/outputs/apk/debug/app-debug.apk` (13 MB). Descargar del Codespace → sideload manual.

## Hitos conseguidos
- B-0001 build verificado (`2eed05b`, s4)
- T-0001 primer test verde 3/3 (`e44f69b`, s5)
- T-0002 10 tests `:core:domain` (`43c9a0c`, s6)
- C-0003 config `:core:media` (`62e1927`, s7)
- T-0003 32 tests `:core:media` (`3e53c42`, s8)
- C-0004 KSP + Room config (`b0152b2`, s9A)
- C-0005 Room genera código real (`acbcf0b`+`77ac1ce`, s9B1)
- T-0004 12 tests `:core:data` (`72aad23`, s9B2)
- C-0006 `:core:data` completo (`72aad23`, s9B2)
- T-0005 33 tests `:core:data` (`d7874b8`, s10)
- C-0007 integración scan→save→load (`d7874b8`, s10)
- C-0008 `:core:playback` Media3 compilando (`597fb14`, s11A)
- C-0009 primera APK instalable (`bb3cdd3`, s11B1)
- C-0010 APK con reproducción + Diagnostics (sesión 11B2)

## Total tests verdes: 75 (10 domain + 32 media + 33 data)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- **Validación empírica en dispositivo: pendiente (siguiente paso).**
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (validación empírica — post-cierre)
1. Descargar APK del Codespace (`app/build/outputs/apk/debug/app-debug.apk`) → transferir a dispositivo (USB/MTP, email, Drive) → sideload.
2. Ejecutar app → conceder permiso → verificar lista carga → click en pista → reproducción audible.
3. Verificar notificación Media3, audio focus, segundo plano.
4. Extraer log de diagnóstico: `/sdcard/Android/data/com.aura.app/files/diagnostics/session-XXX.log` (USB/MTP o `adb pull`).
5. Compartir log conmigo → diagnóstico exacto por fase.
6. Actualizar `TEST_MATRIX.md` T-0001..T-0007 con resultados reales.

## Si validación OK → checkpoint de producto C-0001
- v0.1 base funcional (reproductor local básico: lista + reproducción + notificación).
- Próxima sesión (12): `:feature:library` con design tokens + UI pulida + ViewModel.
- Sesión 13+: favoritos + listas manuales + repeat/shuffle UI + pulido.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19 (3 casos).
- Diagnostics log: ver ADR-0010. Base de la validación empírica.
