/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Consulta y guarda en la base de datos las asistencias de los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.Optional;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAsistenciaDAO;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AsistenciaDAO implements IAsistenciaDAO {

    private static final Logger LOGGER = Logger.getLogger(AsistenciaDAO.class.getName());

    private static final String CONSULTA_POR_ESTUDIANTE_Y_DIA =
            "SELECT id_asistencia, id_estudiante, dia_cubierto, hora_entrada, "
            + "hora_salida, extemporanea FROM asistencia "
            + "WHERE id_estudiante = ? AND dia_cubierto = ?";
    private static final String INSERCION_ENTRADA =
            "INSERT INTO asistencia (id_estudiante, dia_cubierto, hora_entrada, "
            + "extemporanea) VALUES (?, ?, ?, ?)";
    private static final String ACTUALIZACION_SALIDA =
            "UPDATE asistencia SET hora_salida = ?, extemporanea = extemporanea OR ? "
            + "WHERE id_asistencia = ? AND hora_salida IS NULL";

    private static final String ENTIDAD = "la asistencia";
    private static final String ENTIDAD_ENTRADA = "registro de entrada";
    private static final String ENTIDAD_SALIDA = "registro de salida";

    @Override
    public Optional<Asistencia> buscarPorEstudianteYDia(int idEstudiante,
            LocalDate diaCubierto) throws DAOException {
        Optional<Asistencia> asistenciaEncontrada = Optional.empty();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_ESTUDIANTE_Y_DIA)) {
            sentencia.setInt(1, idEstudiante);
            sentencia.setDate(2, Date.valueOf(diaCubierto));
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    asistenciaEncontrada = Optional.of(convertirAsistencia(resultado));
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD));
        }

        return asistenciaEncontrada;
    }

    @Override
    public OperacionResultado registrarEntrada(Asistencia asistencia) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(INSERCION_ENTRADA)) {
            sentencia.setInt(1, asistencia.getIdEstudiante());
            sentencia.setDate(2, Date.valueOf(asistencia.getDiaCubierto()));
            sentencia.setTime(3, Time.valueOf(asistencia.getHoraEntrada()));
            sentencia.setBoolean(4, asistencia.isExtemporanea());

            if (sentencia.executeUpdate() > 0) {
                resultado = new OperacionResultado(
                        false, MensajesDAO.mensajeRegistrado(ENTIDAD_ENTRADA));
            } else {
                resultado = new OperacionResultado(
                        true, MensajesDAO.mensajeNoRegistrado(ENTIDAD_ENTRADA));
            }
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return resultado;
    }

    @Override
    public OperacionResultado registrarSalida(Asistencia asistencia) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_SALIDA)) {
            sentencia.setTime(1, Time.valueOf(asistencia.getHoraSalida()));
            sentencia.setBoolean(2, asistencia.isExtemporanea());
            sentencia.setInt(3, asistencia.getIdAsistencia());
            if (sentencia.executeUpdate() > 0) {
                resultado = new OperacionResultado(
                        false, MensajesDAO.mensajeRegistrado(ENTIDAD_SALIDA));
            } else {
                resultado = new OperacionResultado(
                        true, MensajesDAO.mensajeNoEncontrado("una entrada abierta"));
            }
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return resultado;
    }

    private Asistencia convertirAsistencia(ResultSet resultado) throws SQLException {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdAsistencia(resultado.getInt("id_asistencia"));
        asistencia.setIdEstudiante(resultado.getInt("id_estudiante"));
        asistencia.setDiaCubierto(resultado.getDate("dia_cubierto").toLocalDate());
        asistencia.setHoraEntrada(resultado.getTime("hora_entrada").toLocalTime());
        Time horaSalida = resultado.getTime("hora_salida");
        if (horaSalida != null) {
            asistencia.setHoraSalida(horaSalida.toLocalTime());
        }
        asistencia.setExtemporanea(resultado.getBoolean("extemporanea"));
        return asistencia;
    }
}