# PROJECT_STATE — AURA

**Última actualización:** 2026-12-18
**Fase:** v0.1 · :core:playback compilando con Media3 — listo para :app + validación en dispositivo

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `597fb14` (feat(playback): :core:playback con Media3; cierre sesión 11A)
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (B-0001)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33 (total 75 verdes)
- Compilación: `:core:playback:compileDebugKotlin` → BUILD SUCCESSFUL (Media3 1.5.0, C-0008)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos (PlaybackController con setQueue(tracks: List<Track>), LibraryRepository con 7 métodos). 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests (mapper 12 + repo impl 21 con FakeTrackDao).
- `:core:playback`: **Media3** — PlaybackControllerImpl (6 métodos + toMediaItem) + AuraMediaSessionService (ExoPlayer + MediaSession + AudioFocus). Manifest con service mediaPlayback. Compila.
- `app/src/main/AndroidManifest.xml`: permisos READ_EXTERNAL_STORAGE + READ_MEDIA_AUDIO (ADR-0006). Sin código Kotlin en `app/`.
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + plugin KSP + Media3 1.5.0.
- Gradle wrapper 8.10.2, gradle.properties para Codespace (ADR-0004).
- `docs/`: producto, ADRs (0001-0008), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).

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
- **C-0008**: `:core:playback` compilando con Media3 (sesión 11A)

## Total tests verdes: 75 (10 domain + 32 media + 33 data)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y validación real: requieren dispositivo (sesión 11B).
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 11B)
1. `:app` ejecutable: MainActivity (Compose) + permiso runtime + orquestación scan→save→load→reproducir.
2. Añadir deps Compose + project(:core:data) + project(:core:media) + project(:core:playback) a `:app`.
3. Añadir permisos FOREGROUND_SERVICE + FOREGROUND_SERVICE_MEDIA_PLAYBACK.
4. `./gradlew :app:assembleDebug --no-daemon` → APK.
5. **Validación en dispositivo** (Xiaomi o Cubot): instalar, permiso, biblioteca carga, reproducción, notificación, audio focus, segundo plano.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
