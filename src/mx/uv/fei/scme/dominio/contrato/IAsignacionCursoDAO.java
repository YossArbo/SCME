/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 30/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Operaciones de acceso a datos para asignar cursos a los estudiantes.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IAsignacionCursoDAO {

    /**
     * Comprueba si el estudiante ya tiene asignado el curso indicado.
     *
     * @param idEstudiante identificador del estudiante
     * @param idCurso identificador del curso
     * @return verdadero si la inscripción ya existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeAsignacion(int idEstudiante, int idCurso) throws DAOException;

    /**
     * Asigna un curso a todos los estudiantes seleccionados en el periodo indicado.
     *
     * @param idsEstudiantes identificadores de los estudiantes seleccionados
     * @param idCurso identificador del curso
     * @param periodo periodo escolar de la inscripción
     * @return verdadero si se guardaron todas las asignaciones
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean asignarCurso(List<Integer> idsEstudiantes, int idCurso, String periodo)
            throws DAOException;
}
