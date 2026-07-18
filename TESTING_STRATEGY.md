# Estrategia de Pruebas (Testing Strategy)

## 1. Cobertura Exigida
* **Estado actual: 0%.** El proyecto no tiene ningún test automatizado (no hay `JUnit`, ni carpeta `test/`, ni scripts de verificación) — toda la validación hasta ahora fue manual, corriendo `Main` y probando la webapp en `http://localhost:8080`.
* Reglas de negocio que, de escribirse tests, deberían ser las primeras en cubrirse porque ya han causado bugs reales o son la parte más frágil del sistema:
  * Borrado por `idRegistro` en `G_EliminarIndice` / `DAO_Indice` (ver `CHANGELOG.md` 1.1.0 — hubo un bug de borrado incorrecto ya corregido; regresión fácil de reintroducir).
  * Reconstrucción y consulta del índice invertido (`E_IndiceInvertido`, `ServiceConsultarIndice`) — es el corazón del proyecto.
  * Alta/baja concurrente sobre las listas `CopyOnWriteArrayList` en `DAO_Expediente`/`DAO_Indice`.
  * Selección de implementación en `Main.java` según `ConexionOracle.configurada()` (memoria vs Oracle) — debe garantizar que sin las 3 variables de entorno el sistema arranca igual que siempre.

## 2. Estrategias por Capa
* **Frontend:** la webapp (`webapp/`, HTML/JS puro, sin framework ni bundler) no tiene tests automatizados ni entorno para correrlos (no hay `package.json`). La verificación es manual: abrir el navegador y probar los flujos de crear/consultar/eliminar. Si se agregan tests, lo más barato es apuntar a pruebas de integración HTTP contra `ApiServer` (ver Backend) en vez de herramientas de UI, dado que no hay build de frontend que las soporte.
* **Backend:** Java puro sin frameworks (no hay Maven/Gradle, se compila con `javac` directo a `out/`). No hay JUnit en el classpath. Para introducir tests habría que decidir primero cómo se ejecutan (agregar Maven/Gradle es el camino estándar, pero hoy el proyecto deliberadamente no los usa — ver README). La estrategia recomendada, dado el estado actual, es:
  * Tests unitarios sobre `servicio/` y `entidad/` (lógica pura, sin I/O), que es donde vive la lógica del índice invertido y las reglas de negocio.
  * Tests de las implementaciones `DAO_*` (memoria) verificando que operaciones concurrentes (altas/bajas simultáneas) no corrompen el índice.
  * Los repositorios `Oracle*RepositoryImpl` no son testeables hoy sin una instancia Oracle real disponible (ver `ORACLE_SETUP.md`: "no pude probarlo contra un Oracle real"); cualquier test contra ellos debería ser de integración, marcado como opcional/omitible si no hay Oracle disponible en el entorno de CI.

## 3. Inyección de Fallos (Fault Injection)
* Actualmente no se simula ningún fallo de forma automatizada.
* Fallos relevantes para este proyecto que deberían simularse si se agregan tests:
  * Ausencia o valores inválidos de `DB_URL`/`DB_USER`/`DB_PASSWORD` (debe caer a memoria sin romper el arranque — comportamiento ya descrito en `ORACLE_SETUP.md` como respaldo para el día de la presentación).
  * Caída/timeout de conexión a Oracle a mitad de una operación (no hay evidencia en el código de manejo explícito de reintentos; `ConexionOracle` abre la conexión leyendo el entorno una sola vez).
  * Borrado concurrente del mismo `idRegistro` desde dos hilos (para confirmar que `CopyOnWriteArrayList` + el borrado quirúrgico no dejan el índice inconsistente).
  * Peticiones HTTP malformadas o con campos faltantes contra `ApiServer` (23 puntos de `try/catch` en ese archivo hoy, sin ningún test que confirme sus respuestas de error).

## 4. Decisiones Históricas y Deuda Técnica
* **Deuda técnica principal:** el proyecto no tiene ningún test automatizado. Toda la calidad depende de revisión manual y de pruebas ad-hoc antes de cada entrega. Introducir un framework de pruebas (JUnit) implica primero decidir un sistema de build (Maven/Gradle), lo cual hoy se evita a propósito para mantener el proyecto simple (`javac` + classpath manual, sin dependencias — ver README y `ORACLE_SETUP.md`, que insiste en no agregar Maven).
* **1.1.0 — borrado por `idRegistro`:** se corrigió un bug real de borrado incorrecto en el índice con `CopyOnWriteArrayList` (ver `CHANGELOG.md`). No quedó ningún test de regresión para este caso; es el candidato número uno si se decide invertir en un primer test.
* **Integración Oracle:** implementada y compilada contra `java.sql`, pero explícitamente **no probada contra una instancia Oracle real** (`ORACLE_SETUP.md`, sección "Importante: no pude probarlo contra un Oracle real"). No es una decisión de testing rechazada, sino una limitación de entorno documentada por el propio proyecto: no hubo Oracle disponible para validar de punta a punta.
* No se encontró en el código ni en la documentación ninguna decisión explícita de "no se implementó tal estrategia de testing porque tal motivo" — por eso no se listan decisiones de tests descartadas más allá de lo anterior.
