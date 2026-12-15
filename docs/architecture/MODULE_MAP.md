# MODULE_MAP — AURA

Mapa de módulos, dependencias y contratos. Contrastar con `settings.gradle.kts` real cuando exista.

---

## Módulos de v0.1 (planificados, aún sin Gradle)

| Módulo | Responsabilidad | No debe hacer |
|---|---|---|
| `:app` | Arranque, navegación raíz, DI y ensamblado de funciones activas. | No consulta MediaStore directamente ni contiene lógica duplicada. |
| `:core:domain` | Entidades básicas, reglas puras, contratos PlaybackController y casos de uso actuales. | No depende de UI ni APIs Android concretas. |
| `:core:data` | Room/SQLite, repositorios, cachés y persistencia de pistas, favoritos y listas manuales. | No hace trabajo en tiempo real. |
| `:core:media` | MediaStore, SAF opcional, escaneo paginado, metadata y filtro de no música. | No escanea datos privados ni decodifica pistas en Main Thread. |
| `:core:playback` | Media3, MediaSessionService, reproducción normal de un deck, cola, controles y audio focus. | Un solo propietario de sesión; sin IA/DSP pesado. |
| `:feature:library` | Biblioteca, búsqueda, artistas/álbumes, favoritos, listas manuales y exclusiones. | No ser fuente de verdad ni ejecutar análisis pesado. |

## Módulos futuros (NO crear hasta su etapa)

| Módulo | Etapa |
|---|---|
| `:core:audio` | v0.2 / v0.5+ |
| `:feature:sound-settings` | v0.2 |
| `:feature:discovery` | v0.3–v0.4 |
| `:feature:dj` | v0.5+ |

## Reglas de dependencias
- Grafo dirigido sin ciclos.
- `:core:domain` no depende de módulos Android/UI.
- `:core:audio` no depende de UI, DB, red ni ML.
- `:feature:dj` coordina interfaces y planes; la mezcla ocurre en `:core:audio`.

## Contratos de integración
- `LibraryRepository`: entrega solo pistas con permiso válido y elegibilidad compatible.
- `PlaybackController`: punto único para play/pause/seek/queue/route; MediaSession con un único propietario.
- `AudioEngine` (v0.2+): no implementar en v0.1 salvo prototipo aislado aprobado.
- `MusicAnalysisRepository` (v0.3+): se crea cuando inicie IA musical.
- `SmartPlaylistUseCase` (v0.4): solo tracks elegibles; v0.1 solo listas manuales.
- `DjSessionDirector` (v0.5+): no crear placeholder en v0.1.
- `AudioProfileRepository` (v0.2+): se crea al desarrollar Sound.

---

**Estado real del repo:** los módulos existen solo como carpetas con `.gitkeep`. No hay `build.gradle.kts`, ni código, ni dependencias.
