/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Guarda en la base de datos los horarios de los estudiantes junto con el detalle
 * de sus días de la semana y rangos horas.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IHorarioDAO;
import mx.uv.fei.scme.dominio.pojo.Horario;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class HorarioDAO implements IHorarioDAO {

    private static final Logger LOGGER = Logger.getLogger(HorarioDAO.class.getName());
    
    private static final String LLAMADA_REGISTRAR_HORARIO =
            "{CALL sp_registrar_horario(?, ?)}";    
    
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al registrar el horario";
    private static final String MENSAJE_HORARIO_REGISTRADO =
            "El horario ha sido registrado exitosamente";
   
    @Override
    public OperacionResultado registrarHorario(List<Horario> diasHorario) throws DAOException {
        
        OperacionResultado resultado;
        
        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia = conexion.prepareCall(LLAMADA_REGISTRAR_HORARIO)) {
            if (diasHorario == null) {
                sentencia.setNull(1, Types.VARCHAR);
            } else {
                sentencia.setString(1, construirJsonDias(diasHorario));
            }
            sentencia.registerOutParameter(2, Types.INTEGER);

            sentencia.execute();
            int idHorarioGenerado = sentencia.getInt(2);
            for (Horario dia : diasHorario) {
                dia.setIdHorario(idHorarioGenerado);
            }
            resultado = new OperacionResultado(false, MENSAJE_HORARIO_REGISTRADO);
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
        }
        
        return resultado;
    }
    
    private String construirJsonDias(List<Horario> diasHorario) {
        StringBuilder json = new StringBuilder("[");
        for (int indice = 0; indice < diasHorario.size(); indice++) {
            Horario dia = diasHorario.get(indice);
            if (indice > 0) {
                json.append(",");
            }
            json.append("{\"dia\":\"")
                    .append(dia.getDiaSemana())
                    .append("\",\"horaEntrada\":\"")
                    .append(Time.valueOf(dia.getHoraEntrada()))
                    .append("\",\"horaSalida\":\"")
                    .append(Time.valueOf(dia.getHoraSalida()))
                    .append("\"}");
        }
        json.append("]");
        return json.toString();
    }
}
