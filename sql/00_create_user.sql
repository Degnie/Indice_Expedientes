-- Ejecutar UNA SOLA VEZ, conectado como SYS AS SYSDBA (SQL Developer: conexión "Role: SYSDBA").
-- Crea un usuario dedicado de privilegios minimos para esta app, en vez de usar SYS.
--
-- Reemplazar 'CAMBIAR_ESTA_CONTRASENA' por una contraseña elegida por quien administra
-- la base de datos. Esa contraseña NO se comparte por chat/correo: se define directo en
-- esta consola SQL y luego se usa solo como variable de entorno DB_PASSWORD en la máquina
-- que corre la app.

ALTER SESSION SET CONTAINER = FREEPDB1;

CREATE USER gestion_crud IDENTIFIED BY "CAMBIAR_ESTA_CONTRASENA";
GRANT CONNECT, RESOURCE TO gestion_crud;
GRANT UNLIMITED TABLESPACE TO gestion_crud;

-- A partir de aquí, sql/01_schema.sql y sql/02_seed.sql se ejecutan conectado
-- como GESTION_CRUD (no como SYS).
