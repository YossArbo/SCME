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

public class ConstanciaDAO implements IConstanciaDAO {

    private static final Logger LOGGER = Logger.getLogger(ConstanciaDAO.class.getName());

    private static final String CONSULTA_PENDIENTES =
            "SELECT id_inscripcion, estado, folio, periodo FROM constancia "
            + "WHERE estado = 'NO_ACREDITADA' ORDER BY id_inscripcion";
    private static final String CONSULTA_POR_INSCRIPCION =
            "SELECT id_inscripcion, estado, folio, periodo FROM constancia "
            + "WHERE id_inscripcion = ?";
    private static final String ACTUALIZACION_ESTADO =
            "UPDATE constancia SET estado = ?, folio = ? WHERE id_inscripcion = ?";

    private static final String ENTIDAD = "la constancia";
    private static final String ENTIDAD_CONSULTA = "las constancias";

    @Override
    public List<Constancia> obtenerPendientes() throws DAOException {
        List<Constancia> constancias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_PENDIENTES);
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
            sentencia.setString(2, constancia.getFolio().trim());
            sentencia.setInt(3, constancia.getIdInscripcion());
            actualizada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return actualizada;
    }

    private Constancia convertirConstancia(ResultSet resultado) throws SQLException {
        Constancia constancia = new Constancia();
        constancia.setIdInscripcion(resultado.getInt("id_inscripcion"));
        constancia.setEstado(EstadoConstancia.valueOf(resultado.getString("estado")));
        constancia.setFolio(resultado.getString("folio"));
        constancia.setPeriodo(resultado.getString("periodo"));
        return constancia;
    }
}
