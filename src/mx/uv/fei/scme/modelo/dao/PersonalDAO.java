/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Consulta y guarda en la base de datos la información del personal.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IPersonalDAO;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class PersonalDAO implements IPersonalDAO {

    private static final Logger LOGGER = Logger.getLogger(PersonalDAO.class.getName());

    private static final String CONSULTA_DATO_REGISTRADO =
            "SELECT u.id_usuario FROM usuario u "
            + "LEFT JOIN personal p ON p.id_usuario = u.id_usuario "
            + "WHERE p.no_personal = ? OR u.correo = ? OR u.telefono = ?";
    private static final String CONSULTA_NOMBRE_USUARIO =
            "SELECT id_usuario FROM cuenta WHERE nombre_usuario = ?";
    private static final String INSERCION_USUARIO =
            "INSERT INTO usuario (nombre, apellidos, correo, telefono) VALUES (?, ?, ?, ?)";
    private static final String INSERCION_PERSONAL =
            "INSERT INTO personal (id_usuario, no_personal, rol, especialidad) "
            + "VALUES (?, ?, ?, ?)";
    private static final String INSERCION_CUENTA =
            "INSERT INTO cuenta (id_usuario, nombre_usuario, contrasenia) VALUES (?, ?, ?)";

    private static final int CODIGO_REGISTRO_DUPLICADO = 1062;

    private static final String MENSAJE_REGISTRO_ERROR_CONSULTA =
            "Error al consultar el personal";
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al guardar el personal";
    private static final String MENSAJE_REGISTRO_ERROR_REVERSION =
            "Error al revertir el registro del personal";
    private static final String MENSAJE_SIN_IDENTIFICADOR =
            "No se obtuvo el identificador del usuario";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";
    private static final String MENSAJE_DATO_DUPLICADO =
            "El número de personal, correo o teléfono ya se encuentra registrado";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Por favor, complete correctamente todos los campos obligatorios";

    @Override
    public boolean existeDatoRegistrado(Personal personal) throws DAOException {
        if (personal == null || personal.getNoPersonal() == null
                || personal.getCorreo() == null || personal.getTelefono() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }

        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_DATO_REGISTRADO)) {
            sentencia.setString(1, personal.getNoPersonal());
            sentencia.setString(2, personal.getCorreo());
            sentencia.setString(3, personal.getTelefono());
            try (ResultSet resultado = sentencia.executeQuery()) {
                existe = resultado.next();
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return existe;
    }

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) throws DAOException {
        if (nombreUsuario == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }

        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_NOMBRE_USUARIO)) {
            sentencia.setString(1, nombreUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                existe = resultado.next();
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return existe;
    }

    @Override
    public boolean registrarPersonal(Personal personal) throws DAOException {
        validarRegistro(personal);

        boolean registrado = false;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            // Las tres tablas se guardan en una sola transacción: todo o nada.
            conexion.setAutoCommit(false);
            try {
                int idUsuario = insertarUsuario(conexion, personal);
                insertarPersonal(conexion, idUsuario, personal);
                if (personal.getNombreUsuario() != null) {
                    insertarCuenta(conexion, idUsuario, personal);
                }
                conexion.commit();
                personal.setIdUsuario(idUsuario);
                registrado = true;
            } catch (SQLException excepcion) {
                revertirCambios(conexion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(obtenerMensajeError(excepcion), excepcion);
        }

        return registrado;
    }

    private void validarRegistro(Personal personal) throws DAOException {
        if (personal == null || personal.getNombre() == null
                || personal.getApellidos() == null || personal.getCorreo() == null
                || personal.getTelefono() == null || personal.getNoPersonal() == null
                || personal.getRol() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }
        if (personal.getNombreUsuario() != null && personal.getContrasenia() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }
    }

    private int insertarUsuario(Connection conexion, Personal personal) throws SQLException {
        int idUsuario = 0;

        try (PreparedStatement sentencia = conexion.prepareStatement(
                INSERCION_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, personal.getNombre());
            sentencia.setString(2, personal.getApellidos());
            sentencia.setString(3, personal.getCorreo());
            sentencia.setString(4, personal.getTelefono());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (!llaves.next()) {
                    throw new SQLException(MENSAJE_SIN_IDENTIFICADOR);
                }
                idUsuario = llaves.getInt(1);
            }
        }

        return idUsuario;
    }

    private void insertarPersonal(Connection conexion, int idUsuario, Personal personal)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(INSERCION_PERSONAL)) {
            sentencia.setInt(1, idUsuario);
            sentencia.setString(2, personal.getNoPersonal());
            sentencia.setString(3, personal.getRol().name());
            sentencia.setString(4, personal.getEspecialidad());
            sentencia.executeUpdate();
        }
    }

    private void insertarCuenta(Connection conexion, int idUsuario, Personal personal)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(INSERCION_CUENTA)) {
            sentencia.setInt(1, idUsuario);
            sentencia.setString(2, personal.getNombreUsuario());
            sentencia.setString(3, personal.getContrasenia());
            sentencia.executeUpdate();
        }
    }

    private void revertirCambios(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_REVERSION, excepcion);
        }
    }

    private String obtenerMensajeError(SQLException excepcion) {
        String mensaje = MENSAJE_ERROR_CONEXION;

        if (excepcion.getErrorCode() == CODIGO_REGISTRO_DUPLICADO) {
            mensaje = MENSAJE_DATO_DUPLICADO;
        }

        return mensaje;
    }
}
