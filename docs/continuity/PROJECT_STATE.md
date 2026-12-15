# PROJECT_STATE — AURA

**Última actualización:** 2026-12-15
**Fase:** v0.1 · :core:domain con modelos + contratos + 10 tests verdes

## Estado del repositorio
- Rama: `main`
- Último commit: `43c9a0c` (feat(domain): Playlist, RepeatMode, contratos; cierre sesión 6)
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (hito B-0001)
- Tests: `./gradlew :core:domain:test --no-daemon` → **10/10 verdes** (hito T-0002)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable todavía)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts` mínimo.
- `:core:domain` con código real:
  - Modelos: `Track`, `Playlist`, `RepeatMode` (+ tests)
  - Contratos: `PlaybackController`, `LibraryRepository` (interfaces)
  - Deps: `testImplementation(libs.junit)` solo
- Gradle wrapper 8.10.2, manifest mínimo, gradle.properties para Codespace (ADR-0004).
- `docs/` completo: producto, ADRs (0001-0004), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk`.
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).

## Hitos conseguidos
- **B-0001**: build verificado (commit `2eed05b`, sesión 4)
- **T-0001**: primer test verde (3/3, commit `e44f69b`, sesión 5)
- **T-0002**: 10 tests verdes en :core:domain (sesión 6)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y dispositivo: requieren máquina local (ADR-0002).
- Warning del Kotlin compile daemon: no bloquea; monitorizar (ver INCIDENT_LOG).

## Tarea inmediata (sesión 7)
1. Tests de contratos con mocks/fakes mínimos (opcional, evaluar).
2. Empezar `:core:data` (Room + implementación de LibraryRepository) — requiere añadir deps Room (ADR-0005).
3. O empezar `:core:media` (MediaStore + filtro no-música).

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Warning Kotlin compile daemon (e: daemon terminated): no bloquea, monitorizar.
