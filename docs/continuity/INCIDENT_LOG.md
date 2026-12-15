# INCIDENT_LOG — AURA

Fallos no resueltos, builds fallidos, crashes, ANR, audio glitches e incidentes de datos.

Nunca maquillar un incidente como resuelto.

---

## Estado inicial
Sin incidentes abiertos.

---

## Plantilla
### YYYY-MM-DD — Incidente
- **Severidad:** crítica / alta / media / baja
- **Estado:** abierto / mitigado / cerrado
- **Evidencia (logs, comando, salida):**
- **Impacto:**
- **Acción tomada:**

## 2026-12-15 — Corrupción de pegado en heredocs largos
- **Severidad:** baja (sin impacto en build/código; solo docs)
- **Estado:** mitigado
- **Evidencia:** dos sesiones consecutivas, pegos >150 líneas se cortan a mitad; el primer caso fue solo artefacto de visualización (`.gitignore` quedó íntegro), el segundo truncó `PROJECT_STATE.md` antes de commit `5e69a79`.
- **Acción:** `PROJECT_STATE.md` reescrito en 6 chunks <10 líneas. Regla operativa: heredocs de máximo ~15 líneas en este Codespace.
- **Prevención:** dividir cualquier archivo nuevo en chunks cortos; verificar con `wc -l` y `cat` antes de commitear.

## 2026-12-15 — Tercera corrupción de pegado: ADR-0003 truncado
- **Severidad:** baja (solo docs; sin impacto en código/build)
- **Estado:** mitigado
- **Evidencia:** commit `5764499` incluyó ADR-0003 con 46 líneas (esperado ~55); el heredoc `ADR03` se cortó en "3. Registrar...". MASTER_PLAN.md 178 líneas (verificación pendiente de duplicaciones).
- **Acción:** ADR-0003 completado con append en commit posterior; verificación de MASTER_PLAN.md.
- **Prevención:** heredocs en este Codespace se corrompen cuando hay >2 seguidos en un mismo pegado. A partir de ahora: **1 heredoc por bloque pegado; esperar el prompt `$` entre bloques; verificar `wc -l` tras cada uno antes de pegar el siguiente.**


## 2026-12-15 — OOM del daemon de Gradle en Codespace
- **Severidad:** media (bloqueó el primer build exitoso)
- **Estado:** mitigado
- **Síntoma:** `./gradlew build` falló con `Gradle build daemon disappeared unexpectedly (it may have been killed or may have crashed)` tras ~2 min. Log del daemon: `Daemon vm is shutting down... The daemon has exited normally or was terminated in response to a user interrupt.`
- **Causa raíz:** OOM killer del Codespace mató el daemon de Gradle con `org.gradle.jvmargs=-Xmx2048m` y `org.gradle.parallel=true`. Espacio de memoria insuficiente en el contenedor.
- **Acción:** ADR-0004. `gradle.properties` con `-Xmx1536m -XX:MaxMetaspaceSize=512m` + `parallel=false`; build con `--no-daemon`.
- **Resultado:** `BUILD SUCCESSFUL in 1m 15s` (348 tasks) en el intento siguiente.
- **Prevención:** en Codespace mantener la configuración de ADR-0004. En máquina local con más RAM (ADR-0002) se puede volver a `-Xmx2048m` + `parallel=true`.

## 2026-12-15 — Kotlin compile daemon termina al arrancar (warning, no bloqueante)
- **Severidad:** baja (warning visible, build termina `BUILD SUCCESSFUL`)
- **Estado:** mitigado (no requiere acción; monitorizar)
- **Síntoma:** `./gradlew :core:domain:test --no-daemon` mostró `e: The daemon has terminated unexpectedly on startup attempt #1 with error code: 0. The daemon process output: 1. Kotlin compile daemon is ready`. Build terminó `BUILD SUCCESSFUL in 30s`, 10/10 tests verdes.
- **Causa probable:** OOM del Kotlin compile daemon (proceso JVM aparte del Gradle daemon) en Codespace con memoria limitada. Tras el fallo, Gradle cae a compilación in-process o reintenta y funciona.
- **Acción:** ninguna. Si se repite frecuentemente, evaluar `kotlin.compiler.execution.strategy=in-process` en `gradle.properties` (evita el daemon separado de Kotlin).
- **Prevención:** monitorizar en próximas sesiones. Si aparece en cada build, aplicar mitigación.
