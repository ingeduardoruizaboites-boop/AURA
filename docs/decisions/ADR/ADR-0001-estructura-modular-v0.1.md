# ADR-0001 — Estructura modular inicial de v0.1

- **Fecha:** 2026-12-15
- **Estado:** Aprobado por Eduardo (delegación 2026-12-15)
- **Decisores:** Eduardo (producto), R2 (Arquitecto Principal)

## Contexto
El Prompt Maestro de Continuidad v1.1 define que v0.1 (AURA Player) arranca con seis módulos funcionales mínimos. Las versiones posteriores añaden módulos (`:core:audio`, `:feature:sound-settings`, `:feature:discovery`, `:feature:dj`) solo cuando la etapa correspondiente comienza y existe tarea, contrato y pruebas.

## Decisión
Crear en v0.1 los módulos:
- `:app`
- `:core:domain`
- `:core:data`
- `:core:media`
- `:core:playback`
- `:feature:library`

No crear módulos futuros hasta su etapa.

## Alternativas consideradas
1. **Monolito inicial**: una sola app con paquetes. Menor configuración, pero límites difusos al crecer.
2. **Modular desde v0.1** (elegida): mayor configuración inicial, límites claros y alineados con el Prompt Maestro.

## Consecuencias
- Se necesita `settings.gradle.kts` con los seis módulos y reglas de dependencias.
- Cada módulo tendrá su `build.gradle.kts` mínimo sin código placeholder.

## Aprobación
Pendiente de la decisión explícita de Eduardo (nivel 1 de autoridad).
