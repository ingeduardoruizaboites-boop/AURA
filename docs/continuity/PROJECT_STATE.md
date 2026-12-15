# PROJECT_STATE — AURA

**Última actualización:** 2026-12-15
**Fase:** v0.1 · :core:media listo para código (ADRs 0005/0006 aprobadas, Track.path)

## Estado del repositorio
- Rama: `main`
- Último commit: `62e1927` (feat(media): ADR-0005, ADR-0006, Track.path; cierre sesión 7)
- Builds: `./gradlew build --no-daemon` → BUILD SUCCESSFUL (hito B-0001)
- Tests: `./gradlew :core:domain:test --no-daemon` → **10/10 verdes** (hito T-0002)
- Compilación: `:core:media:compileDebugKotlin` → BUILD SUCCESSFUL (dep a :core:domain resuelta)
- Módulos cerrados: ninguno (v0.1 sin app ejecutable)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track (con `path: String`), Playlist, RepeatMode, contratos. 10 tests verdes.
- `:core:media`: `build.gradle.kts` con `implementation(project(":core:domain"))` (sin código aún).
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
- **C-0003**: config para :core:media lista (sesión 7)

## Bloqueos
- Ningún bloqueo crítico para código JVM puro.
- Instrumented tests y dispositivo: requieren máquina local (ADR-0002).
- Warning del Kotlin compile daemon: no bloquea; monitorizar (ver INCIDENT_LOG).

## Tarea inmediata (sesión 8)
1. `:core:media`: `TrackFilter` (lógica pura de filtro según ADR-0006) + tests JUnit en JVM puro.
2. Tests con fixtures (paths de WhatsApp, Telegram, duración < 30s, etc.) → 15+ tests esperados.
3. Si los tests pasan: `MediaStoreScanner` (query + construcción de Track + filtro) — sin tests JVM puros (requiere Android), se verificará en dispositivo.
4. Tras `:core:media` con código: empezar `:core:data` (Room + KSP, ADR-0005).

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Warning Kotlin compile daemon (e: daemon terminated): no bloquea, monitorizar.
