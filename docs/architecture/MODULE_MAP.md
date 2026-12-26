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

**Estado real (sesión 12B1):**
- `:core:domain`: Track, Playlist, RepeatMode; PlaybackController (setQueue List<Track>), LibraryRepository (7 métodos). 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests); MediaStoreScanner. **`api(project(":core:domain"))`**.
- `:core:data`: TrackEntity, TrackDao (7 queries), AuraDatabase, TrackMapper, LibraryRepositoryImpl (7 métodos). 33 tests. **`api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`**.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. **`api(project(":core:domain"))` + `api(media3-*)`**.
- `app/`: **UI GLASS ACTIVA — reproducción temporalmente rota (restaura 12B2c)**. `MainActivity.setContent { MaterialTheme { MainAppRoot() } }` — `MainAppRoot` es la UI activa. **`MainAppRoot.kt` (164 líneas)**: permission state + `LaunchedEffect(hasPermission)` con `MediaStoreScanner.scan() → libraryRepository.saveTracks()` + `initialScanDone` state + `when`: `!hasPermission → PermissionRequestScreen`, `!initialScanDone → LoadingScreen`, else `Scaffold(bottomBar={AuraBottomNav}, content={AuraNavHost})`. Sub-composables `PermissionRequestScreen` + `LoadingScreen`. `onNavigate` con patrón Compose Navigation. **`AppRoot`, `LibraryScreen`, `TrackRow` de `:app` son dead code** (definidos pero no renderizados; se eliminan en 12B2c). **Reproducción NO funciona en 12B2b** — `MainAppRoot` no tiene MediaController ni onTrackClick aún (restaura en 12B2c). App muestra: 3 tabs glass + Home count + Library tracks + Search placeholder. APK 12B2b 12 MB. Dep nueva `navigation-compose` en `:app/build.gradle.kts`. Diagnostics.kt intacto. Manifest sin cambios.
- `:feature:library`: **COMPLETO PARA 12B1** (design system + navegación + screens funcionales):
  - `design/`: DesignTokens, GlassCard, GlassButton, GlassIconButton
  - `navigation/`: `Screen.kt` (sealed: Home, Search, Library), `AuraBottomNav.kt` (GlassCard + Row + 3 NavItem con Icons.AutoMirrored.Filled.List para Library), `AuraNavHost.kt` (NavHost con 3 composable(route) + libraryRepository param)
  - `state/`: `LibraryUiState.kt` (sealed: Loading/Empty/Success(tracks)/Error(message))
  - `components/`: `TrackItem.kt` (GlassCard clickable + title + artist-album), `SectionHeader.kt` (titleLarge)
  - `screens/library/`: `LibraryViewModel.kt` (ViewModel + StateFlow + viewModelScope + loadTracks + Factory), `LibraryScreen.kt` (viewModel(factory) + collectAsStateWithLifecycle + when(uiState) + LazyColumn con TrackItem)
  - `screens/home/`: `HomeScreen.kt` funcional mínimo (LaunchedEffect + track count + SectionHeader + "Próximamente" para secciones complejas; sin ViewModel aún)
  - `screens/search/`: `SearchScreen.kt` placeholder ("Próximamente: búsqueda — sesión 13")
  - `src/test/`: `LibraryViewModelTest.kt` (4 tests: init→Success, init→Empty, init→Error, loadTracks→refresh). `FakeLibraryRepository` con 7 métodos.
  - Deps nuevas (TOML): `androidx-navigation-compose`, `lifecycle-viewmodel-compose`, `lifecycle-viewmodel-ktx`, `lifecycle-runtime-compose`, `kotlinx-coroutines-android`, `kotlinx-coroutines-test`, `material-icons-core`
  - Compila. 4 tests verdes. Sin ViewModel para Home/Search. Sin Player UI (12C). Sin Search funcional (13). Sin Favorites/Playlists (13). Sin Artists/Albums/Folders/Repeat/Shuffle UI (14).
- ADRs aprobadas: 0001-0011.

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
