-- Datos de prueba. Credenciales para iniciar sesión:
--   Coordinadora:    usuario crojas    contraseña Cl1n!ca-Co01
--   Administrativo:  usuario lherrera  contraseña Cl1n!ca-Ad02
INSERT INTO usuario (id_usuario, nombre, apellidos, correo, telefono) VALUES
    (1, 'Carmen', 'Rojas Luna', 'c.rojas@clinica.edu.mx', '55 1200 4567'),
    (2, 'Lucía', 'Herrera Montes', 'l.herrera@clinica.edu.mx', '33 1760 9082');

INSERT INTO personal (id_usuario, no_personal, rol, especialidad) VALUES
    (1, 'P-0000', 'COORDINADORA', NULL),
    (2, 'P-0003', 'ADMINISTRATIVO', NULL);

INSERT INTO cuenta (id_usuario, nombre_usuario, contrasenia) VALUES
    (1, 'crojas', SHA2('Cl1n!ca-Co01', 256)),
    (2, 'lherrera', SHA2('Cl1n!ca-Ad02', 256));
    
CREATE USER IF NOT EXISTS 'scme_app'@'localhost' IDENTIFIED BY 'SCME_Sup3rUs3r#1';
GRANT ALL PRIVILEGES ON scme_db.* TO 'scme_app'@'localhost';
FLUSH PRIVILEGES;

GRANT ALL PRIVILEGES ON scme_db.* TO 'scme_app'@'localhost';
FLUSH PRIVILEGES;