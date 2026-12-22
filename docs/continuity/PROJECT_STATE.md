# PROJECT_STATE — AURA

**Última actualización:** 2026-12-21
**Fase:** v0.1 · Vertical slice de reproducción validado empíricamente — UI glass aprobada, arranca sesión 12

## Estado del repositorio
- Rama: `main`
- Último commit funcional: `8432739` (docs(ux): ADR-0011 visión UI + TEST_MATRIX validación empírica V-0001; cierre sesión 11C)
- APK: `app/build/outputs/apk/debug/app-debug.apk` 13 MB (validada en Cubot Android 16)
- Tests: `:core:domain` 10/10; `:core:media` 32/32; `:core:data` 33/33 (total 75 unitarios verdes)
- Validación empírica: **V-0001** — 7/7 pruebas críticas OK en Cubot KingKong ES 5, Android 16
- Working tree: limpio, sincronizado con `origin/main`

## Existe en el repo
- 6 módulos con `build.gradle.kts`.
- `:core:domain`: Track, Playlist, RepeatMode; contratos. 10 tests.
- `:core:media`: TrackFilter + TrackFilterTest (32 tests) + MediaStoreScanner. `api(project(":core:domain"))`.
- `:core:data`: Room + mappers + LibraryRepositoryImpl (7 métodos). 33 tests. `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)`.
- `:core:playback`: Media3 1.5.0 — PlaybackControllerImpl + AuraMediaSessionService + manifest service mediaPlayback. `api(project(":core:domain"))` + `api(media3-*)`.
- `app/`: **APP VALIDADA EN DISPOSITIVO** — MainActivity + Compose + permiso + scan→save→load + reproducción (MediaController + PlaybackControllerImpl + Play/Pausa) + Diagnostics (ADR-0010). APK 13 MB.
- `:feature:library`: esqueleto sin código. **UI glass + navegación van aquí en sesión 12 (ADR-0011)**.
- `gradle/libs.versions.toml`: KSP 2.0.21-1.0.27 + Media3 1.5.0 + Compose BOM.
- `docs/`: producto, ADRs (0001-0011), continuidad, calidad, licencias.

## Entorno (Codespace)
- JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 persistido en `~/.bashrc`. Verificar `java -version` al inicio.
- Android SDK en `$HOME/android-sdk` (platforms;android-35, build-tools;34.0.0, platform-tools).
- `./gradlew build --no-daemon` con config de ADR-0004.
- Dispositivos objetivo: Xiaomi Redmi 9S (Android 11/12), **Cubot KingKong ES 5 (Android 16) — validado V-0001**.

## Validación empírica V-0001 (Cubot KingKong ES 5, Android 16)
✅ App abre sin crash
✅ Permiso runtime funciona
✅ 1000+ tracks cargan (MediaStore → Room)
✅ Click en track suena
✅ Notificación Media3 con metadatos
✅ Audio focus (YouTube pausa)
✅ Segundo plano (pantalla apagada)
⏳ Bluetooth/auriculares pendiente (T-0003)
❌ UI glass completa, búsqueda, favoritos, playlists, repeat/shuffle UI — sesiones 12-14

## Hitos conseguidos
- B-0001 build verificado (`2eed05b`, s4)
- T-0001 primer test verde 3/3 (`e44f69b`, s5)
- T-0002 10 tests `:core:domain` (`43c9a0c`, s6)
- C-0003 config `:core:media` (`62e1927`, s7)
- T-0003 32 tests `:core:media` (`3e53c42`, s8)
- C-0004 KSP + Room config (`b0152b2`, s9A)
- C-0005 Room genera código real (`acbcf0b`+`77ac1ce`, s9B1)
- T-0004 12 tests `:core:data` (`72aad23`, s9B2)
- C-0006 `:core:data` completo (`72aad23`, s9B2)
- T-0005 33 tests `:core:data` (`d7874b8`, s10)
- C-0007 integración scan→save→load (`d7874b8`, s10)
- C-0008 `:core:playback` Media3 compilando (`597fb14`, s11A)
- C-0009 primera APK instalable (`bb3cdd3`, s11B1)
- C-0010 APK con reproducción + Diagnostics (`59e3c99`, s11B2)
- **V-0001 validación empírica exitosa: reproducción en dispositivo real (2026-12-21, Cubot Android 16)** ← **NUEVO**

## Total: 75 tests unitarios verdes + 1 APK validada empíricamente (7/7 pruebas críticas)

## Bloqueos
- Ningún bloqueo crítico técnico.
- Warning Kotlin compile daemon: no bloquea, monitorizar.
- T-0003 (Bluetooth) no probado — pendiente sesión 14.

## Tarea inmediata (sesión 12 — ADR-0011 UI glass)
1. **12A**: `:feature:library` module + DesignTokens.kt + GlassButton/GlassCard/GlassIconButton + `:app` dep a `:feature:library`. Compile verifica.
2. **12B**: AuraNavHost + AuraBottomNav (3 tabs) + HomeScreen + LibraryScreen (tabs internos) + refactor `:app/MainActivity`. Compile + verificar reproducción sigue.
3. **12C**: MiniPlayer + FullPlayer (modal expandible) + PlayerViewModel + transiciones. Compile + verificar en dispositivo: glass + transiciones + reproducción.
4. **13**: Search + Favorites + Playlists funcionales.
5. **14**: Artists/Albums/Folders + Repeat/Shuffle UI + Queue UI + Bluetooth verification + **P-0001 checkpoint v0.1 completo**.

## Notas
- La memoria de conversación no sustituye la inspección del repo.
- 1 heredoc por pego; verificar `wc -l` + `cat`.
- En Codespace: `./gradlew build --no-daemon` con config ADR-0004.
- El display del terminal glitchea; confiar en `wc -l` + `cat`.
- Antes de pegar código de otra app en esta terminal: **NO**. Package AURA = `com.aura.*`.
- Gradle: `implementation` vs `api` — ver LESSONS_LEARNED 2026-12-19 (3 casos).
- Diagnostics log: ver ADR-0010. Base de la validación empírica.
- UI/UX vision: ver ADR-0011 (glass + Spotify-style + design tokens).
