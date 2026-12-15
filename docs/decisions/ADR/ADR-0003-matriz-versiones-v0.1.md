# ADR-0003 — Matriz de versiones inicial para v0.1

- **Fecha:** 2026-12-15
- **Estado:** Aprobado por Eduardo (delegación 2026-12-15) — versiones concretas a verificar al primer build
- **Decisores:** Eduardo (producto), R2 (Arquitecto Principal), R15 (DevOps)

## Contexto

v0.1 (AURA Player) necesita una matriz de versiones estable y documentada. El proyecto se construye en diciembre de 2026. Las versiones exactas se verifican al primer build contra la matriz oficial.

## Decisión — baseline conservador + verificación al build

| Componente | Baseline | Nota |
|---|---|---|
| JDK | 17 | Requerido por AGP 8.x. |
| Gradle | 8.10.x (o última 8.x estable) | Verificar compatibilidad con AGP elegido. |
| AGP | 8.7.x (o última 8.x estable) | Verificar compatibilidad con Android Studio local. |
| Kotlin | 2.0.x | Compose compiler plugin integrado desde Kotlin 2.0. |
| Compose BOM | 2024.10.x o posterior | Verificar última estable. |
| Media3 | 1.5.x o posterior | Verificar última estable. |
| compileSdk | 35 (Android 15) | Ajustar si Android 16 es estable y Android Studio lo soporta. |
| targetSdk | 35 | Sincronizado con compileSdk. |
| minSdk | 26 (Android 8.0) | Cubre MediaSessionService, foreground service y AAudio con comportamiento predecible. |

## Estrategia de aplicación

1. Al crear `gradle/libs.versions.toml`, verificar última versión estable compatible de cada componente.
2. Comprobar matriz de compatibilidad oficial (AGP ↔ Kotlin ↔ Compose ↔ Media3 ↔ Gradle ↔ JDK).
3. Registrar en este ADR (fecha de verificación) las versiones finales aplicadas.
4. Cualquier cambio posterior de versión requiere ADR-0004 o actualización justificada de esta ADR.
5. No se cambian versiones "para probar suerte".

## Alternativas consideradas

1. Version catalog dinámico (latest.release): rechazado — rompe reproducibilidad.
2. Versiones fijadas a mano sin verificación: rechazado — riesgo de incompatibilidad.
3. Baseline conservador + verificación al build (elegido): reproducible y seguro.

## Consecuencias

- `libs.versions.toml` será la fuente de verdad de versiones.
- La primera tarea de Gradle incluirá verificación de versiones y actualización de esta ADR con las versiones concretas.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-15). Las versiones concretas aplicadas al primer build quedan registradas en la sección "Estrategia de aplicación" punto 3.

4. Cualquier cambio posterior de versión requiere ADR-0004 o actualización justificada de esta ADR.
5. No se cambian versiones "para probar suerte".

## Alternativas consideradas

1. Version catalog dinámico (latest.release): rechazado — rompe reproducibilidad.
2. Versiones fijadas a mano sin verificación: rechazado — riesgo de incompatibilidad.
3. Baseline conservador + verificación al build (elegido): reproducible y seguro.

## Consecuencias

- `libs.versions.toml` será la fuente de verdad de versiones.
- La primera tarea de Gradle incluirá verificación de versiones y actualización de esta ADR con las versiones concretas.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-15). Las versiones concretas aplicadas al primer build quedan registradas en la sección "Estrategia de aplicación" punto 3.

---

## Verificación 2026-12-15 — primer BUILD SUCCESSFUL

Build real en Codespace (`/workspaces/AURA`, commit `2eed05b`):

```
BUILD SUCCESSFUL in 1m 15s
348 actionable tasks: 139 executed, 39 from cache, 170 up-to-date
```

### Versiones efectivamente usadas

| Componente | Baseline ADR | Verificado en build | Estado |
|---|---|---|---|
| JDK | 17 | 17.0.21.1 (Ubuntu OpenJDK) | ✅ |
| Gradle (wrapper) | 8.10.2 | 8.10.2 | ✅ |
| AGP | 8.7.2 | 8.7.2 | ✅ |
| Kotlin | 2.0.21 | 2.0.21 | ✅ |
| Compose BOM | 2024.10.01 | 2024.10.01 | ✅ |
| Media3 | 1.5.0 | 1.5.0 (declarada, sin uso aún) | ✅ |
| compileSdk | 35 | 35 | ✅ |
| targetSdk | 35 | 35 | ✅ |
| minSdk | 26 | 26 | ✅ |
| **Build-Tools** | (no estaba en baseline) | **34.0.0** instalado automáticamente por AGP 8.7.2 | 🆕 |

### Observaciones

- **Build-Tools 34.0.0** fue instalado automáticamente por AGP 8.7.2. **No es 35.0.0** como podría esperarse. Se registra aquí para futuros ajustes.
- **Advertencias de `kotlinOptions` deprecado** en 5 `build.gradle.kts` (app + 4 android library): son *warnings*, no bloquean el build. Se refactorizarán a `compilerOptions` cuando haya código real.
- **`org.gradle.parallel=false`** y `-Xmx1536m` (ver ADR-0004) fueron necesarios para evitar OOM en Codespace. Build exitoso con esa configuración.
- **`--no-daemon`** usado en el build exitoso.
- **Lint corrió** (`:app:lintReportDebug` generó reporte HTML).

### Notas para futuras sesiones

- Las versiones del baseline **coinciden con lo verificado**. No hay que cambiar `libs.versions.toml`.
- Si en una sesión futura se añade código que requiera versiones específicas, la verificación debe repetirse y documentarse aquí.
