/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 27/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Abre las conexiones con la base de datos a partir de la
 *              configuración del archivo database.properties.
 */

package mx.uv.fei.scme.modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {

    private static final String ARCHIVO_PROPIEDADES = "database.properties";
    private static final String LLAVE_DRIVER = "db.driver";
    private static final String LLAVE_URL = "db.url";
    private static final String LLAVE_USUARIO = "db.user";
    private static final String LLAVE_CONTRASENIA = "db.password";

    private static final String MENSAJE_ARCHIVO_NO_ENCONTRADO =
            "No se encontró el archivo database.properties";
    private static final String MENSAJE_ARCHIVO_ILEGIBLE =
            "No fue posible leer el archivo database.properties";
    private static final String MENSAJE_PROPIEDAD_FALTANTE =
            "Falta la siguiente propiedad en database.properties: ";
    private static final String MENSAJE_DRIVER_NO_ENCONTRADO =
            "No se encontró el driver de MySQL";

    private ConexionBD() {}

    public static Connection obtenerConexion() throws SQLException {
        Properties propiedades = cargarPropiedades();

        try {
            Class.forName(propiedades.getProperty(LLAVE_DRIVER));
        } catch (ClassNotFoundException excepcion) {
            throw new SQLException(MENSAJE_DRIVER_NO_ENCONTRADO, excepcion);
        }

        return DriverManager.getConnection(
                propiedades.getProperty(LLAVE_URL),
                propiedades.getProperty(LLAVE_USUARIO),
                propiedades.getProperty(LLAVE_CONTRASENIA));
    }

    // Los errores se lanzan como SQLException para que el DAO los registre y los traduzca. <- borrar después el comment
    private static Properties cargarPropiedades() throws SQLException {
        Properties propiedades = new Properties();

        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_PROPIEDADES)) {
            if (entrada == null) {
                throw new SQLException(MENSAJE_ARCHIVO_NO_ENCONTRADO);
            }
            propiedades.load(entrada);
        } catch (IOException excepcion) {
            throw new SQLException(MENSAJE_ARCHIVO_ILEGIBLE, excepcion);
        }

        validarPropiedades(propiedades);
        return propiedades;
    }

    private static void validarPropiedades(Properties propiedades) throws SQLException {
        String[] llaves = {LLAVE_DRIVER, LLAVE_URL, LLAVE_USUARIO, LLAVE_CONTRASENIA};

        for (String llave : llaves) {
            if (propiedades.getProperty(llave) == null) {
                throw new SQLException(MENSAJE_PROPIEDAD_FALTANTE + llave);
            }
        }
    }
}
