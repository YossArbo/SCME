/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Operaciones de acceso a datos de los estudiantes.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IEstudianteDAO {

    /**
     * Comprueba si la matrícula, el correo o el teléfono ya están registrados.
     *
     * @param estudiante datos del estudiante que se desea registrar o actualizar
     * @return verdadero si alguno de los datos ya existe en otro registro
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeDatoRegistrado(Estudiante estudiante) throws DAOException;

    /**
     * Guarda un nuevo estudiante junto con la asignación de su área clínica.
     *
     * @param estudiante datos personales, institucionales y área asignada
     * @return resultado de la operación
     * @throws DAOException si ocurre un error de conexión con la base de datos
     */
    OperacionResultado registrarEstudiante(Estudiante estudiante) throws DAOException;

    /**
     * Modifica los datos de un estudiante existente.
     *
     * @param estudiante datos actualizados del estudiante, incluido su identificador
     * @return resultado de la operación
     * @throws DAOException si ocurre un error de conexión con la base de datos
     */
    OperacionResultado actualizarEstudiante(Estudiante estudiante) throws DAOException;
    
    /**
     * Obtiene los estudiantes activos.
     *
     * @return los estudiantes ordenados por apellidos y nombre, o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Estudiante> obtenerEstudiantesActivos() throws DAOException;

    /**
     * Obtiene los estudiantes activos que no tienen un horario registrado.
     *
     * @return los estudiantes ordenados por apellidos y nombre, o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Estudiante> obtenerEstudiantesSinHorario() throws DAOException;

    /**
     * Busca estudiantes activos por una parte de su matrícula o de su nombre completo.
     *
     * @param criterio texto que se desea buscar
     * @return los estudiantes que coinciden, o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Estudiante> buscarPorMatriculaONombre(String criterio) throws DAOException;
}
