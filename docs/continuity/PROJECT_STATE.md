# PROJECT_STATE — AURA

**Última actualización:** 2026-12-15
**Fase:** v0.1 · :core:media con TrackFilter + MediaStoreScanner + 32 tests verdes

## Estado del repositorio
- Rama: `main`
- Último commit: `3e53c42` (feat(media): TrackFilter + TrackFilterTest + MediaStoreScanner; cierre sesión 8)
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (hito B-0001)
- Tests: `:core:domain` 10/10 verdes (T-0002); `:core:media` 32/32 verdes (T-0003)
- Compilación: `:core:media:compileDebugKotlin` → BUILD SUCCESSFUL (MediaStoreScanner + Android APIs)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track (con path), Playlist, RepeatMode, contratos. 10 tests verdes.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests verdes) + MediaStoreScanner (sin tests JVM).
- `app/src/main/AndroidManifest.xml`: 2 permisos (ADR-0006).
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
- **T-0003**: 32 tests verdes en :core:media (sesión 8)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y dispositivo: requieren máquina local (ADR-0002).
- Warning Kotlin compile daemon: no bloquea, monitorizar.

## Tarea inmediata (sesión 9)
1. `:core:data`: aplicar ADR-0005 (Room + KSP) en `build.gradle.kts` + `libs.versions.toml`.
2. Implementar `LibraryRepository` con Room (o empezar por entidades DAO + tests JVM de mappers).
3. Alternativa: empezar `:core:playback` (Media3) si prefieres avanzar en la ruta de reproducción.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
