/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Operaciones de acceso a datos para registrar horarios de estudiantes 
 * con sus dias de la semana y rangos de horas.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Horario;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IHorarioDAO {

    /**
     * Registra un horario junto con sus dias de la semana y horas de entrada y salida
     *
     * @param diasHorario  lista de días con su hora de entrada y hora de salida
     * @return resultado de la operación (éxito o error de validación de la BD)
     * @throws DAOException si no es posible guardar en la base de datos por error de conexión.
     */
    OperacionResultado registrarHorario(List<Horario> diasHorario) throws DAOException;
}
