/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta y guarda en la base de datos la información de las áreas clínicas.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAreaDAO;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AreaDAO implements IAreaDAO {

    private static final Logger LOGGER = Logger.getLogger(AreaDAO.class.getName());

    private static final String CONSULTA_AREAS =
            "SELECT id_area, codigo, nombre, cupo FROM area ORDER BY nombre";
    private static final String CONSULTA_EXISTENTE =
            "SELECT id_area FROM area WHERE codigo = ? OR nombre = ?";
    private static final String INSERCION_AREA =
            "INSERT INTO area (codigo, nombre, cupo) VALUES (?, ?, ?)";
    private static final String ACTUALIZACION_AREA =
            "UPDATE area SET codigo = ?, nombre = ?, cupo = ? WHERE id_area = ?";

    private static final String ENTIDAD = "el área clínica";
    private static final String ENTIDAD_CONSULTA = "las áreas clínicas";

    @Override
    public List<Area> obtenerAreas() throws DAOException {
        List<Area> areas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_AREAS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Area area = new Area();
                area.setIdArea(resultado.getInt("id_area"));
                area.setCodigo(resultado.getString("codigo"));
                area.setNombre(resultado.getString("nombre"));
                area.setCupo(resultado.getInt("cupo"));
                areas.add(area);
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return areas;
    }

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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return actualizada;
    }
}
