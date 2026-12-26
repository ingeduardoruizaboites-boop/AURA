# RESTORE_POINTS — AURA

Inventario de checkpoints, tags, commit hashes, bundles y verificación.

---

## Estado actual
- Sin checkpoint estable.
- El único commit (`194482d`, Initial commit) no es un checkpoint de producto: no hay build ni pruebas.

## Primer checkpoint
Se creará tras el primer `BUILD SUCCESSFUL` con pruebas pertinentes pasando.

---

## Plantilla para futuras entradas
### Checkpoint NNNN — YYYY-MM-DD
- **Tag:** `checkpoint/vX.Y-NN`
- **Commit hash:**
- **Bundle (si existe):** ruta + verificación
- **Build verificado:** comando + resultado
- **Pruebas verificadas:** comando + resultado
- **Notas:**

## Hito de configuración C-0001 — 2026-12-15
- **Tipo:** hito de configuración, NO checkpoint de producto.
- **Commit:** `e3572d4`
- **Build:** no aplica (sin Gradle).
- **Pruebas:** no aplica.
- **Uso:** punto de retorno para deshacer cambios posteriores de configuración.


## Sesión 3 — Esqueleto Gradle v0.1
- **Commit:** `bd8dfba`
- **Tipo:** hito de configuración C-0002 (NO checkpoint de producto).
- **Build:** no ejecutado aún (requiere máquina local).
- **Pruebas:** no aplica.
- **Contenido:** 10 archivos Gradle (settings, build raíz, gradle.properties, libs.versions.toml, 6 build.gradle.kts de módulo); 6 .gitkeep borrados.
- **Próximo paso:** gradle wrapper + ./gradlew build en local → primer BUILD SUCCESSFUL → checkpoint de producto C-0001.

## Hito B-0001 — 2026-12-15 — Primer BUILD SUCCESSFUL del esqueleto
- **Tipo:** hito de build verificado, NO checkpoint de producto.
- **Commit:** `2eed05b` (wrapper + manifest + gradle.properties ajustado)
- **Comando:** `./gradlew build --no-daemon` (en Codespace, `ANDROID_HOME=/home/codespace/android-sdk`, JDK 17)
- **Resultado:** `BUILD SUCCESSFUL in 1m 15s`, 348 actionable tasks (139 executed, 39 from cache, 170 up-to-date)
- **Qué compila:** 6 módulos (`app`, `core:domain`, `core:data`, `core:media`, `core:playback`, `feature:library`), manifest mínimo, lint corrió.
- **Qué NO tiene todavía:** código Kotlin, tests, app ejecutable, pantallas, dispositivo probado.
- **Por qué NO es checkpoint de producto:** no cumple “funciona en dispositivo indicado” ni “interfaz completa” ni “pruebas pertinentes” de la definición de terminado del Prompt Maestro.
- **Uso:** punto de retorno técnico para empezar a escribir código real de v0.1.
- **Primer checkpoint de producto:** pendiente. Será cuando v0.1 tenga código funcional, tests, y se pruebe en dispositivo real.

## Hito T-0001 — 2026-12-15 — Primer test unitario verde
- **Tipo:** hito de test verificado, NO checkpoint de producto.
- **Commit:** `e44f69b` (feat(domain): Track + tests unitarios)
- **Comando:** `./gradlew :core:domain:test --no-daemon`
- **Resultado:** `BUILD SUCCESSFUL in 55s`, 4 actionable tasks executed.
- **Evidencia XML:** `core/domain/build/test-results/test/TEST-com.aura.core.domain.model.TrackTest.xml`: tests=3, failures=0, errors=0, skipped=0.
- **Qué hay:** `Track.kt` (data class con 6 campos) + `TrackTest.kt` (3 tests: equals, copy, not-equals).
- **Qué NO hay todavía:** Playlist, RepeatMode, contratos, resto de domain; resto de módulos sin código.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado, casos de uso completos.

## Hito T-0002 — 2026-12-15 — 10 tests unitarios verdes en :core:domain
- **Tipo:** hito de test verificado, NO checkpoint de producto.
- **Commit:** `43c9a0c` (feat(domain): Playlist, RepeatMode, contratos PlaybackController y LibraryRepository — 10 tests verdes)
- **Comando:** `./gradlew :core:domain:test --no-daemon`
- **Resultado:** `BUILD SUCCESSFUL in 30s`, 4 tasks executed.
- **Evidencia XML:** 3 XMLs, 10 tests, 0 failures: TrackTest (3) + PlaylistTest (4) + RepeatModeTest (3).
- **Qué hay:** 3 modelos (Track, Playlist, RepeatMode) + 2 contratos (PlaybackController, LibraryRepository) + 3 archivos de test.
- **Qué NO hay:** implementación de contratos; resto de módulos sin código; tests instrumentados; UI.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, implementación de repos/playback, dispositivo probado.

## Hito C-0003 — 2026-12-15 — Configuración para :core:media lista
- **Tipo:** hito de configuración, NO checkpoint de producto.
- **Commit:** `62e1927` (feat(media): ADR-0005 Room+KSP, ADR-0006 MediaStore+filtro+permisos, Track.path, :core:media dep a domain)
- **Qué se hizo:** ADR-0005 (Room+KSP futuro), ADR-0006 (MediaStore+filtro+permisos), manifest con 2 permisos, `Track.path: String` añadido, `:core:media` con dep a `:core:domain`.
- **Verificación:** `./gradlew :core:domain:test --no-daemon` → BUILD SUCCESSFUL (10/10 verdes con Track.path); `./gradlew :core:media:compileDebugKotlin --no-daemon` → BUILD SUCCESSFUL (dep resuelve).
- **Qué NO hay:** código de `:core:media` aún; sin Room aplicado; sin app ejecutable.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado, casos de uso completos.

## Hito T-0003 — 2026-12-15 — 32 tests unitarios verdes en :core:media
- **Tipo:** hito de test verificado, NO checkpoint de producto.
- **Commit:** `3e53c42` (feat(media): TrackFilter + TrackFilterTest (32 tests verdes) + MediaStoreScanner)
- **Comando:** `./gradlew :core:media:test --no-daemon`
- **Resultado:** `BUILD SUCCESSFUL in 47s`, 32 actionable tasks.
- **Evidencia XML:** `core/media/build/test-results/testDebugUnitTest/TEST-com.aura.core.media.filter.TrackFilterTest.xml`: tests=32, failures=0, errors=0, skipped=0. También en `testReleaseUnitTest`.
- **Qué hay:** `TrackFilter` (object con `shouldExclude(path, durationMs)`) + `TrackFilterTest` (32 tests JVM); `MediaStoreScanner` (query + filtro + construye `Track`, sin tests JVM — verificación en dispositivo).
- **Total proyecto:** 42 tests verdes (10 domain + 32 media).
- **Qué NO hay:** tests de `MediaStoreScanner` (requiere Android APIs — verificación en dispositivo); implementación de `LibraryRepository` con Room; `:core:playback`; UI; app ejecutable.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado, casos de uso completos.


## Hito C-0004 — 2026-12-15 — KSP + Room configurados en :core:data
- **Tipo:** hito de configuración, NO checkpoint de producto.
- **Commit:** `b0152b2` (build(data): KSP 2.0.21-1.0.27 + Room 2.6.1 en :core:data)
- **Qué se hizo:** KSP 2.0.21-1.0.27 añadido a `libs.versions.toml` + plugin `com.google.devtools.ksp`; `core/data/build.gradle.kts` con plugin KSP + deps `room-runtime`, `room-ktx`, `ksp(room-compiler)`.
- **Verificación:** `./gradlew :core:data:compileDebugKotlin --no-daemon` → BUILD SUCCESSFUL in 42s (5 tasks executed). KSP procesó sin errores, Room compiló.
- **Versiones confirmadas:** KSP 2.0.21-1.0.27 (Maven Central 200), Room 2.6.1, Kotlin 2.0.21, AGP 8.7.2.
- **Qué NO hay:** entidades Room, DAO, mappers, LibraryRepository impl; tests de `:core:data`.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado.


## Hito C-0005 — 2026-12-16 — Room genera código real en :core:data (KSP + entidades + DAO + Database)
- **Tipo:** hito de configuración, NO checkpoint de producto.
- **Commit:** `2bad4d8` (docs(continuity): cierre sesión 9B1 — Room generando código real, incidente MallaLocate resuelto)
- **Qué se hizo:** TrackEntity (@Entity tableName="tracks", @PrimaryKey sin autoGenerate, 7 campos), TrackDao (@Dao con 5 queries suspend), AuraDatabase (@Database v1 singleton). KSP procesó anotaciones y generó `AuraDatabase_Impl.java` y `TrackDao_Impl.java` en `core/data/build/generated/ksp/debug/java/`.
- **Verificación:** `./gradlew :core:data:compileDebugKotlin --no-daemon` = BUILD SUCCESSFUL in 53s. KSP generated confirmados en filesystem.
- **Incidente en la sesión:** código de otra app (MallaLocate) contaminó commit `acbcf0b` (mezclado con el trabajo 9B1); limpiado en commit `77ac1ce` (rm -rf app/src/main/java/com/mallalocate). Ver INCIDENT_LOG.
- **Qué NO hay:** mappers (`TrackMapper`), `TrackMapperTest`, `LibraryRepositoryImpl` (sesión 9B2).
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado.

## Hito T-0004 — 2026-12-16 — 12 tests unitarios verdes en :core:data
- **Tipo:** hito de test verificado, NO checkpoint de producto.
- **Commit:** `72aad23` (feat(data): :core:data completo — TrackMapper + LibraryRepositoryImpl + TrackDao ampliado + fix dep domain; 12 tests verdes)
- **Comando:** `./gradlew :core:data:test --no-daemon`
- **Resultado:** `BUILD SUCCESSFUL in 35s`, 38 actionable tasks.
- **Evidencia XML:** `core/data/build/test-results/testDebugUnitTest/TEST-com.aura.core.data.mapper.TrackMapperTest.xml`: tests=12, failures=0, errors=0, skipped=0. También en testReleaseUnitTest.
- **Total proyecto:** 54 tests verdes (10 domain + 32 media + 12 data).
- **Qué hay:** `TrackMapper` (extensiones toDomain/toEntity) + `TrackMapperTest` (12 tests JVM); `TrackDao` con 7 queries (getAll, getById, search, getByAlbum, getByArtist, insertAll, deleteAll); `LibraryRepositoryImpl` con 5 métodos suspend + withContext Dispatchers.IO.
- **Qué NO hay:** tests de `LibraryRepositoryImpl` (glue trivial); tests de Room DAO (requiere instrumented); `:core:playback`; UI; app ejecutable.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado, casos de uso completos.

## Hito C-0006 — 2026-12-16 — :core:data completo (Room + mappers + LibraryRepositoryImpl)
- **Tipo:** hito de configuración + código, NO checkpoint de producto.
- **Commit:** `72aad23` (feat(data): :core:data completo — TrackMapper + LibraryRepositoryImpl + TrackDao ampliado + fix dep domain; 12 tests verdes)
- **Qué se hizo:** `LibraryRepositoryImpl` (5 métodos suspend con withContext Dispatchers.IO), `TrackMapper` (extensiones toDomain/toEntity), `TrackMapperTest` (12 tests JVM), `TrackDao` ampliado con getByAlbum + getByArtist, fix de dependencia `:core:data` → `:core:domain`.
- **Verificación:** `:core:data:compileDebugKotlin` = BUILD SUCCESSFUL in 30s; `:core:data:test` = BUILD SUCCESSFUL in 35s (12/12 tests).
- **Qué NO hay:** `:core:playback`, `:feature:library`, `:app` con Activity; integración scan→save (MediaStoreScanner → LibraryRepositoryImpl); app ejecutable.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado, casos de uso completos.

## Hito T-0005 — 2026-12-18 — 33 tests unitarios verdes en :core:data
- **Tipo:** hito de test verificado, NO checkpoint de producto.
- **Commit:** `d7874b8` (feat(data): integración scan→save→load — ADR-0007, saveTracks/clearAll, FakeTrackDao, 21 tests repo; total 75 tests verdes)
- **Comando:** `./gradlew :core:data:test --no-daemon`
- **Resultado:** `BUILD SUCCESSFUL in 1m 29s`, 38 actionable tasks.
- **Evidencia XML:** `TEST-com.aura.core.data.repository.LibraryRepositoryImplTest.xml`: tests=21, failures=0, errors=0. `TEST-com.aura.core.data.mapper.TrackMapperTest.xml`: tests=12.
- **Total proyecto:** 75 tests verdes (10 domain + 32 media + 33 data).
- **Qué hay:** `LibraryRepositoryImplTest` (21 tests JVM con `FakeTrackDao`), `TrackMapperTest` (12 tests). `LibraryRepository` (domain) con 7 métodos: getAllTracks, getTrackById, searchTracks, getTracksByAlbum, getTracksByArtist, saveTracks, clearAll. `LibraryRepositoryImpl` implementando los 7.
- **Qué NO hay:** tests de Room DAO real (requiere instrumented); `:core:playback`; UI; app ejecutable.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado, casos de uso completos.

## Hito C-0007 — 2026-12-18 — Integración scan→save→load (ADR-0007)
- **Tipo:** hito de configuración + código, NO checkpoint de producto.
- **Commit:** `d7874b8` (feat(data): integración scan→save→load — ADR-0007, saveTracks/clearAll, FakeTrackDao, 21 tests repo; total 75 tests verdes)
- **Qué se hizo:** ADR-0007 aprobada (B1: 2 métodos en `LibraryRepository`). `LibraryRepository.kt` +2 métodos (saveTracks, clearAll). `LibraryRepositoryImpl.kt` +2 métodos con withContext IO + import toEntity. `FakeTrackDao.kt` in-memory replicando semántica Room (REPLACE, sort, search case-insensitive). `LibraryRepositoryImplTest.kt` 21 tests JVM.
- **Verificación:** `:core:data:compileDebugKotlin` = BUILD SUCCESSFUL; `:core:data:test` = BUILD SUCCESSFUL in 1m 29s (33/33 tests: 12 mapper + 21 repo impl).
- **Qué NO hay:** `:core:playback` (Media3), `:feature:library` (UI), `:app` con Activity. La orquestación del flujo scan→save→load (llamar scanner.scan() + repo.saveTracks + repo.getAllTracks) se hará en `:feature:library` o `:app` en sesiones 11-12.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado.

## Hito C-0008 — 2026-12-18 — :core:playback compilando con Media3
- **Tipo:** hito de configuración + código, NO checkpoint de producto.
- **Commit:** `597fb14` (feat(playback): :core:playback con Media3 — PlaybackControllerImpl + AuraMediaSessionService + ADR-0008 setQueue(List<Track>))
- **Qué se hizo:** ADR-0008 aprobada. `PlaybackController` (domain) cambio de firma `setQueue(tracks: List<Track>, startIndex)`. `:core:playback` con deps Media3 1.5.0 (exoplayer + session + common) + coroutines + domain. `PlaybackControllerImpl` (6 métodos con withContext Main.immediate + toMediaItem helper). `AuraMediaSessionService` (MediaSessionService con ExoPlayer + AudioAttributes + handleAudioBecomingNoisy + onGetSession + onDestroy). Manifest del módulo con `<service foregroundServiceType="mediaPlayback" exported intent-filter>`.
- **Verificación:** `./gradlew :core:playback:compileDebugKotlin --no-daemon` = BUILD SUCCESSFUL in 1m 50s (8 tasks: 5 executed, 3 from cache). Media3 1.5.0 + Kotlin 2.0.21 + AGP 8.7.2 compatibles.
- **Sin tests JVM:** Media3 es Android APIs (validación real en dispositivo en sesión 11B). No se añade Robolectric (ADR-0005).
- **Qué NO hay:** `:app` ejecutable (Activity + permiso runtime + orquestación scan→save→load→reproducir + validación en dispositivo). Sin `:feature:library`. Sin prueba en dispositivo aún.
- **Por qué NO es checkpoint de producto:** falta app ejecutable, UI, dispositivo probado (validación pendiente sesión 11B).


## Hito C-0009 — 2026-12-19 — Primera APK instalable de la app
- **Tipo:** hito de app ejecutable, NO checkpoint de producto (falta validación en dispositivo).
- **Commit:** `bb3cdd3` (feat(app): primera APK instalable — MainActivity Compose + permiso runtime + scan→save→load; fix api en :core:data y :core:media)
- **APK:** `app/build/outputs/apk/debug/app-debug.apk`, 8.5 MB, Android package válido. Generada con `./gradlew :app:assembleDebug --no-daemon` = BUILD SUCCESSFUL in 2m (77 tasks: 23 executed, 54 up-to-date).
- **Qué hay en la app:** MainActivity + Compose (MaterialTheme + Surface). Permiso runtime (READ_MEDIA_AUDIO en API 33+ / READ_EXTERNAL_STORAGE en API ≤32) via ActivityResultContracts.RequestPermission. LaunchedEffect(hasPermission) orquesta scan→save→load. LibraryScreen con LazyColumn + TrackRow (título + artista + álbum) + botón "Escanear de nuevo". Sin reproducción aún (11B2).
- **Fix importante:** `implementation` → `api` en `:core:data` (project domain + room.runtime) y `:core:media` (project domain). Sin esto, `:app` no veía `Track`, `RoomDatabase`, `LibraryRepository` (visibilidad no transitiva de `implementation`).
- **Qué NO hay:** reproducción (MediaController + PlaybackControllerImpl + Play/Stop — sesión 11B2); `:feature:library` separada; design tokens; validación en dispositivo; UI pulida.
- **Por qué NO es checkpoint de producto:** falta validación en dispositivo real (instalar, permiso, lista carga, reproducción, notificación, audio focus, segundo plano).


## Hito C-0010 — 2026-12-19 — APK con reproducción + Diagnostics log (validación empírica pendiente)
- **Tipo:** hito de app ejecutable con reproducción + sistema de diagnóstico, NO checkpoint de producto (falta validación empírica en dispositivo).
- **Commit:** `59e3c99` (feat(app): reproducción con MediaController + Diagnostics log (ADR-0010); fix api en :core:playback — APK 13 MB)
- **APK:** `app/build/outputs/apk/debug/app-debug.apk`, 13 MB (vs 8.5 MB de 11B1 — Media3 + Guava añadieron ~4.5 MB). Manifest merged verificado: service AuraMediaSessionService con foregroundServiceType="mediaPlayback" + 4 permisos AURA + 2 transitivos (ACCESS_NETWORK_STATE, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION de Media3/AndroidX).
- **Qué se hizo:** ADR-0010 (Diagnostics log). Diagnostics.kt (session log exportable en getExternalFilesDir("diagnostics")). MainActivity: MediaController async (SessionToken + buildAsync + ListenableFuture + MoreExecutors.directExecutor), PlaybackControllerImpl, Player.Listener.onIsPlayingChanged, LibraryScreen con Play/Pause + TrackRow clickable, 14 eventos instrumentados. Manifest: FOREGROUND_SERVICE + FOREGROUND_SERVICE_MEDIA_PLAYBACK. app/build.gradle.kts: project(":core:playback"). Fix api en :core:playback (3er caso implementation→api: project domain + 3 Media3).
- **Verificación:** :app:compileDebugKotlin BUILD SUCCESSFUL in 2m 13s; :app:assembleDebug BUILD SUCCESSFUL in 1m 28s (96 tasks); APK 13 MB generada.
- **Qué NO hay:** validación empírica en dispositivo real (instalar, ejecutar, lista carga, reproducción audible, notificación, audio focus, segundo plano). :feature:library separada. Design tokens.
- **Por qué NO es checkpoint de producto:** falta validación empírica en dispositivo. La APK existe y compila, pero no se ha ejecutado en hardware real aún.

## Hito V-0001 — 2026-12-21 — Validación empírica exitosa: vertical slice de reproducción funciona en dispositivo real
- **Tipo:** hito de validación empírica (dispositivo real), NO checkpoint de producto v0.1 completo.
- **Dispositivo:** Cubot KingKong ES 5, Android 16, app v0.1.0-alpha01 (APK debug 13 MB, commit `59e3c99`).
- **Validado por Eduardo (tester):** app abre sin crash, permiso runtime funciona, 1000+ tracks cargan, click en track suena, notificación Media3 con metadatos aparece, audio focus funciona (YouTube pausa), segundo plano funciona (pantalla apagada). Sin errores visibles ni crashes.
- **Qué cadena completa se validó:** MediaStore → TrackFilter → saveTracks (Room) → getAllTracks → LazyColumn → click → MediaController → ExoPlayer → audio → notificación Media3 → segundo plano → audio focus.
- **Tests empíricos ejecutados:** T-0001 (arranque), T-0002 (segundo plano), T-0007 (filtro implícito), T-0008 (permiso), T-0009 (notificación), T-0010 (audio focus), T-0011 (audio audible). 7/7 en Cubot Android 16. Ver TEST_MATRIX.
- **Pendiente de validación:** T-0003 (Bluetooth/auriculares). T-0004 (repeat/shuffle UI — no implementados). T-0005/T-0006 (favoritos/búsqueda — features no implementadas aún).
- **Qué NO hay todavía (v0.1 incompleto):** UI glass completa (ADR-0011), búsqueda, favoritos, playlists manuales, carpetas, artists/albums views, repeat/shuffle UI, queue UI, verificación Bluetooth. UI actual es mínima (LazyColumn + Play/Pausa + Escanear).
- **Por qué NO es checkpoint de producto:** v0.1 requiere "interfaz completa para sus casos/estados" (Prompt Maestro). La UI actual es mínima funcional, no completa. El hito P-0001 (checkpoint de producto v0.1) se registrará cuando la UI glass + funcionalidades estén completas y validadas.
- **Hito siguiente:** `P-0001` — checkpoint de producto v0.1 completo (estimado: tras sesiones 12A/12B/12C + 13 + 14).

## Hito C-0011 — 2026-12-22 — :feature:library con design system glass
- **Tipo:** hito de configuración + código, NO checkpoint de producto.
- **Commit:** `e4f01d8` (feat(feature): :feature:library design system glass — DesignTokens + GlassCard/GlassButton/GlassIconButton (ADR-0011); addendum glass sin blur real)
- **Qué se hizo:** `:feature:library` activado con design system glass (ADR-0011). `build.gradle.kts` con plugin `kotlin.compose` + `buildFeatures { compose = true }` + deps Compose (`compose-bom`, `ui`, `ui-graphics`, `material3`, `foundation`) + `api(project(":core:domain"))`. Nueva dep `androidx-foundation` en `libs.versions.toml`. Archivos de design: `DesignTokens.kt` (AuraColors dark+light+shared, AuraSpacing, AuraRadii, AuraMotion), `GlassCard.kt`, `GlassButton.kt`, `GlassIconButton.kt` (translúcido + border sin blur real — ver addendum ADR-0011). `:app` con `implementation(project(":feature:library"))` (declarada, sin consumidor aún — refactor de MainActivity va en 12B).
- **Verificación:** `./gradlew :feature:library:compileDebugKotlin --no-daemon` = BUILD SUCCESSFUL in 2m 1s (8 tasks: 7 executed, 1 up-to-date). `./gradlew :app:compileDebugKotlin --no-daemon` = BUILD SUCCESSFUL in 1m 21s (66 tasks: 37 executed, 21 from cache, 8 up-to-date) — sin regresión.
- **Qué NO hay:** navegación (AuraNavHost, AuraBottomNav), ViewModels, screens (Home, Search, Library, Player), refactor de MainActivity. Todo eso va en 12B, 12C.
- **Por qué NO es checkpoint de producto:** falta UI completa funcional. `:feature:library` tiene design tokens + componentes reutilizables, pero no se usan en ninguna pantalla aún. La UI de la app sigue siendo la mínima de 11B2.
- **Hito siguiente:** `C-0012` (12B: navegación + Home + Library + ViewModels + refactor MainActivity), `C-0013` (12C: MiniPlayer + FullPlayer + transiciones + verificar en dispositivo), `P-0001` (v0.1 completo).


## Hito C-0012 — 2026-12-23 — :feature:library completo: navegación + Home/Library funcionales + ViewModel + 4 tests
- **Tipo:** hito de configuración + código + tests, NO checkpoint de producto.
- **Commit:** `a4ffb96` (feat(feature): navegación glass + Home/Library funcionales + LibraryViewModel + 4 tests (C-0012); :app intacta)
- **Qué se hizo:** `:feature:library` completado con navegación glass + 3 screens + ViewModel + tests. `Screen.kt` sealed routes. `AuraBottomNav.kt` (GlassCard + 3 NavItem con `Icons.AutoMirrored.Filled.List` — fix deprecación). `AuraNavHost.kt` (NavHost + libraryRepository param). `LibraryUiState.kt` sealed (Loading/Empty/Success/Error). `LibraryViewModel.kt` + Factory (MutableStateFlow + viewModelScope + loadTracks). `LibraryScreen.kt` funcional (viewModel(factory) + collectAsStateWithLifecycle + when(uiState) + LazyColumn con TrackItem). `HomeScreen.kt` funcional mínimo (LaunchedEffect + track count + "Próximamente"). `SearchScreen.kt` placeholder. `TrackItem.kt` + `SectionHeader.kt` components. `LibraryViewModelTest.kt` (4 tests con FakeLibraryRepository + StandardTestDispatcher + @OptIn). Deps nuevas TOML: navigation-compose 2.8.4, lifecycle-viewmodel-compose, lifecycle-viewmodel-ktx, lifecycle-runtime-compose, coroutines-test, material-icons-core. **`:app` NO se tocó** — reproducción validada V-0001 sigue intacta.
- **Verificación:** `:feature:library:compileDebugKotlin` BUILD SUCCESSFUL in 1m 39s; `:feature:library:test` BUILD SUCCESSFUL in 39s (4/4 tests verdes, XML tests=4 failures=0 errors=0, sin warnings); `:app:compileDebugKotlin` BUILD SUCCESSFUL in 25s (sin regresión).
- **Qué NO hay:** `:app` usando el feature (refactor MainActivity → 12B2). MiniPlayer + FullPlayer + transiciones (12C). HomeViewModel completo (13). Search funcional (13). Favorites/Playlists (13). Artists/Albums/Folders + Repeat/Shuffle UI + Queue UI (14). Bluetooth verification (14).
- **Por qué NO es checkpoint de producto:** la app instalable todavía no usa el feature. La UI glass está compilando pero no se ve en pantalla. P-0001 (checkpoint producto v0.1) sigue pendiente.
- **Hito siguiente:** `C-0013` (12B2: refactor MainActivity + app usa AuraNavHost + verificar en dispositivo), `C-0014` (12C: MiniPlayer + FullPlayer + transiciones + verificar), `P-0001` (v0.1 completo).


## Hito C-0013 — 2026-12-26 — `MainAppRoot` creado (coexistente con `AppRoot`): prepara 12B2b
- **Tipo:** hito de configuración + código, NO checkpoint de producto.
- **Commit:** `e1a4bb4` (feat(app): MainAppRoot creado (coexistente con AppRoot) — nav + feature:library + Scaffold; :app validada V-0001 intacta (C-0013))
- **Qué se hizo:** `MainAppRoot.kt` (56 líneas) en `:app`. Composable que integra `rememberNavController()` + `remember { LibraryRepositoryImpl(AuraDatabase...) }` + `Scaffold(bottomBar = { AuraBottomNav(...) })` + `AuraNavHost(navController, libraryRepository, modifier)`. `onNavigate` con `popUpTo(graph.startDestinationId) { saveState = true }`, `launchSingleTop = true`, `restoreState = true`. **NO se renderiza aún** — `MainActivity.setContent` sigue con `AppRoot()` (app validada V-0001 intacta). Dep nueva `navigation-compose` en `:app/build.gradle.kts`.
- **Verificación:** `./gradlew :app:compileDebugKotlin --no-daemon` = BUILD SUCCESSFUL in 1m 56s (66 tasks: 1 executed, 65 up-to-date). Coexistencia confirmada: `MainAppRoot` grep en MainActivity=0, `AppRoot()` grep=2 (definición + llamada en `setContent`).
- **Qué NO hay:** `MainActivity` usando `MainAppRoot` (12B2b). Scan→save→load conectado a `MainAppRoot` (12B2b). `MediaController` + `PlaybackControllerImpl` + `onTrackClick` callback en `MainAppRoot` (12B2c). Botón rescan UI (12C/13). APK regenerada (12B2c).
- **Por qué NO es checkpoint de producto:** `MainAppRoot` compila pero no se renderiza. La UI glass no se ve aún en pantalla. Reproducción validada V-0001 sigue intacta via `AppRoot`.
- **Hito siguiente:** `C-0014` (12B2b: `setContent { MainAppRoot() }` + scan→save→load conectado + verificar compile). `C-0015` (12B2c: MediaController + PlaybackControllerImpl + onTrackClick + APK + verificar dispositivo). `P-0001` (v0.1 completo).


## Hito C-0014 — 2026-12-26 — `MainAppRoot` activado: UI glass renderizada (reproducción temporalmente rota)
- **Tipo:** hito de configuración + código, NO checkpoint de producto. **Estado intermedio con regresión temporal de reproducción**.
- **Commit:** `f932c10` (feat(app): MainAppRoot activado — UI glass visible (3 tabs + Home + Library + Search placeholder); reproducción temporalmente rota (C-0014))
- **Qué se hizo:** `MainActivity.setContent { MaterialTheme { MainAppRoot() } }`. `MainAppRoot.kt` (164 líneas) completo: permission state (`hasPermission` + `rememberLauncherForActivityResult`), `LaunchedEffect(hasPermission)` con `MediaStoreScanner.scan() → libraryRepository.saveTracks()`, `initialScanDone` state, `when` con 3 branches (PermissionRequestScreen / LoadingScreen / Scaffold+AuraBottomNav+AuraNavHost), sub-composables `PermissionRequestScreen` y `LoadingScreen`. `onNavigate` con patrón Compose Navigation.
- **Verificación:** `:app:compileDebugKotlin` BUILD SUCCESSFUL (37s); `:app:assembleDebug` BUILD SUCCESSFUL in 2m 27s (115 tasks); APK 12 MB (`app/build/outputs/apk/debug/app-debug.apk`, Android package válido).
- **Estado de la app (honestidad):** UI glass renderizada (3 tabs + Home count + Library tracks + Search placeholder). **Reproducción NO funciona** — `MainAppRoot` no tiene MediaController ni onTrackClick aún. `AppRoot`/`LibraryScreen`/`TrackRow` en `:app` son dead code (warnings esperados, se eliminan en 12B2c).
- **V-0001:** sigue válido para APK 12B1 (versión anterior con reproducción). La app 12B2b no reproduce — V-0001 no aplica a este estado intermedio. Se re-valida en 12B2c.
- **Qué NO hay:** MediaController + PlaybackControllerImpl en `MainAppRoot` (12B2c). `onTrackClick` callback en `AuraNavHost`+`LibraryScreen` (12B2c). Eliminación de `AppRoot`/`LibraryScreen`/`TrackRow` dead code (12B2c). MiniPlayer + FullPlayer (12C). Verificación en dispositivo de 12B2b (pendiente — la verificación en dispositivo va al cierre de 12B2c).
- **Por qué NO es checkpoint de producto:** reproducción rota (regresión temporal). `:app` no cumple V-0001 en este estado intermedio. P-0001 sigue pendiente.
- **Hito siguiente:** `C-0015` (12B2c: MediaController + PlaybackControllerImpl + onTrackClick callback + eliminar dead code + APK + verificar dispositivo → reproducción restaurada V-0001 re-validado). `C-0016` (12C: MiniPlayer + FullPlayer + transiciones). `P-0001` (v0.1 completo).
