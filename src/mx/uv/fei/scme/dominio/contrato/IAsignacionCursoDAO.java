/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 30/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Operaciones de acceso a datos para asignar cursos a los estudiantes.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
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
     * @param idPeriodo identificador del periodo escolar de la inscripción
     * @return resultado de la operación (éxito o error de validación en la base de datos)
     * @throws DAOException si ocurre un error de conexión con la base de datos
     */
    OperacionResultado asignarCurso(List<Integer> idsEstudiantes, int idCurso, int idPeriodo)
            throws DAOException;
}
