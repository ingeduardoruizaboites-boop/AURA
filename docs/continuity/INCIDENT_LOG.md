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
