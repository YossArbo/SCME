/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Operaciones de acceso a datos para consultar  y gestionar guardias.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import java.util.Optional;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IGuardiaDAO {

    /**
     * Obtiene todas las guardias activas ordenadas por día y hora de entrada.
     *
     * @return las guardias ordenadas por día y hora de entrada, o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Guardia> obtenerGuardiasActivas() throws DAOException;

    /**
     * Busca una guardia activa por su identificador.
     *
     * @param idGuardia identificador de la guardia
     * @return la guardia encontrada o un valor vacío si no existe o fue eliminada
     * @throws DAOException si no es posible consultar la base de datos
     */
    Optional<Guardia> buscarPorId(int idGuardia) throws DAOException;

    /**
     * Guarda una guardia nueva.
     *
     * @param guardia datos de la guardia 
     * @return resultado de la operación: si el registro se guardó es éxito, si existe traslape, 
     * devuelve un resultado con error y el mensaje de validación
     * @throws DAOException si no es posible guardar en la base de datos
     */
    OperacionResultado registrarGuardia(Guardia guardia) throws DAOException;

    /**
     * Modifica el día y el horario de una guardia activa.
     *
     * @param guardia datos de la guardia, incluido su identificador
     * @return resultado de la operación: si el registro se guardó es éxito, si existe traslape, 
     * devuelve un resultado con error y el mensaje de validación
     * @throws DAOException si no es posible guardar en la base de datos
     */
    OperacionResultado actualizarGuardia(Guardia guardia) throws DAOException;

    /**
     * Realiza la baja lógica de una guardia activa registrando su fecha de eliminación.
     *
     * @param idGuardia identificador de la guardia
     * @return resultado de la operación (éxito o flujo alterno si no existe)
     * @throws DAOException si no es posible guardar en la base de datos
     */
    OperacionResultado eliminarGuardia(int idGuardia) throws DAOException;
}