/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Consulta y guarda las guardias asignadas a los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAsignacionGuardiaDAO;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AsignacionGuardiaDAO implements IAsignacionGuardiaDAO {

    private static final Logger LOGGER =
            Logger.getLogger(AsignacionGuardiaDAO.class.getName());

    private static final String CONSULTA_ASIGNACION =
            "SELECT id_estudiante FROM estudiante_guardia "
            + "WHERE id_estudiante = ? AND id_guardia = ?";
    private static final String CONSULTA_TOTAL_ASIGNADAS =
            "SELECT COUNT(*) AS total FROM estudiante_guardia eg "
            + "INNER JOIN guardia g ON g.id_guardia = eg.id_guardia "
            + "WHERE eg.id_estudiante = ? AND g.fecha_eliminacion IS NULL";
    private static final String INSERCION_ASIGNACION =
            "INSERT INTO estudiante_guardia (id_estudiante, id_guardia) "
            + "SELECT ?, id_guardia FROM guardia "
            + "WHERE id_guardia = ? AND fecha_eliminacion IS NULL";

    private static final String COLUMNA_TOTAL = "total";
    private static final int CODIGO_REGISTRO_DUPLICADO = 1062;

    private static final String MENSAJE_REGISTRO_ERROR_CONSULTA =
            "Error al consultar las guardias asignadas";
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al asignar la guardia";
    private static final String MENSAJE_REGISTRO_ERROR_REVERSION =
            "Error al revertir la asignación de la guardia";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";
    private static final String MENSAJE_GUARDIA_ASIGNADA =
            "La guardia seleccionada ya se encuentra asignada al estudiante";
    private static final String MENSAJE_SELECCION_INCOMPLETA =
            "Por favor, seleccione al menos un estudiante y una guardia para continuar";

    @Override
    public boolean existeAsignacion(int idEstudiante, int idGuardia) throws DAOException {
        validarIdentificador(idEstudiante);
        validarIdentificador(idGuardia);

        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_ASIGNACION)) {
            sentencia.setInt(1, idEstudiante);
            sentencia.setInt(2, idGuardia);
            try (ResultSet resultado = sentencia.executeQuery()) {
                existe = resultado.next();
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return existe;
    }

    @Override
    public int contarGuardiasAsignadas(int idEstudiante) throws DAOException {
        validarIdentificador(idEstudiante);

        int total = 0;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_TOTAL_ASIGNADAS)) {
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    total = resultado.getInt(COLUMNA_TOTAL);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return total;
    }

    @Override
    public boolean asignarGuardia(List<Integer> idsEstudiantes, int idGuardia)
            throws DAOException {
        validarSeleccion(idsEstudiantes, idGuardia);

        boolean asignada = false;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                asignada = insertarAsignaciones(conexion, idsEstudiantes, idGuardia);
                if (asignada) {
                    conexion.commit();
                } else {
                    conexion.rollback();
                }
            } catch (SQLException excepcion) {
                revertirCambios(conexion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(obtenerMensajeError(excepcion), excepcion);
        }

        return asignada;
    }

    private void validarIdentificador(int identificador) throws DAOException {
        if (identificador <= 0) {
            throw new DAOException(MENSAJE_SELECCION_INCOMPLETA);
        }
    }

    private void validarSeleccion(List<Integer> idsEstudiantes, int idGuardia)
            throws DAOException {
        validarIdentificador(idGuardia);
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            throw new DAOException(MENSAJE_SELECCION_INCOMPLETA);
        }
        for (Integer idEstudiante : idsEstudiantes) {
            if (idEstudiante == null) {
                throw new DAOException(MENSAJE_SELECCION_INCOMPLETA);
            }
            validarIdentificador(idEstudiante);
        }
    }

    private boolean insertarAsignaciones(Connection conexion, List<Integer> idsEstudiantes,
            int idGuardia) throws SQLException {
        boolean completas = true;

        try (PreparedStatement sentencia =
                conexion.prepareStatement(INSERCION_ASIGNACION)) {
            for (Integer idEstudiante : idsEstudiantes) {
                sentencia.setInt(1, idEstudiante);
                sentencia.setInt(2, idGuardia);
                sentencia.addBatch();
            }
            for (int filasInsertadas : sentencia.executeBatch()) {
                completas = completas && filasInsertadas > 0;
            }
        }

        return completas;
    }

    private void revertirCambios(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_REVERSION, excepcion);
        }
    }

    private String obtenerMensajeError(SQLException excepcion) {
        String mensaje = MENSAJE_ERROR_CONEXION;

        if (excepcion.getErrorCode() == CODIGO_REGISTRO_DUPLICADO) {
            mensaje = MENSAJE_GUARDIA_ASIGNADA;
        }

        return mensaje;
    }
}