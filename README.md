# IndiceExpedientes

CRUD de índice invertido para expedientes, con interfaz web (HTML/JS) y backend en Java puro (sin frameworks). Proyecto del curso SIBEJ.

## Arquitectura

```
Presentación (webapp/, HTML/JS)
     -> Web (ApiServer, puente HTTP)
     -> Control (G_*) -> Servicio -> DAO -> Entidades (E_*)
```

- **Control**: `G_ModificarIndice`, `G_ConsultarIndice`, `G_EliminarIndice`.
- **Servicio**: lógica de creación, mantenimiento, consulta y eliminación del índice.
- **DAO**: acceso a datos vía interfaces (`IExpedienteRepository`, `IIndiceRepository`, `IAuditoriaRepository`), con dos implementaciones intercambiables: en memoria (`DAO_*`) u Oracle (`Oracle*RepositoryImpl`).
- **Entidades**: `E_Expediente`, `E_IndiceInvertido`, `E_RegistroAuditoria`.

## Persistencia

Corre en memoria por defecto, sin configuración adicional. Cambia a Oracle automáticamente si detecta las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`. Ver [ORACLE_SETUP.md](ORACLE_SETUP.md) para la guía completa de integración con Oracle (creación de usuario, esquema, driver JDBC, variables de entorno).

## Cómo ejecutar

```powershell
javac -d out -encoding UTF-8 (Get-ChildItem -Recurse -Filter *.java src | % FullName)
java -cp out Main
```

Abre `http://localhost:8080` en el navegador. Ctrl+C en la consola para detener el servidor.

Para correr contra Oracle en vez de memoria, ver la sección de variables de entorno y driver JDBC en [ORACLE_SETUP.md](ORACLE_SETUP.md).

## Estructura del repo

- `src/`: código Java (control, servicio, dao, entidad, web, util).
- `webapp/`: interfaz web (HTML/CSS/JS), consumida vía HTTP local.
- `sql/`: scripts de creación de usuario, esquema y datos semilla para Oracle.
- `out/`: clases compiladas (no versionado).
