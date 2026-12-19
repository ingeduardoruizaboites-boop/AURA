# ADR-0008 — PlaybackController con Media3 y cambio de firma de setQueue

- **Fecha:** 2026-12-18
- **Estado:** Aprobado por Eduardo (delegación 2026-12-18)
- **Decisores:** Eduardo, R2 (Arquitecto), R4 (Playback y MediaSession)

## Contexto

El contrato `PlaybackController` (sesión 6) define `setQueue(trackIds: List<Long>, startIndex: Int = 0)`. `:core:playback` implementará el contrato con **Media3** (`ExoPlayer`, `MediaSession`, `MediaSessionService`).

**Problema identificado:** ExoPlayer construye `MediaItem` desde URIs (`content://...`), no desde IDs numéricos. Con `setQueue(trackIds)` alguien debe resolver IDs → URIs:
- Opción A: `PlaybackControllerImpl` inyecta `LibraryRepository` y hace `repo.getTrackById()` por cada id (round-trips N).
- Opción B: el caller (`:app`) obtiene `List<Track>` de `repo.getAllTracks()` y pasa directo al controller.

**Además:** `MediaSession` requiere que `ExoPlayer` se cree en el mismo `Looper` y que `MediaSessionService` gestione el lifecycle. Los métodos `suspend` de `PlaybackController` deben ejecutarse en main thread (requisito de ExoPlayer). Necesitamos `kotlinx-coroutines-android` en `:core:playback` para `Dispatchers.Main.immediate`.

## Decisión — Cambiar setQueue a List<Track>

`PlaybackController.setQueue(tracks: List<Track>, startIndex: Int = 0)`. Firma exacta:

    suspend fun setQueue(tracks: List<Track>, startIndex: Int = 0)

`Track` ya contiene `uri: String`, `id: Long`, `title`, `artist`, `album`, `durationMs`, `path`. Todo lo que ExoPlayer + la notificación necesitan. Sin round-trip al repo.

## Decisión — Arquitectura de :core:playback con Media3

- `PlaybackControllerImpl` (implementa `PlaybackController`): constructor con `ExoPlayer` + `MediaSession` inyectados. Métodos `suspend` con `withContext(Dispatchers.Main.immediate)`.
- `AuraMediaSessionService` (`MediaSessionService`): dueño del lifecycle de `ExoPlayer` + `MediaSession`. Crea ambos en `onCreate`, los libera en `onDestroy`. No usa `PlaybackControllerImpl` directamente — la sesión se crea con `MediaSession.Builder(context, player).setCallback(...)`.
- **Importante:** `PlaybackControllerImpl` y `AuraMediaSessionService` son **dos objetos distintos** que comparten el `ExoPlayer`. El servicio crea el `ExoPlayer` y el `MediaSession`; el controller recibe el `ExoPlayer` para manipularlo. No hay `release()` en el contrato (el dominio no conoce el ciclo de vida Android; el servicio libera en `onDestroy`).

## Alternativas consideradas

1. **Mantener `setQueue(trackIds)` + inyectar `LibraryRepository` en `PlaybackControllerImpl`:** rechazado. Requiere N llamadas `repo.getTrackById()` (round-trips al repo). Además acopla `:core:playback` a `:core:data` sin necesidad — el controller solo necesita URIs, no acceso a la DB.
2. **Pasar `List<String>` de URIs:** rechazado. Pierde metadatos (title, artist, album, durationMs) que la notificación Media3 necesita para mostrar `MediaMetadata`. El caller tendría que construir `MediaMetadata` antes de pasar — más complejo y propenso a error.
3. **Pasar `List<MediaItem>`:** rechazado. `MediaItem` es un tipo de Media3 (Android API). El contrato `PlaybackController` en `:core:domain` debe ser puro (sin dependencias de Media3). Pasar `Track` mantiene el contrato limpio.
4. **Unificar `PlaybackControllerImpl` y `AuraMediaSessionService` en una sola clase:** rechazado. El `MediaSessionService` tiene un lifecycle gestionado por el sistema (onCreate/onGetSession/onDestroy). El `PlaybackControllerImpl` es un contrato de dominio con `suspend fun`. Mezclarlos viola separación de responsabilidades y complica los tests futuros (si se añade Robolectric o fakes de MediaSession).
5. **Añadir `release(): Unit` al contrato:** rechazado para v0.1. El `PlaybackController` es dominio puro; `release` es ciclo de vida Android. El `MediaSessionService.onDestroy` es el lugar correcto. Si en v0.2+ se necesita `release` desde el controller (ej: multi-sesión), se añade entonces.

## Consecuencias

- **`PlaybackController.kt` (domain)** — cambio de firma de `setQueue`: `trackIds: List<Long>` → `tracks: List<Track>`. 1 línea modificada. Los tests de `:core:domain` no cambian (no hay tests de `PlaybackController` — es interfaz sin lógica).
- **`:core:playback/build.gradle.kts`** — añade:
  - `implementation(project(":core:domain"))` (para `PlaybackController`, `Track`, `RepeatMode`)
  - `implementation(libs.androidx.media3.exoplayer)`
  - `implementation(libs.androidx.media3.session)`
  - `implementation(libs.androidx.media3.common)`
  - `implementation(libs.kotlinx.coroutines.android)` (para `Dispatchers.Main.immediate`)
- **`PlaybackControllerImpl.kt` (core:playback)** — clase que implementa `PlaybackController` con `ExoPlayer` + `MediaSession` inyectados por constructor. `withContext(Dispatchers.Main.immediate)` en cada método.
- **`AuraMediaSessionService.kt` (core:playback)** — `MediaSessionService` que crea `ExoPlayer` y `MediaSession` en `onCreate()`, los libera en `onDestroy()`. `onGetSession(controllerInfo)` devuelve el `MediaSession`.
- **Manifest de `:core:playback`** — declarar `<service android:name=".AuraMediaSessionService" android:foregroundServiceType="mediaPlayback" android:exported="true">` con intent-filter `androidx.media3.session.MediaSessionService`. En v0.1 el service se declara en el manifest del módulo `:core:playback`. Si al merge con `:app` hay conflictos, se resuelve por manifest merger.
- **Permisos en `:app`** — añadir `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` (para targetSdk 35, Android 14+ requiere `foregroundServiceType` declarado). Se hará en sesión 11B.
- **Sin tests JVM en `:core:playback`** — Media3 es Android APIs (ExoPlayer, MediaSession, AudioFocus). Validación real en dispositivo (11B). No se añade Robolectric (decisión ADR-0005: sin Robolectric en v0.1).
- **Tests de `:core:domain`** — 10 tests siguen verdes (el cambio de firma no rompe tests porque no hay tests de `PlaybackController`).
- **`:app` (sesión 11B)** — `MainActivity` obtiene `List<Track>` de `repo.getAllTracks()` y llama `controller.setQueue(tracks, 0)` + `play()`.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-18). Cambio de firma de `setQueue` a `List<Track>` aprobado en sesión 11A. Arquitectura `PlaybackControllerImpl` (ExoPlayer + MediaSession inyectados) + `AuraMediaSessionService` (lifecycle) aprobada en la misma sesión. Dispositivo disponible se usa en sesión 11B para validación real de reproducción.
