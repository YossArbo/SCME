/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Consulta y guarda las guardias asignadas a los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IAsignacionGuardiaDAO;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class AsignacionGuardiaDAO implements IAsignacionGuardiaDAO {

    private static final Logger LOGGER =
            Logger.getLogger(AsignacionGuardiaDAO.class.getName());

    private static final String CONSULTA_TOTAL_ASIGNADAS =
            "SELECT COUNT(*) AS total FROM estudiante_guardia eg "
            + "INNER JOIN guardia g ON g.id_guardia = eg.id_guardia "
            + "WHERE eg.id_estudiante = ? AND g.fecha_eliminacion IS NULL";
    private static final String LLAMADA_ASIGNAR_GUARDIA =
            "{CALL sp_asignar_guardia(?, ?)}";

    private static final String COLUMNA_TOTAL = "total";

    private static final String MENSAJE_REGISTRO_ERROR_CONSULTA =
            "Error al consultar las guardias asignadas";
    private static final String MENSAJE_REGISTRO_ERROR_GUARDADO =
            "Error al asignar la guardia";
     private static final String MENSAJE_GUARDIA_ASIGNADA =
            "La guardia ha sido asignada exitosamente";

    @Override
    public int contarGuardiasAsignadas(int idEstudiante) throws DAOException {
        
        int total = 0;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_TOTAL_ASIGNADAS)) {
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    total = resultado.getInt(COLUMNA_TOTAL);
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_CONSULTA);
        }

        return total;
    }

    @Override
    public OperacionResultado asignarGuardia(List<Integer> idsEstudiantes, int idGuardia)
            throws DAOException {
        
        OperacionResultado  resultado;
        
        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia = conexion.prepareCall(LLAMADA_ASIGNAR_GUARDIA)) {
            if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
                sentencia.setNull(1, Types.VARCHAR);
            } else {
                sentencia.setString(1, idsEstudiantes.toString());
            }
            sentencia.setInt(2, idGuardia);
            
            sentencia.execute();
            resultado = new OperacionResultado(false, MENSAJE_GUARDIA_ASIGNADA);
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MENSAJE_REGISTRO_ERROR_GUARDADO);
        }
        return resultado;
    }

}