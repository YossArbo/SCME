/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta y guarda las inscripciones de cursos asignados a los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAsignacionCursoDAO;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AsignacionCursoDAO implements IAsignacionCursoDAO {

    private static final Logger LOGGER =
            Logger.getLogger(AsignacionCursoDAO.class.getName());

    private static final String CONSULTA_ASIGNACION =
            "SELECT id_inscripcion FROM inscripcion "
            + "WHERE id_estudiante = ? AND id_curso = ?";
    private static final String LLAMADA_ASIGNAR_CURSO =
            "{CALL sp_asignar_curso(?, ?, ?)}";

    private static final String ENTIDAD = "asignación de curso";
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
    public OperacionResultado asignarCurso(List<Integer> idsEstudiantes, int idCurso,
            String periodo) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia = conexion.prepareCall(LLAMADA_ASIGNAR_CURSO)) {
            sentencia.setString(1, idsEstudiantes.toString());
            sentencia.setInt(2, idCurso);
            sentencia.setString(3, periodo.trim());

            sentencia.execute();
            resultado = new OperacionResultado(false, MensajesDAO.mensajeRegistrado(ENTIDAD));
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return resultado;
    }
}
