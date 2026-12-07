/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Consulta y guarda en la base de datos la información de los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;
import mx.uv.fei.scme.utilidad.Utilidades;

public class EstudianteDAO implements IEstudianteDAO {

    private static final Logger LOGGER = Logger.getLogger(EstudianteDAO.class.getName());

    private static final String CONSULTA_DATO_REGISTRADO =
            "SELECT u.id_usuario FROM usuario u "
            + "LEFT JOIN estudiante e ON e.id_usuario = u.id_usuario "
            + "WHERE (e.matricula = ? OR u.correo = ? OR u.telefono = ?) "
            + "AND u.id_usuario <> ?";
    private static final String CONSULTA_ACTIVOS =
            "SELECT u.id_usuario, u.nombre, u.apellidos, e.matricula "
            + "FROM estudiante e "
            + "INNER JOIN usuario u ON u.id_usuario = e.id_usuario "
            + "WHERE e.fecha_inactivacion IS NULL "
            + "ORDER BY u.apellidos, u.nombre";
    private static final String CONSULTA_SIN_HORARIO =
            "SELECT u.id_usuario, u.nombre, u.apellidos, e.matricula "
            + "FROM estudiante e "
            + "INNER JOIN usuario u ON u.id_usuario = e.id_usuario "
            + "WHERE e.fecha_inactivacion IS NULL AND e.id_horario IS NULL "
            + "ORDER BY u.apellidos, u.nombre";
    private static final String CONSULTA_POR_CRITERIO =
            "SELECT u.id_usuario, u.nombre, u.apellidos, e.matricula "
            + "FROM estudiante e "
            + "INNER JOIN usuario u ON u.id_usuario = e.id_usuario "
            + "WHERE e.fecha_inactivacion IS NULL AND (e.matricula LIKE ? "
            + "OR CONCAT(u.nombre, ' ', u.apellidos) LIKE ?) "
            + "ORDER BY u.apellidos, u.nombre";
    private static final String LLAMADA_REGISTRAR_ESTUDIANTE =
            "{CALL sp_registrar_estudiante(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String LLAMADA_ACTUALIZAR_ESTUDIANTE =
            "{CALL sp_actualizar_estudiante(?, ?, ?, ?, ?, ?, ?, ?, ?)}";

    private static final String ENTIDAD = "estudiante";
    private static final String ENTIDAD_CONSULTA = "los estudiantes";

    @Override
    public boolean existeDatoRegistrado(Estudiante estudiante) throws DAOException {
        boolean existe = false;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_DATO_REGISTRADO)) {
            sentencia.setString(1, estudiante.getMatricula().trim());
            sentencia.setString(2, estudiante.getCorreo().trim());
            sentencia.setString(3, estudiante.getTelefono().trim());
            sentencia.setInt(4, estudiante.getIdUsuario());
            try (ResultSet resultado = sentencia.executeQuery()) {
                existe = resultado.next();
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return existe;
    }

    @Override
    public OperacionResultado registrarEstudiante(Estudiante estudiante) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia =
                        conexion.prepareCall(LLAMADA_REGISTRAR_ESTUDIANTE)) {
            sentencia.setString(1, estudiante.getNombre().trim());
            sentencia.setString(2, estudiante.getApellidos().trim());
            sentencia.setString(3, estudiante.getCorreo().trim());
            sentencia.setString(4, estudiante.getTelefono().trim());
            sentencia.setString(5, estudiante.getMatricula().trim());
            Utilidades.asignarEnteroOpcional(sentencia, 6, estudiante.getIdTutor());
            Utilidades.asignarEnteroOpcional(sentencia, 7, estudiante.getIdHorario());
            Utilidades.asignarEnteroOpcional(sentencia, 8, estudiante.getIdArea());
            sentencia.registerOutParameter(9, Types.INTEGER);

            sentencia.execute();
            estudiante.setIdUsuario(sentencia.getInt(9));
            resultado = new OperacionResultado(false, MensajesDAO.mensajeRegistrado(ENTIDAD));
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return resultado;
    }

    @Override
    public OperacionResultado actualizarEstudiante(Estudiante estudiante) throws DAOException {
        OperacionResultado resultado;

        try (Connection conexion = ConexionBD.obtenerConexion();
                CallableStatement sentencia =
                        conexion.prepareCall(LLAMADA_ACTUALIZAR_ESTUDIANTE)) {
            sentencia.setInt(1, estudiante.getIdUsuario());
            sentencia.setString(2, estudiante.getNombre().trim());
            sentencia.setString(3, estudiante.getApellidos().trim());
            sentencia.setString(4, estudiante.getCorreo().trim());
            sentencia.setString(5, estudiante.getTelefono().trim());
            sentencia.setString(6, estudiante.getMatricula().trim());
            if (estudiante.getFechaInactivacion() == null) {
                sentencia.setNull(7, Types.DATE);
            } else {
                sentencia.setDate(7, Date.valueOf(estudiante.getFechaInactivacion()));
            }
            Utilidades.asignarEnteroOpcional(sentencia, 8, estudiante.getIdTutor());
            Utilidades.asignarEnteroOpcional(sentencia, 9, estudiante.getIdHorario());

            sentencia.execute();
            resultado = new OperacionResultado(false, MensajesDAO.mensajeActualizado(ENTIDAD));
        } catch (SQLException excepcion) {
            resultado = ManejadorErrorDAO.manejarErrorEscritura(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorGuardado(ENTIDAD));
        }

        return resultado;
    }

    @Override
    public List<Estudiante> obtenerEstudiantesActivos() throws DAOException {
        return consultarEstudiantes(CONSULTA_ACTIVOS);
    }

    @Override
    public List<Estudiante> obtenerEstudiantesSinHorario() throws DAOException {
        return consultarEstudiantes(CONSULTA_SIN_HORARIO);
    }

    @Override
    public List<Estudiante> buscarPorMatriculaONombre(String criterio) throws DAOException {
        List<Estudiante> estudiantes = new ArrayList<>();
        String patron = "%" + Utilidades.escaparComodines(criterio.trim()) + "%";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTA_POR_CRITERIO)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    estudiantes.add(convertirEstudiante(resultado));
                }
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return estudiantes;
    }

    private List<Estudiante> consultarEstudiantes(String consulta) throws DAOException {
        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                estudiantes.add(convertirEstudiante(resultado));
            }
        } catch (SQLException excepcion) {
            throw ManejadorErrorDAO.crearErrorConsulta(
                    excepcion, LOGGER, MensajesDAO.mensajeErrorConsulta(ENTIDAD_CONSULTA));
        }

        return estudiantes;
    }

    private Estudiante convertirEstudiante(ResultSet resultado) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdUsuario(resultado.getInt("id_usuario"));
        estudiante.setNombre(resultado.getString("nombre"));
        estudiante.setApellidos(resultado.getString("apellidos"));
        estudiante.setMatricula(resultado.getString("matricula"));
        return estudiante;
    }
}
