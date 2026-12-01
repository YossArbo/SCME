/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Operaciones de acceso a datos para asignar guardias a los estudiantes.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IAsignacionGuardiaDAO {

    /**
     * Comprueba si el estudiante ya tiene asignada la guardia.
     *
     * @param idEstudiante identificador del estudiante
     * @param idGuardia identificador de la guardia
     * @return verdadero si la asignación ya existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeAsignacion(int idEstudiante, int idGuardia) throws DAOException;

    /**
     * Cuenta las guardias no eliminadas que tiene asignadas un estudiante.
     *
     * @param idEstudiante identificador del estudiante
     * @return el número de guardias asignadas
     * @throws DAOException si no es posible consultar la base de datos
     */
    int contarGuardiasAsignadas(int idEstudiante) throws DAOException;

    /**
     * Asigna una guardia activa a todos los estudiantes indicados o a ninguno.
     *
     * @param idsEstudiantes identificadores de los estudiantes seleccionados
     * @param idGuardia identificador de la guardia
     * @return verdadero si se guardaron todas las asignaciones
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean asignarGuardia(List<Integer> idsEstudiantes, int idGuardia) throws DAOException;
}