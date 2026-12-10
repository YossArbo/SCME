/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Operaciones de acceso a datos para registrar y actualizar 
 * (incluye eliminar) personal.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import java.util.Optional;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IPersonalDAO {

   /**
     * Comprueba si una cuenta ya utiliza el nombre de usuario.
     *
     * @param nombreUsuario nombre de usuario que se desea asignar
     * @return verdadero si el nombre de usuario ya existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeNombreUsuario(String nombreUsuario) throws DAOException;
    
     /**
     * Busca un integrante del personal activo por su identificador.
     *
     * @param idUsuario identificador del usuario
     * @return el personal encontrado o un valor vacío si no existe o tiene baja lógica
     * @throws DAOException si no es posible consultar la base de datos
     */
    Optional<Personal> buscarPorId(int idUsuario) throws DAOException;
    
    /**
     * Obtiene los integrantes del personal activo (sin baja lógica).
     *
     * @return el personal ordenado por apellidos y nombre, o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Personal> obtenerPersonalActivo() throws DAOException;
    
    /**
     * Guarda un integrante del personal y, si tiene nombre de usuario, su cuenta de acceso.
     *
     * @param personal datos del personal a registrar
     * @return resultado de la operacion (exito o error de validacion en la base de datos)
     * @throws DAOException si no es posible guardar en la base de datos (error de conexión)
     */
    OperacionResultado registrarPersonal(Personal personal) throws DAOException;
    
    /**
     *Actualiza los datos de un integrante del personal (incluyendo su baja lógica mediante fecha 
     * de eliminacion) 
     * @param personal datos actualizados del personal
     * @return resultado de la operacion  (exito o error de validacion en la base de datos)
     * @throws DAOException si ocurre un error de conexion con la base de datos
     */
    OperacionResultado actualizarPersonal(Personal personal) throws DAOException;
    
    /**
     * Realiza la baja lógica de un integrante del personal activo. La base de datos registra
     * la fecha de eliminación.
     *
     * @param idUsuario identificador del personal que se da de baja
     * @return resultado de la operación (éxito o error si no existe o ya fue eliminado)
     * @throws DAOException si no es posible guardar en la base de datos (error de conexión)
     */
    OperacionResultado eliminarPersonal(int idUsuario) throws DAOException;
}
