# LESSONS_LEARNED — AURA

Bitácora append-only de errores, causas raíz, intentos fallidos, solución verificada y prevención.

No se afirma aprendizaje sin evidencia escrita en este archivo y verificada en el repositorio.

---

## Estado inicial
Sin lecciones registradas. El proyecto acaba de arrancar.

---

## Plantilla para futuras entradas

### YYYY-MM-DD — Título breve
- **Contexto:**
- **Síntoma:**
- **Causa raíz:**
- **Intentos fallidos:**
- **Solución verificada (commit/PR):**
- **Prevención:**

## 2026-12-15 — Pegado de heredocs largos se corrompe
- **Síntoma:** contenido pegado se corta y mezcla con texto de otro buffer; el heredoc termina antes de tiempo y el resto va al shell como basura.
- **Mitigación:** heredocs < 15 líneas; verificar `wc -l` + `cat` antes de `git add`.
- **Lección:** no commitear un archivo nuevo sin verificar su contenido real primero.

## 2026-12-15 — Heredocs múltiples en un solo pegado se corrompen (3ra vez)
- **Síntoma:** dos o más heredocs pegados juntos en terminal; el segundo o tercero se corta a mitad y el resto del pegado se mezcla con basura que llega al shell.
- **Mitigación:** un heredoc por bloque pegado; esperar prompt `$`; verificar `wc -l` tras cada uno; no agrupar.
- **Lección:** agrupar comandos con heredocs en un solo pegado es la causa raíz. No es "longitud" — es cantidad de heredocs por pegado.


## 2026-12-15 — Display del terminal glitchea sin corromper archivos
- **Síntoma:** el echo del pegado muestra texto mezclado/basura en la terminal, pero los archivos escritos por Python están íntegros.
- **Causa:** glitch de renderizado del terminal del Codespace, no del contenido.
- **Mitigación:** confiar en `wc -l` + `cat`/`tail` antes de asumir corrupción. No reconstruir un archivo sin verificarlo primero.
- **Lección:** la verificación real es el `wc -l` + `cat` del archivo, no el echo del pegado.


## 2026-12-15 — Gradle OOM en Codespace: reducir heap + sin paralelo + sin daemon
- **Síntoma:** `Gradle build daemon disappeared unexpectedly` a mitad del build.
- **Causa raíz:** memoria del Codespace insuficiente para Gradle con `-Xmx2048m` y `parallel=true`.
- **Solución verificada (commit `2eed05b`):** `-Xmx1536m -XX:MaxMetaspaceSize=512m`, `org.gradle.parallel=false`, ejecutar con `--no-daemon`. Build exitoso en 1m 15s.
- **Prevención:** usar esta configuración en Codespace; si persiste, bajar a `-Xmx1024m`. En máquina local con más RAM, revertir a valores mayores.
- **Lección:** "Gradle build daemon disappeared" en contenedores casi siempre es OOM. Antes de sospechar código, revisar `dmesg` o la config de memoria del contenedor.

## 2026-12-15 — JAVA_HOME de JDK 17 se pierde entre shells en Codespace
- **Síntoma:** `./gradlew :core:domain:test --no-daemon` falló con `What went wrong: 25.0.5.0.2` (mismo error de sesión 4).
- **Causa raíz:** `export JAVA_HOME=...` de sesión 4 solo duró esa shell. Al abrir terminal nueva, `JAVA_HOME=/usr/local/sdkman/candidates/java/current` (Java 25). El JDK 17 seguía instalado pero no en uso.
- **Solución verificada:** añadir `export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` y `export PATH="$JAVA_HOME/bin:$PATH"` a `~/.bashrc`. Verificado tras `export` + `java -version` = 17.0.21.1.
- **Prevención:** verificar `java -version` al inicio de cada sesión en Codespace antes de invocar gradlew. Si no es 17.x, `source ~/.bashrc` o re-export.
- **Lección:** los `export` manuales en terminal NO persisten. Requisitos de entorno que deban sobrevivir sesiones van a `~/.bashrc`.

## 2026-12-15 — Kotlin compile daemon falla al arrancar en Codespace (warning)
- **Síntoma:** `e: The daemon has terminated unexpectedly on startup attempt #1` durante `:core:domain:compileKotlin`. Build sigue con `BUILD SUCCESSFUL`.
- **Causa probable:** OOM del Kotlin compile daemon (proceso JVM separado) en Codespace con memoria limitada. Es el mismo patrón del OOM del Gradle daemon (ADR-0004).
- **Solución:** ninguna por ahora; el warning no bloquea. Si se vuelve frecuente, añadir `kotlin.compiler.execution.strategy=in-process` a `gradle.properties` — compila dentro del mismo daemon de Gradle, sin proceso aparte.
- **Lección:** en Codespace con RAM limitada, cada daemon extra (Gradle, Kotlin, Kotlin compiler) suma. Los `e:` de daemons que no bloquean son a menudo OOM silenciosos.


## 2026-12-16 — Pegado accidental de código de otra app (MallaLocate)
- **Síntoma:** build :app falla con `Unresolved reference` masivos en `MainActivity.kt` de package `com.mallalocate.app`.
- **Causa:** pegado en terminal de un script Python de otra app (MallaLocate) mezclado con sesión 9B1 de AURA. El script incluía `git add` + `git commit` + `git push` de la otra app, que commiteó todo junto en `acbcf0b`.
- **Solución verificada (commit `77ac1ce`):** `rm -rf app/src/main/java/com/mallalocate` + `git add -A` + commit + push. `:app:compileDebugKotlin` = BUILD SUCCESSFUL tras el fix.
- **Qué se preservó:** trabajo 9B1 de AURA (TrackEntity, TrackDao, AuraDatabase, core/data/build.gradle.kts +2) sigue en repo. Manifest y app/build.gradle.kts intactos.
- **Lección:** nunca pegar scripts multi-línea de otra app en esta terminal; verificar `git status` antes de commitear; `acbcf0b` tiene commit message de MallaLocate (no se reescribe historia); `77ac1ce` documenta el fix.
- **Prevención estructural:** antes de pegar cualquier bloque nuevo, confirmar que el package/namespace es AURA (`com.aura.core.*`, `com.aura.app`). Verificar con `grep -r "mallalocate\|malla_locate" core/ app/ src/ 2>&1` antes de cada `git add`.


## 2026-12-16 — Gap de dependencia :core:data -> :core:domain
- **Síntoma:** `./gradlew :core:data:test --no-daemon` falló con `Unresolved reference 'domain'` y `Unresolved reference 'Track'` en `TrackMapper.kt`. :core:data llevaba 2 sesiones (9A, 9B1) compilando sin problemas.
- **Causa raíz:** `:core:data/build.gradle.kts` nunca declaró `implementation(project(":core:domain"))`. TrackEntity/TrackDao/AuraDatabase solo usan primitivos (Long, String) → compilaban sin domain. `TrackMapper` fue el primer archivo que importa `Track` del dominio → expuso el gap.
- **Solución verificada (commit en 9B2):** añadir `implementation(project(":core:domain"))` como primera dep en `core/data/build.gradle.kts`. `:core:data:test` → BUILD SUCCESSFUL (12/12 tests).
- **Prevención:** al crear un módulo nuevo, listar todos los módulos de los que depende (aunque aún no los use) vs. solo los que usa hoy. En este caso, `:core:data` sabía que iba a implementar `LibraryRepository` (de `:core:domain`) desde el inicio, pero la dep se olvidó.

## 2026-12-16 — Pego duplicado accidental: bash errors son ruido, archivo OK
- **Síntoma:** un pego doble del mismo bloque Python produjo errores de bash (`import: command not found`, `syntax error near unexpected token`).
- **Causa:** el segundo pego se hizo sin el `python3 << 'LIBREPO'` inicial → bash interpretó las líneas Python como comandos.
- **Verificación:** `wc -l` + `cat` del archivo creado por el primer pego → archivo íntegro (28 líneas, contenido esperado). El `OK` del primer pego confirmaba creación exitosa.
- **Lección:** si el primer pego imprimió `OK`, el archivo existe. Los errores de bash de pegos duplicados son ruido. Siempre verificar con `wc -l` + `cat` después de un pego doble antes de asumir corrupción.
- **Prevención:** no pegar el mismo bloque dos veces. Si el primer pego no imprimió `OK`, esperar el prompt `$` y reintentar UNA vez, no dos.


## 2026-12-19 — Gradle: implementation vs api para visibilidad transitiva
- **Síntoma:** `:core:data` y `:core:media` compilaban bien, pero `:app:compileDebugKotlin` falló con cientos de `Unresolved reference 'domain'`, `Unresolved reference 'Track'`, `Cannot access 'androidx.room.RoomDatabase' which is a supertype of 'AuraDatabase'`, `Cannot access 'com.aura.core.domain.contract.LibraryRepository' which is a supertype of 'LibraryRepositoryImpl'`.
- **Causa raíz:** `:core:data` y `:core:media` declaraban `implementation(project(":core:domain"))` y `implementation(libs.androidx.room.runtime)`. `implementation` en Gradle **no expone** transitivamente las dependencias a los consumidores. `:app` no ve `Track` (domain) ni `RoomDatabase` (room.runtime) aunque `:core:data` los use internamente. El API público de `:core:data` (`LibraryRepositoryImpl : LibraryRepository`, `AuraDatabase : RoomDatabase`) usa esos tipos → `:app` necesita verlos.
- **Solución verificada (commit sesión 11B1):**
  - `core/data/build.gradle.kts`: `implementation(project(":core:domain"))` → `api(...)` + `implementation(libs.androidx.room.runtime)` → `api(...)`.
  - `core/media/build.gradle.kts`: `implementation(project(":core:domain"))` → `api(...)`.
  - `:app:compileDebugKotlin` = BUILD SUCCESSFUL in 56s tras el fix.
- **Regla Gradle:** usar `api(...)` cuando el API público del módulo (interfaces implementadas, tipos de retorno, superclases, tipos de parámetros) expone la dependencia. Usar `implementation(...)` cuando la dependencia es solo interna.
- **Prevención:** al añadir una dependencia a un módulo, evaluar: ¿algún tipo de esta dependencia aparece en el API público? Si sí → `api`. Si no → `implementation`. `:core:data` y `:core:media` usan `Track` y `LibraryRepository` (domain) en su API → `api`. `:core:data` usa `RoomDatabase` (room.runtime) en su API → `api`. `room-ktx` y `coroutines` son implementación interna → `implementation`.


## 2026-12-19 — Refuerzo: implementation vs api (3er caso — :core:playback/Media3)
- **Contexto:** mismo patrón que sesión 11B1 (caso `:core:data` → Room + `:core:media` → domain). Ahora en `:core:playback` → Media3.
- **Síntoma:** `:app:compileDebugKotlin` falló con `Unresolved reference 'MediaController'`, `'SessionToken'`, `'Player'`, `'MoreExecutors'`, `Cannot access class 'androidx.media3.common.Player'`. :core:playback compilaba bien por separado.
- **Causa:** `:core:playback` declara `implementation(libs.androidx.media3.exoplayer/session/common)`. El API público `PlaybackControllerImpl(player: Player)` usa `Player` de Media3 common. `:app` necesita ver Media3 → `api`.
- **Solución verificada:** cambiar las 3 deps Media3 a `api(...)` en `core/playback/build.gradle.kts`. `:app:compileDebugKotlin` = BUILD SUCCESSFUL in 2m 13s.
- **Regla reforzada:** el patrón se ha dado 3 veces (Room, domain, Media3). **Regla operativa permanente:** al crear un módulo, evaluar cada dep: ¿su tipo aparece en el API público del módulo? Si sí → `api`. Si no → `implementation`. Aplicar **proactivamente** en módulos nuevos, no esperar al fallo de compilación del consumidor.
- **Casos concretos del proyecto:**
  - `:core:data` → `api(project(":core:domain"))` + `api(libs.androidx.room.runtime)` + `implementation(room-ktx, coroutines, ksp)`
  - `:core:media` → `api(project(":core:domain"))` + `implementation(junit-test)`
  - `:core:playback` → `api(project(":core:domain"))` + `api(media3-exoplayer/session/common)` + `implementation(coroutines)`
- **Prevención:** `:feature:library` (sesión 12) usará `api`/`implementation` correctamente desde el inicio. Al añadir Compose/ViewModel/Material3 al feature, evaluar qué tipos son API pública del feature.
