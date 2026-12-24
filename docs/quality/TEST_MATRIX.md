# TEST_MATRIX — AURA

Dispositivos, escenarios, pruebas y resultados. Separar ejecutadas, pendientes y no aplicables.

---

## Dispositivos objetivo (definidos 2026-12-15)

| Dispositivo | Android | API | Rol |
|---|---|---|---|
| Xiaomi Redmi 9S | Android 11 / 12 | 30 / 31 | Primario (gama media) |
| Cubot KingKong ES 5 | Android 16 | 36+ | Secundario (Android reciente) |

- **minSdk 26**: ambos ≥ API 30. Compatible.
- **targetSdk 35**: probar en ambos (uno con API < 35, otro ≥ 35).

## Estrategia de tests por módulo

| Módulo | Tipo de test | Framework | Dónde ejecuta |
|---|---|---|---|
| :core:domain | Unit (JVM puro) | JUnit 4 | Codespace OK |
| :core:data | Unit + instrumented (Room) | JUnit 4 + AndroidX Test | Unit: Codespace; Instr: dispositivo |
| :core:media | Unit + instrumented (MediaStore) | JUnit 4 + AndroidX Test | Unit: Codespace; Instr: dispositivo |
| :core:playback | Instrumented (Media3, MediaSession) | AndroidX Test | Dispositivo |
| :feature:library | Unit + UI (Compose) | JUnit 4 + Compose UI Test | Unit: Codespace; UI: dispositivo |
| :app | Instrumented (UI, navegación) | Compose UI Test | Dispositivo |

**Nota Codespace:** sin emulador fiable ni USB, los instrumented van en máquina local con dispositivo conectado o emulador acelerado (ADR-0002). Los unit tests JUnit corren en Codespace sin problemas.

## Matriz de pruebas v0.1

| ID | Escenario | Tipo | Dispositivo | Estado |
|---|---|---|---|---|
| T-0001 | Arranque de app sin crash | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (2026-12-21) |
| T-0002 | Reproducción con pantalla apagada | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (2026-12-21) |
| T-0003 | Controles auriculares/Bluetooth | Manual | — | Pendiente (no probado) |
| T-0004 | Cola, repeat, shuffle | Manual | Cubot KingKong ES 5, Android 16 | Parcial (cola básica OK; repeat/shuffle UI no implementados) |
| T-0005 | Favoritos y listas manuales persisten | Manual | — | Pendiente — feature no implementada (sesión 13+) |
| T-0006 | Búsqueda en biblioteca | Manual | — | Pendiente — feature no implementada (sesión 13+) |
| T-0007 | Filtro de notas de voz / no-música | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (implícito: 1000+ tracks sin notas de voz) |
| T-0008 | Permiso runtime funciona | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (2026-12-21) |
| T-0009 | Notificación Media3 con metadatos | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (2026-12-21) |
| T-0010 | Audio focus (YouTube interrumpe) | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (2026-12-21) |
| T-0011 | Reproducción audible al click | Manual | Cubot KingKong ES 5, Android 16 | ✅ Ejecutada-OK (2026-12-21) |

Estados: Pendiente · Ejecutada-OK · Ejecutada-FALLO · No aplica.

## Unit tests ejecutados (por módulo)

| Módulo | Tests | Última ejecución | Resultado |
|---|---|---|---|
| :core:domain | TrackTest (3) + PlaylistTest (4) + RepeatModeTest (3) | 2026-12-15 | 10/10 OK (XML en build/test-results) |
| :core:media | TrackFilterTest (32) | 2026-12-15 | 32/32 OK (XML en testDebugUnitTest + testReleaseUnitTest) |
| :core:data | TrackMapperTest (12) + LibraryRepositoryImplTest (21) | 2026-12-18 | 33/33 OK (XML en testDebugUnitTest) |
| :feature:library | LibraryViewModelTest (4) | 2026-12-23 | 4/4 OK (XML en testDebugUnitTest) |

**Última actualización:** sesión 12B1, 2026-12-23 (navegación + screens funcionales; 4 tests nuevos en feature:library; 79 tests totales).
