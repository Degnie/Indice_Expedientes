-- Datos semilla: los mismos 15 expedientes de demo que trae DAO_Expediente.java,
-- para que la presentación luzca igual en memoria o en Oracle.

INSERT INTO expediente VALUES (1, 'exp-2024-0001.pdf', '/repo/2024/0001', TIMESTAMP '2024-03-10 09:00:00', 'sentencia condenatoria homicidio culposo apelacion');
INSERT INTO expediente VALUES (2, 'exp-2024-0002.pdf', '/repo/2024/0002', TIMESTAMP '2024-05-22 09:00:00', 'demanda civil incumplimiento contrato arrendamiento');
INSERT INTO expediente VALUES (3, 'exp-2024-0003.pdf', '/repo/2024/0003', TIMESTAMP '2024-07-02 09:00:00', 'recurso apelacion sentencia absolutoria robo agravado');
INSERT INTO expediente VALUES (4, 'exp-2024-0004.pdf', '/repo/2024/0004', TIMESTAMP '2024-01-15 09:00:00', 'demanda laboral despido arbitrario indemnizacion');
INSERT INTO expediente VALUES (5, 'exp-2024-0005.pdf', '/repo/2024/0005', TIMESTAMP '2024-02-20 09:00:00', 'sentencia divorcio pension alimenticia custodia menor');
INSERT INTO expediente VALUES (6, 'exp-2024-0006.pdf', '/repo/2024/0006', TIMESTAMP '2024-03-05 09:00:00', 'recurso casacion estafa agravada perjuicio economico');
INSERT INTO expediente VALUES (7, 'exp-2024-0007.pdf', '/repo/2024/0007', TIMESTAMP '2024-03-28 09:00:00', 'demanda civil desalojo incumplimiento arrendamiento');
INSERT INTO expediente VALUES (8, 'exp-2024-0008.pdf', '/repo/2024/0008', TIMESTAMP '2024-04-12 09:00:00', 'sentencia condenatoria lesiones culposas transito');
INSERT INTO expediente VALUES (9, 'exp-2024-0009.pdf', '/repo/2024/0009', TIMESTAMP '2024-04-30 09:00:00', 'recurso apelacion medida cautelar embargo bienes');
INSERT INTO expediente VALUES (10, 'exp-2024-0010.pdf', '/repo/2024/0010', TIMESTAMP '2024-05-18 09:00:00', 'demanda alimentos filiacion reconocimiento paternidad');
INSERT INTO expediente VALUES (11, 'exp-2024-0011.pdf', '/repo/2024/0011', TIMESTAMP '2024-06-03 09:00:00', 'sentencia absolutoria hurto simple falta pruebas');
INSERT INTO expediente VALUES (12, 'exp-2024-0012.pdf', '/repo/2024/0012', TIMESTAMP '2024-06-21 09:00:00', 'recurso nulidad proceso administrativo sancion multa');
INSERT INTO expediente VALUES (13, 'exp-2024-0013.pdf', '/repo/2024/0013', TIMESTAMP '2024-07-09 09:00:00', 'demanda civil peticion herencia sucesion intestada');
INSERT INTO expediente VALUES (14, 'exp-2024-0014.pdf', '/repo/2024/0014', TIMESTAMP '2024-07-25 09:00:00', 'sentencia condenatoria homicidio calificado apelacion');
INSERT INTO expediente VALUES (15, 'exp-2024-0015.pdf', '/repo/2024/0015', TIMESTAMP '2024-08-10 09:00:00', 'recurso apelacion sentencia civil incumplimiento contrato');

-- El contador de la secuencia debe seguir después del último id insertado a mano.
ALTER SEQUENCE seq_expediente RESTART START WITH 16;

COMMIT;
