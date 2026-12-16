# PROJECT_STATE — AURA

**Última actualización:** 2026-12-16
**Fase:** v0.1 · :core:data completo — Room + mappers + LibraryRepositoryImpl + 12 tests verdes

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `491b435` (docs coherencia 9B2); código 9B2 en `72aad23`
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (B-0001)
- Tests: `:core:domain` 10/10 (T-0002); `:core:media` 32/32 (T-0003); `:core:data` 12/12 (T-0004)
- Compilación: `:core:data:compileDebugKotlin` → BUILD SUCCESSFUL (Room + mappers + impl)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode, contratos. 10 tests verdes.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner.
- `:core:data`: **completo** — TrackEntity, TrackDao (7 queries), AuraDatabase, TrackMapper (toDomain/toEntity), LibraryRepositoryImpl (5 métodos suspend con withContext IO). 12 tests verdes (TrackMapperTest).
- `app/src/main/AndroidManifest.xml`: 2 permisos (ADR-0006). Sin código Kotlin en `app/`.
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + plugin KSP.
- Gradle wrapper 8.10.2, gradle.properties para Codespace (ADR-0004).
- `docs/`: producto, ADRs (0001-0006), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk`.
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
- **T-0004**: 12 tests verdes `:core:data` (sesión 9B2)
- **C-0006**: `:core:data` completo (sesión 9B2)

## Total tests verdes: 54 (10 domain + 32 media + 12 data)

## Incidentes resueltos
- **MallaLocate (2026-12-16)**: código de otra app contaminó `acbcf0b`; limpiado en `77ac1ce`.
- **Gap dep `:core:domain` (2026-12-16)**: `:core:data` no declaró `implementation(project(":core:domain"))`; expuesto por `TrackMapper`; fix en 9B2.
- **Pego duplicado (2026-12-16)**: bash errors del segundo pego son ruido, archivo OK. Ver LESSONS_LEARNED.

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y dispositivo: requieren máquina local (ADR-0002).
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 10)
1. `:core:playback`: Media3 (ExoPlayer + MediaSessionService) implementando `PlaybackController`.
2. O alternativa: integración `:core:media` → `:core:data` (flujo scan → save → load).
3. Decisión pendiente de Eduardo sobre prioridad.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
