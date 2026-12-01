/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: heyoa
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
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
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAsistenciaDAO;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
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

    private static final String COLUMNA_ID_ASISTENCIA = "id_asistencia";
    private static final String COLUMNA_ID_ESTUDIANTE = "id_estudiante";
    private static final String COLUMNA_DIA_CUBIERTO = "dia_cubierto";
    private static final String COLUMNA_HORA_ENTRADA = "hora_entrada";
    private static final String COLUMNA_HORA_SALIDA = "hora_salida";
    private static final String COLUMNA_EXTEMPORANEA = "extemporanea";

    private static final int CODIGO_REGISTRO_DUPLICADO = 1062;

    private static final String MENSAJE_REGISTRO_ERROR_CONSULTA =
            "Error al consultar la asistencia";
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al guardar la asistencia";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";
    private static final String MENSAJE_REGISTRO_DUPLICADO =
            "Ya existe un registro con los datos ingresados";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Por favor, complete correctamente todos los campos obligatorios";

    @Override
    public Optional<Asistencia> buscarPorEstudianteYDia(int idEstudiante,
            LocalDate diaCubierto) throws DAOException {
        if (idEstudiante <= 0 || diaCubierto == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }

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
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return asistenciaEncontrada;
    }

    @Override
    public boolean registrarEntrada(Asistencia asistencia) throws DAOException {
        if (asistencia == null || asistencia.getIdEstudiante() <= 0
                || asistencia.getDiaCubierto() == null
                || asistencia.getHoraEntrada() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }

        boolean registrada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(INSERCION_ENTRADA)) {
            sentencia.setInt(1, asistencia.getIdEstudiante());
            sentencia.setDate(2, Date.valueOf(asistencia.getDiaCubierto()));
            sentencia.setTime(3, Time.valueOf(asistencia.getHoraEntrada()));
            sentencia.setBoolean(4, asistencia.isExtemporanea());
            registrada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(obtenerMensajeError(excepcion), excepcion);
        }

        return registrada;
    }

    @Override
    public boolean registrarSalida(Asistencia asistencia) throws DAOException {
        if (asistencia == null || asistencia.getIdAsistencia() <= 0
                || asistencia.getHoraSalida() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }

        boolean registrada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_SALIDA)) {
            sentencia.setTime(1, Time.valueOf(asistencia.getHoraSalida()));
            sentencia.setBoolean(2, asistencia.isExtemporanea());
            sentencia.setInt(3, asistencia.getIdAsistencia());
            registrada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return registrada;
    }

    private Asistencia convertirAsistencia(ResultSet resultado) throws SQLException {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdAsistencia(resultado.getInt(COLUMNA_ID_ASISTENCIA));
        asistencia.setIdEstudiante(resultado.getInt(COLUMNA_ID_ESTUDIANTE));
        asistencia.setDiaCubierto(resultado.getDate(COLUMNA_DIA_CUBIERTO).toLocalDate());
        asistencia.setHoraEntrada(resultado.getTime(COLUMNA_HORA_ENTRADA).toLocalTime());
        Time horaSalida = resultado.getTime(COLUMNA_HORA_SALIDA);
        if (horaSalida != null) {
            asistencia.setHoraSalida(horaSalida.toLocalTime());
        }
        asistencia.setExtemporanea(resultado.getBoolean(COLUMNA_EXTEMPORANEA));
        return asistencia;
    }

    private String obtenerMensajeError(SQLException excepcion) {
        String mensaje = MENSAJE_ERROR_CONEXION;

        if (excepcion.getErrorCode() == CODIGO_REGISTRO_DUPLICADO) {
            mensaje = MENSAJE_REGISTRO_DUPLICADO;
        }

        return mensaje;
    }
}