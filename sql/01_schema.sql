-- Esquema Oracle SQL para "Gestion_CRUD" (Sistema de Índice Invertido de Expedientes)
-- Ejecutar con el usuario/esquema que usará la aplicación (el mismo de DB_USER).

CREATE TABLE expediente (
    id_expediente       NUMBER PRIMARY KEY,
    nombre_archivo      VARCHAR2(255) NOT NULL,
    ruta_almacenamiento VARCHAR2(500),
    fecha_modificacion  TIMESTAMP NOT NULL,
    contenido_simulado  CLOB
);

CREATE SEQUENCE seq_expediente START WITH 1 INCREMENT BY 1;

CREATE TABLE registro_indice (
    id_registro     NUMBER PRIMARY KEY,
    id_expediente   NUMBER NOT NULL REFERENCES expediente(id_expediente),
    termino         VARCHAR2(200) NOT NULL,
    frecuencia      NUMBER NOT NULL
);

CREATE SEQUENCE seq_registro_indice START WITH 1 INCREMENT BY 1;
CREATE INDEX idx_registro_termino ON registro_indice(termino);
CREATE INDEX idx_registro_expediente ON registro_indice(id_expediente);

-- Fila única con metadatos del índice (fecha de la última indexación completa/incremental).
CREATE TABLE indice_metadata (
    id                      NUMBER PRIMARY KEY CHECK (id = 1),
    fecha_ultima_indexacion TIMESTAMP
);
INSERT INTO indice_metadata (id, fecha_ultima_indexacion) VALUES (1, NULL);

CREATE TABLE auditoria (
    id_auditoria    NUMBER PRIMARY KEY,
    accion          VARCHAR2(100) NOT NULL,
    motivo          VARCHAR2(500) NOT NULL,
    fecha           TIMESTAMP NOT NULL,
    datos_afectados VARCHAR2(1000)
);

CREATE SEQUENCE seq_auditoria START WITH 1 INCREMENT BY 1;

COMMIT;
