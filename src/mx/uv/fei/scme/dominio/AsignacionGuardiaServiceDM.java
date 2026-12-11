/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Reglas de negocio para asignar una guardia a uno o varios estudiantes.
 */

package mx.uv.fei.scme.dominio;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import mx.uv.fei.scme.dominio.contrato.IAsignacionGuardiaDAO;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.contrato.IGuardiaDAO;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AsignacionGuardiaDAO;
import mx.uv.fei.scme.modelo.dao.EstudianteDAO;
import mx.uv.fei.scme.modelo.dao.GuardiaDAO;

public class AsignacionGuardiaServiceDM {

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_SELECCION_INVALIDA =
            "Por favor, seleccione al menos un estudiante y una guardia para continuar";
    private static final String MENSAJE_GUARDIA_ASIGNADA =
            "La guardia ha sido asignada exitosamente";

    private final IAsignacionGuardiaDAO asignacionGuardiaDAO;
    private final IEstudianteDAO estudianteDAO;
    private final IGuardiaDAO guardiaDAO;

    public AsignacionGuardiaServiceDM() {
        this(new AsignacionGuardiaDAO(), new EstudianteDAO(), new GuardiaDAO());
    }

    public AsignacionGuardiaServiceDM(IAsignacionGuardiaDAO asignacionGuardiaDAO,
            IEstudianteDAO estudianteDAO, IGuardiaDAO guardiaDAO) {
        if (asignacionGuardiaDAO == null || estudianteDAO == null || guardiaDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.asignacionGuardiaDAO = asignacionGuardiaDAO;
        this.estudianteDAO = estudianteDAO;
        this.guardiaDAO = guardiaDAO;
    }

    public List<Estudiante> consultarEstudiantesActivos() throws DAOException {
        return estudianteDAO.obtenerEstudiantesActivos();
    }

    public List<Guardia> consultarGuardiasActivas() throws DAOException {
        return guardiaDAO.obtenerGuardiasActivas();
    }

    public int consultarTotalGuardiasAsignadas(int idEstudiante) throws DAOException {
        int total = 0;

        if (idEstudiante > 0) {
            total = asignacionGuardiaDAO.contarGuardiasAsignadas(idEstudiante);
        }

        return total;
    }

    public OperacionResultado asignarGuardia(List<Integer> idsEstudiantes, int idGuardia)
            throws DAOException {
        OperacionResultado resultado;

        if (!esSeleccionValida(idsEstudiantes, idGuardia)) {
            resultado = new OperacionResultado(true, MENSAJE_SELECCION_INVALIDA);
        } else {
            List<Integer> idsSinRepetir = new ArrayList<>(new LinkedHashSet<>(idsEstudiantes));
            resultado = asignacionGuardiaDAO.asignarGuardia(idsSinRepetir, idGuardia);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_GUARDIA_ASIGNADA);
            }
        }

        return resultado;
    }

    private boolean esSeleccionValida(List<Integer> idsEstudiantes, int idGuardia) {
        boolean valida = idsEstudiantes != null && !idsEstudiantes.isEmpty() && idGuardia > 0;

        if (valida) {
            for (Integer idEstudiante : idsEstudiantes) {
                if (idEstudiante == null || idEstudiante <= 0) {
                    valida = false;
                    break;
                }
            }
        }

        return valida;
    }
}