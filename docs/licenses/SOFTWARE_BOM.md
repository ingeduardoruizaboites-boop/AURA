# SOFTWARE_BOM — AURA

Inventario de librerías, modelos, pesos, datasets, códecs y licencias.

Bloquea distribución cuando una licencia no esté aclarada.

---

## Estado
Sin dependencias integradas. El repo solo contiene configuración inicial y documentación.

---

## Plantilla

| Componente | Versión | Tipo | Licencia código | Licencia pesos/datos | Uso | Estado |
|---|---|---|---|---|---|---|
| JUnit | 4.13.2 | test-only | Apache 2.0 | N/A | Unit tests JVM (:core:domain) | Integrado |
| Room | 2.6.1 | runtime | Apache 2.0 | N/A | Persistencia local (:core:data) | Integrado |
| KSP | 2.0.21-1.0.27 | build-time | Apache 2.0 | N/A | Procesador anotaciones Room | Integrado |

## Regla
Ninguna biblioteca, modelo, dataset, códec o dependencia se integra sin verificar: licencia del código, licencia de pesos/datos (si aplica), compatibilidad, mantenimiento, tamaño y rendimiento.
