/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Reglas de negocio para registrar la asistencia extemporánea de un estudiante.
 */

package mx.uv.fei.scme.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import mx.uv.fei.scme.dominio.contrato.IAsistenciaDAO;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class AsistenciaServiceDM {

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
    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";

    private final IAsistenciaDAO asistenciaDAO;
    private final IEstudianteDAO estudianteDAO;

    public AsistenciaServiceDM(IAsistenciaDAO asistenciaDAO, IEstudianteDAO estudianteDAO) {
        if (asistenciaDAO == null || estudianteDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.asistenciaDAO = asistenciaDAO;
        this.estudianteDAO = estudianteDAO;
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
                resultado = registrarSalida(existente.get(), hora);
            }
        }

        return resultado;
    }

    private OperacionResultado registrarSalida(Asistencia asistencia, LocalTime hora)
            throws DAOException {
        OperacionResultado resultado;

        if (asistencia.getHoraSalida() != null) {
            resultado = new OperacionResultado(true, MENSAJE_SALIDA_EXISTENTE);
        } else if (!hora.isAfter(asistencia.getHoraEntrada())) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else {
            asistencia.setHoraSalida(hora);
            asistencia.setExtemporanea(true);
            resultado = confirmarRegistro(asistenciaDAO.registrarSalida(asistencia));
        }

        return resultado;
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
}
