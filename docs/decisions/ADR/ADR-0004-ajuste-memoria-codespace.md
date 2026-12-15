# ADR-0004 — Ajuste de memoria de Gradle para Codespace

- **Fecha:** 2026-12-15
- **Estado:** Aprobado por Eduardo (delegación 2026-12-15)
- **Decisores:** Eduardo, R15 (DevOps), R17 (Infraestructura)

## Contexto
En el primer build en Codespace, el daemon de Gradle fue terminado por OOM
con `org.gradle.jvmargs=-Xmx2048m` y `org.gradle.parallel=true`. El log del
daemon confirma la terminación abrupta sin stacktrace de error.

## Decisión
Para builds en Codespace:
- `org.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=512m -Dfile.encoding=UTF-8`
- `org.gradle.parallel=false`
- `org.gradle.caching=true`
- Ejecutar con `./gradlew build --no-daemon`

## Alternativas consideradas
1. Máquina local con más RAM: válida a largo plazo (ADR-0002), pero el
   Codespace sigue siendo útil para iterar sin salir de la nube.
2. Reducir aún más la memoria (-Xmx1024m): probar solo si persiste OOM.
3. Mantener el valor original: rechazado, mata el daemon.

## Consecuencias
- Builds más lentos en Codespace (sin paralelismo), pero estables.
- En máquina local con RAM suficiente, se puede volver a `parallel=true` y
  `-Xmx2048m` o más. Se decidirá al migrar (ADR-0002).

## Aprobación
Aprobado por delegación explícita de Eduardo (2026-12-15).
