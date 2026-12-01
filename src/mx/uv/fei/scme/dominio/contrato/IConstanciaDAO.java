/*
- Autor: Miguel Ángel Aguilar Carrillo
- Fecha de creación: 30/11/2026
- Fecha de modificación: 01/12/2026
- Descripción: Operaciones de acceso a datos de las constancias de cursos.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IConstanciaDAO {

    /**
     * Recupera la lista de constancias pendientes de validación.
     *
     * @return lista de constancias pendientes
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Constancia> obtenerPendientes() throws DAOException;

    /**
     * Busca la constancia asociada a una inscripción específica.
     *
     * @param idInscripcion identificador de la inscripción
     * @return la constancia encontrada o null si no existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    Constancia buscarPorInscripcion(int idInscripcion) throws DAOException;

    /**
     * Actualiza el estado de una constancia, asignando folio al aprobar o motivo al rechazar.
     *
     * @param constancia datos de la constancia con su inscripción, estado y folio o motivo
     * @return verdadero si la constancia se actualizó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean actualizarEstado(Constancia constancia) throws DAOException;
}
