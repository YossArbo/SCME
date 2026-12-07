/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta en la base de datos los periodos escolares registrados.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IPeriodoDAO;
import mx.uv.fei.scme.dominio.pojo.Periodo;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class PeriodoDAO implements IPeriodoDAO {

    private static final Logger LOGGER = Logger.getLogger(PeriodoDAO.class.getName());

    private static final String CONSULTA_PERIODOS =
            "SELECT id_periodo, nombre, fecha_inicio, fecha_fin FROM periodo "
            + "ORDER BY fecha_fin DESC, fecha_inicio DESC, id_periodo DESC";

    private static final String ENTIDAD_CONSULTA = "los periodos escolares";

    @Override
    public List<Periodo> obtenerPeriodos() throws DAOException {
        List<Periodo> periodos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTA_PERIODOS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                periodos.add(convertirPeriodo(resultado));
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return periodos;
    }

    private Periodo convertirPeriodo(ResultSet resultado) throws SQLException {
        Periodo periodo = new Periodo();
        periodo.setIdPeriodo(resultado.getInt("id_periodo"));
        periodo.setNombre(resultado.getString("nombre"));
        periodo.setFechaInicio(resultado.getDate("fecha_inicio").toLocalDate());
        periodo.setFechaFin(resultado.getDate("fecha_fin").toLocalDate());
        return periodo;
    }
}
