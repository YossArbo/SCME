SET NAMES utf8mb4;

USE scme_db;

-- Datos de prueba. Credenciales para iniciar sesión:
--   Coordinadora:    usuario crojas    contraseña Cl1n!ca-Co01
--   Administrativo:  usuario lherrera  contraseña Cl1n!ca-Ad02
--   Estudiante:      usuario S24013297 contraseña Estud1@nte01

INSERT INTO usuario (id_usuario, nombre, apellidos, correo, telefono) VALUES
    (1, 'Carmen', 'Rojas Luna', 'c.rojas@clinica.edu.mx', '55 1200 4567'),
    (2, 'Lucía', 'Herrera Montes', 'l.herrera@clinica.edu.mx', '33 1760 9082'),
    (3, 'Roberto', 'Mendoza Silva', 'r.mendoza@clinica.edu.mx', '22 8100 1122'),
    (4, 'Sofía', 'Navarro Cruz', 's.navarro@clinica.edu.mx', '22 8100 3344'),
    (5, 'Valeria', 'Ortiz Méndez', 'v.ortiz@estudiantes.clinica.edu.mx', '22 8201 1001'),
    (6, 'Diego', 'Ramírez Lozano', 'd.ramirez@estudiantes.clinica.edu.mx', '22 8201 1002'),
    (7, 'Camila', 'Fuentes Aguilar', 'c.fuentes@estudiantes.clinica.edu.mx', '22 8201 1003'),
    (8, 'Emiliano', 'Soto Barrera', 'e.soto@estudiantes.clinica.edu.mx', '22 8201 1004'),
    (9, 'Regina', 'Castillo Ponce', 'r.castillo@estudiantes.clinica.edu.mx', '22 8201 1005');

INSERT INTO personal (id_usuario, no_personal, rol, especialidad) VALUES
    (1, 'P-0000', 'COORDINADORA', NULL),
    (2, 'P-0003', 'ADMINISTRATIVO', NULL),
    (3, 'P-0010', 'DOCENTE', 'Medicina Interna'),
    (4, 'P-0011', 'TUTOR', 'Pediatría');

INSERT INTO cuenta (id_usuario, nombre_usuario, contrasenia) VALUES
    (1, 'crojas', SHA2('Cl1n!ca-Co01', 256)),
    (2, 'lherrera', SHA2('Cl1n!ca-Ad02', 256)),
    (5, 'S24013297', SHA2('Estud1@nte01', 256));

INSERT INTO horario (id_horario) VALUES
    (1),
    (2);

INSERT INTO horario_dia (id_horario, dia_semana, hora_entrada, hora_salida) VALUES
    (1, 'LUNES', '08:00:00', '14:00:00'),
    (1, 'MIERCOLES', '08:00:00', '14:00:00'),
    (1, 'VIERNES', '08:00:00', '14:00:00'),
    (2, 'MARTES', '14:00:00', '20:00:00'),
    (2, 'JUEVES', '14:00:00', '20:00:00');

INSERT INTO estudiante (id_usuario, matricula, fecha_inactivacion, id_tutor, id_horario) VALUES
    (5, 'S24013297', NULL, 4, 1),
    (6, 'S24013310', NULL, 4, 2),
    (7, 'S24013355', NULL, 4, NULL),
    (8, 'S24013402', NULL, NULL, NULL),
    (9, 'S23011876', '2026-06-30', NULL, NULL);

INSERT INTO periodo (id_periodo, nombre, fecha_inicio, fecha_fin) VALUES
    (1, '2026-1', '2026-02-02', '2026-06-26'),
    (2, '2026-2', '2026-08-17', '2026-12-18');

INSERT INTO area (id_area, codigo, nombre, cupo) VALUES
    (1, 'URG', 'Urgencias', 15),
    (2, 'MIN', 'Medicina interna', 20),
    (3, 'CIR', 'Cirugía general', 15),
    (4, 'PED', 'Pediatría', 20);

INSERT INTO practica (id_estudiante, id_area, calificacion, id_periodo) VALUES
    (5, 1, NULL, 2),
    (6, 2, NULL, 2),
    (7, 3, NULL, 2),
    (8, 2, NULL, 2),
    (9, 4, 9, 1);

INSERT INTO curso (id_curso, codigo, nombre, descripcion, cupo) VALUES
    (1, 'ANA-101-A', 'Anatomía Humana I', 'Fundamentos anatómicos del cuerpo humano', 30),
    (2, 'FIS-201-A', 'Fisiología Cardiorrespiratoria', 'Funcionamiento cardiovascular y pulmonar', 25),
    (3, 'FAR-301-A', 'Farmacología Clínica', 'Principios de farmacocinética y farmacodinamia', 30),
    (4, 'BIO-401-A', 'Bioética y Legislación Médica', 'Normativa clínica y ética profesional', 35);

INSERT INTO inscripcion (id_inscripcion, id_estudiante, id_curso, fecha_asignacion) VALUES
    (1, 5, 1, '2026-08-20'),
    (2, 6, 1, '2026-08-20'),
    (3, 5, 2, '2026-09-01');

INSERT INTO constancia (id_inscripcion, documento, estado, folio, comentarios, id_periodo) VALUES
    (1, 'constancia_anatomia_S24013297.pdf', 'ACREDITADA', 'CONST-2026-001', 'Documento validado correctamente', 2),
    (2, 'constancia_anatomia_S24013310.pdf', 'NO_ACREDITADA', NULL, NULL, 2),
    (3, 'constancia_fisiologia_S24013297.pdf', 'NO_ACREDITADA', NULL, NULL, 2);

INSERT INTO asistencia (id_asistencia, id_estudiante, dia_cubierto, hora_entrada, hora_salida, extemporanea) VALUES
    (1, 5, '2026-12-04', '08:05:00', '14:00:00', 0),
    (2, 6, '2026-12-04', '14:15:00', '20:05:00', 1);

INSERT INTO guardia (id_guardia, dia_cubierto, hora_entrada, hora_salida, fecha_eliminacion) VALUES
    (1, '2026-12-12', '08:00:00', '14:00:00', NULL),
    (2, '2026-12-13', '08:00:00', '14:00:00', NULL);

INSERT INTO estudiante_guardia (id_estudiante, id_guardia) VALUES
    (5, 1),
    (6, 2);
