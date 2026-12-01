/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Operaciones sobre los horarios de los estudiantes.
 */

package mx.uv.fei.scme.dominio.contrato;

import mx.uv.fei.scme.dominio.pojo.Horario;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IHorarioDAO {

    /**
     * Registra un horario y lo asigna a un estudiante activo que no tiene horario.
     *
     * @param horario turno y horas que se desean registrar
     * @param idEstudiante identificador del estudiante
     * @return falso si el estudiante no existe, está inactivo o ya tiene horario
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarHorario(Horario horario, int idEstudiante) throws DAOException;
}
