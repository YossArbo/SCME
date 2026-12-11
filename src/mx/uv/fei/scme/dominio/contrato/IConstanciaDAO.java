/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Operaciones de acceso a datos de las constancias de cursos.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IConstanciaDAO {

    /**
     * Recupera todas las constancias registradas junto con el documento y estudiante asignado.
     *
     * @return lista de constancias registradas o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Constancia> obtenerConstancias() throws DAOException;

    /**
     * Filtra las constancias por ID, documento, matrícula o nombre del estudiante.
     *
     * @param criterio texto de búsqueda ingresado por el personal
     * @return lista de constancias que coinciden con el criterio o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Constancia> buscarPorCriterio(String criterio) throws DAOException;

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
     * Actualiza el estado y los comentarios de una constancia.
     *
     * @param constancia datos de la constancia con su inscripción, estado y comentarios
     * @return verdadero si la constancia se actualizó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean actualizarEstado(Constancia constancia) throws DAOException;

    /**
     * Actualiza el nombre o ruta del archivo PDF asociado a una constancia.
     *
     * @param idInscripcion identificador de la inscripción de la constancia
     * @param documento nombre o ruta del documento PDF
     * @return verdadero si el documento se actualizó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean actualizarDocumento(int idInscripcion, String documento) throws DAOException;
}
