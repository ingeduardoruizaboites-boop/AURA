# PROJECT_STATE — AURA

**Última actualización:** 2026-12-22
**Fase:** v0.1 · `:feature:library` activado con design system glass — arranca 12B (nav + screens)

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `f5bfb0d` (docs coherencia 12A); código 12A en `e4f01d8`
- APK: `app/build/outputs/apk/debug/app-debug.apk` 13 MB (validada V-0001 en Cubot Android 16)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33 (total 75 unitarios verdes)
- Compilación: `:feature:library` BUILD SUCCESSFUL (design system glass); `:app` BUILD SUCCESSFUL (sin regresión)
- Validación empírica: **V-0001** — 7/7 pruebas críticas OK en Cubot KingKong ES 5, Android 16
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. `api(project(":core:domain"))` + `api(media3-*)`.
- `:feature:library`: **ACTIVADO (12A)** — design system glass (ADR-0011 + addendum): `DesignTokens.kt` (AuraColors, AuraSpacing, AuraRadii, AuraMotion), `GlassCard.kt`, `GlassButton.kt`, `GlassIconButton.kt`. `kotlin.compose` plugin + `buildFeatures { compose = true }` + Compose deps + `api(project(":core:domain"))`. `libs.versions.toml`: nueva dep `androidx-foundation`. Sin navegación/screens aún (12B, 12C).
- `app/`: APP EJECUTABLE VALIDADA. MainActivity + Compose. Permiso runtime. scan→save→load. LibraryScreen minimal. MediaController + PlaybackControllerImpl + Play/Pausa. Diagnostics.kt. Manifest: LAUNCHER + 4 permisos. APK 13 MB. **Nueva dep `implementation(project(":feature:library"))`** (sin consumidor aún; refactor en 12B).
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + Media3 1.5.0 + Compose BOM + `androidx-foundation` (nueva en 12A).
- `docs/`: producto, ADRs (0001-0011 + addendum), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), Cubot KingKong ES 5 (Android 16) — validado V-0001.

## Validación empírica V-0001 (Cubot KingKong ES 5, Android 16)
✅ App abre sin crash · ✅ Permiso runtime · ✅ 1000+ tracks cargan · ✅ Click en track suena · ✅ Notificación Media3 · ✅ Audio focus · ✅ Segundo plano
⏳ Bluetooth/auriculares pendiente (T-0003)

## Hitos conseguidos (16 hitos)
- B-0001 build verificado (s4)
- T-0001..T-0005 tests unitarios (75 verdes, s5-s10)
- C-0003..C-0010 config/código core + app (s7-s11B2)
- **V-0001 validación empírica exitosa: reproducción en dispositivo real (s11C)**
- **C-0011 `:feature:library` design system glass (s12A)** ← NUEVO

## Total: 75 tests unitarios verdes + 1 APK validada (7/7 pruebas críticas) + design system glass compilando

## Bloqueos
- Ningún bloqueo crítico técnico.
- Warning Kotlin compile daemon: no bloquea, monitorizar.
- Warning menor: import `MaterialTheme` no usado en GlassButton.kt (cosmético).
- T-0003 (Bluetooth) pendiente — sesión 14.

## Tarea inmediata (sesión 12B — nav + screens)
1. `libs.versions.toml`: añadir `navigation-compose` + `lifecycle-viewmodel-compose` (consumidores reales: AuraNavHost + HomeViewModel/LibraryViewModel).
2. `:feature:library`: `navigation/AuraNavHost.kt`, `navigation/AuraBottomNav.kt`, `navigation/Screen.kt` (sealed routes).
3. `screens/home/HomeScreen.kt` + `HomeViewModel.kt`.
4. `screens/library/LibraryScreen.kt` + `LibraryViewModel.kt`.
5. `:app/MainActivity.kt` refactor: `setContent { AuraNavHost(...) }` consumiendo `:feature:library`.
6. Compile `:feature:library` + `:app`. Verificar en dispositivo que reproducción sigue funcionando.
7. Sesión 12C: MiniPlayer + FullPlayer + transiciones + verificar en dispositivo.
8. Sesión 13: Search + Favorites + Playlists. Sesión 14: Artists/Albums/Folders + Repeat/Shuffle UI + Queue UI + Bluetooth + **P-0001 checkpoint v0.1 completo**.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19 (3 casos).
- Diagnostics log: ver ADR-0010. Base de la validación empírica.
- UI/UX vision: ver ADR-0011 + addendum (glass sin blur real v0.1).
