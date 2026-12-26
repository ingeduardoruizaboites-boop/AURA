# PROJECT_STATE — AURA

**Última actualización:** 2026-12-23
**Fase:** v0.1 · `:feature:library` completo (navegación + Home/Library funcionales + ViewModel + 4 tests) — arranca 12B2 (refactor MainActivity)

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `a4ffb96` (feat(feature): navegación glass + Home/Library funcionales + LibraryViewModel + 4 tests; cierre sesión 12B1)
- APK: `app/build/outputs/apk/debug/app-debug.apk` 13 MB (validada V-0001 en Cubot Android 16; sin tocar en 12B1)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33; `:feature:library` 4/4 (total **79 unitarios verdes**)
- Compilación: `:feature:library` BUILD SUCCESSFUL (navegación + screens + ViewModel); `:app` BUILD SUCCESSFUL (sin regresión)
- Validación empírica: **V-0001** — 7/7 pruebas críticas OK en Cubot KingKong ES 5, Android 16
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. `api(project(":core:domain"))` + `api(media3-*)`.
- `:feature:library`: **COMPLETO PARA 12B1** — design system glass + navegación + screens funcionales + ViewModel + 4 tests:
  - `design/`: DesignTokens, GlassCard, GlassButton, GlassIconButton (12A)
  - `navigation/`: Screen (sealed), AuraBottomNav (GlassCard + 3 NavItem), AuraNavHost (NavHost + libraryRepository param)
  - `state/`: LibraryUiState (Loading/Empty/Success/Error)
  - `components/`: TrackItem (glass clickable), SectionHeader
  - `screens/library/`: LibraryViewModel + Factory (StateFlow + viewModelScope + loadTracks), LibraryScreen (viewModel(factory) + collectAsStateWithLifecycle + when(uiState) + LazyColumn)
  - `screens/home/`: HomeScreen funcional mínimo (LaunchedEffect + track count + "Próximamente"; sin ViewModel aún)
  - `screens/search/`: SearchScreen placeholder ("sesión 13")
  - `src/test/`: LibraryViewModelTest (4 tests con FakeLibraryRepository + StandardTestDispatcher + @OptIn)
  - Deps TOML nuevas: navigation-compose 2.8.4, lifecycle-viewmodel-compose, lifecycle-viewmodel-ktx, lifecycle-runtime-compose, kotlinx-coroutines-test, material-icons-core
- `app/`: **INTACTA en 12B1** — reproducción validada V-0001 sigue funcionando. MainActivity + Compose + permiso + scan→save→load + MediaController + PlaybackControllerImpl + Play/Pausa + Diagnostics. Manifest: LAUNCHER + 4 permisos. APK 13 MB. Dep `implementation(project(":feature:library"))` declarada pero sin consumidor aún (refactor MainActivity va en 12B2).
- `docs/`: producto, ADRs (0001-0011 + addendum glass), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16) — validado V-0001.

## Validación empírica V-0001 (Cubot KingKong ES 5, Android 16)
✅ App abre sin crash · ✅ Permiso runtime · ✅ 1000+ tracks cargan · ✅ Click en track suena · ✅ Notificación Media3 · ✅ Audio focus · ✅ Segundo plano
⏳ Bluetooth/auriculares pendiente (T-0003)

## Hitos conseguidos (17 hitos)
- B-0001 build verificado (s4)
- T-0001..T-0005 tests unitarios (s5-s10)
- C-0003..C-0010 config/código core + app (s7-s11B2)
- V-0001 validación empírica exitosa: reproducción en dispositivo real (s11C)
- C-0011 `:feature:library` design system glass (s12A)
- **C-0012 `:feature:library` navegación + Home/Library funcionales + ViewModel + 4 tests (s12B1)** ← NUEVO

## Total: 79 tests unitarios verdes + 1 APK validada (7/7 pruebas críticas) + feature:library completo compilando

## Bloqueos
- Ningún bloqueo crítico técnico.
- Warning Kotlin compile daemon: no bloquea, monitorizar.
- T-0003 (Bluetooth) pendiente — sesión 14.

## Tarea inmediata (sesión 12B2 — refactor MainActivity + verificación en dispositivo)
1. `:app/MainActivity.kt` refactor: `setContent { AuraNavHost(navController, libraryRepository) }` consumiendo `:feature:library`.
   - Mover lógica de `AppRoot` (scan→save→load, MediaController, PlaybackControllerImpl) a un ViewModel/estado compartido en `:app` (o `:feature:library`).
   - `NavHostController` creado en MainActivity con `rememberNavController()`.
   - `libraryRepository` construido en `:app` (tiene `AuraDatabase` + `LibraryRepositoryImpl`) y pasado a `AuraNavHost`.
   - `AuraBottomNav` conectado al `navController` con `currentBackStackEntryAsState()`.
2. Compile `:feature:library` + `:app`.
3. `:app:assembleDebug` → APK.
4. **Verificar en dispositivo (Cubot):** app usa feature, 3 tabs visibles, Home con count, Library con tracks reales, Search placeholder, **reproducción sigue funcionando** (re-verificar V-0001).
5. Sesión 12C: MiniPlayer + FullPlayer + transiciones + verificar en dispositivo.
6. Sesión 13: HomeViewModel completo + Search funcional + Favorites + Playlists.
7. Sesión 14: Artists/Albums/Folders + Repeat/Shuffle UI + Queue UI + Bluetooth + **P-0001 checkpoint v0.1 completo**.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19 (3 casos).
- Diagnostics log: ver ADR-0010. Base de la validación empírica.
- UI/UX vision: ver ADR-0011 + addendum (glass sin blur real v0.1).
- `@OptIn(ExperimentalCoroutinesApi::class)` para tests con StandardTestDispatcher.
