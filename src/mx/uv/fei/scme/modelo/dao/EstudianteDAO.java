/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Consulta y guarda en la base de datos la información de los estudiantes.
 */

package mx.uv.fei.scme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.ConexionBD;

public class EstudianteDAO implements IEstudianteDAO {

    private static final Logger LOGGER = Logger.getLogger(EstudianteDAO.class.getName());

    private static final String CONSULTA_DATO_REGISTRADO =
            "SELECT u.id_usuario FROM usuario u "
            + "LEFT JOIN estudiante e ON e.id_usuario = u.id_usuario "
            + "WHERE (e.matricula = ? OR u.correo = ? OR u.telefono = ?) "
            + "AND u.id_usuario <> ?";
    private static final String CONSULTA_PERIODO_RECIENTE =
            "SELECT id_periodo FROM periodo ORDER BY fechaFin DESC LIMIT 1";
    private static final String INSERCION_USUARIO =
            "INSERT INTO usuario (nombre, apellidos, correo, telefono) VALUES (?, ?, ?, ?)";
    private static final String INSERCION_ESTUDIANTE =
            "INSERT INTO estudiante (id_usuario, matricula, id_tutor, id_horario) "
            + "VALUES (?, ?, ?, ?)";
    private static final String INSERCION_PRACTICA =
            "INSERT INTO practica (id_estudiante, id_area, id_periodo) VALUES (?, ?, ?)";
    private static final String ACTUALIZACION_USUARIO =
            "UPDATE usuario SET nombre = ?, apellidos = ?, correo = ?, telefono = ? "
            + "WHERE id_usuario = ?";
    private static final String ACTUALIZACION_ESTUDIANTE =
            "UPDATE estudiante SET matricula = ?, fecha_inactivacion = ?, "
            + "id_tutor = ?, id_horario = ? WHERE id_usuario = ?";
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
    
    private static final String COLUMNA_ID_PERIODO = "id_periodo";
    private static final String COLUMNA_ID_USUARIO = "id_usuario";
    private static final String COLUMNA_NOMBRE = "nombre";
    private static final String COLUMNA_APELLIDOS = "apellidos";
    private static final String COLUMNA_MATRICULA = "matricula";

    private static final String MENSAJE_ERROR_CONSULTA =
            "Error al consultar los estudiantes";
    private static final String MENSAJE_ERROR_GUARDADO =
            "Error al guardar el estudiante";
    private static final String MENSAJE_ERROR_REVERSION =
            "Error al revertir el registro del estudiante";
    private static final String MENSAJE_SIN_IDENTIFICADOR =
            "No se obtuvo el identificador del usuario";
    private static final String MENSAJE_ERROR_CONEXION =
            "Error de conexión con la base de datos";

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
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return existe;
    }

    @Override
    public boolean registrarEstudiante(Estudiante estudiante) throws DAOException {
        boolean registrado = false;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idUsuario = insertarUsuario(conexion, estudiante);
                estudiante.setIdUsuario(idUsuario);
                insertarEstudiante(conexion, estudiante);
                insertarPracticaInicial(conexion, estudiante);
                conexion.commit();
                registrado = true;
            } catch (SQLException excepcion) {
                revertirCambios(conexion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return registrado;
    }

    @Override
    public boolean actualizarEstudiante(Estudiante estudiante) throws DAOException {
        boolean actualizado = false;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                boolean usuarioActualizado = actualizarUsuario(conexion, estudiante);
                boolean estudianteActualizado = actualizarDatosEstudiante(conexion, estudiante);
                actualizado = usuarioActualizado && estudianteActualizado;
                if (actualizado) {
                    conexion.commit();
                } else {
                    conexion.rollback();
                }
            } catch (SQLException excepcion) {
                revertirCambios(conexion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_GUARDADO, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return actualizado;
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
        String patron = "%" + escaparComodines(criterio.trim()) + "%";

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
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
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
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_CONSULTA, excepcion);
            throw new DAOException(MENSAJE_ERROR_CONEXION, excepcion);
        }

        return estudiantes;
    }

    // Evita que los símbolos escritos por el usuario funcionen como comodines.
    private String escaparComodines(String texto) {
        return texto.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private Estudiante convertirEstudiante(ResultSet resultado) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdUsuario(resultado.getInt(COLUMNA_ID_USUARIO));
        estudiante.setNombre(resultado.getString(COLUMNA_NOMBRE));
        estudiante.setApellidos(resultado.getString(COLUMNA_APELLIDOS));
        estudiante.setMatricula(resultado.getString(COLUMNA_MATRICULA));
        return estudiante;
    }

    private int insertarUsuario(Connection conexion, Estudiante estudiante)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                INSERCION_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, estudiante.getNombre().trim());
            sentencia.setString(2, estudiante.getApellidos().trim());
            sentencia.setString(3, estudiante.getCorreo().trim());
            sentencia.setString(4, estudiante.getTelefono().trim());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
        }
        throw new SQLException(MENSAJE_SIN_IDENTIFICADOR);
    }

    private void insertarEstudiante(Connection conexion, Estudiante estudiante)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(INSERCION_ESTUDIANTE)) {
            sentencia.setInt(1, estudiante.getIdUsuario());
            sentencia.setString(2, estudiante.getMatricula().trim());
            asignarEnteroOpcional(sentencia, 3, estudiante.getIdTutor());
            asignarEnteroOpcional(sentencia, 4, estudiante.getIdHorario());
            sentencia.executeUpdate();
        }
    }

    private void insertarPracticaInicial(Connection conexion, Estudiante estudiante)
            throws SQLException {
        if (estudiante.getIdArea() == null || estudiante.getIdArea() <= 0) {
            return;
        }
        Integer idPeriodo = obtenerPeriodoReciente(conexion);
        if (idPeriodo == null) {
            return;
        }
        try (PreparedStatement sentencia =
                conexion.prepareStatement(INSERCION_PRACTICA)) {
            sentencia.setInt(1, estudiante.getIdUsuario());
            sentencia.setInt(2, estudiante.getIdArea());
            sentencia.setInt(3, idPeriodo);
            sentencia.executeUpdate();
        }
    }

    private Integer obtenerPeriodoReciente(Connection conexion) throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_PERIODO_RECIENTE);
                ResultSet resultado = sentencia.executeQuery()) {
            if (resultado.next()) {
                return resultado.getInt(COLUMNA_ID_PERIODO);
            }
        }
        return null;
    }

    private boolean actualizarUsuario(Connection conexion, Estudiante estudiante)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(ACTUALIZACION_USUARIO)) {
            sentencia.setString(1, estudiante.getNombre().trim());
            sentencia.setString(2, estudiante.getApellidos().trim());
            sentencia.setString(3, estudiante.getCorreo().trim());
            sentencia.setString(4, estudiante.getTelefono().trim());
            sentencia.setInt(5, estudiante.getIdUsuario());
            return sentencia.executeUpdate() > 0;
        }
    }

    private boolean actualizarDatosEstudiante(Connection conexion, Estudiante estudiante)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(ACTUALIZACION_ESTUDIANTE)) {
            sentencia.setString(1, estudiante.getMatricula().trim());
            if (estudiante.getFechaInactivacion() == null) {
                sentencia.setNull(2, Types.DATE);
            } else {
                sentencia.setDate(2, Date.valueOf(estudiante.getFechaInactivacion()));
            }
            asignarEnteroOpcional(sentencia, 3, estudiante.getIdTutor());
            asignarEnteroOpcional(sentencia, 4, estudiante.getIdHorario());
            sentencia.setInt(5, estudiante.getIdUsuario());
            return sentencia.executeUpdate() > 0;
        }
    }

    private void asignarEnteroOpcional(PreparedStatement sentencia, int indice, Integer valor)
            throws SQLException {
        if (valor == null || valor <= 0) {
            sentencia.setNull(indice, Types.INTEGER);
        } else {
            sentencia.setInt(indice, valor);
        }
    }

    private void revertirCambios(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, MENSAJE_ERROR_REVERSION, excepcion);
        }
    }
}
