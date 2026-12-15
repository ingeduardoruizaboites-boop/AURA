# LESSONS_LEARNED — AURA

Bitácora append-only de errores, causas raíz, intentos fallidos, solución verificada y prevención.

No se afirma aprendizaje sin evidencia escrita en este archivo y verificada en el repositorio.

---

## Estado inicial
Sin lecciones registradas. El proyecto acaba de arrancar.

---

## Plantilla para futuras entradas

### YYYY-MM-DD — Título breve
- **Contexto:**
- **Síntoma:**
- **Causa raíz:**
- **Intentos fallidos:**
- **Solución verificada (commit/PR):**
- **Prevención:**

## 2026-12-15 — Pegado de heredocs largos se corrompe
- **Síntoma:** contenido pegado se corta y mezcla con texto de otro buffer; el heredoc termina antes de tiempo y el resto va al shell como basura.
- **Mitigación:** heredocs < 15 líneas; verificar `wc -l` + `cat` antes de `git add`.
- **Lección:** no commitear un archivo nuevo sin verificar su contenido real primero.

## 2026-12-15 — Heredocs múltiples en un solo pegado se corrompen (3ra vez)
- **Síntoma:** dos o más heredocs pegados juntos en terminal; el segundo o tercero se corta a mitad y el resto del pegado se mezcla con basura que llega al shell.
- **Mitigación:** un heredoc por bloque pegado; esperar prompt `$`; verificar `wc -l` tras cada uno; no agrupar.
- **Lección:** agrupar comandos con heredocs en un solo pegado es la causa raíz. No es "longitud" — es cantidad de heredocs por pegado.


## 2026-12-15 — Display del terminal glitchea sin corromper archivos
- **Síntoma:** el echo del pegado muestra texto mezclado/basura en la terminal, pero los archivos escritos por Python están íntegros.
- **Causa:** glitch de renderizado del terminal del Codespace, no del contenido.
- **Mitigación:** confiar en `wc -l` + `cat`/`tail` antes de asumir corrupción. No reconstruir un archivo sin verificarlo primero.
- **Lección:** la verificación real es el `wc -l` + `cat` del archivo, no el echo del pegado.


## 2026-12-15 — Gradle OOM en Codespace: reducir heap + sin paralelo + sin daemon
- **Síntoma:** `Gradle build daemon disappeared unexpectedly` a mitad del build.
- **Causa raíz:** memoria del Codespace insuficiente para Gradle con `-Xmx2048m` y `parallel=true`.
- **Solución verificada (commit `2eed05b`):** `-Xmx1536m -XX:MaxMetaspaceSize=512m`, `org.gradle.parallel=false`, ejecutar con `--no-daemon`. Build exitoso en 1m 15s.
- **Prevención:** usar esta configuración en Codespace; si persiste, bajar a `-Xmx1024m`. En máquina local con más RAM, revertir a valores mayores.
- **Lección:** "Gradle build daemon disappeared" en contenedores casi siempre es OOM. Antes de sospechar código, revisar `dmesg` o la config de memoria del contenedor.
