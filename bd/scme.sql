SET NAMES utf8mb4;

CREATE DATABASE scme_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE scme_db;

CREATE TABLE usuario (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(60) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT uq_usuario_telefono UNIQUE (telefono)
);

-- Solo tienen fila en esta tabla los usuarios con acceso al sistema.
CREATE TABLE cuenta (
    id_usuario INT NOT NULL,
    nombre_usuario VARCHAR(45) NOT NULL,
    contrasenia VARCHAR(255) NOT NULL,
    PRIMARY KEY (id_usuario),
    CONSTRAINT uq_cuenta_nombre_usuario UNIQUE (nombre_usuario),
    CONSTRAINT fk_cuenta_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
);

CREATE TABLE personal (
    id_usuario INT NOT NULL,
    no_personal VARCHAR(20) NOT NULL,
    -- La intercalación distingue mayúsculas para que coincida con el enum de Java.
    rol VARCHAR(15) COLLATE utf8mb4_0900_as_cs NOT NULL,
    especialidad VARCHAR(60) NULL,
    fecha_eliminacion DATE NULL,
    PRIMARY KEY (id_usuario),
    CONSTRAINT uq_personal_no_personal UNIQUE (no_personal),
    CONSTRAINT chk_personal_rol
        CHECK (rol IN ('DOCENTE', 'TUTOR', 'COORDINADORA', 'ADMINISTRATIVO')),
    -- La especialidad es obligatoria para docentes y tutores y no aplica a los demás.
    CONSTRAINT chk_personal_especialidad CHECK (
        (rol IN ('DOCENTE', 'TUTOR') AND especialidad IS NOT NULL)
        OR (rol IN ('COORDINADORA', 'ADMINISTRATIVO') AND especialidad IS NULL)),
    CONSTRAINT fk_personal_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
);

CREATE TABLE horario (
    id_horario INT NOT NULL AUTO_INCREMENT,
    turno VARCHAR(10) COLLATE utf8mb4_0900_as_cs NOT NULL,
    hora_entrada TIME NOT NULL,
    hora_salida TIME NOT NULL,
    PRIMARY KEY (id_horario),
    CONSTRAINT chk_horario_turno CHECK (turno IN ('MATUTINO', 'VESPERTINO')),
    CONSTRAINT chk_horario_horas CHECK (hora_salida > hora_entrada)
);

CREATE TABLE estudiante (
    id_usuario INT NOT NULL,
    matricula VARCHAR(12) NOT NULL,
    fecha_inactivacion DATE NULL,
    id_tutor INT NULL,
    id_horario INT NULL,
    PRIMARY KEY (id_usuario),
    CONSTRAINT uq_estudiante_matricula UNIQUE (matricula),
    CONSTRAINT fk_estudiante_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario),
    CONSTRAINT fk_estudiante_tutor FOREIGN KEY (id_tutor)
        REFERENCES personal (id_usuario),
    CONSTRAINT fk_estudiante_horario FOREIGN KEY (id_horario)
        REFERENCES horario (id_horario)
);

CREATE TABLE periodo (
    id_periodo INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(45) NOT NULL,
    fechaInicio DATE NOT NULL,
    fechaFin DATE NOT NULL,
    PRIMARY KEY (id_periodo),
    CONSTRAINT uq_periodo_nombre UNIQUE (nombre),
    CONSTRAINT chk_periodo_fechas CHECK (fechaFin > fechaInicio)
);

CREATE TABLE area (
    id_area INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    cupo INT NOT NULL,
    PRIMARY KEY (id_area),
    CONSTRAINT uq_area_codigo UNIQUE (codigo),
    CONSTRAINT uq_area_nombre UNIQUE (nombre),
    CONSTRAINT chk_area_cupo CHECK (cupo > 0)
);

CREATE TABLE practica (
    id_estudiante INT NOT NULL,
    id_area INT NOT NULL,
    calificacion INT NULL,
    id_periodo INT NOT NULL,
    PRIMARY KEY (id_estudiante, id_area),
    CONSTRAINT chk_practica_calificacion CHECK (calificacion >= 0),
    CONSTRAINT fk_practica_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_usuario),
    CONSTRAINT fk_practica_area FOREIGN KEY (id_area)
        REFERENCES area (id_area),
    CONSTRAINT fk_practica_periodo FOREIGN KEY (id_periodo)
        REFERENCES periodo (id_periodo)
);

CREATE TABLE curso (
    id_curso INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    cupo INT NOT NULL,
    PRIMARY KEY (id_curso),
    CONSTRAINT uq_curso_codigo UNIQUE (codigo),
    CONSTRAINT chk_curso_cupo CHECK (cupo > 0)
);

CREATE TABLE inscripcion (
    id_inscripcion INT NOT NULL AUTO_INCREMENT,
    id_estudiante INT NOT NULL,
    id_curso INT NOT NULL,
    fecha_asignacion DATE NOT NULL,
    periodo VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_inscripcion),
    CONSTRAINT uq_inscripcion_estudiante_curso UNIQUE (id_estudiante, id_curso),
    CONSTRAINT fk_inscripcion_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_usuario),
    CONSTRAINT fk_inscripcion_curso FOREIGN KEY (id_curso)
        REFERENCES curso (id_curso)
);

CREATE TABLE constancia (
    id_inscripcion INT NOT NULL,
    estado VARCHAR(15) COLLATE utf8mb4_0900_as_cs NOT NULL DEFAULT 'NO_ACREDITADA',
    folio VARCHAR(30) NULL,
    periodo VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_inscripcion),
    CONSTRAINT uq_constancia_folio UNIQUE (folio),
    CONSTRAINT chk_constancia_estado CHECK (estado IN ('NO_ACREDITADA', 'ACREDITADA')),
    CONSTRAINT fk_constancia_inscripcion FOREIGN KEY (id_inscripcion)
        REFERENCES inscripcion (id_inscripcion)
);

CREATE TABLE asistencia (
    id_asistencia INT NOT NULL AUTO_INCREMENT,
    id_estudiante INT NOT NULL,
    dia_cubierto DATE NOT NULL,
    hora_entrada TIME NOT NULL,
    hora_salida TIME NULL,
    extemporanea TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id_asistencia),
    CONSTRAINT uq_asistencia_estudiante_dia UNIQUE (id_estudiante, dia_cubierto),
    CONSTRAINT chk_asistencia_horas
        CHECK (hora_salida IS NULL OR hora_salida > hora_entrada),
    CONSTRAINT chk_asistencia_extemporanea CHECK (extemporanea IN (0, 1)),
    CONSTRAINT fk_asistencia_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_usuario)
);

-- El traslape entre guardias activas se valida en la capa de dominio.
CREATE TABLE guardia (
    id_guardia INT NOT NULL AUTO_INCREMENT,
    dia_cubierto DATE NOT NULL,
    hora_entrada TIME NOT NULL,
    hora_salida TIME NOT NULL,
    fecha_eliminacion DATE NULL,
    PRIMARY KEY (id_guardia),
    CONSTRAINT chk_guardia_horas CHECK (hora_salida > hora_entrada)
);

CREATE TABLE estudiante_guardia (
    id_estudiante INT NOT NULL,
    id_guardia INT NOT NULL,
    PRIMARY KEY (id_estudiante, id_guardia),
    CONSTRAINT fk_estudiante_guardia_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_usuario),
    CONSTRAINT fk_estudiante_guardia_guardia FOREIGN KEY (id_guardia)
        REFERENCES guardia (id_guardia)
);