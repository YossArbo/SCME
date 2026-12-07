/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Operaciones de acceso a datos de los cursos del catálogo.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.excepciones.DAOException;

public interface ICursoDAO {

    /**
     * Obtiene todos los cursos registrados en el catálogo.
     *
     * @return lista de cursos o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Curso> obtenerCursos() throws DAOException;

    /**
     * Comprueba si ya existe un curso registrado con el mismo código o nombre.
     *
     * @param codigo código del curso
     * @param nombre nombre del curso
     * @return verdadero si el código o el nombre ya existen
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeCurso(String codigo, String nombre) throws DAOException;

    /**
     * Guarda un nuevo curso en el catálogo.
     *
     * @param curso datos del curso a registrar
     * @return verdadero si el registro se guardó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarCurso(Curso curso) throws DAOException;

    /**
     * Modifica los datos de un curso existente.
     *
     * @param curso datos actualizados del curso, incluido su identificador
     * @return verdadero si el curso se actualizó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean actualizarCurso(Curso curso) throws DAOException;
}
