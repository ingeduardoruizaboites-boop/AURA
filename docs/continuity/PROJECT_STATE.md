# PROJECT_STATE — AURA

**Última actualización:** 2026-12-15
**Fase:** v0.1 · Esqueleto Gradle compilado (build verificado) — listo para código real

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `2eed05b` (wrapper + manifest + gradle.properties)
- Builds ejecutados: **1 exitoso** — `./gradlew build --no-daemon`, `BUILD SUCCESSFUL in 1m 15s`, 348 tasks
- Módulos cerrados: ninguno (sin código Kotlin aún)
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts` mínimo y `dependencies {}` vacío.
- `settings.gradle.kts`, `build.gradle.kts` raíz, `gradle.properties` (config para Codespace, ver ADR-0004), `gradle/libs.versions.toml` (versiones verificadas en build).
- Gradle wrapper 8.10.2: `gradlew`, `gradlew.bat`, `gradle/wrapper/`.
- `app/src/main/AndroidManifest.xml` (mínimo, sin Activities).
- `docs/product/MASTER_PLAN.md` — borrador consolidado v1.1.
- `docs/decisions/ADR/` — 0001, 0002, 0003 (con verificación de build), 0004 (memoria Codespace).
- `docs/continuity/` — completo. `docs/architecture/MODULE_MAP.md`, `docs/quality/TEST_MATRIX.md`, `docs/licenses/SOFTWARE_BOM.md`.

## Entorno verificado (Codespace)
- JDK 17.0.21.1 (`JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`)
- Android SDK en `$HOME/android-sdk`: `platforms;android-35`, `build-tools;34.0.0`, `platform-tools`
- `local.properties`: `sdk.dir=/home/codespace/android-sdk` (ignorado por git)
- Build-Tools usado por AGP 8.7.2: **34.0.0** (no 35.0.0)

## Hito conseguido
- **Hito B-0001** (build verificado): commit `2eed05b`. Detalle en `RESTORE_POINTS.md`.
- **NO es checkpoint de producto**: falta código, tests, app ejecutable, dispositivo probado.

## Bloqueos
- Dispositivo objetivo de v0.1 no definido (no bloquea código).
- Sin tests escritos todavía.

## Tarea inmediata (sesión 5)
1. Definir dispositivo objetivo (pendiente desde sesión 1).
2. Empezar código real por `:core:domain` (JVM puro, primero).
3. Tests unitarios pertinentes antes de cerrar cada módulo.
4. Tras `:core:domain`: `:core:data` (Room) y `:core:media` (MediaStore).

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- Regla operativa: 1 heredoc por pego; verificar con `wc -l` y `cat`.
- En Codespace: `./gradlew build --no-daemon` con la config de ADR-0004.
- El display del terminal del Codespace glitchea; confiar en `wc -l` + `cat`, no en el echo.
