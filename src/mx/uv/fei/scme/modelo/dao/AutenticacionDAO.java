/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 29/11/2026
 * Fecha de modificación: 05/12/2026
 * Descripción: Consulta en la base de datos las cuentas de acceso del personal.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAutenticacionDAO;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.dominio.pojo.Rol;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AutenticacionDAO implements IAutenticacionDAO {

    private static final Logger LOGGER = Logger.getLogger(AutenticacionDAO.class.getName());

    private static final String CONSULTA_POR_CREDENCIALES =
            "SELECT u.id_usuario, u.nombre, u.apellidos, c.nombre_usuario, "
            + "p.no_personal, p.rol "
            + "FROM cuenta c "
            + "INNER JOIN usuario u ON u.id_usuario = c.id_usuario "
            + "INNER JOIN personal p ON p.id_usuario = c.id_usuario "
            + "WHERE c.nombre_usuario = ? AND c.contrasenia = ? "
            + "AND p.fecha_eliminacion IS NULL";
    private static final String CONSULTA_ESTUDIANTE_POR_CREDENCIALES =
            "SELECT u.id_usuario, u.nombre, u.apellidos, u.correo, u.telefono, "
            + "e.matricula, e.id_tutor, e.id_horario "
            + "FROM cuenta c "
            + "INNER JOIN usuario u ON u.id_usuario = c.id_usuario "
            + "INNER JOIN estudiante e ON e.id_usuario = c.id_usuario "
            + "WHERE c.nombre_usuario = ? AND c.contrasenia = ? "
            + "AND e.fecha_inactivacion IS NULL";

    private static final String ENTIDAD_CONSULTA = "las credenciales";

    @Override
    public Optional<Personal> buscarPorCredenciales(String nombreUsuario,
            String contraseniaCifrada) throws DAOException {
        Optional<Personal> personalEncontrado = Optional.empty();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_CREDENCIALES)) {
            sentencia.setString(1, nombreUsuario);
            sentencia.setString(2, contraseniaCifrada);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    personalEncontrado = Optional.of(convertirPersonal(resultado));
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return personalEncontrado;
    }

    @Override
    public Optional<Estudiante> buscarEstudiantePorCredenciales(String nombreUsuario,
            String contraseniaCifrada) throws DAOException {
        Optional<Estudiante> estudianteEncontrado = Optional.empty();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_ESTUDIANTE_POR_CREDENCIALES)) {
            sentencia.setString(1, nombreUsuario);
            sentencia.setString(2, contraseniaCifrada);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    estudianteEncontrado = Optional.of(convertirEstudiante(resultado));
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return estudianteEncontrado;
    }

    private Estudiante convertirEstudiante(ResultSet resultado) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdUsuario(resultado.getInt("id_usuario"));
        estudiante.setNombre(resultado.getString("nombre"));
        estudiante.setApellidos(resultado.getString("apellidos"));
        estudiante.setCorreo(resultado.getString("correo"));
        estudiante.setTelefono(resultado.getString("telefono"));
        estudiante.setMatricula(resultado.getString("matricula"));
        int idTutor = resultado.getInt("id_tutor");
        if (!resultado.wasNull()) {
            estudiante.setIdTutor(idTutor);
        }
        int idHorario = resultado.getInt("id_horario");
        if (!resultado.wasNull()) {
            estudiante.setIdHorario(idHorario);
        }
        return estudiante;
    }

    private Personal convertirPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdUsuario(resultado.getInt("id_usuario"));
        personal.setNombre(resultado.getString("nombre"));
        personal.setApellidos(resultado.getString("apellidos"));
        personal.setNombreUsuario(resultado.getString("nombre_usuario"));
        personal.setNoPersonal(resultado.getString("no_personal"));
        personal.setRol(Rol.valueOf(resultado.getString("rol")));
        return personal;
    }
}