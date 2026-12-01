/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Consulta y actualiza las constancias de cursos en la base de datos.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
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

    private static final String COLUMNA_ID_INSCRIPCION = "id_inscripcion";
    private static final String COLUMNA_ESTADO = "estado";
    private static final String COLUMNA_FOLIO = "folio";
    private static final String COLUMNA_PERIODO = "periodo";

    private static final String MENSAJE_ERROR_CONSULTA =
            "Error al consultar las constancias";
    private static final String MENSAJE_ERROR_GUARDADO =
            "Error al actualizar la constancia";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";

    @Override
    public List<Constancia> obtenerPendientes() throws DAOException {
        List<Constancia> constancias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_PENDIENTES);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Constancia constancia = new Constancia();
                constancia.setIdInscripcion(resultado.getInt(COLUMNA_ID_INSCRIPCION));
                constancia.setEstado(EstadoConstancia.valueOf(resultado.getString(COLUMNA_ESTADO)));
                constancia.setFolio(resultado.getString(COLUMNA_FOLIO));
                constancia.setPeriodo(resultado.getString(COLUMNA_PERIODO));
                constancias.add(constancia);
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return constancias;
    }

    @Override
    public Constancia buscarPorInscripcion(int idInscripcion) throws DAOException {
        Constancia constancia = new Constancia();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_INSCRIPCION)) {
            sentencia.setInt(1, idInscripcion);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    constancia.setIdInscripcion(resultado.getInt(COLUMNA_ID_INSCRIPCION));
                    constancia.setEstado(EstadoConstancia.valueOf(resultado.getString(COLUMNA_ESTADO)));
                    constancia.setFolio(resultado.getString(COLUMNA_FOLIO));
                    constancia.setPeriodo(resultado.getString(COLUMNA_PERIODO));
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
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
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return actualizada;
    }
}
