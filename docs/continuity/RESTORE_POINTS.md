# RESTORE_POINTS — AURA

Inventario de checkpoints, tags, commit hashes, bundles y verificación.

---

## Estado actual
- Sin checkpoint estable.
- El único commit (`194482d`, Initial commit) no es un checkpoint de producto: no hay build ni pruebas.

## Primer checkpoint
Se creará tras el primer `BUILD SUCCESSFUL` con pruebas pertinentes pasando.

---

## Plantilla para futuras entradas
### Checkpoint NNNN — YYYY-MM-DD
- **Tag:** `checkpoint/vX.Y-NN`
- **Commit hash:**
- **Bundle (si existe):** ruta + verificación
- **Build verificado:** comando + resultado
- **Pruebas verificadas:** comando + resultado
- **Notas:**

## Hito de configuración C-0001 — 2026-12-15
- **Tipo:** hito de configuración, NO checkpoint de producto.
- **Commit:** `e3572d4`
- **Build:** no aplica (sin Gradle).
- **Pruebas:** no aplica.
- **Uso:** punto de retorno para deshacer cambios posteriores de configuración.


## Sesión 3 — Esqueleto Gradle v0.1
- **Commit:** `bd8dfba`
- **Tipo:** hito de configuración C-0002 (NO checkpoint de producto).
- **Build:** no ejecutado aún (requiere máquina local).
- **Pruebas:** no aplica.
- **Contenido:** 10 archivos Gradle (settings, build raíz, gradle.properties, libs.versions.toml, 6 build.gradle.kts de módulo); 6 .gitkeep borrados.
- **Próximo paso:** gradle wrapper + ./gradlew build en local → primer BUILD SUCCESSFUL → checkpoint de producto C-0001.
