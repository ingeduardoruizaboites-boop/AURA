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

**Estado real (sesión 12A):**
- `:core:domain`: Track, Playlist, RepeatMode; PlaybackController (setQueue List<Track>), LibraryRepository (7 métodos). 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests); MediaStoreScanner. **`api(project(":core:domain"))`**.
- `:core:data`: TrackEntity, TrackDao (7 queries), AuraDatabase, TrackMapper, LibraryRepositoryImpl (7 métodos). 33 tests. **`api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`**.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. **`api(project(":core:domain"))` + `api(media3-*)`**.
- `app/`: **APP EJECUTABLE CON REPRODUCCIÓN** (validada V-0001 en Cubot Android 16). MainActivity + Compose. Permiso runtime. scan→save→load. LibraryScreen minimal. MediaController + PlaybackControllerImpl + Play/Pausa. Diagnostics.kt. Manifest: LAUNCHER + 4 permisos. APK debug 13 MB. **Nueva dep: `implementation(project(":feature:library"))`** (declarada pero sin consumidor aún; refactor de MainActivity va en 12B).
- `:feature:library`: **MÓDULO ACTIVADO (sesión 12A)** — design system glass:
  - `design/DesignTokens.kt` (51 líneas): AuraColors (dark+light+shared), AuraSpacing (xs/sm/md/lg/xl), AuraRadii (Small/Medium/Large/Pill), AuraMotion (durations + easings)
  - `design/GlassCard.kt` (33 líneas): composable glass card con isSystemInDarkTheme + background + border + RoundedCornerShape
  - `design/GlassButton.kt` (51 líneas): glass pill button con clickable + ripple + RowScope content
  - `design/GlassIconButton.kt` (48 líneas): glass circle icon button
  - `plugins`: android.library + kotlin.android + **kotlin.compose**; `buildFeatures { compose = true }`. Deps: `api(project(":core:domain"))` + Compose (bom, ui, ui-graphics, material3, foundation). `libs.versions.toml`: nueva dep `androidx-foundation`.
  - Sin navegación, sin ViewModels, sin screens aún (12B, 12C).
- ADRs aprobadas: 0001-0011 (ADR-0011 visión UI/UX + addendum glass sin blur real).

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
