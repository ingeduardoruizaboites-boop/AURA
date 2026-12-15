# Documento Maestro de Producto AURA v1.1 — Borrador Consolidado

**Versión:** 1.1 (borrador consolidado operativo)
**Fecha:** 2026-12-15
**Estado:** BORRADOR — aprobación formal pendiente de Eduardo
**Naturaleza:** Consolidación operativa del Prompt Maestro de Continuidad AURA v1.1. **No introduce alcance nuevo.** Si Eduardo dispone de una versión autoritativa, este archivo debe ser reemplazado.

---

## 1. Identidad del producto

- **Nombre interno:** AURA (provisional; ver §4).
- **Tipo:** Aplicación Android local-first.
- **Propuesta central:** "Tu música local, organizada con inteligencia, reproducida con el mejor sonido que permite tu equipo y mezclada como una sesión DJ según el ambiente que quieras crear."
- **No es:** streaming, catálogo remoto, búsqueda en Internet, cuenta obligatoria.
- **Modelo de datos:** todo local. Sin servidores propios.

## 2. Tres experiencias principales

| Experiencia | Resultado esperado | Condición |
|---|---|---|
| Reproductor Hi-Fi | Reproducción local con mínima alteración, cola, favoritos, controles y continuidad. | Original/Hi-Fi separado de procesamiento adaptativo; respetar límites de formato, codec y dispositivo. |
| Reproductor inteligente | Clasificación local, preferencias opcionales, descubrimiento, listas semanales/por ocasión. | Solo música elegible; análisis fuera del hilo de audio. |
| DJ automático | Selección, orden, sincronización, transiciones y progresión musical. | Integrado en listas con "Reproducir" y "Mezclar con DJ". |

## 3. Reglas no negociables

Ver Prompt Maestro §0. Resumen operativo:

- Reproducción con prioridad absoluta sobre escaneo, clasificación, recomendaciones, visuales, mantenimiento.
- Archivos locales autorizados. No se suben canciones, metadatos ni historial.
- Sin streaming, catálogo remoto, búsqueda en Internet, cuenta obligatoria.
- Notas de voz, grabaciones, podcasts, audiolibros, tonos, alarmas, notificaciones y clips de mensajería se excluyen antes del análisis musical profundo y de crear listas automáticas o sesiones DJ.
- La app controla solo su propia reproducción; no interfiere con otras apps.
- Adaptativo respeta capacidades reales del equipo. No prometer envolvente físico desde altavoz mono ni subgraves inalcanzables.

- Original/Hi-Fi y Adaptive/DJ Mix son rutas distintas. No llamar "bit-perfect" a una ruta con EQ, limitador, virtualizador, resampling o efectos propios.
- Cada versión es sección vertical completa: interfaz final, caso de uso, datos, permisos, errores y pruebas.
- Tokens de identidad visual desde v0.1; solo pantallas de la versión activa.
- Ninguna dependencia entra sin verificar licencia de código, licencia de pesos/datos, compatibilidad, mantenimiento, tamaño y rendimiento.

## 4. Marca

AURA es nombre interno provisional. No usar en logo público, ficha de tienda, dominio, publicidad ni solicitud de marca hasta liberación formal. Verificación IMPI/MARCia, WIPO, tiendas, dominios y clases aplicables antes de publicación.

## 5. Estrategia de construcción evolutiva

### 5.1 v0.1 AURA Player — meta inmediata

Reproductor local instalable y de uso diario:

- Biblioteca desde MediaStore.
- Filtro conservador de notas de voz y audios no musicales.
- Búsqueda.
- Canciones / artistas / álbumes.
- Favoritos.
- Listas manuales.

- Cola.
- Repeat / Shuffle.
- MediaSession.
- Reproducción en segundo plano.
- Notificación y controles de auriculares/Bluetooth cuando sean compatibles.

**v0.1 NO incluye:** ecualizador avanzado, Bass Lab, perfiles por dispositivo, modelos ML, listas por estado de ánimo, recomendación semanal, DJ de dos decks, stems, efectos, audio espacial propio. Sin pantallas vacías ni controles simulados. Reproducción normal completa y estable.

### 5.2 Roadmap

| Versión | Nombre | Alcance |
|---|---|---|
| v0.1 | AURA Player | Reproductor local completo y utilizable. |
| v0.2 | AURA Sound | EQ, perfiles de salida, Bass Lab, limiter/headroom, bypass, espacialización compatible. |
| v0.3 | AURA Intelligence | Análisis local y clasificación. |
| v0.4 | Smart Playlists | Ambientes, eventos y listas semanales. |
| v0.5 | DJ básico | Dos decks y transición segura integrados en listas. |
| v0.6 | DJ avanzado | Phrase/key matching, Bass Swap, build/drop y efectos. |
| v1.0 | — | Endurecimiento, compatibilidad, licencias y release. |

## 6. Arquitectura objetivo

### 6.1 v0.1 — seis módulos funcionales

| Módulo | Responsabilidad | No debe hacer |
|---|---|---|
| :app | Arranque, navegación raíz, DI, ensamblado. | No consulta MediaStore directamente ni contiene lógica duplicada. |
| :core:domain | Entidades, reglas puras, contratos PlaybackController, casos de uso. | No depende de UI ni APIs Android. |
| :core:data | Room/SQLite, repositorios, cachés, persistencia. | No hace trabajo en tiempo real. |
| :core:media | MediaStore, SAF opcional, escaneo paginado, metadata, filtro de no música. | No escanea datos privados ni decodifica en Main Thread. |
| :core:playback | Media3, MediaSessionService, un deck, cola, controles, audio focus. | Un solo propietario de sesión; sin IA/DSP pesado. |
| :feature:library | Biblioteca, búsqueda, artistas/álbumes, favoritos, listas manuales, exclusiones. | No es fuente de verdad ni ejecuta análisis pesado. |

### 6.2 Módulos futuros (no crear hasta su etapa)

| Módulo | Etapa |
|---|---|
| :core:audio | v0.2 / v0.5+ |
| :feature:sound-settings | v0.2 |
| :feature:discovery | v0.3–v0.4 |
| :feature:dj | v0.5+ |

### 6.3 Reglas de dependencias

- Grafo dirigido sin ciclos.
- :core:domain no depende de Android/UI.
- :core:audio no depende de UI, DB, red, ML.
- :feature:dj coordina interfaces y planes; mezcla en :core:audio.

### 6.4 Contratos de integración

- LibraryRepository: solo pistas con permiso válido y elegibilidad compatible.
- PlaybackController: punto único para play/pause/seek/queue/route; MediaSession con único propietario.
- AudioEngine (v0.2+): procesa PCM y parámetros; no resuelve archivos, no consulta Room, no hace red, no controla UI. No implementar en v0.1 salvo prototipo aislado aprobado.
- MusicAnalysisRepository (v0.3+): features, confidence, modelVersion, estado.
- SmartPlaylistUseCase (v0.4): solo tracks elegibles; v0.1 solo listas manuales.
- DjSessionDirector (v0.5+): no crear placeholder en v0.1.
- AudioProfileRepository (v0.2+): perfil coincidente o genérico seguro.

## 7. Definición de terminado por versión

Una versión se cierra solo cuando:

- Compila.
- Pasa pruebas unitarias/integración.
- Funciona en dispositivo indicado.
- Conserva regresión de versiones previas.
- Interfaz completa para casos/estados.
- Documentación/bitácora actualizada.
- Checkpoint restaurable creado.

La primera meta no es un demo. Es un reproductor normal que se pueda usar horas con la pantalla apagada.

## 8. Criterios de aceptación de v0.1

| ID | Criterio | Estado |
|---|---|---|
| AC-01 | La app arranca y muestra la biblioteca local sin crash. | Pendiente |
| AC-02 | Play, pausa, saltar, seek. | Pendiente |
| AC-03 | Cola con repeat/shuffle. | Pendiente |
| AC-04 | Favoritos persisten entre sesiones. | Pendiente |
| AC-05 | Listas manuales persisten entre sesiones. | Pendiente |
| AC-06 | Reproducción con pantalla apagada. | Pendiente |
| AC-07 | MediaSession y notificación con metadatos correctos. | Pendiente |
| AC-08 | Controles de auriculares/Bluetooth funcionan cuando el dispositivo lo permite. | Pendiente |
| AC-09 | Notas de voz, grabaciones, podcasts y audiolibros excluidos por defecto. | Pendiente |
| AC-10 | Sin streaming, cuenta ni subida de datos. | Pendiente |
| AC-11 | Sin pantallas vacías ni controles simulados. | Pendiente |
| AC-12 | Sin ecualizador, Bass Lab, ML, DJ ni efectos propios en v0.1. | Pendiente |
| AC-13 | La app no interfiere con otras apps. | Pendiente |
| AC-14 | Todos los permisos declarados están justificados y documentados. | Pendiente |

Cada AC se verifica con evidencia (logs, screenshots, tests) antes de marcar v0.1 como cerrada.

## 9. Restricciones técnicas

- Privacidad: local-first; sin subida de canciones, metadatos ni historial.
- Permisos: solo los necesarios; cada uno justificado.
- Licencias: ninguna dependencia sin verificar licencia de código + pesos/datos + compatibilidad + mantenimiento + tamaño + rendimiento.
- Rendimiento: reproducción con prioridad absoluta. Escaneo, análisis y clasificación fuera del hilo de audio y de la UI principal.
- Rendimiento: en dispositivos modestos, no degradar reproducción (CPU, memoria, batería, temperatura, I/O).
- Seguridad: archivos, permisos, datos locales, logging, exportación; sin transferencia de música a servidores.

## 10. Entorno de desarrollo

- Edición/versionado: GitHub Codespace.
- Compilación y pruebas: máquina local con Android Studio (ADR-0002).

## 11. Referencias

- Prompt Maestro de Continuidad AURA v1.1.
- docs/architecture/MODULE_MAP.md.
- docs/decisions/ADR/.
- docs/quality/TEST_MATRIX.md.
- docs/licenses/SOFTWARE_BOM.md.
- docs/continuity/.

---

Aprobación pendiente de Eduardo. Hasta aprobación explícita, este documento es consolidación operativa; el Prompt Maestro sigue siendo la fuente autoritativa de reglas de trabajo.
