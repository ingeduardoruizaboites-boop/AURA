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
