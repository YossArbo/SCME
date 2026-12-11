/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta y actualiza las constancias de cursos en la base de datos.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IConstanciaDAO;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.dominio.pojo.EstadoConstancia;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;
import mx.uv.fei.scme.utilidad.Utilidades;

public class ConstanciaDAO implements IConstanciaDAO {

    private static final Logger LOGGER = Logger.getLogger(ConstanciaDAO.class.getName());

    private static final String CONSULTA_BASE =
            "SELECT c.id_inscripcion, c.documento, c.estado, c.folio, c.comentarios, "
            + "c.id_periodo, e.matricula, CONCAT(u.nombre, ' ', u.apellidos) AS estudiante, "
            + "cu.nombre AS curso, "
            + "(SELECT GROUP_CONCAT(DISTINCT a.nombre SEPARATOR ', ') "
            + "FROM practica p INNER JOIN area a ON a.id_area = p.id_area "
            + "WHERE p.id_estudiante = i.id_estudiante) AS area "
            + "FROM constancia c "
            + "INNER JOIN inscripcion i ON i.id_inscripcion = c.id_inscripcion "
            + "INNER JOIN estudiante e ON e.id_usuario = i.id_estudiante "
            + "INNER JOIN usuario u ON u.id_usuario = e.id_usuario "
            + "INNER JOIN curso cu ON cu.id_curso = i.id_curso ";
    private static final String CONSULTA_TODAS =
            CONSULTA_BASE + "ORDER BY c.id_inscripcion";
    private static final String CONSULTA_POR_CRITERIO =
            CONSULTA_BASE
            + "WHERE c.estado <> 'ACREDITADA' "
            + "AND (CAST(c.id_inscripcion AS CHAR) LIKE ? "
            + "OR e.matricula LIKE ? "
            + "OR CONCAT(u.nombre, ' ', u.apellidos) LIKE ?) "
            + "ORDER BY c.id_inscripcion";
    private static final String CONSULTA_PENDIENTES =
            CONSULTA_BASE + "WHERE c.estado <> 'ACREDITADA' ORDER BY c.id_inscripcion";
    private static final String CONSULTA_POR_INSCRIPCION =
            CONSULTA_BASE + "WHERE c.id_inscripcion = ?";
    private static final String ACTUALIZACION_ESTADO =
            "UPDATE constancia SET estado = ?, comentarios = ?, folio = ? "
            + "WHERE id_inscripcion = ?";
    private static final String ACTUALIZACION_DOCUMENTO =
            "UPDATE constancia SET documento = ? WHERE id_inscripcion = ?";

    private static final String ENTIDAD = "la constancia";
    private static final String ENTIDAD_CONSULTA = "las constancias";

    @Override
    public List<Constancia> obtenerConstancias() throws DAOException {
        return consultarLista(CONSULTA_TODAS);
    }

    @Override
    public List<Constancia> buscarPorCriterio(String criterio) throws DAOException {
        List<Constancia> constancias = new ArrayList<>();
        String patron = "%" + Utilidades.escaparComodines(criterio.trim()) + "%";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_CRITERIO)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            sentencia.setString(3, patron);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    constancias.add(convertirConstancia(resultado));
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return constancias;
    }

    @Override
    public List<Constancia> obtenerPendientes() throws DAOException {
        return consultarLista(CONSULTA_PENDIENTES);
    }

    @Override
    public Constancia buscarPorInscripcion(int idInscripcion) throws DAOException {
        Constancia constancia = null;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_INSCRIPCION)) {
            sentencia.setInt(1, idInscripcion);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    constancia = convertirConstancia(resultado);
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return constancia;
    }

    @Override
    public boolean actualizarEstado(Constancia constancia) throws DAOException {
        boolean actualizada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_ESTADO)) {
            sentencia.setString(1, constancia.getEstado().name());
            Utilidades.asignarTextoOpcional(sentencia, 2, constancia.getComentarios());
            Utilidades.asignarTextoOpcional(sentencia, 3, constancia.getFolio());
            sentencia.setInt(4, constancia.getIdInscripcion());
            actualizada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return actualizada;
    }

    @Override
    public boolean actualizarDocumento(int idInscripcion, byte[] documento) throws DAOException {
        boolean actualizada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_DOCUMENTO)) {
            sentencia.setBytes(1, documento);
            sentencia.setInt(2, idInscripcion);
            actualizada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return actualizada;
    }

    private List<Constancia> consultarLista(String consulta) throws DAOException {
        List<Constancia> constancias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                constancias.add(convertirConstancia(resultado));
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return constancias;
    }

    private Constancia convertirConstancia(ResultSet resultado) throws SQLException {
        Constancia constancia = new Constancia();
        constancia.setIdInscripcion(resultado.getInt("id_inscripcion"));
        constancia.setDocumento(resultado.getBytes("documento"));
        constancia.setEstado(EstadoConstancia.valueOf(resultado.getString("estado")));
        constancia.setFolio(resultado.getString("folio"));
        constancia.setComentarios(resultado.getString("comentarios"));
        constancia.setIdPeriodo(resultado.getInt("id_periodo"));
        constancia.setMatriculaEstudiante(resultado.getString("matricula"));
        constancia.setNombreEstudiante(resultado.getString("estudiante"));
        constancia.setNombreCurso(resultado.getString("curso"));
        constancia.setAreaEstudiante(resultado.getString("area"));
        return constancia;
    }
}
