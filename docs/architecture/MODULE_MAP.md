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

**Estado real (sesión 11B2):**
- `:core:domain`: Track, Playlist, RepeatMode; PlaybackController (setQueue List<Track>), LibraryRepository (7 métodos). 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests); MediaStoreScanner. **`api(project(":core:domain"))`** (fix visibilidad transitiva).
- `:core:data`: TrackEntity, TrackDao (7 queries), AuraDatabase, TrackMapper, LibraryRepositoryImpl (7 métodos). 33 tests. **`api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`** (fix visibilidad transitiva).
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. **`api(project(":core:domain"))` + `api(media3-*)`** (fix visibilidad transitiva, 3er caso). Ahora sí incluido en `:app` (dep añadida en 11B2).
- `app/`: **APP EJECUTABLE CON REPRODUCCIÓN** — MainActivity + Compose. Permiso runtime. scan→save→load. LibraryScreen (LazyColumn + TrackRow clickable + botones "Escanear" + "Play/Pausa"). MediaController (Media3) en LaunchedEffect (SessionToken + buildAsync + ListenableFuture + MoreExecutors.directExecutor). PlaybackControllerImpl(mediaController). Player.Listener.onIsPlayingChanged. Click TrackRow → setQueue + play. DisposableEffect release. Diagnostics.kt (ADR-0010): session log en getExternalFilesDir("diagnostics")/session-YYYY-MM-DD-HHmmss.log, formato [HH:mm:ss.SSS] EVENT | k=v, @Synchronized, 14 eventos. Deps: project(:core:data, :core:media, :core:playback) + Compose (bom, material3, activity-compose, ui, lifecycle-runtime-ktx) + core-ktx. Manifest: LAUNCHER + 4 permisos (READ_EXTERNAL_STORAGE maxSdk 32, READ_MEDIA_AUDIO, FOREGROUND_SERVICE, FOREGROUND_SERVICE_MEDIA_PLAYBACK) + theme builtin. APK debug: 13 MB (vs 8.5 MB 11B1 — Media3+Guava añadieron ~4.5 MB). Service MediaSessionService en merged manifest verificado.
- `:feature:library`: esqueleto sin código (UI en :app; migración en sesión 12).
- ADRs aprobadas: 0001-0010 (ADR-0010 Diagnostics log exportable).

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
