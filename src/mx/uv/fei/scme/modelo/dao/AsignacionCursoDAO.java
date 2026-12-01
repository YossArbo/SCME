/*
- Autor: Miguel Ángel Aguilar Carrillo
- Fecha de creación: 01/12/2026
- Fecha de modificación: 01/12/2026
- Descripción: Consulta y guarda las inscripciones de cursos asignados a los estudiantes.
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

    private static final String MENSAJE_ERROR_CONSULTA =
            "Error al consultar las asignaciones de cursos";
    private static final String MENSAJE_ERROR_GUARDADO =
            "Error al asignar el curso";
    private static final String MENSAJE_ERROR_REVERSION =
            "Error al revertir la asignación del curso";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";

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
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return existe;
    }

    @Override
    public boolean asignarCurso(List<Integer> idsEstudiantes, int idCurso, String periodo)
            throws DAOException {
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            return false;
        }

        boolean asignado = false;
        String periodoLimpio = periodo == null ? "" : periodo.trim();

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                asignado = insertarAsignaciones(
                        conexion, idsEstudiantes, idCurso, periodoLimpio);
                if (asignado) {
                    conexion.commit();
                } else {
                    conexion.rollback();
                }
            } catch (SQLException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    LOGGER.log(Level.SEVERE, MENSAJE_ERROR_REVERSION, excepcionReversion);
                }
                throw excepcion;
            } finally {
                try {
                    conexion.setAutoCommit(true);
                } catch (SQLException excepcionAutoCommit) {
                    LOGGER.log(Level.WARNING, MENSAJE_ERROR_REVERSION, excepcionAutoCommit);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return asignado;
    }

    private boolean insertarAsignaciones(Connection conexion, List<Integer> idsEstudiantes,
            int idCurso, String periodo) throws SQLException {
        boolean completas = true;

        try (PreparedStatement sentencia =
                conexion.prepareStatement(INSERCION_ASIGNACION)) {
            for (Integer idEstudiante : idsEstudiantes) {
                if (idEstudiante == null) {
                    completas = false;
                    break;
                }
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
}