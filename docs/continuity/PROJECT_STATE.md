# PROJECT_STATE — AURA

**Última actualización:** 2026-12-15
**Fase:** v0.1 · :core:data con KSP + Room configurados y compilando

## Estado del repositorio
- Rama: `main`
- Último commit: `b0152b2` (build(data): KSP + Room en :core:data; cierre sesión 9A)
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (hito B-0001)
- Tests: `:core:domain` 10/10 (T-0002); `:core:media` 32/32 (T-0003)
- Compilación: `:core:data:compileDebugKotlin` → BUILD SUCCESSFUL (KSP+Room, hito C-0004)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode, contratos. 10 tests verdes.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner.
- `:core:data`: config KSP + Room, sin código Room aún.
- `app/src/main/AndroidManifest.xml`: 2 permisos (ADR-0006).
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + plugin KSP.
- Gradle wrapper 8.10.2, gradle.properties para Codespace (ADR-0004).
- `docs/`: producto, ADRs (0001-0006), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk`.
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).

## Hitos conseguidos
- **B-0001**: build verificado (commit `2eed05b`, sesión 4)
- **T-0001**: primer test verde (3/3, commit `e44f69b`, sesión 5)
- **T-0002**: 10 tests verdes en :core:domain (commit `43c9a0c`, sesión 6)
- **C-0003**: config :core:media (commit `62e1927`, sesión 7)
- **T-0003**: 32 tests verdes en :core:media (commit `3e53c42`, sesión 8)
- **C-0004**: KSP + Room configurados en :core:data (sesión 9A)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y dispositivo: requieren máquina local (ADR-0002).
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 9B)
1. `:core:data`: entidades Room (`TrackEntity`), `TrackDao`, `AuraDatabase`.
2. Mappers (`Track ↔ TrackEntity`) + tests JVM puros.
3. `LibraryRepositoryImpl` con Room.
4. `./gradlew :core:data:test --no-daemon` → tests verdes esperados.
5. Añadir `testImplementation(libs.junit)` a `core/data/build.gradle.kts` (necesario para los tests JVM).

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- KSP+Room confirmados empíricamente (ADR-0005 verificación).
