/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Consulta y guarda en la base de datos la información de las guardias.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IGuardiaDAO;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class GuardiaDAO implements IGuardiaDAO {

    private static final Logger LOGGER = Logger.getLogger(GuardiaDAO.class.getName());

    private static final String CONSULTA_ACTIVAS =
            "SELECT id_guardia, dia_cubierto, hora_entrada, hora_salida "
            + "FROM guardia WHERE fecha_eliminacion IS NULL "
            + "ORDER BY dia_cubierto, hora_entrada";
    private static final String CONSULTA_POR_ID =
            "SELECT id_guardia, dia_cubierto, hora_entrada, hora_salida "
            + "FROM guardia WHERE id_guardia = ? AND fecha_eliminacion IS NULL";
    private static final String CONSULTA_TRASLAPE =
            "SELECT id_guardia FROM guardia "
            + "WHERE fecha_eliminacion IS NULL AND dia_cubierto = ? "
            + "AND hora_entrada < ? AND hora_salida > ? AND id_guardia <> ?";
    private static final String INSERCION_GUARDIA =
            "INSERT INTO guardia (dia_cubierto, hora_entrada, hora_salida) VALUES (?, ?, ?)";
    private static final String ACTUALIZACION_GUARDIA =
            "UPDATE guardia SET dia_cubierto = ?, hora_entrada = ?, hora_salida = ? "
            + "WHERE id_guardia = ? AND fecha_eliminacion IS NULL";
    private static final String ELIMINACION_GUARDIA =
            "UPDATE guardia SET fecha_eliminacion = CURRENT_DATE "
            + "WHERE id_guardia = ? AND fecha_eliminacion IS NULL";

    private static final String COLUMNA_ID_GUARDIA = "id_guardia";
    private static final String COLUMNA_DIA_CUBIERTO = "dia_cubierto";
    private static final String COLUMNA_HORA_ENTRADA = "hora_entrada";
    private static final String COLUMNA_HORA_SALIDA = "hora_salida";

    private static final String MENSAJE_REGISTRO_ERROR_CONSULTA =
            "Error al consultar las guardias";
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al guardar la guardia";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Por favor, complete correctamente todos los campos obligatorios";

    @Override
    public List<Guardia> obtenerGuardiasActivas() throws DAOException {
        List<Guardia> guardias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_ACTIVAS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                guardias.add(convertirGuardia(resultado));
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return guardias;
    }

    @Override
    public Optional<Guardia> buscarPorId(int idGuardia) throws DAOException {
        validarIdentificador(idGuardia);

        Optional<Guardia> guardiaEncontrada = Optional.empty();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_POR_ID)) {
            sentencia.setInt(1, idGuardia);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    guardiaEncontrada = Optional.of(convertirGuardia(resultado));
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return guardiaEncontrada;
    }

    @Override
    public boolean existeTraslape(Guardia guardia) throws DAOException {
        validarDatos(guardia);

        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_TRASLAPE)) {
            sentencia.setDate(1, Date.valueOf(guardia.getDiaCubierto()));
            sentencia.setTime(2, Time.valueOf(guardia.getHoraSalida()));
            sentencia.setTime(3, Time.valueOf(guardia.getHoraEntrada()));
            sentencia.setInt(4, guardia.getIdGuardia());
            try (ResultSet resultado = sentencia.executeQuery()) {
                existe = resultado.next();
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return existe;
    }

    @Override
    public boolean registrarGuardia(Guardia guardia) throws DAOException {
        validarDatos(guardia);

        boolean registrada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(INSERCION_GUARDIA)) {
            asignarHorario(sentencia, guardia);
            registrada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return registrada;
    }

    @Override
    public boolean actualizarGuardia(Guardia guardia) throws DAOException {
        validarDatos(guardia);
        validarIdentificador(guardia.getIdGuardia());

        boolean actualizada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_GUARDIA)) {
            asignarHorario(sentencia, guardia);
            sentencia.setInt(4, guardia.getIdGuardia());
            actualizada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return actualizada;
    }

    @Override
    public boolean eliminarGuardia(int idGuardia) throws DAOException {
        validarIdentificador(idGuardia);

        boolean eliminada = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ELIMINACION_GUARDIA)) {
            sentencia.setInt(1, idGuardia);
            eliminada = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_REGISTRO_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return eliminada;
    }

    private void validarDatos(Guardia guardia) throws DAOException {
        if (guardia == null || guardia.getDiaCubierto() == null
                || guardia.getHoraEntrada() == null || guardia.getHoraSalida() == null) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }
    }

    private void validarIdentificador(int idGuardia) throws DAOException {
        if (idGuardia <= 0) {
            throw new DAOException(MENSAJE_DATOS_INCOMPLETOS);
        }
    }

    private void asignarHorario(PreparedStatement sentencia, Guardia guardia)
            throws SQLException {
        sentencia.setDate(1, Date.valueOf(guardia.getDiaCubierto()));
        sentencia.setTime(2, Time.valueOf(guardia.getHoraEntrada()));
        sentencia.setTime(3, Time.valueOf(guardia.getHoraSalida()));
    }

    private Guardia convertirGuardia(ResultSet resultado) throws SQLException {
        Guardia guardia = new Guardia();
        guardia.setIdGuardia(resultado.getInt(COLUMNA_ID_GUARDIA));
        guardia.setDiaCubierto(resultado.getDate(COLUMNA_DIA_CUBIERTO).toLocalDate());
        guardia.setHoraEntrada(resultado.getTime(COLUMNA_HORA_ENTRADA).toLocalTime());
        guardia.setHoraSalida(resultado.getTime(COLUMNA_HORA_SALIDA).toLocalTime());
        return guardia;
    }
}
