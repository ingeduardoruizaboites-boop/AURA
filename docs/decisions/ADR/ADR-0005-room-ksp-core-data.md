# ADR-0005 — Room + KSP para `:core:data`

- **Fecha:** 2026-12-15
- **Estado:** Aprobado por Eduardo (delegación 2026-12-15)
- **Decisores:** Eduardo, R2 (Arquitecto), R3 (Ingeniero Senior Kotlin)

## Contexto

`:core:data` implementará `LibraryRepository` con persistencia local (Room/SQLite, según Prompt Maestro §0). `libs.versions.toml` ya declara Room 2.6.1 pero no está consumido. Hace falta decidir:
- Motor de procesamiento de anotaciones: KSP o KAPT.
- Configuración de testing de Room.
- Momento de aplicación.

## Decisión — Room + KSP

Se usa **Room 2.6.1 + KSP** (no KAPT). Motivos:

- **KSP** (Kotlin Symbol Processing) es el reemplazo oficial de KAPT para Kotlin 2.0+. Es más rápido (análisis de código sin javac), mejor soportado por Google, y no está deprecado.
- **KAPT** está deprecado desde Kotlin 1.9+ y es incompatible con Kotlin 2.0+ sin workarounds. No es opción realista.

### Plugin y dependencias (cuando se aplique en sesión 8+)

    plugin com.google.devtools.ksp version = kspVersion (alineado con Kotlin 2.0.21)
    
    En :core:data/build.gradle.kts:
    
    plugins {
        alias(libs.plugins.ksp)
        alias(libs.plugins.android.library)
        alias(libs.plugins.kotlin.android)
    }
    
    dependencies {
        implementation(libs.androidx.room.runtime)
        implementation(libs.androidx.room.ktx)
        ksp(libs.androidx.room.compiler)
    }

### Versión de KSP

La versión de KSP debe coincidir con Kotlin: **`2.0.21-1.0.x`** (existen varias patch). La versión exacta se confirma en `libs.versions.toml` al aplicar el ADR (se evalúa en sesión 8). Como referencia, `2.0.21-1.0.28` es una de las versiones publicadas para Kotlin 2.0.21.

## Decisión — Testing de Room: diferido

Para v0.1 minimalista:
- **Tests JVM puros de la lógica de mappers y filtros** en `:core:data` (sin Room).
- **Tests de DAO con Room in-memory** quedan fuera del scope de `:core:data` en v0.1 hasta tener dispositivo/máquina local (ADR-0002). Se ejecutarán como instrumented tests en el dispositivo cuando exista app ejecutable.
- **Sin Robolectric** en v0.1: añade peso y complejidad de build sin valor inmediato para el objetivo "reproductor local usable".


## Alternativas consideradas

1. **KAPT en vez de KSP:** rechazado — KAPT está deprecado desde Kotlin 1.9+ y es incompatible con Kotlin 2.0+ sin workarounds. No es opción realista.
2. **Room con testing Robolectric en v0.1:** rechazado — añade dependencia pesada y complejidad de build sin valor inmediato. Los tests JVM puros de lógica de filtros/mappers cubren lo esencial. Instrumented tests de Room van al dispositivo cuando exista app ejecutable.
3. **Room in-memory con `androidx.room:room-testing` en tests JVM:** rechazado para v0.1 — `room-testing` está diseñado para instrumented tests con `AndroidJUnit4` runner, no para JVM puro. Requiere Robolectric o dispositivo.
4. **SQLite raw (sin Room):** rechazado — más código de plumbing, sin migraciones automáticas, sin compile-time verification. Room da mucho por poco.
5. **`SQLDelight`:** rechazado — segunda opción válida, pero Room está más integrado con Android y con `libs.versions.toml` ya declarado.

## Consecuencias

- `:core:data/build.gradle.kts` tendrá `plugins { alias(libs.plugins.ksp); ... }` y `ksp(libs.androidx.room.compiler)` cuando se aplique.
- `libs.versions.toml` gana `ksp = "2.0.21-1.0.x"` y `ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }` en `[plugins]`.
- **Momento de aplicación:** sesión 8+ cuando se implemente `LibraryRepository` en `:core:data`. **No se aplica en sesión 7** (esta sesión solo `:core:media` + docs).
- Los tests de Room (DAO) quedan fuera de v0.1 en Codespace. Se ejecutan en dispositivo (instrumented) cuando exista app ejecutable.
- Si en sesión 8 la versión de KSP `2.0.21-1.0.x` no está publicada o no es compatible, se evalúa y ajusta en ese momento. Este ADR documenta la decisión arquitectónica, no la versión exacta.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-15). Motor (Room), procesador (KSP) y estrategia de tests (JVM puros para lógica, instrumented diferidos para DAOs) aprobados en la misma sesión.

---

## Verificación 2026-12-15 — KSP + Room compilan en :core:data

Build real en Codespace:

    ./gradlew :core:data:compileDebugKotlin --no-daemon
    BUILD SUCCESSFUL in 42s (5 actionable tasks: 5 executed)

### Versiones efectivamente usadas

| Componente | Valor | Confirmado |
|---|---|---|
| KSP | 2.0.21-1.0.27 | ✅ Maven Central 200, compila con Kotlin 2.0.21 |
| Room | 2.6.1 | ✅ `room-runtime`, `room-ktx`, `room-compiler` vía KSP |
| Kotlin | 2.0.21 | ✅ sin cambios |
| AGP | 8.7.2 | ✅ sin cambios |
| Gradle | 8.10.2 | ✅ sin cambios |

### Decisiones confirmadas

- **KSP `2.0.21-1.0.27`**: compatible con Kotlin 2.0.21 y Room 2.6.1. Verificado empíricamente.
- **Plugin `com.google.devtools.ksp`** aplicado en `:core:data` con `alias(libs.plugins.ksp)`.
- **Dependencias Room**: `implementation(libs.androidx.room.runtime)`, `implementation(libs.androidx.room.ktx)`, `ksp(libs.androidx.room.compiler)`.
- **Sin KAPT, sin Robolectric**: consistente con la decisión original.

### Próximo paso

Código Room en sesión 9B: entidades (`TrackEntity`), DAO (`TrackDao`), `AuraDatabase`, mappers (`Track ↔ TrackEntity`), tests JVM puros de mappers, implementación de `LibraryRepository`. **No se avanza a código Room sin verificar que KSP + Room compilan (este ADR lo confirma).**
