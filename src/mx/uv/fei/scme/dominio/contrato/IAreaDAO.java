/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 30/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Operaciones de acceso a datos de las áreas clínicas.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IAreaDAO {

    /**
     * Obtiene todas las áreas clínicas registradas.
     *
     * @return lista de áreas disponibles o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Area> obtenerAreas() throws DAOException;

    /**
     * Comprueba si ya existe un área con el mismo código o nombre.
     *
     * @param codigo código identificador del área
     * @param nombre nombre del área
     * @return verdadero si el código o el nombre ya están registrados
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeArea(String codigo, String nombre) throws DAOException;

    /**
     * Guarda una nueva área clínica en la base de datos.
     *
     * @param area datos del área a registrar
     * @return verdadero si el registro se guardó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarArea(Area area) throws DAOException;

    /**
     * Modifica los datos de un área clínica existente.
     *
     * @param area datos actualizados del área, incluido su identificador
     * @return verdadero si el área se actualizó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean actualizarArea(Area area) throws DAOException;
}
