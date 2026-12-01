/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Guarda en la base de datos los horarios de los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IHorarioDAO;
import mx.uv.fei.scme.dominio.pojo.Horario;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class HorarioDAO implements IHorarioDAO {

    private static final Logger LOGGER = Logger.getLogger(HorarioDAO.class.getName());

    private static final String INSERCION_HORARIO =
            "INSERT INTO horario (turno, hora_entrada, hora_salida) VALUES (?, ?, ?)";
    private static final String ASIGNACION_HORARIO =
            "UPDATE estudiante SET id_horario = ? WHERE id_usuario = ? "
            + "AND id_horario IS NULL AND fecha_inactivacion IS NULL";

    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al registrar el horario";
    private static final String MENSAJE_REGISTRO_ERROR_REVERSION =
            "Error al revertir el registro del horario";
    private static final String MENSAJE_SIN_IDENTIFICADOR =
            "No se obtuvo el identificador del horario";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Por favor, complete correctamente todos los campos obligatorios";

    @Override
    public boolean registrarHorario(Horario horario, int idEstudiante) throws DAOException {
        validarHorario(horario);

        boolean registrado = false;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            // El horario solo se guarda si se puede asignar al estudiante.
            conexion.setAutoCommit(false);
            try {
                int idHorario = insertarHorario(conexion, horario);
                if (asignarHorario(conexion, idHorario, idEstudiante)) {
                    conexion.commit();
                    horario.setIdHorario(idHorario);
                    registrado = true;
                } else {
                    conexion.rollback();
                }
            } catch (SQLException excepcion) {
                revertirCambios(conexion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return registrado;
    }

    private void validarHorario(Horario horario) throws DAOException {
        if (horario == null || horario.getTurno() == null
                || horario.getHoraEntrada() == null || horario.getHoraSalida() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }
    }

    private int insertarHorario(Connection conexion, Horario horario) throws SQLException {
        int idHorario;

        try (PreparedStatement sentencia = conexion.prepareStatement(
                INSERCION_HORARIO, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, horario.getTurno().name());
            sentencia.setTime(2, Time.valueOf(horario.getHoraEntrada()));
            sentencia.setTime(3, Time.valueOf(horario.getHoraSalida()));
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException(MENSAJE_SIN_IDENTIFICADOR);
                }
                idHorario = claves.getInt(1);
            }
        }

        return idHorario;
    }

    private boolean asignarHorario(Connection conexion, int idHorario, int idEstudiante)
            throws SQLException {
        boolean asignado;

        try (PreparedStatement sentencia = conexion.prepareStatement(ASIGNACION_HORARIO)) {
            sentencia.setInt(1, idHorario);
            sentencia.setInt(2, idEstudiante);
            asignado = sentencia.executeUpdate() > 0;
        }

        return asignado;
    }

    private void revertirCambios(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_REVERSION, excepcion);
        }
    }
}
