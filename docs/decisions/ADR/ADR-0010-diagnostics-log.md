# ADR-0010 — Sistema de diagnóstico: session log exportable

- **Fecha:** 2026-12-19
- **Estado:** Aprobado por Eduardo (delegación 2026-12-19)
- **Decisores:** Eduardo, R2 (Arquitecto), R15 (Debugging Forense/DevOps)

## Contexto

Sesión 11B2 va a validar la app en dispositivo real (Xiaomi Redmi 9S / Cubot KingKong ES 5). Sin acceso directo al dispositivo, necesitamos evidencia empírica del funcionamiento: qué permiso, cuántos tracks escaneados, si falló alguna fase, si MediaController conectó, si el play se ejecutó.

Depender de "cuéntame qué ves" pierde información. Preferimos que la app escriba un archivo de log session-scoped que pueda extraerse por USB/MTP/adb pull y compartirse para análisis.

## Decisión — Session log en external files dir

La app escribe un archivo de texto por sesión en:

    context.getExternalFilesDir("diagnostics")/session-YYYY-MM-DD-HHmmss.log

En dispositivo: `/sdcard/Android/data/com.aura.app/files/diagnostics/session-XXX.log`. Accesible por USB/MTP, `adb pull`, file managers compatibles (Android 11+ lo restringe a apps/file managers con SAF; USB/MTP desde PC funciona).

**Cada launch = nuevo archivo.** Sesión-scoped, no acumulativo. Si el usuario abre la app 3 veces, hay 3 logs.

## Decisión — Formato de línea

Una línea por evento, formato fijo:

    [HH:mm:ss.SSS] EVENT_TYPE | key=value key=value

- Timestamp: `HH:mm:ss.SSS` (hora local del dispositivo, ms precision)
- `EVENT_TYPE`: constante uppercase snake_case (ej: `SCAN_START`, `SCAN_DONE`, `PERMISSION_RESULT`)
- `key=value`: pares separados por espacio; los `value` pueden ser strings, números, booleanos

Ejemplo de log esperado:

    [10:23:45.123] SESSION_START | device=Xiaomi Redmi 9S android=12 api=31 app=0.1.0-alpha01
    [10:23:45.500] PERMISSION_REQUEST | permission=android.permission.READ_MEDIA_AUDIO
    [10:23:48.200] PERMISSION_RESULT | granted=true
    [10:23:48.500] SCAN_START
    [10:23:49.100] SCAN_DONE | count=142
    [10:23:49.200] SAVE_START | count=142
    [10:23:50.500] SAVE_DONE
    [10:23:50.600] LOAD_START
    [10:23:50.900] LOAD_DONE | count=142
    [10:24:05.300] TRACK_CLICK | index=0 title="Song A"
    [10:24:05.500] MEDIA_CONTROLLER_BUILD_START
    [10:24:06.200] MEDIA_CONTROLLER_CONNECTED
    [10:24:06.300] PLAYBACK_SET_QUEUE | startIndex=0 count=142
    [10:24:06.400] PLAYBACK_PLAY
    [10:25:30.100] SESSION_END

**Uso:** con este log puedo diagnosticar exactamente: cuántos tracks, timings, excepciones, si MediaController conectó, si play() se ejecutó. Sin adivinar.

## Eventos instrumentados

| Evento | Cuándo | Keys |
|---|---|---|
| `SESSION_START` | `onCreate` de MainActivity | device, android, api, app |
| `PERMISSION_REQUEST` | Antes de `launcher.launch(perm)` | permission |
| `PERMISSION_RESULT` | Callback del launcher | granted |
| `SCAN_START` / `SCAN_DONE` / `SCAN_ERROR` | En LaunchedEffect / onRescan | count (done), msg (error) |
| `SAVE_START` / `SAVE_DONE` / `SAVE_ERROR` | Después de scan | count (start), msg (error) |
| `LOAD_START` / `LOAD_DONE` / `LOAD_ERROR` | Después de save | count (done), msg (error) |
| `RESCAN_CLICK` | Botón "Escanear de nuevo" | — |
| `TRACK_CLICK` | Click en TrackRow | index, title |
| `MEDIA_CONTROLLER_BUILD_START` | Antes de `buildAsync()` | — |
| `MEDIA_CONTROLLER_CONNECTED` | Callback success del ListenableFuture | — |
| `MEDIA_CONTROLLER_ERROR` | Callback failure | msg |
| `PLAYBACK_SET_QUEUE` | Después de `setQueue(tracks, index)` | startIndex, count |
| `PLAYBACK_PLAY` / `PLAYBACK_PAUSE` | Después de `play()` / `pause()` | — |
| `PLAYBACK_ERROR` | Catch en play/pause | msg |
| `SESSION_END` | `onDestroy` de MainActivity | — |

## Thread-safety

`Diagnostics.log(event, ...)` es `@Synchronized` sobre un objeto lock interno. Los eventos vienen de main thread (UI events) y de IO thread (scan/save/load). El lock garantiza escritura atómica de línea. Sin corrupción entre threads.

## Alternativas consideradas

1. **`android.util.Log` (logcat):** rechazado. Logcat no es extraíble fácilmente desde dispositivo sin adb. No hay archivo persistente. Los logs se pierden al cerrar.
2. **Crashlytics / Firebase:** rechazado. Dependencia externa + subida de datos (contradice ADR-0006 local-first). Sin servidores en v0.1.
3. **Log en `filesDir` (internal):** rechazado. No accesible por USB/MTP sin root. `getExternalFilesDir` es accesible por USB/MTP en PC (Android 11+ restringe a file managers, pero USB/MTP sigue funcionando).
4. **Log acumulativo (un solo archivo):** rechazado. Crecería sin límite. Session-scoped es más limpio y permite correlacionar cada launch.
5. **Formato JSON:** rechazado para v0.1. Plain text es más legible al ojo y más compacto. Si en v0.2+ se necesita parseo programático, se añade JSON Lines (una línea = un objeto JSON).
6. **Sin log (solo descripción verbal):** rechazado. Pierde información. El log es evidencia empírica.

## Consecuencias

- Nuevo archivo `app/src/main/java/com/aura/app/Diagnostics.kt` (singleton con `@Synchronized` writer).
- `MainActivity.kt` llama `Diagnostics.log(...)` en puntos clave: `onCreate`, permission result, scan/save/load, MediaController, playback, `onDestroy`.
- El archivo de log se crea en `getExternalFilesDir("diagnostics")`. Si el directorio no existe, se crea. Si falla la escritura (raro), se ignora silenciosamente (logging no debe romper la app).
- **Riesgo de privacidad:** el log contiene títulos de tracks (nombres de archivo). Es dato local del usuario. Se queda en el dispositivo hasta que el usuario lo extraiga manualmente. No se sube. Cumple local-first.
- Para v0.2+ se puede añadir rotación (max 5 logs, eliminar más viejos). Para v0.1 sin límite (el usuario borra manualmente si quiere).

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-19). Sistema de session log exportable aprobado. Uso: Eduardo extrae el log del dispositivo (USB/MTP o `adb pull`) y lo comparte para análisis. Es la base de la validación empírica de 11B2.
