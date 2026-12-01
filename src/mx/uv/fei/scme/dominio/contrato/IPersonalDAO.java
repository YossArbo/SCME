/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Operaciones de acceso a datos del personal.
 */

package mx.uv.fei.scme.dominio.contrato;

import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IPersonalDAO {

    /**
     * Comprueba si el número de personal, el correo o el teléfono ya están registrados.
     *
     * @param personal datos del integrante que se desea registrar
     * @return verdadero si alguno de los tres datos ya existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeDatoRegistrado(Personal personal) throws DAOException;

    /**
     * Comprueba si una cuenta ya utiliza el nombre de usuario.
     *
     * @param nombreUsuario nombre de usuario que se desea asignar
     * @return verdadero si el nombre de usuario ya existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeNombreUsuario(String nombreUsuario) throws DAOException;

    /**
     * Guarda un integrante del personal y, si tiene nombre de usuario, su cuenta de acceso.
     *
     * @param personal datos del integrante, con la contraseña ya cifrada si tiene cuenta
     * @return verdadero si el registro se guardó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarPersonal(Personal personal) throws DAOException;
}
