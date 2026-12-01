/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Consulta y guarda en la base de datos la información de las áreas clínicas.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAreaDAO;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AreaDAO implements IAreaDAO {

    private static final Logger LOGGER = Logger.getLogger(AreaDAO.class.getName());

    private static final String CONSULTA_EXISTENTE =
            "SELECT id_area FROM area WHERE codigo = ? OR nombre = ?";
    private static final String INSERCION_AREA =
            "INSERT INTO area (codigo, nombre, cupo) VALUES (?, ?, ?)";
    private static final String ACTUALIZACION_AREA =
            "UPDATE area SET codigo = ?, nombre = ?, cupo = ? WHERE id_area = ?";

    private static final String MENSAJE_ERROR_CONSULTA =
            "Error al consultar las áreas clínicas";
    private static final String MENSAJE_ERROR_GUARDADO =
            "Error al guardar el área clínica";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";

    @Override
    public boolean existeArea(String codigo, String nombre) throws DAOException {
        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_EXISTENTE)) {
            sentencia.setString(1, codigo.trim());
            sentencia.setString(2, nombre.trim());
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
    public boolean registrarArea(Area area) throws DAOException {
        boolean registrada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(INSERCION_AREA)) {
            sentencia.setString(1, area.getCodigo().trim());
            sentencia.setString(2, area.getNombre().trim());
            sentencia.setInt(3, area.getCupo());
            registrada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return registrada;
    }

    @Override
    public boolean actualizarArea(Area area) throws DAOException {
        boolean actualizada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_AREA)) {
            sentencia.setString(1, area.getCodigo().trim());
            sentencia.setString(2, area.getNombre().trim());
            sentencia.setInt(3, area.getCupo());
            sentencia.setInt(4, area.getIdArea());
            actualizada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return actualizada;
    }
}
