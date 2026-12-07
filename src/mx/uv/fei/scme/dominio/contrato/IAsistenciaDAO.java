/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Operaciones de acceso a datos para consultar y registrar asistencias.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.time.LocalDate;
import java.util.Optional;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IAsistenciaDAO {

    /**
     * Busca la asistencia de un estudiante en un día.
     *
     * @param idEstudiante identificador del estudiante
     * @param diaCubierto fecha de la asistencia a consultar
     * @return la asistencia encontrada o un valor vacío si no existe un registro ese día
     * @throws DAOException si no es posible consultar la base de datos (error de conexión)
     */
    Optional<Asistencia> buscarPorEstudianteYDia(int idEstudiante, LocalDate diaCubierto)
            throws DAOException;

    /**
     * Guarda una asistencia nueva con su hora de entrada.
     *
     * @param asistencia datos de la asistencia (entrada y si es extemporánea)
     * @return resultado de la operación (éxito o error de validación de la BD)
     * @throws DAOException si no es posible guardar en la base de datos (error de conexión)
     */
    OperacionResultado registrarEntrada(Asistencia asistencia) throws DAOException;

    /**
     * Registra la hora de salida de una asistencia abierta (sin salida previa).
     *
     * @param asistencia identificador, hora de salida y marca de extemporánea
     * @return resultado de la operación (éxito o error si ya tenía salida registrada)
     * @throws DAOException si no es posible guardar en la base de datos (error de conexión)
     */
    OperacionResultado registrarSalida(Asistencia asistencia) throws DAOException;
}