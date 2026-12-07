/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Consulta y guarda en la base de datos la información del personal.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IPersonalDAO;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.dominio.pojo.Rol;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class PersonalDAO implements IPersonalDAO {

    private static final Logger LOGGER = Logger.getLogger(PersonalDAO.class.getName());

    private static final String CONSULTA_EXISTE_NOMBRE_USUARIO =
            "SELECT 1 FROM cuenta WHERE nombre_usuario = ?";
    private static final String CONSULTA_POR_ID =
            "SELECT u.id_usuario, u.nombre, u.apellidos, u.correo, u.telefono, "
            + "p.no_personal, p.rol, p.especialidad "
            + "FROM personal p INNER JOIN usuario u ON u.id_usuario = p.id_usuario "
            + "WHERE p.id_usuario = ? AND p.fecha_eliminacion IS NULL";
    private static final String LLAMADA_REGISTRAR_PERSONAL =
            "{CALL sp_registrar_personal(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String LLAMADA_ACTUALIZAR_PERSONAL =
            "{CALL sp_actualizar_personal(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
    
    private static final String COLUMNA_ID_USUARIO = "id_usuario";
    private static final String COLUMNA_NOMBRE = "nombre";
    private static final String COLUMNA_APELLIDOS = "apellidos";
    private static final String COLUMNA_CORREO = "correo";
    private static final String COLUMNA_TELEFONO = "telefono";
    private static final String COLUMNA_NO_PERSONAL = "no_personal";
    private static final String COLUMNA_ROL = "rol";
    private static final String COLUMNA_ESPECIALIDAD = "especialidad";
    
     private static final String MENSAJE_REGISTRO_ERROR_CONSULTA =
            "Error al consultar el personal";
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al guardar el personal";
    private static final String MENSAJE_PERSONAL_REGISTRADO =
            "El personal fue registrado exitosamente";
    private static final String MENSAJE_PERSONAL_ACTUALIZADO =
            "Personal modificado con éxito";
    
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
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_CONSULTA);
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
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_CONSULTA);
        }

        return personalEncontrado;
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
            asignarTextoOpcional(sentencia, 7, personal.getEspecialidad());
            asignarTextoOpcional(sentencia, 8, personal.getNombreUsuario());
            asignarTextoOpcional(sentencia, 9, personal.getContrasenia());
            sentencia.registerOutParameter(10, Types.INTEGER);
            
            sentencia.execute();
            personal.setIdUsuario(sentencia.getInt(10));
            resultado = new OperacionResultado(false, MENSAJE_PERSONAL_REGISTRADO);
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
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
            asignarTextoOpcional(sentencia, 8, personal.getEspecialidad());
            if (personal.getFechaEliminacion() == null) {
                sentencia.setNull(9, Types.DATE);
            } else {
                sentencia.setDate(9, Date.valueOf(personal.getFechaEliminacion()));
            }

            sentencia.execute();
            resultado = new OperacionResultado(false, MENSAJE_PERSONAL_ACTUALIZADO);
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
        }
        
        return resultado;
    }

    private void asignarTextoOpcional(CallableStatement sentencia, int indice, String valor)
            throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, valor);
        }
    }
    
    private Personal convertirPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdUsuario(resultado.getInt(COLUMNA_ID_USUARIO));
        personal.setNombre(resultado.getString(COLUMNA_NOMBRE));
        personal.setApellidos(resultado.getString(COLUMNA_APELLIDOS));
        personal.setCorreo(resultado.getString(COLUMNA_CORREO));
        personal.setTelefono(resultado.getString(COLUMNA_TELEFONO));
        personal.setNoPersonal(resultado.getString(COLUMNA_NO_PERSONAL));
        personal.setRol(Rol.valueOf(resultado.getString(COLUMNA_ROL)));
        personal.setEspecialidad(resultado.getString(COLUMNA_ESPECIALIDAD));
        return personal;
    }
}
