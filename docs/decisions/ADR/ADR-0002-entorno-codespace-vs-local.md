# ADR-0002 — Entorno: Codespace para edición/versionado, compilación y pruebas en local

- **Fecha:** 2026-12-15
- **Estado:** Aprobado por Eduardo (delegación 2026-12-15)
- **Decisores:** Eduardo (producto), R15 (DevOps), R17 (Infraestructura)

## Contexto
El repositorio se trabaja actualmente en un GitHub Codespace (`/workspaces/AURA`, usuario `codespace`). Un Codespace:
- No incluye Android Studio ni el SDK de Android preinstalado.
- Tiene emulación y conexión USB a dispositivo físico problemáticas.
- No permite cerrar el criterio "funciona en dispositivo indicado" ni la prueba de reproducción con pantalla apagada.

## Decisión
- **Codespace**: edición, configuración, versionado, documentación de continuidad.
- **Máquina local con Android Studio** (o entorno con emulador acelerado): compilación, pruebas instrumentadas y validación en dispositivo físico de v0.1.

## Alternativas consideradas
1. Instalar SDK de Android en Codespace: viable para compilar, no fiable para emular ni para probar audio/segundo plano.
2. Trabajar todo en local: pierde el Codespace como entorno rápido de edición.
3. Híbrido (elegida): Codespace para edición/versionado, local para build/pruebas reales.

## Consecuencias
- Los builds reportados como válidos deben ejecutarse en local.
- `TEST_MATRIX.md` separará pruebas ejecutadas en Codespace (si las hay) de las ejecutadas en dispositivo real.

## Aprobación
Pendiente de la decisión explícita de Eduardo.
