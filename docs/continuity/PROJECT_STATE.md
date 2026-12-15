# PROJECT_STATE — AURA

**Última actualización:** 2026-12-15
**Fase:** v0.1 · Primer test unitario verde — arranque de código real

## Estado del repositorio
- Rama: `main`
- Último commit: `e44f69b` (feat(domain): Track + tests unitarios; cierre sesión 5)
- Builds: `./gradlew build --no-daemon` → **BUILD SUCCESSFUL** (hito B-0001)
- Tests: `./gradlew :core:domain:test --no-daemon` → **BUILD SUCCESSFUL** (hito T-0001, 3/3 verdes)
- Módulos cerrados: ninguno (código real apenas empieza)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts` mínimo.
- `:core:domain` con código: `Track.kt` (data class 6 campos), `TrackTest.kt` (3 tests JUnit).
- `core/domain/build.gradle.kts` con `testImplementation(libs.junit)`.
- Gradle wrapper 8.10.2, manifest mínimo, gradle.properties configurado para Codespace (ADR-0004).
- `docs/` completo: producto, ADRs (0001-0004), continuidad, calidad, licencias.

## Entorno (Codespace — requisitos verificados)
- **JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64** persistido en `~/.bashrc`. Verificar con `java -version` al inicio de cada shell.
- Android SDK en `$HOME/android-sdk`.
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo definidos en `TEST_MATRIX.md`: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16).

## Hitos conseguidos
- **Hito B-0001**: build verificado (commit `2eed05b`, sesión 4)
- **Hito T-0001**: primer test unitario verde (sesión 5)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y prueba en dispositivo: requieren máquina local con dispositivo (ADR-0002). Pendiente.

## Tarea inmediata (sesión 6)
1. Añadir `Playlist.kt` + `RepeatMode.kt` + tests.
2. Añadir contratos `PlaybackController` + `LibraryRepository` (interfaces sin implementar).
3. Verificar con `./gradlew :core:domain:test --no-daemon`.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: verificar `java -version` = 17.x antes de gradlew. Si no, `source ~/.bashrc`.
- El display del terminal del Codespace glitchea; confiar en `wc -l` + `cat`, no en el echo.
