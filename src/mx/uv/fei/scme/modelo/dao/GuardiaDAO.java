/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 06/12/2026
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
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IGuardiaDAO;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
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
    private static final String MENSAJE_GUARDIA_REGISTRADA =
           "La guardia ha sido registrada exitosamente";
    private static final String MENSAJE_GUARDIA_ACTUALIZADA =
            "Los datos de la guardia han sido actualizados exitosamente";
    private static final String MENSAJE_GUARDIA_ELIMINADA =
            "Guardia eliminada exitosamente";
    private static final String MENSAJE_GUARDIA_NO_REGISTRADA =
            "No fue posible registrar la guardia";
    private static final String MENSAJE_GUARDIA_NO_ENCONTRADA =
            "No se encontró la guardia activa indicada";
    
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
             throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_CONSULTA);
        }

        return guardias;
    }

    @Override
    public Optional<Guardia> buscarPorId(int idGuardia) throws DAOException {
        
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
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_CONSULTA);
        }

        return guardiaEncontrada;
    }

    @Override
    public OperacionResultado registrarGuardia(Guardia guardia) throws DAOException {
        
        OperacionResultado resultado;
        
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(INSERCION_GUARDIA)) {
            asignarHorario(sentencia, guardia);
            if (sentencia.executeUpdate() > 0) {
                resultado = new OperacionResultado(false, MENSAJE_GUARDIA_REGISTRADA);
            } else {
                resultado = new OperacionResultado(true, MENSAJE_GUARDIA_NO_REGISTRADA);
            }
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
        }
        return resultado;
    }

    @Override
    public OperacionResultado actualizarGuardia(Guardia guardia) throws DAOException {
        
        OperacionResultado resultado;
        
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ACTUALIZACION_GUARDIA)) {
            asignarHorario(sentencia, guardia);
            sentencia.setInt(4, guardia.getIdGuardia());
           if (sentencia.executeUpdate() > 0) {
               resultado = new OperacionResultado(false, MENSAJE_GUARDIA_ACTUALIZADA); 
           } else {
               resultado = new OperacionResultado(true, MENSAJE_GUARDIA_NO_ENCONTRADA);
           }
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
        }
        return resultado;
    }

    @Override
    public OperacionResultado eliminarGuardia(int idGuardia) throws DAOException {
        
        OperacionResultado resultado;
        
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(ELIMINACION_GUARDIA)) {
            sentencia.setInt(1, idGuardia);
            if (sentencia.executeUpdate() > 0) {
                resultado = new OperacionResultado(false, MENSAJE_GUARDIA_ELIMINADA);
            } else {
                resultado = new OperacionResultado(true, MENSAJE_GUARDIA_NO_ENCONTRADA);
            }
        } catch (SQLException excepcion) {
             resultado =  ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
        }
        return resultado;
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
