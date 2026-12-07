/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 05/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Centraliza el manejo de errores SQL de escritura en los DAO,
 * distinguiendo validaciones de negocio (SQLSTATE 45000) de errores de conexión.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;

public final class ManejadorErrorDAO {

    private static final String ESTADO_ERROR_NEGOCIO = "45000";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";

    private ManejadorErrorDAO() {
    }

    public static OperacionResultado manejarErrorEscritura(
            SQLException excepcion, Logger logger, String mensajeRegistro) throws DAOException {
        if (ESTADO_ERROR_NEGOCIO.equals(excepcion.getSQLState())) {
            return new OperacionResultado(true, excepcion.getMessage());
        }
        throw crearErrorConsulta(excepcion, logger, mensajeRegistro);
    }
    
    public static DAOException crearErrorConsulta(
            SQLException excepcion, Logger logger, String mensajeRegistro) {
        logger.log(Level.SEVERE, mensajeRegistro, excepcion);
        return new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
    }
}
