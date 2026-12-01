/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Operaciones de acceso a datos de las asistencias.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.time.LocalDate;
import java.util.Optional;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IAsistenciaDAO {

    /**
     * Busca la asistencia de un estudiante en un día.
     *
     * @param idEstudiante identificador del estudiante
     * @param diaCubierto día de la asistencia
     * @return la asistencia encontrada o un valor vacío si no existe
     * @throws DAOException si no es posible consultar la base de datos
     */
    Optional<Asistencia> buscarPorEstudianteYDia(int idEstudiante, LocalDate diaCubierto)
            throws DAOException;

    /**
     * Guarda una asistencia nueva con su hora de entrada.
     *
     * @param asistencia estudiante, día, hora de entrada y marca de extemporánea
     * @return verdadero si la entrada se guardó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarEntrada(Asistencia asistencia) throws DAOException;

    /**
     * Agrega la hora de salida a una asistencia que todavía no la tiene.
     *
     * @param asistencia identificador, hora de salida y marca de extemporánea
     * @return verdadero si la salida se guardó
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrarSalida(Asistencia asistencia) throws DAOException;
}