/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta y guarda las inscripciones de cursos asignados a los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAsignacionCursoDAO;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AsignacionCursoDAO implements IAsignacionCursoDAO {

    private static final Logger LOGGER =
            Logger.getLogger(AsignacionCursoDAO.class.getName());

    private static final String CONSULTA_ASIGNACION =
            "SELECT id_inscripcion FROM inscripcion "
            + "WHERE id_estudiante = ? AND id_curso = ?";
    private static final String INSERCION_ASIGNACION =
            "INSERT INTO inscripcion (id_estudiante, id_curso, fecha_asignacion, periodo) "
            + "VALUES (?, ?, CURRENT_DATE, ?)";

    private static final String ENTIDAD = "la asignación del curso";
    private static final String ENTIDAD_CONSULTA = "las asignaciones de cursos";

    @Override
    public boolean existeAsignacion(int idEstudiante, int idCurso) throws DAOException {
        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_ASIGNACION)) {
            sentencia.setInt(1, idEstudiante);
            sentencia.setInt(2, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                existe = resultado.next();
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return existe;
    }

    @Override
    public boolean asignarCurso(List<Integer> idsEstudiantes, int idCurso, String periodo)
            throws DAOException {
        boolean asignado = false;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                asignado = insertarAsignaciones(
                        conexion, idsEstudiantes, idCurso, periodo.trim());
                if (asignado) {
                    conexion.commit();
                } else {
                    conexion.rollback();
                }
            } catch (SQLException excepcion) {
                revertirCambios(conexion);
                throw excepcion;
            } finally {
                restaurarAutoCommit(conexion);
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return asignado;
    }

    private boolean insertarAsignaciones(Connection conexion, List<Integer> idsEstudiantes,
            int idCurso, String periodo) throws SQLException {
        boolean completas = true;

        try (PreparedStatement sentencia =
                conexion.prepareStatement(INSERCION_ASIGNACION)) {
            for (Integer idEstudiante : idsEstudiantes) {
                sentencia.setInt(1, idEstudiante);
                sentencia.setInt(2, idCurso);
                sentencia.setString(3, periodo);
                if (sentencia.executeUpdate() <= 0) {
                    completas = false;
                    break;
                }
            }
        }

        return completas;
    }

    private void revertirCambios(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MensajesDAO.mensajeErrorReversion(ENTIDAD), excepcion);
        }
    }

    private void restaurarAutoCommit(Connection conexion) {
        try {
            conexion.setAutoCommit(true);
        } catch (SQLException excepcion) {
            LOGGER.log(Level.WARNING, MensajesDAO.mensajeErrorReversion(ENTIDAD), excepcion);
        }
    }
}
