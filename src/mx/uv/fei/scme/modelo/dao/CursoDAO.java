/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta y guarda en la base de datos los cursos del catálogo.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.ICursoDAO;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class CursoDAO implements ICursoDAO {

    private static final Logger LOGGER = Logger.getLogger(CursoDAO.class.getName());

    private static final String CONSULTA_CURSOS =
            "SELECT id_curso, codigo, nombre, descripcion, cupo FROM curso ORDER BY nombre";
    private static final String CONSULTA_EXISTENTE =
            "SELECT id_curso FROM curso WHERE codigo = ? OR nombre = ?";
    private static final String INSERCION_CURSO =
            "INSERT INTO curso (codigo, nombre, descripcion, cupo) VALUES (?, ?, ?, ?)";
    private static final String ACTUALIZACION_CURSO =
            "UPDATE curso SET codigo = ?, nombre = ?, descripcion = ?, cupo = ? "
            + "WHERE id_curso = ?";

    private static final String ENTIDAD = "el curso";
    private static final String ENTIDAD_CONSULTA = "los cursos";

    @Override
    public List<Curso> obtenerCursos() throws DAOException {
        List<Curso> cursos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_CURSOS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Curso curso = new Curso();
                curso.setIdCurso(resultado.getInt("id_curso"));
                curso.setCodigo(resultado.getString("codigo"));
                curso.setNombre(resultado.getString("nombre"));
                curso.setDescripcion(resultado.getString("descripcion"));
                curso.setCupo(resultado.getInt("cupo"));
                cursos.add(curso);
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return cursos;
    }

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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return actualizado;
    }
}
