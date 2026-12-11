/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Reglas de negocio para registrar, consultar, actualizar y eliminar guardias.
 */

package mx.uv.fei.scme.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import mx.uv.fei.scme.dominio.contrato.IGuardiaDAO;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.GuardiaDAO;

public class GuardiaServiceDM {

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_GUARDIA_REGISTRADA =
            "La guardia ha sido registrada exitosamente";
   private static final String MENSAJE_GUARDIA_ACTUALIZADA =
            "Los datos de la guardia han sido actualizados exitosamente";
    private static final String MENSAJE_GUARDIA_ELIMINADA = "Guardia eliminada exitosamente"; 

    private final IGuardiaDAO guardiaDAO;

    public GuardiaServiceDM() {
        this(new GuardiaDAO());
    }

    public GuardiaServiceDM(IGuardiaDAO guardiaDAO) {
        if (guardiaDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.guardiaDAO = guardiaDAO;
    }
    
    public List<Guardia> consultarGuardiasActivas() throws DAOException {
        return guardiaDAO.obtenerGuardiasActivas();
    }

    public Optional<Guardia> consultarGuardia(int idGuardia) throws DAOException {
        Optional<Guardia> guardia = Optional.empty();

        if (esIdentificadorValido(idGuardia)) {
            guardia = guardiaDAO.buscarPorId(idGuardia);
        }

        return guardia;
    }

    public OperacionResultado registrarGuardia(Guardia guardia) throws DAOException {
        OperacionResultado resultado;

        if (!esGuardiaValida(guardia)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else {
            resultado = guardiaDAO.registrarGuardia(guardia);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_GUARDIA_REGISTRADA);
            }
        }

        return resultado;
    }
    
    public OperacionResultado actualizarGuardia(Guardia guardia) throws DAOException {
        OperacionResultado resultado;

        if (!esGuardiaValida(guardia) || !esIdentificadorValido(guardia.getIdGuardia())) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else {
            resultado = guardiaDAO.actualizarGuardia(guardia);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_GUARDIA_ACTUALIZADA);
            }
        }

        return resultado;
    }
    
    public OperacionResultado eliminarGuardia(int idGuardia) throws DAOException {
        OperacionResultado resultado;

        if (!esIdentificadorValido(idGuardia)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else {
            resultado = guardiaDAO.eliminarGuardia(idGuardia);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_GUARDIA_ELIMINADA);
            }
        }

        return resultado;
    }
    
    private boolean esIdentificadorValido(int idGuardia) {
        return idGuardia > 0;
    }

    private boolean esGuardiaValida(Guardia guardia) {
        return guardia != null
                && guardia.getDiaCubierto() != null
                && guardia.getHoraEntrada() != null
                && guardia.getHoraSalida() != null
                && guardia.getHoraSalida().isAfter(guardia.getHoraEntrada())
                && esInicioVigente(guardia);
    }

    private boolean esInicioVigente(Guardia guardia) {
        LocalDate hoy = LocalDate.now();
        boolean vigente = !guardia.getDiaCubierto().isBefore(hoy);

        if (vigente && guardia.getDiaCubierto().equals(hoy)) {
            vigente = !guardia.getHoraEntrada()
                    .isBefore(LocalTime.now().truncatedTo(ChronoUnit.MINUTES));
        }

        return vigente;
    }
}
