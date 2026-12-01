/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Operaciones de acceso a datos de las guardias.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import java.util.Optional;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IGuardiaDAO {

    /**
     * Obtiene las guardias que no han sido eliminadas.
     *
     * @return las guardias ordenadas por día y hora de entrada, o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Guardia> obtenerGuardiasActivas() throws DAOException;

    /**
     * Busca una guardia que no haya sido eliminada.
     *
     * @param idGuardia identificador de la guardia
     * @return la guardia encontrada o un valor vacío si no existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    Optional<Guardia> buscarPorId(int idGuardia) throws DAOException;

    /**
     * Comprueba si otra guardia activa se traslapa en el mismo día.
     *
     * @param guardia datos de la guardia que se desea registrar o actualizar
     * @return verdadero si los horarios se traslapan
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeTraslape(Guardia guardia) throws DAOException;

    /**
     * Guarda una guardia nueva.
     *
     * @param guardia datos de la guardia
     * @return verdadero si el registro se guardó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarGuardia(Guardia guardia) throws DAOException;

    /**
     * Modifica el día y el horario de una guardia activa.
     *
     * @param guardia datos de la guardia, incluido su identificador
     * @return verdadero si la guardia se actualizó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean actualizarGuardia(Guardia guardia) throws DAOException;

    /**
     * Elimina lógicamente una guardia registrando la fecha de eliminación.
     *
     * @param idGuardia identificador de la guardia
     * @return verdadero si la guardia se eliminó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean eliminarGuardia(int idGuardia) throws DAOException;
}