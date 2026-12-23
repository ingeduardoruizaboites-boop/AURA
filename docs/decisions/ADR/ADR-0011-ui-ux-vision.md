# ADR-0011 — Visión UI/UX: glass aesthetic + navegación Spotify-style

- **Fecha:** 2026-12-21
- **Estado:** Aprobado por Eduardo (2026-12-21)
- **Decisores:** Eduardo (producto), R10 (UX/UI), R11 (Motion/Viz)

## Contexto

Sesión 11B2 validó empíricamente el vertical slice de reproducción en Cubot KingKong ES 5 (Android 16): app abre, permiso funciona, 1000+ tracks cargan, click reproduce audio, notificación Media3 aparece, audio focus funciona (YouTube pausa), segundo plano funciona (pantalla apagada). 7/7 pruebas críticas pasadas.

**Lo que falta para v0.1 completo:** UI funcional. La UI actual es mínima (LazyColumn + 2 botones). Cumple el criterio técnico pero no el producto visual.

Eduardo expresó la visión UI/UX en sesión 11C:
- **Estética**: Apple Music-style → botones glass (glassmorphic), efectos de transición premium, animaciones.
- **Estructura**: Spotify-style → navegación con secciones (Home, Search, Library, Playlists, Favoritos, Carpetas).
- **Reparto funcional**: Home / Search / Your Library (con Playlists, Favoritos, Carpetas como secciones).

## Decisión — Estética: glassmorphism + transiciones

**Glass buttons/cards:**
- Fondo translúcido (blanco o gris con alpha ~15-25%)
- `Modifier.blur(radius = 20.dp)` del contenido detrás (requiere Android 12+ / API 31+; Cubot Android 16 lo soporta nativo; Xiaomi Redmi 9S Android 12 → API 31 → también)
- Border sutil (1dp, alpha ~20%)
- Sombra suave
- **Fallback API < 31:** superficie semi-transparente sólida sin blur. Se documenta en el design system.

**Transiciones premium:**
- `AnimatedContent` para cambios de pantalla (slide + fade)
- `AnimatedVisibility` para mini player expand/collapse
- `animateFloatAsState` para play/pause icon morph
- `Crossfade` para cambio de track actual
- Duraciones: 200-300ms para micro-interacciones, 350-400ms para transiciones de pantalla
- Easing: `FastOutSlowInEasing` (Material) o `CubicBezierEasing(0.4, 0.0, 0.2, 1.0)` (ease in-out)

**Iconografía:** Material Symbols (outlined para estado normal, filled para estado activo).

## Decisión — Navegación: Spotify-style

**Estructura primaria (bottom navigation):**
- **Home** — dashboard con accesos rápidos: Recientes, Favoritos, Playlists recientes, "Reproducir todo"
- **Search** — búsqueda en biblioteca por título, artista, álbum. Filtros: Todo / Canciones / Álbumes / Artistas
- **Your Library** — lista de colecciones: Playlists (manuales), Favoritos, Carpetas (folders del dispositivo), Artistas, Álbumes

**Mini player persistente:**
- Encima del bottom nav, siempre visible cuando hay track activo
- Muestra: título, artista, botón play/pause, botón "next"
- Tap → expande a full player (modal con `AnimatedVisibility` slide-up)

**Full player (modal):**
- Cover (placeholder si no hay artwork), título grande, artista, barra de progreso, controles (prev / play-pause / next), botones shuffle + repeat, cola visible
- Fondo: gradiente extraído del album art (palette) o color derivado del theme

**Bottom nav:**
- 3 tabs iniciales (Home, Search, Your Library) — Spotify tiene 3
- Iconos Material Symbols + label
- Fondo glass
- Indicador activo con pill glass

## Pantallas v0.1 (alcance UI completo)

**1. Home**
- Header glass con saludo (no username — local-first, sin cuentas)
- Sección "Recientes" — últimos 5 tracks reproducidos (de Room)
- Sección "Favoritos" — preview (max 5) + botón "Ver todos"
- Sección "Playlists recientes" — preview (max 5) + botón "Ver todas"
- Sección "Carpetas" — carpetas de música (folders) + botón "Ver todas"
- Botón "Reproducir todo" (glass)

**2. Search**
- Barra de búsqueda glass con icono lupa
- Resultados en secciones: Canciones / Álbumes / Artistas
- Filtro chips glass: Todo / Canciones / Álbumes / Artistas
- Búsqueda en tiempo real con `debounce(300ms)` en query
- Estado vacío: "Busca en tu biblioteca"

**3. Your Library**
- Tabs internos: Playlists / Favoritos / Carpetas / Artistas / Álbumes
- Cada tab muestra lista correspondiente
- Crear playlist (FAB glass)
- Crear favoritos (default "Favorites" playlist, no creada hasta añadir)

**4. Mini Player (persistente)**
- Visible cuando hay track activo
- Glass card flotante, altura 64dp
- Título + artista + Play/Pause + Next
- Progress bar sutil (linear, alpha 30%)
- Tap → expande a Full Player

**5. Full Player (modal expandible)**
- Slide-up animation (`AnimatedVisibility`)
- Cover grande (placeholder si no artwork)
- Título + artista + álbum centrados
- Progress bar con time labels (current / total)
- Controles: Shuffle (toggle) / Prev / Play-Pause (grande) / Next / Repeat (toggle)
- Botón "Cola" → muestra next 5 tracks
- Botón "Cerrar" (chevron down glass)

## Design tokens v0.1

**Colores** (light + dark; dark default):
- Background: `#0A0A0A` (dark) / `#FFFFFF` (light)
- Surface: `#1A1A1A` / `#F5F5F5`
- Glass surface: `Color.White.copy(alpha = 0.08f)` (dark) / `Color.Black.copy(alpha = 0.06f)` (light)
- Glass border: `Color.White.copy(alpha = 0.12f)` (dark) / `Color.Black.copy(alpha = 0.08f)` (light)
- Text primary: `#FFFFFF` / `#121212`
- Text secondary: `Color(0xFF9E9E9E)` / `Color(0xFF6F6F6F)`
- Accent: `Color(0xFF3B82F6)` (blue) — se puede cambiar
- Error: `Color(0xFFEF4444)`

**Glass parameters** (componentes):
- Blur radius: `20.dp` (API 31+), fallback solid semi-transparent
- Border width: `1.dp`
- Background alpha: `0.08f` (dark) / `0.06f` (light)
- Border alpha: `0.12f` (dark) / `0.08f` (light)
- Corner radii: `12.dp` (small), `16.dp` (medium), `24.dp` (large), `999.dp` (pill)

**Typography** (Material 3 defaults):
- Headline Large: 32sp/40sp (títulos de pantalla)
- Headline Medium: 28sp/36sp (headers)
- Title Large: 22sp/28sp (dialog titles)
- Title Medium: 16sp/24sp (track titles)
- Body Medium: 14sp/20sp (artists, metadata)
- Body Small: 12sp/16sp (secondary info)
- Label Large: 14sp/20sp (buttons)

**Spacing**:
- xs: `4.dp`, sm: `8.dp`, md: `16.dp`, lg: `24.dp`, xl: `32.dp`

**Motion**:
- Micro-interactions: `200ms` `FastOutSlowInEasing`
- Screen transitions: `350ms` `FastOutSlowInEasing`
- Player expansion: `400ms` `FastOutSlowInEasing`
- Bounce / emphasis: `500ms` `CubicBezierEasing(0.34, 1.56, 0.64, 1.0)` (overshoot)

## Estructura de módulos — plan de sesión 12

**Decisión:** la UI compleja se mueve de `:app` a `:feature:library`. `:app` queda como entry point (Activity + DI wiring) que consume `:feature:library`.

**Arquitectura de la nueva UI (sesión 12):**
- `:feature:library/design/` — DesignTokens.kt (colores, spacing, typography, motion), GlassButton.kt, GlassCard.kt, GlassBar.kt, GlassIconButton.kt
- `:feature:library/navigation/` — AuraNavHost.kt, AuraBottomNav.kt, Screen.kt (sealed routes)
- `:feature:library/screens/home/` — HomeScreen.kt + HomeViewModel.kt
- `:feature:library/screens/search/` — SearchScreen.kt + SearchViewModel.kt
- `:feature:library/screens/library/` — LibraryScreen.kt + LibraryViewModel.kt
- `:feature:library/screens/player/` — MiniPlayer.kt, FullPlayer.kt, PlayerViewModel.kt
- `:feature:library/components/` — TrackItem.kt, PlaylistCard.kt, SectionHeader.kt

**Dependencias nuevas de `:feature:library`:**
- `api(project(":core:domain"))` — Track, RepeatMode, contratos
- `implementation(libs.androidx.lifecycle.viewmodel.compose)` — ViewModel + collectAsState
- Compose: `activity-compose`, `compose-bom`, `material3`, `ui`, `ui-graphics`, `ui-tooling-preview`, `foundation` (para blur/AnimatedContent/clickable/etc.)
- `implementation(libs.androidx.lifecycle.runtime.ktx)`, `implementation(libs.androidx.core.ktx)`

**`app/build.gradle.kts` tras sesión 12:**
- Mantiene: `project(":core:data")`, `project(":core:media")`, `project(":core:playback")`
- Añade: `implementation(project(":feature:library"))`
- La `MainActivity` de `:app` sigue siendo el `LAUNCHER`; su `setContent` ahora llama `AuraNavHost(controller)` desde `:feature:library`
- El código actual de `MainActivity` en `:app` (AppRoot + LibraryScreen + TrackRow + Diagnostics) se refactoriza: la lógica de AppRoot se mueve a `:feature:library` ViewModels + screens. Diagnostics.kt queda en `:app` (lo llama MainActivity onCreate) o se mueve a feature si se decide.

## Plan de implementación — sesión 12 (incremental, sin romper reproducción)

**Sesión 12A (setup):**
1. Crear `:feature:library` module (build.gradle.kts con deps)
2. DesignTokens.kt (colores, spacing, typography, motion)
3. GlassButton.kt, GlassCard.kt, GlassIconButton.kt
4. `:app` deps: `implementation(project(":feature:library"))`
5. Compile verifica que el módulo existe y design tokens compilan

**Sesión 12B (navegación + Home + LibraryScreen funcional):**
1. AuraNavHost.kt con Compose Navigation (3 tabs)
2. AuraBottomNav.kt (glass)
3. HomeScreen.kt (con datos reales de Room: recientes, favoritos, playlists)
4. LibraryScreen.kt (con tabs internos)
5. `:app/MainActivity.kt` refactor: `setContent { AuraNavHost(...) }`
6. Compile + verificar que reproducción sigue funcionando en dispositivo

**Sesión 12C (Player + transiciones):**
1. MiniPlayer.kt (persistente, glass, progress bar)
2. FullPlayer.kt (modal expandible con AnimatedVisibility)
3. PlayerViewModel.kt (expone MediaController state)
4. Play/Pause morph animations, screen transitions
5. Compile + verificar en dispositivo: reproducción + UI glass + transiciones

**Nota:** Reproducción end-to-end (validada en 11B2) sigue funcionando durante toda la sesión 12. No hay regresión.

## Alternativas consideradas

1. **Mantener toda la UI en `:app` sin `:feature:library`:** rechazado. `:app` crecería a 1000+ líneas con navegación, tokens, screens, viewmodels. `:feature:library` es el módulo correcto para UI (MODULE_MAP ya lo declara como esqueleto).
2. **Usar Material 3 dynamic colors (Material You):** rechazado para v0.1. El glass aesthetic requiere un theme oscuro controlado con alphas específicos. Dynamic colors de wallpaper romperían la estética glass. Se puede añadir como opción en v0.2+.
3. **Usar Hilt para DI:** rechazado para v0.1. La app es pequeña (1 Activity, 3-4 ViewModels). Inyección manual via `viewModel(factory = ...)` o `ViewModelProvider.Factory` es suficiente. Hilt se evalúa en v0.2+ si el grafo de DI crece.
4. **Compose Navigation vs Navigation Component:** Compose Navigation (`androidx.navigation:navigation-compose`) es la opción estándar para Compose. `Navigation Component` XML es la opción legacy (no aplica).
5. **Glass con blur real vs semi-transparency:** el blur real (`Modifier.blur`) requiere API 31+. Para API 26-30 (minSdk 26), usar fallback semi-transparent. Ambos aprobados, con detección runtime.
6. **Múltiples Activities vs Single-Activity:** Single-Activity (actual) + Compose Navigation. Múltiples Activities complican la comunicación con MediaController. Rechazado.

## Consecuencias

- **`:feature:library` se activa** (deja de ser esqueleto sin código). Module Map se actualiza.
- **`:app` deja de ser "app con UI":** ahora es entry point + DI + Activity. La UI vive en `:feature:library`.
- **El código actual de `MainActivity.kt` (AppRoot, LibraryScreen, TrackRow)** se refactoriza: sus responsabilidades van a `:feature:library` (screens, viewmodels) + `:app` (Activity + Diagnostics).
- **Diagnostics.kt** (ADR-0010) se mantiene en `:app`. Los ViewModels de `:feature:library` no llaman Diagnostics directamente (evita acoplamiento feature → app). Los eventos de diagnóstico se emiten desde `:app` (MainActivity) y desde el service Media3 si aplica. En v0.2+ se puede considerar un módulo `:core:diagnostics` compartido.
- **La estética glass** se implementa con `Modifier.blur` (API 31+) + fallback semi-transparente. Cubot Android 16 y Xiaomi Android 12 soportan blur nativo.
- **Nuevas deps en `:feature:library`:** `lifecycle-viewmodel-compose` (no estaba en `libs.versions.toml` — se añade en sesión 12), Compose (ya está), core-ktx (ya está).
- **Tests:** la UI Compose no tiene tests JVM significativos (requiere instrumented + Robolectric o dispositivo). Los ViewModels sí tienen tests JVM puros (con `FakeLibraryRepository`, `FakeMediaController`). En sesión 12+ se añaden ~10-15 tests de ViewModels. Por ahora (11C), los 75 tests existentes siguen verdes.
- **Riesgo de regresión:** la sesión 12 refactoriza MainActivity. Si algo falla, la reproducción se rompe. Mitigación: la sesión 12 va en 3 sub-sesiones (12A, 12B, 12C), cada una con commit atómico. Si 12C rompe algo, se vuelve a 12B.

## Aprobación

Aprobado por Eduardo (2026-12-21) en sesión 11C. Estética glass (glassmorphism + transiciones premium), estructura Spotify-style (Home / Search / Your Library + MiniPlayer + FullPlayer), design tokens v0.1, y plan de implementación incremental en 3 sub-sesiones (12A, 12B, 12C) aprobados. La validación empírica de 11B2 (7/7 pruebas críticas pasadas en Cubot Android 16) es la base para esta decisión de UI completa.

## Addendum 2026-12-22 — Glass sin blur real del fondo en v0.1

Implementando los glass components (GlassCard, GlassButton, GlassIconButton) en sesión 12A, se identificó que `Modifier.blur` de Compose blurea el **propio contenido** del composable, no el fondo detrás. Para glassmorphism real (blur del fondo), se necesitaría `RenderEffect` del View layer o librerías como `haze` (dep nueva + complejidad).

**Decisión v0.1:** translúcido + border sutil, **sin blur real del fondo**.

Implementación actual:
- Fondo: `AuraColors.DarkGlassSurface` (alpha 0.08) o `LightGlassSurface` (alpha 0.06)
- Border: `1.dp` con `AuraColors.DarkGlassBorder` (alpha 0.12) o `LightGlassBorder` (alpha 0.08)
- Forma: `RoundedCornerShape(AuraRadii.Medium)` / `Pill` / `CircleShape`
- `isSystemInDarkTheme()` elige palette

**Efecto visual:** look glass translúcido con border claro. No es glassmorphism "verdadero" (sin blur del fondo), pero se aproxima. Es la aproximación común en Android sin dependencias pesadas.

**Blur real se evalúa en v0.2+.** Si el rendimiento y la complejidad lo justifican, se considera `haze` u otra técnica. Para v0.1, la estética glass se mantiene por translúcido + border.
