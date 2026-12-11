/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 11/12/2026
 * Descripción: Reglas de negocio para consultar y registrar asistencias diarias y extemporáneas.
 */

package mx.uv.fei.scme.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import mx.uv.fei.scme.dominio.contrato.IAsistenciaDAO;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AsistenciaDAO;
import mx.uv.fei.scme.modelo.dao.EstudianteDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class AsistenciaServiceDM {

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_ASISTENCIA_REGISTRADA =
            "La asistencia extemporánea ha sido registrada exitosamente";
    private static final String MENSAJE_ENTRADA_EXISTENTE =
            "El estudiante ya tiene una asistencia registrada en ese día";
    private static final String MENSAJE_SALIDA_SIN_ENTRADA =
            "No se puede registrar la salida porque el estudiante no tiene una entrada "
            + "registrada en ese día";
    private static final String MENSAJE_SALIDA_EXISTENTE =
            "El estudiante ya tiene una salida registrada en ese día";
    private static final String MENSAJE_SALIDA_NO_POSTERIOR =
            "La hora de salida debe ser posterior a la hora de entrada";
    private static final String MENSAJE_SELECCIONE_ESTUDIANTE =
            "Seleccione un estudiante para continuar";
    private static final String MENSAJE_SIN_ENTRADA_ABIERTA =
            "No existe una entrada abierta para registrar la salida";
    private static final String MENSAJE_ENTRADA_GUARDADA =
            "Se ha registrado la hora de entrada a las ";
    private static final String MENSAJE_SALIDA_GUARDADA =
            "Se ha registrado la hora de salida a las ";
    private static final String MENSAJE_RECORDATORIO_SALIDA =
            "Recuerde registrar su hora de salida";
    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";

    public enum EstadoAsistenciaInicio {
        ENTRADA_REGISTRADA,
        PENDIENTE_SALIDA,
        COMPLETA
    }

    public static final class ResultadoInicioAsistencia {
        private final EstadoAsistenciaInicio estado;
        private final String mensaje;

        public ResultadoInicioAsistencia(EstadoAsistenciaInicio estado, String mensaje) {
            this.estado = estado;
            this.mensaje = mensaje;
        }

        public EstadoAsistenciaInicio getEstado() {
            return estado;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

    private final IAsistenciaDAO asistenciaDAO;
    private final IEstudianteDAO estudianteDAO;

    public AsistenciaServiceDM() {
        this(new AsistenciaDAO(), new EstudianteDAO());
    }

    public AsistenciaServiceDM(IAsistenciaDAO asistenciaDAO, IEstudianteDAO estudianteDAO) {
        if (asistenciaDAO == null || estudianteDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.asistenciaDAO = asistenciaDAO;
        this.estudianteDAO = estudianteDAO;
    }

    public List<Estudiante> obtenerEstudiantesActivos() throws DAOException {
        return estudianteDAO.obtenerEstudiantesActivos();
    }

    public Optional<Asistencia> consultarAsistenciaHoy(int idEstudiante) throws DAOException {
        if (!Utilidades.esEnteroPositivo(idEstudiante)) {
            return Optional.empty();
        }
        return asistenciaDAO.buscarPorEstudianteYDia(idEstudiante, LocalDate.now());
    }

    public OperacionResultado registrarEntrada(Estudiante estudiante, LocalTime horaEntrada,
            boolean extemporanea) throws DAOException {
        
        OperacionResultado resultado;

        if (estudiante == null || !Utilidades.esEnteroPositivo(estudiante.getIdUsuario())) {
            resultado = new OperacionResultado(true, MENSAJE_SELECCIONE_ESTUDIANTE);
        } else if (horaEntrada == null) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (consultarAsistenciaHoy(estudiante.getIdUsuario()).isPresent()) {
            resultado = new OperacionResultado(true, MENSAJE_ENTRADA_EXISTENTE);
        } else {
            Asistencia asistencia = new Asistencia();
            asistencia.setIdEstudiante(estudiante.getIdUsuario());
            asistencia.setDiaCubierto(LocalDate.now());
            asistencia.setHoraEntrada(horaEntrada);
            asistencia.setExtemporanea(extemporanea);

            resultado = asistenciaDAO.registrarEntrada(asistencia);
            if (!resultado.isError()) {
                resultado = new OperacionResultado(
                        false, MENSAJE_ENTRADA_GUARDADA + horaEntrada.format(FORMATO_HORA));
            }
        }

        return resultado;
    }

    public OperacionResultado registrarSalida(Asistencia asistencia, LocalTime horaSalida,
            boolean extemporanea) throws DAOException {
        
        OperacionResultado resultado;

        if (asistencia == null || asistencia.getHoraSalida() != null) {
            resultado = new OperacionResultado(true, MENSAJE_SIN_ENTRADA_ABIERTA);
        } else if (horaSalida == null || asistencia.getHoraEntrada() == null) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (!horaSalida.isAfter(asistencia.getHoraEntrada())) {
            resultado = new OperacionResultado(true, MENSAJE_SALIDA_NO_POSTERIOR);
        } else {
            Asistencia registroSalida =
                    crearCopiaParaSalida(asistencia, horaSalida, extemporanea);
            resultado = asistenciaDAO.registrarSalida(registroSalida);
            if (!resultado.isError()) {
                resultado = new OperacionResultado(
                        false, MENSAJE_SALIDA_GUARDADA + horaSalida.format(FORMATO_HORA));
            }
        }

        return resultado;
    }

    public List<Estudiante> buscarEstudiantes(String criterio) throws DAOException {
        
        List<Estudiante> estudiantes;

        if (Utilidades.esTextoVacio(criterio)) {
            estudiantes = estudianteDAO.obtenerEstudiantesActivos();
        } else {
            estudiantes = estudianteDAO.buscarPorMatriculaONombre(criterio.trim());
        }

        return estudiantes;
    }

    public OperacionResultado registrarEntradaExtemporanea(int idEstudiante, LocalDate dia,
            LocalTime hora) throws DAOException {
        OperacionResultado resultado;

        if (!sonDatosValidos(idEstudiante, dia, hora)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (asistenciaDAO.buscarPorEstudianteYDia(idEstudiante, dia).isPresent()) {
            resultado = new OperacionResultado(true, MENSAJE_ENTRADA_EXISTENTE);
        } else {
            Asistencia asistencia = new Asistencia();
            asistencia.setIdEstudiante(idEstudiante);
            asistencia.setDiaCubierto(dia);
            asistencia.setHoraEntrada(hora);
            asistencia.setExtemporanea(true);
            resultado = confirmarRegistro(asistenciaDAO.registrarEntrada(asistencia));
        }

        return resultado;
    }

    public OperacionResultado registrarSalidaExtemporanea(int idEstudiante, LocalDate dia,
            LocalTime hora) throws DAOException {
        
        OperacionResultado resultado;

        if (!sonDatosValidos(idEstudiante, dia, hora)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else {
            Optional<Asistencia> existente =
                    asistenciaDAO.buscarPorEstudianteYDia(idEstudiante, dia);
            if (!existente.isPresent()) {
                resultado = new OperacionResultado(true, MENSAJE_SALIDA_SIN_ENTRADA);
            } else {
                resultado = guardarSalidaExtemporanea(existente.get(), hora);
            }
        }

        return resultado;
    }

    private OperacionResultado guardarSalidaExtemporanea(Asistencia asistencia, LocalTime hora)
            throws DAOException {
        OperacionResultado resultado;

        if (asistencia.getHoraSalida() != null) {
            resultado = new OperacionResultado(true, MENSAJE_SALIDA_EXISTENTE);
        } else if (!hora.isAfter(asistencia.getHoraEntrada())) {
            resultado = new OperacionResultado(true, MENSAJE_SALIDA_NO_POSTERIOR);
        } else {
            asistencia.setHoraSalida(hora);
            asistencia.setExtemporanea(true);
            resultado = confirmarRegistro(asistenciaDAO.registrarSalida(asistencia));
        }

        return resultado;
    }
    
    private Asistencia crearCopiaParaSalida(Asistencia origen, LocalTime horaSalida,
            boolean extemporanea) {
        Asistencia copia = new Asistencia();
        copia.setIdAsistencia(origen.getIdAsistencia());
        copia.setIdEstudiante(origen.getIdEstudiante());
        copia.setDiaCubierto(origen.getDiaCubierto());
        copia.setHoraEntrada(origen.getHoraEntrada());
        copia.setHoraSalida(horaSalida);
        copia.setExtemporanea(extemporanea);
        return copia;
    }

    private OperacionResultado confirmarRegistro(OperacionResultado resultado) {
        if (!resultado.isError()) {
            resultado.setMensaje(MENSAJE_ASISTENCIA_REGISTRADA);
        }

        return resultado;
    }

    // El día no puede ser futuro y, si es hoy, la hora no puede ser posterior a la actual.
    private boolean sonDatosValidos(int idEstudiante, LocalDate dia, LocalTime hora) {
        boolean sonValidos = Utilidades.esEnteroPositivo(idEstudiante)
                && dia != null && hora != null && !dia.isAfter(LocalDate.now());

        if (sonValidos && dia.isEqual(LocalDate.now())) {
            sonValidos = !hora.isAfter(LocalTime.now());
        }

        return sonValidos;
    }

    public ResultadoInicioAsistencia evaluarAsistenciaAutomatica(Estudiante estudiante,
            LocalTime horaActual) throws DAOException {
        if (estudiante == null || !Utilidades.esEnteroPositivo(estudiante.getIdUsuario())) {
            throw new IllegalArgumentException(MENSAJE_SELECCIONE_ESTUDIANTE);
        }

        Optional<Asistencia> asistenciaHoy = consultarAsistenciaHoy(estudiante.getIdUsuario());
        if (!asistenciaHoy.isPresent()) {
            OperacionResultado resultado = registrarEntrada(estudiante, horaActual, false);
            return new ResultadoInicioAsistencia(
                    EstadoAsistenciaInicio.ENTRADA_REGISTRADA, resultado.getMensaje());
        }

        if (asistenciaHoy.get().getHoraSalida() == null) {
            return new ResultadoInicioAsistencia(
                    EstadoAsistenciaInicio.PENDIENTE_SALIDA, MENSAJE_RECORDATORIO_SALIDA);
        }

        return new ResultadoInicioAsistencia(EstadoAsistenciaInicio.COMPLETA, "");
    }

    public OperacionResultado registrarSalidaHoy(Estudiante estudiante, LocalTime horaSalida)
            throws DAOException {
        if (estudiante == null || !Utilidades.esEnteroPositivo(estudiante.getIdUsuario())) {
            return new OperacionResultado(true, MENSAJE_SELECCIONE_ESTUDIANTE);
        }

        Optional<Asistencia> asistenciaHoy = consultarAsistenciaHoy(estudiante.getIdUsuario());
        return registrarSalida(asistenciaHoy.orElse(null), horaSalida, false);
    }
}
