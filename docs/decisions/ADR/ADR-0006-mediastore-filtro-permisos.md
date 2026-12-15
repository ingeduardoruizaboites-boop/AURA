# ADR-0006 — MediaStore, filtro de no-música y permisos para v0.1

- **Fecha:** 2026-12-15
- **Estado:** Aprobado por Eduardo (delegación 2026-12-15)
- **Decisores:** Eduardo, R2 (Arquitecto), R9 (Biblioteca y Metadatos), R13 (Seguridad/Privacidad)

## Contexto

v0.1 (AURA Player) necesita fuente de biblioteca local. El Prompt Maestro define MediaStore como fuente para v0.1, con exclusión de notas de voz y audios no musicales antes del análisis. Este ADR documenta: fuente, filtro y permisos.

## Decisión — Fuente: MediaStore

`:core:media` consulta `MediaStore.Audio.Media.EXTERNAL_CONTENT_URI` con proyección: `_ID`, `TITLE`, `ARTIST`, `ALBUM`, `DURATION`, `DATA`. Construye `uri = ContentUris.withAppendedId(collection, id)`.

### SAF: fuera de v0.1

SAF (Storage Access Framework) queda fuera de v0.1. Se evaluará en v0.2+ si hace falta para exclusiones finas o selección de árbol.

## Decisión — Filtro de no-música (heurística conservadora)

Un `Track` se excluye si cumple **cualquiera** de:

1. **Duración extrema:** `durationMs < 30_000` (menos de 30 s) o `durationMs > 7_200_000` (más de 2 h). Excluye tonos, alarmas, notificaciones, clips, audiolibros enteros.
2. **Extensión no musical (combinada con path):** `.amr`, `.3gp`, `.m4b`, `.opus`.
3. **Path con carpeta de mensajería o grabación (case-insensitive):** WhatsApp (`/WhatsApp/`, `/WhatsApp Audio/`), Telegram (`/Telegram/`, `/Telegram Audio/`, `/Telegram Voice/`), Messenger (`/Messenger/`, `/Messenger Audio/`), Signal (`/Signal/`, `/Signal Audio/`), grabadoras (`/Voice Recorder/`, `/Voice Memo/`, `/Recordings/`, `/Sound Recorder/`), sistema (`/Ringtones/`, `/Alarms/`, `/Notifications/`), hablado (`/Podcasts/`, `/Audiobooks/`).

El filtro se aplica en `:core:media` **antes** de devolver la lista. No llega a `:core:data`, ni a `:feature:library`, ni a análisis futuro (v0.3+).

## Decisión — Permisos (Android 11+)

En `:app/src/main/AndroidManifest.xml`, declarar solo estos 2 permisos:

    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
        android:maxSdkVersion="32" />
    <uses-permission android:name="android.permission.READ_MEDIA_AUDIO" />

- **Android 11–12 (API 30–32):** `READ_EXTERNAL_STORAGE` con `maxSdkVersion="32"` para que no aplique en API 33+.
- **Android 13+ (API 33+):** `READ_MEDIA_AUDIO` (permiso específico de audio, granular).
- **minSdk 26** cubre ambos. En API 26–29 (Android 8–10) `READ_EXTERNAL_STORAGE` sigue funcionando sin `maxSdkVersion` activo.
- **Sin `WRITE_EXTERNAL_STORAGE`:** v0.1 es solo lectura.
- **Sin `MANAGE_EXTERNAL_STORAGE`:** rechazado por política de Play Store y por privacidad.
- **Solicitud runtime:** `:app` solicita el permiso al iniciar. Si se deniega, la app muestra estado vacío + botón para reintentar. Sin crash.

## Decisión — `Track` gana `path: String`

Aditivo. `Track` actual tiene: `id`, `title`, `artist`, `album`, `durationMs`, `uri`. Se añade `path: String` (ruta real del archivo en el dispositivo, del campo `DATA` de MediaStore). Motivo: el filtro por carpeta necesita path real — el `uri` es `content://` opaco y no contiene la ruta. `TrackTest` se actualiza en la misma sesión.

## Alternativas consideradas

1. **SAF en v0.1:** descartado por complejidad de UX y porque el Prompt Maestro define MediaStore como fuente para v0.1.
2. **Filtro por heurística de contenido (análisis de audio):** descartado para v0.1 — requiere análisis que no existe hasta v0.3. El filtro por duración + extensión + path es conservador y suficiente.
3. **`MANAGE_EXTERNAL_STORAGE`:** rechazado — Play Store lo restringe y viola minimización de permisos.
4. **`Track.path` como opcional (`String?`):** rechazado — complica el código consumidor sin beneficio. MediaStore siempre da `DATA`; si es null, la pista se excluye.

## Consecuencias

- `:app` debe declarar los 2 permisos y solicitarlos en runtime.
- `:core:media` construye `Track` con `path` del campo `DATA`. Si `DATA` es null o vacío, la pista se excluye (no se puede clasificar).
- El filtro se ejecuta antes de cualquier otra operación (data, library, análisis futuro).
- `Track` cambia → `TrackTest` se actualiza (1 línea en `sample()`).
- Tests de `:core:media` en JVM puro validan la heurística de filtro con fixtures.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-15). Criterio del filtro y permisos aprobados por Eduardo en la misma sesión.
