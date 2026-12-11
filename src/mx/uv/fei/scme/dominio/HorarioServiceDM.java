/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 11/12/2026
 * Descripción: Reglas de negocio para registrar un horario formado por varios días de la semana.
 */

package mx.uv.fei.scme.dominio;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mx.uv.fei.scme.dominio.contrato.IHorarioDAO;
import mx.uv.fei.scme.dominio.pojo.Horario;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.HorarioDAO;

public class HorarioServiceDM {

    private static final List<String> DIAS_VALIDOS = Arrays.asList(
            "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO");

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_SALIDA_NO_POSTERIOR =
            "La hora de salida debe ser posterior a la hora de entrada";
    private static final String MENSAJE_DIA_REPETIDO =
            "No puede registrar el mismo día más de una vez";
    private static final String MENSAJE_HORARIO_REGISTRADO =
            "El horario ha sido registrado exitosamente";

    private final IHorarioDAO horarioDAO;

    public HorarioServiceDM() {
        this(new HorarioDAO());
    }

    public HorarioServiceDM(IHorarioDAO horarioDAO) {
        if (horarioDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.horarioDAO = horarioDAO;
    }

    public OperacionResultado registrarHorario(List<Horario> diasHorario) throws DAOException {
        OperacionResultado resultado;

        if (!sonDiasValidos(diasHorario)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (haySalidaNoPosterior(diasHorario)) {
            resultado = new OperacionResultado(true, MENSAJE_SALIDA_NO_POSTERIOR);
        } else if (hayDiaRepetido(diasHorario)) {
            resultado = new OperacionResultado(true, MENSAJE_DIA_REPETIDO);
        } else {
            resultado = horarioDAO.registrarHorario(diasHorario);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_HORARIO_REGISTRADO);
            }
        }

        return resultado;
    }

    private boolean sonDiasValidos(List<Horario> diasHorario) {
        boolean validos = diasHorario != null && !diasHorario.isEmpty();

        for (int indice = 0; validos && indice < diasHorario.size(); indice++) {
            validos = esDiaValido(diasHorario.get(indice));
        }

        return validos;
    }

    private boolean esDiaValido(Horario dia) {
        return dia != null
                && DIAS_VALIDOS.contains(dia.getDiaSemana())
                && dia.getHoraEntrada() != null
                && dia.getHoraSalida() != null;
    }

    private boolean haySalidaNoPosterior(List<Horario> diasHorario) {
        boolean hayNoPosterior = false;

        for (Horario dia : diasHorario) {
            hayNoPosterior = hayNoPosterior
                    || !dia.getHoraSalida().isAfter(dia.getHoraEntrada());
        }

        return hayNoPosterior;
    }

    private boolean hayDiaRepetido(List<Horario> diasHorario) {
        Set<String> diasVistos = new HashSet<>();
        boolean repetido = false;

        for (Horario dia : diasHorario) {
            repetido = repetido || !diasVistos.add(dia.getDiaSemana());
        }

        return repetido;
    }
}