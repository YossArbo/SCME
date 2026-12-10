/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Consulta, guarda y da de baja en la base de datos la información
 * del personal actualizada.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IPersonalDAO;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.dominio.pojo.Rol;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;
import mx.uv.fei.scme.utilidad.Utilidades;

public class PersonalDAO implements IPersonalDAO {

    private static final Logger LOGGER = Logger.getLogger(PersonalDAO.class.getName());

    private static final String CONSULTA_EXISTE_NOMBRE_USUARIO =
            "SELECT 1 FROM cuenta WHERE nombre_usuario = ?";
    private static final String CONSULTA_ACTIVOS =
            "SELECT u.id_usuario, u.nombre, u.apellidos, u.correo, u.telefono, "
            + "p.no_personal, p.rol, p.especialidad "
            + "FROM personal p INNER JOIN usuario u ON u.id_usuario = p.id_usuario "
            + "WHERE p.fecha_eliminacion IS NULL ORDER BY u.apellidos, u.nombre";
    private static final String CONSULTA_POR_ID =
            "SELECT u.id_usuario, u.nombre, u.apellidos, u.correo, u.telefono, "
            + "p.no_personal, p.rol, p.especialidad "
            + "FROM personal p INNER JOIN usuario u ON u.id_usuario = p.id_usuario "
            + "WHERE p.id_usuario = ? AND p.fecha_eliminacion IS NULL";
    private static final String LLAMADA_REGISTRAR_PERSONAL =
            "{CALL sp_registrar_personal(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String LLAMADA_ACTUALIZAR_PERSONAL =
            "{CALL sp_actualizar_personal(?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String LLAMADA_ELIMINAR_PERSONAL =
            "{CALL sp_eliminar_personal(?)}";

    private static final String ENTIDAD = "personal";
    private static final String ENTIDAD_CONSULTA = "el personal";

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) throws DAOException {
        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_EXISTE_NOMBRE_USUARIO)) {
            sentencia.setString(1, nombreUsuario);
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
    public Optional<Personal> buscarPorId(int idUsuario) throws DAOException {
        Optional<Personal> personalEncontrado = Optional.empty();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_ID)) {
            sentencia.setInt(1, idUsuario);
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
    public List<Personal> obtenerPersonalActivo() throws DAOException {
        List<Personal> personalActivo = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_ACTIVOS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                personalActivo.add(convertirPersonal(resultado));
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return personalActivo;
    }

    @Override
    public OperacionResultado registrarPersonal(Personal personal) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia =
                        conexion.prepareCall(LLAMADA_REGISTRAR_PERSONAL)) {
            sentencia.setString(1, personal.getNombre());
            sentencia.setString(2, personal.getApellidos());
            sentencia.setString(3, personal.getCorreo());
            sentencia.setString(4, personal.getTelefono());
            sentencia.setString(5, personal.getNoPersonal());
            sentencia.setString(6, personal.getRol().name());
            Utilidades.asignarTextoOpcional(sentencia, 7, personal.getEspecialidad());
            Utilidades.asignarTextoOpcional(sentencia, 8, personal.getNombreUsuario());
            Utilidades.asignarTextoOpcional(sentencia, 9, personal.getContrasenia());
            sentencia.registerOutParameter(10, Types.INTEGER);

            sentencia.execute();
            personal.setIdUsuario(sentencia.getInt(10));
            resultado = new OperacionResultado(false, MensajesDAO.mensajeRegistrado(ENTIDAD));
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD_CONSULTA));
        }

        return resultado;
    }

    @Override
    public OperacionResultado actualizarPersonal(Personal personal) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia =
                        conexion.prepareCall(LLAMADA_ACTUALIZAR_PERSONAL)) {
            sentencia.setInt(1, personal.getIdUsuario());
            sentencia.setString(2, personal.getNombre());
            sentencia.setString(3, personal.getApellidos());
            sentencia.setString(4, personal.getCorreo());
            sentencia.setString(5, personal.getTelefono());
            sentencia.setString(6, personal.getNoPersonal());
            sentencia.setString(7, personal.getRol().name());
            Utilidades.asignarTextoOpcional(sentencia, 8, personal.getEspecialidad());

            sentencia.execute();
            resultado = new OperacionResultado(false, MensajesDAO.mensajeActualizado(ENTIDAD));
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD_CONSULTA));
        }

        return resultado;
    }
    
    @Override
    public OperacionResultado eliminarPersonal(int idUsuario) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia =
                        conexion.prepareCall(LLAMADA_ELIMINAR_PERSONAL)) {
            sentencia.setInt(1, idUsuario);
            sentencia.execute();
            resultado = new OperacionResultado(false, MensajesDAO.mensajeEliminado(ENTIDAD));
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD_CONSULTA));
        }

        return resultado;
    }

    private Personal convertirPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdUsuario(resultado.getInt("id_usuario"));
        personal.setNombre(resultado.getString("nombre"));
        personal.setApellidos(resultado.getString("apellidos"));
        personal.setCorreo(resultado.getString("correo"));
        personal.setTelefono(resultado.getString("telefono"));
        personal.setNoPersonal(resultado.getString("no_personal"));
        personal.setRol(Rol.valueOf(resultado.getString("rol")));
        personal.setEspecialidad(resultado.getString("especialidad"));
        return personal;
    }
}
