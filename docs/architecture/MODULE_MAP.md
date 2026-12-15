# MODULE_MAP — AURA

Mapa real de módulos, dependencias y contratos. Contrastado con `settings.gradle.kts` y `build.gradle.kts` reales tras sesión 3.

---

## Módulos de v0.1 — creados (esqueleto Gradle, sin código Kotlin)

| Módulo | Ruta | Plugin | Namespace | Responsabilidad | No debe hacer |
|---|---|---|---|---|---|
| :app | `app/` | android.application + kotlin.android + kotlin.compose | `com.aura.app` | Arranque, navegación raíz, DI, ensamblado. | No consulta MediaStore directamente ni contiene lógica duplicada. |
| :core:domain | `core/domain/` | kotlin.jvm | (JVM puro) | Entidades, reglas puras, contratos PlaybackController, casos de uso. | No depende de UI ni APIs Android. |
| :core:data | `core/data/` | android.library + kotlin.android | `com.aura.core.data` | Room/SQLite, repositorios, cachés, persistencia. | No hace trabajo en tiempo real. |
| :core:media | `core/media/` | android.library + kotlin.android | `com.aura.core.media` | MediaStore, SAF opcional, escaneo paginado, metadata, filtro de no música. | No escanea datos privados ni decodifica en Main Thread. |
| :core:playback | `core/playback/` | android.library + kotlin.android | `com.aura.core.playback` | Media3, MediaSessionService, un deck, cola, controles, audio focus. | Un solo propietario de sesión; sin IA/DSP pesado. |
| :feature:library | `feature/library/` | android.library + kotlin.android | `com.aura.feature.library` | Biblioteca, búsqueda, artistas/álbumes, favoritos, listas manuales, exclusiones. | No es fuente de verdad ni ejecuta análisis pesado. |

**Estado real (sesión 8):**
- `:core:domain`: `Track` (con `path: String`), `Playlist`, `RepeatMode`; `PlaybackController`, `LibraryRepository` (interfaces). 10 tests JUnit verdes. Deps: `testImplementation(libs.junit)`.
- `:core:media`: `TrackFilter` (object con `shouldExclude(path, durationMs)`) + `TrackFilterTest` (32 tests JVM verdes); `MediaStoreScanner` (query a MediaStore + filtro + construye `Track`, sin tests JVM — verificación en dispositivo). Deps: `implementation(project(":core:domain"))`, `testImplementation(libs.junit)`.
- `app/src/main/AndroidManifest.xml`: permisos `READ_EXTERNAL_STORAGE` (maxSdkVersion 32) y `READ_MEDIA_AUDIO` (ADR-0006).
- Resto de módulos (core:data, core:playback, feature:library): esqueleto Gradle sin código.
- ADRs aprobadas: 0001-0006. ADR-0005 (Room+KSP, se aplicará en sesión 9+), ADR-0006 (MediaStore+filtro+permisos, aplicado en sesión 7).

## Módulos futuros (NO crear hasta su etapa)

| Módulo | Etapa |
|---|---|
| :core:audio | v0.2 / v0.5+ |
| :feature:sound-settings | v0.2 |
| :feature:discovery | v0.3–v0.4 |
| :feature:dj | v0.5+ |

## Reglas de dependencias

- Grafo dirigido sin ciclos.
- :core:domain no depende de Android/UI (es JVM puro).
- :core:audio (futuro) no depende de UI, DB, red, ML.
- :feature:dj (futuro) coordina interfaces y planes; mezcla en :core:audio.

## Contratos de integración

- LibraryRepository: solo pistas con permiso válido y elegibilidad compatible.
- PlaybackController: punto único para play/pause/seek/queue/route; MediaSession con único propietario.
- AudioEngine (v0.2+): no implementar en v0.1 salvo prototipo aislado aprobado.
- MusicAnalysisRepository (v0.3+): se crea cuando inicie IA musical.
- SmartPlaylistUseCase (v0.4): solo tracks elegibles; v0.1 solo listas manuales.
- DjSessionDirector (v0.5+): no crear placeholder en v0.1.
- AudioProfileRepository (v0.2+): se crea al desarrollar Sound.

---

**Última verificación contra repo:** sesión 3, commit `bd8dfba`.
