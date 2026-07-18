# Integración con Oracle SQL — guía para quien tiene la base de datos

El proyecto sigue funcionando **en memoria por defecto** (sin tocar nada, sale igual que hasta
ahora). Solo cambia a Oracle si detecta 3 variables de entorno configuradas. Esto significa que
si algo falla el día de la presentación, basta con no definir esas variables y el sistema sigue
funcionando con los datos de demo en memoria, sin perder la presentación.

## Confirmado hasta ahora

- Host: `localhost`, puerto `1521`, servicio `freepdb1`, Oracle 21c (Oracle Database Free / XE).
- **Falta**: la contraseña de un usuario dedicado para la app (ver paso 1 — no usar `sys`).

⚠️ **No usar el usuario `sys` para la aplicación.** `sys` es la cuenta administradora de Oracle;
conectarse por JDBC como `sys` requiere el modo especial `AS SYSDBA` y, aunque funcionara, jamás
se debe apuntar una app a la cuenta con más privilegios de toda la base de datos. La persona que
tiene acceso a `sys` debe crear un usuario nuevo solo para esta app (paso 1).

## Pasos que la persona debe seguir en su máquina

### 1. Crear un usuario dedicado para la app (una sola vez, conectado como SYS)

Conectada como `sys` **AS SYSDBA** (en SQL Developer: al crear la conexión, elegir "Role: SYSDBA"),
ejecutar `sql/00_create_user.sql`, cambiando antes la contraseña de ejemplo por una elegida por
ella misma. Esa contraseña no se comparte por chat — se define ahí mismo y luego solo se usa como
variable de entorno `DB_PASSWORD` en la máquina donde corre la app.

### 2. Crear el esquema

Cerrar sesión de `sys` y conectarse como el usuario nuevo (`gestion_crud`, o el nombre que se le
haya puesto) al servicio `freepdb1`. Con cualquier cliente Oracle (SQL Developer, SQL*Plus,
DBeaver, etc.), ejecutar en este orden:

```
sql/01_schema.sql
sql/02_seed.sql
```

`01_schema.sql` crea las tablas (`expediente`, `registro_indice`, `indice_metadata`, `auditoria`) y
sus secuencias. `02_seed.sql` inserta los mismos 15 expedientes de demo que ya existen en la versión
en memoria, para que la presentación luzca igual. (El `ALTER SEQUENCE ... RESTART` de `02_seed.sql`
funciona sin problema en 21c.)

### 3. Conseguir el driver JDBC de Oracle

Descargar `ojdbc11.jar` (si usa JDK 11 o superior) o `ojdbc8.jar` (JDK 8) desde la página oficial de
descargas de drivers JDBC de Oracle, y dejarlo en la carpeta del proyecto (por ejemplo en una
carpeta `lib/`). No se agrega como dependencia Maven porque el proyecto no usa Maven — es un jar
suelto que solo hace falta para **ejecutar**, no para compilar (compilar no requiere el driver,
`java.sql` ya viene en el JDK).

### 4. Definir las 3 variables de entorno

En PowerShell, antes de ejecutar `Main`:

```powershell
$env:DB_URL = "jdbc:oracle:thin:@localhost:1521/freepdb1"
$env:DB_USER = "gestion_crud"
$env:DB_PASSWORD = "la_contraseña_elegida_en_el_paso_1"
```

### 5. Compilar y ejecutar con el driver en el classpath

```powershell
javac -d out -encoding UTF-8 (Get-ChildItem -Recurse -Filter *.java src | % FullName)
java -cp "out;lib\ojdbc11.jar" Main
```

(En Windows el separador del classpath es `;`; en Linux/Mac sería `:`).

### 6. Confirmar que arrancó en modo Oracle

La consola debe mostrar:
```
Persistencia: Oracle (jdbc:oracle:thin:@localhost:1521/freepdb1)
```
Si en cambio dice `Persistencia: en memoria (sin base de datos)`, significa que faltó alguna de
las 3 variables de entorno (revisar que estén definidas en la misma sesión de PowerShell donde se
ejecuta `java`).

## Cómo quedó integrado en el código (por si hay que depurar)

- `dao/ConexionOracle.java`: abre la conexión JDBC leyendo `DB_URL`/`DB_USER`/`DB_PASSWORD` del entorno.
- `dao/Oracle*RepositoryImpl.java` (Expediente, Indice, Auditoria): implementan las mismas interfaces
  (`IExpedienteRepository`, `IIndiceRepository`, `IAuditoriaRepository`) que ya usan los controladores
  (`G_ModificarIndice`, `G_ConsultarIndice`, `G_EliminarIndice`) — por eso no hubo que tocar ninguna
  clase de Control ni de Servicio, solo el cableado en `Main.java`.
- `Main.java`: si `ConexionOracle.configurada()` es `true` (las 3 variables están presentes), instancia
  las clases `Oracle*RepositoryImpl`; si no, instancia las de siempre (`DAO_Expediente`, `DAO_Indice`,
  `DAO_Auditoria`), que siguen existiendo intactas.
- El índice (`registro_indice`) usa los ids que genera la secuencia de Oracle, no los que arma
  `E_IndiceInvertido` en memoria durante la construcción — así los ids que ves en el HTML siempre
  corresponden a lo que hay realmente en la tabla, sin choques entre reinicios del programa.

## Importante: no pude probarlo contra un Oracle real

Este código se escribió y se compiló (sin errores) contra `java.sql`, pero no hay una instancia de
Oracle disponible aquí para probarlo de punta a punta. Cuando la persona lo corra por primera vez,
lo más probable que falle (si falla) es:
- El formato exacto de `DB_URL` (service name vs SID, `/` vs `:`).
- Permisos del usuario para crear tablas/secuencias.
- Que el driver `ojdbc*.jar` no esté en el classpath.

Si algo truena, que copie el mensaje de la excepción completo (queda impreso en la consola gracias
a que `ApiServer` ya hace `printStackTrace()`) y me lo mande para ajustar.
