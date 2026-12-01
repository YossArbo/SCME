/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Consulta y guarda en la base de datos los cursos del catálogo.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.ICursoDAO;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class CursoDAO implements ICursoDAO {

    private static final Logger LOGGER = Logger.getLogger(CursoDAO.class.getName());

    private static final String CONSULTA_EXISTENTE =
            "SELECT id_curso FROM curso WHERE codigo = ? OR nombre = ?";
    private static final String INSERCION_CURSO =
            "INSERT INTO curso (codigo, nombre, descripcion, cupo) VALUES (?, ?, ?, ?)";
    private static final String ACTUALIZACION_CURSO =
            "UPDATE curso SET codigo = ?, nombre = ?, descripcion = ?, cupo = ? "
            + "WHERE id_curso = ?";

    private static final String MENSAJE_ERROR_CONSULTA =
            "Error al consultar los cursos";
    private static final String MENSAJE_ERROR_GUARDADO =
            "Error al guardar el curso";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";

    @Override
    public boolean existeCurso(String codigo, String nombre) throws DAOException {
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
    public boolean registrarCurso(Curso curso) throws DAOException {
        boolean registrado = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(INSERCION_CURSO)) {
            sentencia.setString(1, curso.getCodigo().trim());
            sentencia.setString(2, curso.getNombre().trim());
            sentencia.setString(3, curso.getDescripcion().trim());
            sentencia.setInt(4, curso.getCupo());
            registrado = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return registrado;
    }

    @Override
    public boolean actualizarCurso(Curso curso) throws DAOException {
        boolean actualizado = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_CURSO)) {
            sentencia.setString(1, curso.getCodigo().trim());
            sentencia.setString(2, curso.getNombre().trim());
            sentencia.setString(3, curso.getDescripcion().trim());
            sentencia.setInt(4, curso.getCupo());
            sentencia.setInt(5, curso.getIdCurso());
            actualizado = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return actualizado;
    }
}
