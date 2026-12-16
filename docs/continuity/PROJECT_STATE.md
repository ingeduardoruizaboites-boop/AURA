# PROJECT_STATE — AURA

**Última actualización:** 2026-12-16
**Fase:** v0.1 · :core:data con Room generando código real (9B1 cerrado, mappers en 9B2)

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `2bad4d8` (docs cierre 9B1); código 9B1 en `acbcf0b`; fix MallaLocate en `77ac1ce`
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (B-0001)
- Tests: `:core:domain` 10/10 (T-0002); `:core:media` 32/32 (T-0003); `:core:data` sin tests aún
- Compilación: `:core:data:compileDebugKotlin` → BUILD SUCCESSFUL (KSP+Room con entidades/DAO/Database reales, C-0005)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode, contratos. 10 tests verdes.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner.
- `:core:data`: TrackEntity (@Entity), TrackDao (@Dao 5 queries), AuraDatabase (@Database v1). KSP generó `AuraDatabase_Impl.java` + `TrackDao_Impl.java`. Sin mappers ni LibraryRepositoryImpl aún (9B2).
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
- **C-0005**: Room genera código real en `:core:data` (`acbcf0b` + fix `77ac1ce`, sesión 9B1)

## Incidentes resueltos
- **MallaLocate (2026-12-16)**: código de otra app contaminó `acbcf0b`; limpiado en `77ac1ce`. Ver INCIDENT_LOG + LESSONS_LEARNED. Prevención: verificar package antes de `git add`; nunca pegar scripts de otra app en esta terminal.

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y dispositivo: requieren máquina local (ADR-0002).
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 9B2)
1. `TrackMapper.kt`: extensiones `TrackEntity.toDomain(): Track` y `Track.toEntity(): TrackEntity`.
2. `TrackMapperTest.kt`: ~12-15 tests JVM puros (round-trip, todos los campos, edge cases).
3. `./gradlew :core:data:test --no-daemon` → tests verdes esperados.
4. `LibraryRepositoryImpl.kt`: impl de `LibraryRepository` con `TrackDao` + `withContext(Dispatchers.IO)`.
5. `./gradlew :core:data:compileDebugKotlin --no-daemon` → validar impl.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- KSP + Room confirmados empíricamente (ADR-0005 verificación + C-0005).
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
