# ADR-0007 — Integración scan→save→load: escritura en LibraryRepository

- **Fecha:** 2026-12-16
- **Estado:** Aprobado por Eduardo (delegación 2026-12-16)
- **Decisores:** Eduardo, R2 (Arquitecto), R3 (Ingeniero Kotlin)

## Contexto

`:core:media` (MediaStoreScanner) y `:core:data` (Room + LibraryRepositoryImpl) están completos y testeados por separado, pero no se comunican. `MediaStoreScanner.scan()` devuelve `List<Track>` que no se persiste. `LibraryRepository` solo tiene métodos de lectura. Sin integración scan→save→load, la biblioteca local nunca se llena en DB.

Flujo v0.1 deseado:
1. App pide permiso (READ_MEDIA_AUDIO / READ_EXTERNAL_STORAGE)
2. `MediaStoreScanner.scan()` → `List<Track>`
3. Persistir en Room (insertAll con REPLACE)
4. Leer desde Room (`LibraryRepository.getAllTracks()`)
5. `:feature:library` muestra la lista

## Decisión — B1: añadir 2 métodos a LibraryRepository

Añadir a `LibraryRepository` (contrato en `:core:domain`):

    suspend fun saveTracks(tracks: List<Track>)
    suspend fun clearAll()

`saveTracks` usa `TrackDao.insertAll` con `OnConflictStrategy.REPLACE` (ya configurado en sesión 9B1). Si el `id` ya existe, actualiza metadatos sin duplicar. `clearAll` usa `TrackDao.deleteAll` (reset de biblioteca).

Firmas exactas:

    suspend fun saveTracks(tracks: List<Track>)
    suspend fun clearAll()

Implementación en `LibraryRepositoryImpl` (data): ambas envuelven el DAO con `withContext(Dispatchers.IO)`. `saveTracks` convierte `List<Track>` → `List<TrackEntity>` con `Track.toEntity()` antes de `insertAll`.

## Alternativas consideradas

1. **B2 — TrackStorageRepository separado:** interfaz nueva en `:core:domain` solo para escritura. Rechazado para v0.1: añade contrato + archivo + implementación extra. El `LibraryRepositoryImpl` ya tiene `TrackDao` inyectado y puede exponer escritura trivialmente. Si en v0.2+ crece la complejidad (validaciones, sync, conflictos), se refactoriza a repositorio separado.
2. **Orquestación en `:app` directamente** (`scanner.scan()` + `repo.insertAll()` en el ViewModel de la Activity): rechazado. Mezcla responsabilidades — el ViewModel no debe conocer el `TrackDao`. La escritura debe ir por el contrato `LibraryRepository`.
3. **`TrackStorageRepository` como caso de uso en domain** (`SaveTracksUseCase`): rechazado. Los casos de uso envuelven lógica de negocio compleja. `saveTracks` es delegación trivial a DAO. Cuando haya lógica (validar duplicados por path, merge de metadatos), se introduce UseCase.
4. **Sin `clearAll` en v0.1:** rechazado. Sin `clearAll`, no hay forma de resetear la biblioteca si el usuario revoca permiso o cambia de dispositivo. Es útil para debugging y para el flujo "re-scan completo". Bajo coste, alto valor.

## Consecuencias

- **`LibraryRepository.kt` (domain)** gana 2 métodos `suspend`. Todos los implementadores (actualmente solo `LibraryRepositoryImpl`) deben implementarlos.
- **`LibraryRepositoryImpl.kt` (data)** implementa `saveTracks` (convierte `List<Track>` → `List<TrackEntity>` con `.toEntity()` + `insertAll`) y `clearAll` (`deleteAll`).
- **`FakeTrackDao` (test de data)** — fake in-memory que implementa `TrackDao` con listas mutables. Testea `LibraryRepositoryImpl` sin Room (no requiere instrumented ni Robolectric).
- **`LibraryRepositoryImplTest` (test de data)** — ~12-15 tests JVM puros con `FakeTrackDao`. Cubre saveTracks (vacío, lista, REPLACE, preservación de id), clearAll (con datos, vacío), round-trip save→getAll, mapeo de campos.
- **Test de `:core:domain`** — no se añaden tests para `LibraryRepository` (interfaz). Los tests de domain (10) siguen verdes sin cambios.
- **Integración pendiente** — `:feature:library` o `:app` orquestarán el flujo scan→save→load. En v0.1 no se crea `SaveTracksUseCase` (regla "no caso de uso sin consumidor real").
- **Estrategia de tests** — con `FakeTrackDao` se testea `LibraryRepositoryImpl` sin Android APIs. Room real (con `AuraDatabase_Impl` generado por KSP) se prueba en dispositivo en sesión de validación.

## Aprobación

Aprobado por delegación explícita de Eduardo (2026-12-16). Decisión B1 (2 métodos en `LibraryRepository` + tests con `FakeTrackDao`) aprobada en sesión 10. El dispositivo disponible se usará en sesiones 11-13 (Media3 + UI + validación) — no en 10 porque B es lógica pura JVM.
