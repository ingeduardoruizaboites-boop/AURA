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

**Estado real (sesión 11B1):**
- `:core:domain`: Track, Playlist, RepeatMode; PlaybackController (setQueue List<Track>), LibraryRepository (7 métodos). 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests); MediaStoreScanner. **`api(project(":core:domain"))`** (fix visibilidad transitiva).
- `:core:data`: TrackEntity, TrackDao (7 queries), AuraDatabase, TrackMapper, LibraryRepositoryImpl (7 métodos). 33 tests. **`api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`** (fix visibilidad transitiva).
- `:core:playback`: Media3 1.5.0 compilando — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. No incluido en APK de 11B1 (sin dep de `:app` aún; va en 11B2).
- `app/`: **PRIMERA APP EJECUTABLE** — MainActivity con Compose (ComponentActivity + MaterialTheme). Permiso runtime (ActivityResultContracts.RequestPermission) para READ_MEDIA_AUDIO (API 33+) / READ_EXTERNAL_STORAGE (API ≤32). LaunchedEffect(hasPermission) orquesta scan→save→load. LibraryScreen con LazyColumn + TrackRow + botón "Escanear de nuevo". Deps: project(:core:data) + project(:core:media) + Compose (bom, material3, activity-compose, ui, lifecycle-runtime-ktx) + core-ktx. `buildFeatures { compose = true }`. Manifest: MainActivity LAUNCHER + theme builtin. APK debug generado: 8.5 MB.
- `:feature:library`: esqueleto Gradle sin código (UI en :app de momento; se migra a feature en sesión 12).
- ADRs aprobadas: 0001-0009 (ADR-0009 MediaController + alcance 11B1/11B2).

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
