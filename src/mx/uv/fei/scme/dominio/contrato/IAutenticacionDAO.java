/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Operaciones de acceso a datos para el inicio de sesión.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.Optional;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IAutenticacionDAO {

    /**
     * Busca un integrante del personal activo cuyas credenciales coincidan con las proporcionadas.
     *
     * @param nombreUsuario nombre de usuario de la cuenta
     * @param contraseniaCifrada contraseña cifrada con SHA-256
     * @return el personal encontrado o un valor vacío si las credenciales no coinciden
     * @throws DAOException si no es posible consultar la base de datos
     */
    Optional<Personal> buscarPorCredenciales(String nombreUsuario, String contraseniaCifrada)
            throws DAOException;

    /**
     * Busca un estudiante activo cuyas credenciales coincidan con las proporcionadas.
     *
     * @param nombreUsuario nombre de usuario de la cuenta
     * @param contraseniaCifrada contraseña cifrada con SHA-256
     * @return el estudiante encontrado o un valor vacío si las credenciales no coinciden
     * @throws DAOException si no es posible consultar la base de datos
     */
    Optional<Estudiante> buscarEstudiantePorCredenciales(String nombreUsuario,
            String contraseniaCifrada) throws DAOException;
}
