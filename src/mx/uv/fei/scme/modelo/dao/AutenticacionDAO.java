/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 29/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Consulta en la base de datos las cuentas de acceso del personal.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAutenticacionDAO;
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

    private static final String COLUMNA_ID_USUARIO = "id_usuario";
    private static final String COLUMNA_NOMBRE = "nombre";
    private static final String COLUMNA_APELLIDOS = "apellidos";
    private static final String COLUMNA_NOMBRE_USUARIO = "nombre_usuario";
    private static final String COLUMNA_NO_PERSONAL = "no_personal";
    private static final String COLUMNA_ROL = "rol";

    private static final String MENSAJE_REGISTRO_ERROR = "Error al consultar las credenciales";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Por favor, complete correctamente todos los campos obligatorios";

    @Override
    public Optional<Personal> buscarPorCredenciales(String nombreUsuario,
            String contraseniaCifrada) throws DAOException {
        if (nombreUsuario == null || contraseniaCifrada == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }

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
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return personalEncontrado;
    }

    private Personal convertirPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdUsuario(resultado.getInt(COLUMNA_ID_USUARIO));
        personal.setNombre(resultado.getString(COLUMNA_NOMBRE));
        personal.setApellidos(resultado.getString(COLUMNA_APELLIDOS));
        personal.setNombreUsuario(resultado.getString(COLUMNA_NOMBRE_USUARIO));
        personal.setNoPersonal(resultado.getString(COLUMNA_NO_PERSONAL));
        personal.setRol(Rol.valueOf(resultado.getString(COLUMNA_ROL)));
        return personal;
    }
}