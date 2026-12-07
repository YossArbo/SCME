SET NAMES utf8mb4;

DROP DATABASE IF EXISTS scme_db;

CREATE DATABASE scme_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE scme_db;

CREATE TABLE usuario (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(60) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_usuario_correo (correo),
    UNIQUE KEY uq_usuario_telefono (telefono)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE cuenta (
    id_usuario INT NOT NULL,
    nombre_usuario VARCHAR(45) NOT NULL,
    contrasenia VARCHAR(255) NOT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_cuenta_nombre_usuario (nombre_usuario),
    CONSTRAINT fk_cuenta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE personal (
    id_usuario INT NOT NULL,
    no_personal VARCHAR(20) NOT NULL,
    rol VARCHAR(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL,
    especialidad VARCHAR(60) DEFAULT NULL,
    fecha_eliminacion DATE DEFAULT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_personal_no_personal (no_personal),
    CONSTRAINT fk_personal_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT chk_personal_especialidad CHECK (
        (rol IN ('DOCENTE', 'TUTOR') AND especialidad IS NOT NULL)
        OR (rol IN ('COORDINADORA', 'ADMINISTRATIVO') AND especialidad IS NULL)
    ),
    CONSTRAINT chk_personal_rol CHECK (
        rol IN ('DOCENTE', 'TUTOR', 'COORDINADORA', 'ADMINISTRATIVO')
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE horario (
    id_horario INT NOT NULL AUTO_INCREMENT,
    PRIMARY KEY (id_horario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE horario_dia (
    id_horario INT NOT NULL,
    dia_semana VARCHAR(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL,
    hora_entrada TIME NOT NULL,
    hora_salida TIME NOT NULL,
    PRIMARY KEY (id_horario, dia_semana),
    CONSTRAINT fk_horario_dia_horario FOREIGN KEY (id_horario) REFERENCES horario (id_horario),
    CONSTRAINT chk_horario_dia_horas CHECK (hora_salida > hora_entrada),
    CONSTRAINT chk_horario_dia_semana CHECK (
        dia_semana IN ('LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO')
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE estudiante (
    id_usuario INT NOT NULL,
    matricula VARCHAR(12) NOT NULL,
    fecha_inactivacion DATE DEFAULT NULL,
    id_tutor INT DEFAULT NULL,
    id_horario INT DEFAULT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_estudiante_matricula (matricula),
    KEY fk_estudiante_tutor (id_tutor),
    KEY fk_estudiante_horario (id_horario),
    CONSTRAINT fk_estudiante_horario FOREIGN KEY (id_horario) REFERENCES horario (id_horario),
    CONSTRAINT fk_estudiante_tutor FOREIGN KEY (id_tutor) REFERENCES personal (id_usuario),
    CONSTRAINT fk_estudiante_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE periodo (
    id_periodo INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(45) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    PRIMARY KEY (id_periodo),
    UNIQUE KEY uq_periodo_nombre (nombre),
    CONSTRAINT chk_periodo_fechas CHECK (fecha_fin > fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE area (
    id_area INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    cupo INT NOT NULL,
    PRIMARY KEY (id_area),
    UNIQUE KEY uq_area_codigo (codigo),
    UNIQUE KEY uq_area_nombre (nombre),
    CONSTRAINT chk_area_cupo CHECK (cupo > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE practica (
    id_estudiante INT NOT NULL,
    id_area INT NOT NULL,
    calificacion INT DEFAULT NULL,
    id_periodo INT NOT NULL,
    PRIMARY KEY (id_estudiante, id_area),
    KEY fk_practica_area (id_area),
    KEY fk_practica_periodo (id_periodo),
    CONSTRAINT fk_practica_area FOREIGN KEY (id_area) REFERENCES area (id_area),
    CONSTRAINT fk_practica_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiante (id_usuario),
    CONSTRAINT fk_practica_periodo FOREIGN KEY (id_periodo) REFERENCES periodo (id_periodo),
    CONSTRAINT chk_practica_calificacion CHECK (calificacion >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE curso (
    id_curso INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    cupo INT NOT NULL,
    PRIMARY KEY (id_curso),
    UNIQUE KEY uq_curso_codigo (codigo),
    CONSTRAINT chk_curso_cupo CHECK (cupo > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE inscripcion (
    id_inscripcion INT NOT NULL AUTO_INCREMENT,
    id_estudiante INT NOT NULL,
    id_curso INT NOT NULL,
    fecha_asignacion DATE NOT NULL,
    id_periodo INT NOT NULL,
    PRIMARY KEY (id_inscripcion),
    UNIQUE KEY uq_inscripcion_estudiante_curso (id_estudiante, id_curso),
    KEY fk_inscripcion_curso (id_curso),
    KEY fk_inscripcion_periodo (id_periodo),
    CONSTRAINT fk_inscripcion_curso FOREIGN KEY (id_curso) REFERENCES curso (id_curso),
    CONSTRAINT fk_inscripcion_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiante (id_usuario),
    CONSTRAINT fk_inscripcion_periodo FOREIGN KEY (id_periodo) REFERENCES periodo (id_periodo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE constancia (
    id_inscripcion INT NOT NULL,
    documento VARCHAR(255) NOT NULL,
    estado VARCHAR(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL DEFAULT 'NO_ACREDITADA',
    folio VARCHAR(30) DEFAULT NULL,
    comentarios VARCHAR(255) DEFAULT NULL,
    id_periodo INT NOT NULL,
    PRIMARY KEY (id_inscripcion),
    UNIQUE KEY uq_constancia_folio (folio),
    KEY fk_constancia_periodo (id_periodo),
    CONSTRAINT fk_constancia_inscripcion FOREIGN KEY (id_inscripcion) REFERENCES inscripcion (id_inscripcion),
    CONSTRAINT fk_constancia_periodo FOREIGN KEY (id_periodo) REFERENCES periodo (id_periodo),
    CONSTRAINT chk_constancia_estado CHECK (estado IN ('NO_ACREDITADA', 'ACREDITADA', 'RECHAZADA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE asistencia (
    id_asistencia INT NOT NULL AUTO_INCREMENT,
    id_estudiante INT NOT NULL,
    dia_cubierto DATE NOT NULL,
    hora_entrada TIME NOT NULL,
    hora_salida TIME DEFAULT NULL,
    extemporanea TINYINT NOT NULL DEFAULT '0',
    PRIMARY KEY (id_asistencia),
    UNIQUE KEY uq_asistencia_estudiante_dia (id_estudiante, dia_cubierto),
    CONSTRAINT fk_asistencia_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiante (id_usuario),
    CONSTRAINT chk_asistencia_extemporanea CHECK (extemporanea IN (0, 1)),
    CONSTRAINT chk_asistencia_horas CHECK (hora_salida IS NULL OR hora_salida > hora_entrada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE guardia (
    id_guardia INT NOT NULL AUTO_INCREMENT,
    dia_cubierto DATE NOT NULL,
    hora_entrada TIME NOT NULL,
    hora_salida TIME NOT NULL,
    fecha_eliminacion DATE DEFAULT NULL,
    PRIMARY KEY (id_guardia),
    CONSTRAINT chk_guardia_horas CHECK (hora_salida > hora_entrada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE estudiante_guardia (
    id_estudiante INT NOT NULL,
    id_guardia INT NOT NULL,
    PRIMARY KEY (id_estudiante, id_guardia),
    KEY fk_estudiante_guardia_guardia (id_guardia),
    CONSTRAINT fk_estudiante_guardia_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiante (id_usuario),
    CONSTRAINT fk_estudiante_guardia_guardia FOREIGN KEY (id_guardia) REFERENCES guardia (id_guardia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

DELIMITER ;;

CREATE TRIGGER tgr_validarAsistenciaEstudianteActivo
BEFORE INSERT ON asistencia
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1
        FROM estudiante
        WHERE id_usuario = NEW.id_estudiante
          AND fecha_inactivacion IS NOT NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede registrar asistencia a un estudiante inactivo';
    END IF;
END ;;

CREATE TRIGGER tgr_validarEstudianteInsert
BEFORE INSERT ON estudiante
FOR EACH ROW
BEGIN
    IF NEW.id_tutor IS NOT NULL AND NOT EXISTS (
        SELECT 1
        FROM personal
        WHERE id_usuario = NEW.id_tutor
          AND rol = 'TUTOR'
          AND fecha_eliminacion IS NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El tutor asignado debe ser personal activo con rol TUTOR';
    END IF;

    IF NEW.fecha_inactivacion IS NOT NULL AND NEW.id_horario IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede asignar un horario a un estudiante inactivo';
    END IF;
END ;;

CREATE TRIGGER tgr_validarEstudianteUpdate
BEFORE UPDATE ON estudiante
FOR EACH ROW
BEGIN
    -- Solo valida el tutor cuando cambia, para permitir actualizar estudiantes cuyo tutor fue dado de baja.
    IF NEW.id_tutor IS NOT NULL
       AND NOT (NEW.id_tutor <=> OLD.id_tutor)
       AND NOT EXISTS (
        SELECT 1
        FROM personal
        WHERE id_usuario = NEW.id_tutor
          AND rol = 'TUTOR'
          AND fecha_eliminacion IS NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El tutor asignado debe ser personal activo con rol TUTOR';
    END IF;

    -- Permite inactivar conservando horario previo, pero impide asignar o cambiar horario estando inactivo.
    IF NEW.fecha_inactivacion IS NOT NULL
       AND NEW.id_horario IS NOT NULL
       AND (OLD.id_horario IS NULL OR NEW.id_horario <> OLD.id_horario) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede asignar ni cambiar el horario a un estudiante inactivo';
    END IF;
END ;;

CREATE TRIGGER tgr_validarAsignacionGuardia
BEFORE INSERT ON estudiante_guardia
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1
        FROM guardia
        WHERE id_guardia = NEW.id_guardia
          AND fecha_eliminacion IS NOT NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede asignar una guardia que ya fue eliminada';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM estudiante
        WHERE id_usuario = NEW.id_estudiante
          AND fecha_inactivacion IS NOT NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede asignar una guardia a un estudiante inactivo';
    END IF;
END ;;

CREATE TRIGGER tgr_validarTraslapeGuardiaInsert
BEFORE INSERT ON guardia
FOR EACH ROW
BEGIN
    IF NEW.fecha_eliminacion IS NULL AND EXISTS (
        SELECT 1
        FROM guardia
        WHERE fecha_eliminacion IS NULL
          AND dia_cubierto = NEW.dia_cubierto
          AND hora_entrada < NEW.hora_salida
          AND hora_salida > NEW.hora_entrada
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya existe una guardia registrada con ese horario';
    END IF;
END ;;

CREATE TRIGGER tgr_validarTraslapeGuardiaUpdate
BEFORE UPDATE ON guardia
FOR EACH ROW
BEGIN
    IF NEW.fecha_eliminacion IS NULL AND EXISTS (
        SELECT 1
        FROM guardia
        WHERE fecha_eliminacion IS NULL
          AND dia_cubierto = NEW.dia_cubierto
          AND hora_entrada < NEW.hora_salida
          AND hora_salida > NEW.hora_entrada
          AND id_guardia <> NEW.id_guardia
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya existe una guardia registrada con ese horario';
    END IF;
END ;;

CREATE TRIGGER tgr_evitarEliminacionGuardia
BEFORE DELETE ON guardia
FOR EACH ROW
SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Las guardias deben darse de baja de forma lógica con fecha_eliminacion' ;;

CREATE TRIGGER tgr_validarCambioRolPersonal
BEFORE UPDATE ON personal
FOR EACH ROW
BEGIN
    IF OLD.rol <> NEW.rol AND NOT (OLD.rol = 'DOCENTE' AND NEW.rol = 'TUTOR') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Solo se permite cambiar el rol de DOCENTE a TUTOR; otros cambios requieren baja lógica y nuevo registro';
    END IF;
END ;;

CREATE TRIGGER tgr_evitarEliminacionPersonal
BEFORE DELETE ON personal
FOR EACH ROW
SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'El personal debe darse de baja de forma lógica con fecha_eliminacion' ;;

CREATE PROCEDURE sp_actualizar_estudiante(
    IN p_id_usuario         INT,
    IN p_nombre             VARCHAR(60),
    IN p_apellidos          VARCHAR(80),
    IN p_correo             VARCHAR(100),
    IN p_telefono           VARCHAR(15),
    IN p_matricula          VARCHAR(12),
    IN p_fecha_inactivacion DATE,
    IN p_id_tutor           INT,
    IN p_id_horario         INT
)
BEGIN
    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya existe un registro con los datos ingresados';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF NOT EXISTS (
        SELECT 1
        FROM estudiante
        WHERE id_usuario = p_id_usuario
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró el estudiante indicado';
    END IF;

    UPDATE usuario
    SET nombre = p_nombre,
        apellidos = p_apellidos,
        correo = p_correo,
        telefono = p_telefono
    WHERE id_usuario = p_id_usuario;

    UPDATE estudiante
    SET matricula = p_matricula,
        fecha_inactivacion = p_fecha_inactivacion,
        id_tutor = p_id_tutor,
        id_horario = p_id_horario
    WHERE id_usuario = p_id_usuario;

    COMMIT;
END ;;

CREATE PROCEDURE sp_actualizar_personal(
    IN p_id_usuario   INT,
    IN p_nombre       VARCHAR(60),
    IN p_apellidos    VARCHAR(80),
    IN p_correo       VARCHAR(100),
    IN p_telefono     VARCHAR(15),
    IN p_no_personal  VARCHAR(20),
    IN p_rol          VARCHAR(15),
    IN p_especialidad VARCHAR(60)
)
BEGIN
    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El número de personal, correo o teléfono ya se encuentra registrado';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF NOT EXISTS (
        SELECT 1
        FROM personal
        WHERE id_usuario = p_id_usuario
          AND fecha_eliminacion IS NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró el registro de personal indicado';
    END IF;

    UPDATE usuario
    SET nombre = p_nombre,
        apellidos = p_apellidos,
        correo = p_correo,
        telefono = p_telefono
    WHERE id_usuario = p_id_usuario;

    UPDATE personal
    SET no_personal = p_no_personal,
        rol = p_rol,
        especialidad = p_especialidad
    WHERE id_usuario = p_id_usuario;

    COMMIT;
END ;;

CREATE PROCEDURE sp_asignar_curso(
    IN p_ids_estudiantes JSON,
    IN p_id_curso        INT,
    IN p_id_periodo      INT
)
BEGIN
    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El curso seleccionado ya se encuentra asignado al estudiante';
    END;

    DECLARE EXIT HANDLER FOR 1452
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Uno de los estudiantes seleccionados no existe';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF NOT EXISTS (
        SELECT 1
        FROM curso
        WHERE id_curso = p_id_curso
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El curso seleccionado no existe';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM periodo
        WHERE id_periodo = p_id_periodo
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El periodo seleccionado no existe';
    END IF;

    INSERT INTO inscripcion (id_estudiante, id_curso, fecha_asignacion, id_periodo)
    SELECT jt.id_estudiante, p_id_curso, CURRENT_DATE, p_id_periodo
    FROM JSON_TABLE(
        p_ids_estudiantes,
        '$[*]' COLUMNS (id_estudiante INT PATH '$')
    ) AS jt;

    COMMIT;
END ;;

CREATE PROCEDURE sp_asignar_guardia(
    IN p_ids_estudiantes JSON,
    IN p_id_guardia      INT
)
BEGIN
    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La guardia seleccionada ya se encuentra asignada al estudiante';
    END;

    DECLARE EXIT HANDLER FOR 1452
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Uno de los estudiantes seleccionados no existe';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF NOT EXISTS (
        SELECT 1
        FROM guardia
        WHERE id_guardia = p_id_guardia
          AND fecha_eliminacion IS NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La guardia no existe o ya fue eliminada';
    END IF;

    INSERT INTO estudiante_guardia (id_estudiante, id_guardia)
    SELECT jt.id_estudiante, p_id_guardia
    FROM JSON_TABLE(
        p_ids_estudiantes,
        '$[*]' COLUMNS (id_estudiante INT PATH '$')
    ) AS jt;

    COMMIT;
END ;;

CREATE PROCEDURE sp_eliminar_personal(
    IN p_id_usuario INT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF NOT EXISTS (
        SELECT 1
        FROM personal
        WHERE id_usuario = p_id_usuario
          AND fecha_eliminacion IS NULL
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró el registro de personal indicado';
    END IF;

    UPDATE personal
    SET fecha_eliminacion = CURRENT_DATE
    WHERE id_usuario = p_id_usuario;

    COMMIT;
END ;;

CREATE PROCEDURE sp_registrar_estudiante(
    IN  p_nombre     VARCHAR(60),
    IN  p_apellidos  VARCHAR(80),
    IN  p_correo     VARCHAR(100),
    IN  p_telefono   VARCHAR(15),
    IN  p_matricula  VARCHAR(12),
    IN  p_id_tutor   INT,
    IN  p_id_horario INT,
    IN  p_id_area    INT,
    OUT p_id_usuario INT
)
BEGIN
    DECLARE v_id_periodo INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya existe un registro con los datos ingresados';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO usuario (nombre, apellidos, correo, telefono)
    VALUES (p_nombre, p_apellidos, p_correo, p_telefono);

    SET p_id_usuario = LAST_INSERT_ID();

    INSERT INTO estudiante (id_usuario, matricula, id_tutor, id_horario)
    VALUES (p_id_usuario, p_matricula, p_id_tutor, p_id_horario);

    IF p_id_area IS NOT NULL AND p_id_area > 0 THEN
        SET v_id_periodo = (
            SELECT id_periodo
            FROM periodo
            ORDER BY fecha_fin DESC
            LIMIT 1
        );

        IF v_id_periodo IS NULL THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No existe un periodo registrado para asignar la práctica inicial';
        END IF;

        INSERT INTO practica (id_estudiante, id_area, id_periodo)
        VALUES (p_id_usuario, p_id_area, v_id_periodo);
    END IF;

    COMMIT;
END ;;

CREATE PROCEDURE sp_registrar_horario(
    IN  p_dias       JSON,
    OUT p_id_horario INT
)
BEGIN
    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No puede registrar el mismo día más de una vez';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO horario () VALUES ();
    SET p_id_horario = LAST_INSERT_ID();

    INSERT INTO horario_dia (id_horario, dia_semana, hora_entrada, hora_salida)
    SELECT p_id_horario, jt.dia_semana, jt.hora_entrada, jt.hora_salida
    FROM JSON_TABLE(
        p_dias,
        '$[*]' COLUMNS (
            dia_semana   VARCHAR(10) PATH '$.dia',
            hora_entrada TIME        PATH '$.horaEntrada',
            hora_salida  TIME        PATH '$.horaSalida'
        )
    ) AS jt;

    COMMIT;
END ;;

CREATE PROCEDURE sp_registrar_personal(
    IN  p_nombre         VARCHAR(60),
    IN  p_apellidos      VARCHAR(80),
    IN  p_correo         VARCHAR(100),
    IN  p_telefono       VARCHAR(15),
    IN  p_no_personal    VARCHAR(20),
    IN  p_rol            VARCHAR(15),
    IN  p_especialidad   VARCHAR(60),
    IN  p_nombre_usuario VARCHAR(45),
    IN  p_contrasenia    VARCHAR(255),
    OUT p_id_usuario     INT
)
BEGIN
    DECLARE EXIT HANDLER FOR 1062
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El número de personal, correo o teléfono ya se encuentra registrado';
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO usuario (nombre, apellidos, correo, telefono)
    VALUES (p_nombre, p_apellidos, p_correo, p_telefono);

    SET p_id_usuario = LAST_INSERT_ID();

    INSERT INTO personal (id_usuario, no_personal, rol, especialidad)
    VALUES (p_id_usuario, p_no_personal, p_rol, p_especialidad);

    IF p_nombre_usuario IS NOT NULL THEN
        INSERT INTO cuenta (id_usuario, nombre_usuario, contrasenia)
        VALUES (p_id_usuario, p_nombre_usuario, p_contrasenia);
    END IF;

    COMMIT;
END ;;

DELIMITER ;
