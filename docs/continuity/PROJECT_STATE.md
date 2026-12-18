# PROJECT_STATE — AURA

**Última actualización:** 2026-12-18
**Fase:** v0.1 · Integración scan→save→load completa — :core:data con 33 tests verdes

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `d7874b8` (feat(data): integración scan→save→load; cierre sesión 10)
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (B-0001)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33 (T-0005)
- Compilación: `:core:data:compileDebugKotlin` → BUILD SUCCESSFUL (7 métodos de LibraryRepositoryImpl)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. **LibraryRepository con 7 métodos** (5 lectura + saveTracks + clearAll). 10 tests verdes.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner.
- `:core:data`: **completo + integración scan→save→load** — TrackEntity, TrackDao (7 queries), AuraDatabase, TrackMapper (toDomain/toEntity), LibraryRepositoryImpl (7 métodos con withContext IO). FakeTrackDao + LibraryRepositoryImplTest (21 tests) + TrackMapperTest (12 tests) = 33 verdes.
- `app/src/main/AndroidManifest.xml`: 2 permisos (ADR-0006). Sin código Kotlin en `app/`.
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + plugin KSP.
- Gradle wrapper 8.10.2, gradle.properties para Codespace (ADR-0004).
- `docs/`: producto, ADRs (0001-0007), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk`.
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16). **Dispositivo disponible en sesiones 11+ para validar.**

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
- **T-0005**: 33 tests verdes `:core:data` (sesión 10)
- **C-0007**: integración scan→save→load completa (ADR-0007, sesión 10)

## Total tests verdes: 75 (10 domain + 32 media + 33 data)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests (Room real, Media3, UI): requieren dispositivo/máquina local.
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 11)
1. `:core:playback` con Media3 (ExoPlayer + MediaSessionService) implementando PlaybackController.
2. `:app` con Activity + permiso runtime + orquestación scan→save→load.
3. **Dispositivo disponible** — primera validación real de reproducción.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
