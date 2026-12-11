/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Reglas de negocio y coordinación de datos para validar constancias (CU-29).
 */

package mx.uv.fei.scme.dominio;

import java.util.List;
import mx.uv.fei.scme.dominio.contrato.IConstanciaDAO;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.dominio.pojo.EstadoConstancia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.ConstanciaDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class ConstanciaServiceDM {

    private static final int LONGITUD_MAXIMA_COMENTARIOS = 255;

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_SELECCION_INCOMPLETA =
            "Seleccione una constancia y un estado válido para continuar";
    private static final String MENSAJE_COMENTARIO_RECHAZO =
            "Ingrese los comentarios de revisión al rechazar";
    private static final String MENSAJE_COMENTARIOS_EXTENSOS =
            "Los comentarios exceden la longitud permitida";
    private static final String MENSAJE_ACTUALIZACION_EXITOSA =
            "La constancia ha sido actualizada exitosamente";
    private static final String MENSAJE_PDF_ACTUALIZADO =
            "El PDF se agregó correctamente a la constancia";
    private static final String MENSAJE_DOCUMENTO_EXTENSO =
            "El nombre del archivo PDF excede la longitud permitida";
    private static final String MENSAJE_ERROR_ACTUALIZACION =
            "No fue posible actualizar la constancia";

    private final IConstanciaDAO constanciaDAO;

    public ConstanciaServiceDM() {
        this(new ConstanciaDAO());
    }

    public ConstanciaServiceDM(IConstanciaDAO constanciaDAO) {
        if (constanciaDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.constanciaDAO = constanciaDAO;
    }

    public List<Constancia> obtenerConstancias() throws DAOException {
        return constanciaDAO.obtenerPendientes();
    }

    public List<Constancia> buscarPorCriterio(String criterio) throws DAOException {
        if (Utilidades.esTextoVacio(criterio)) {
            return constanciaDAO.obtenerPendientes();
        }
        return constanciaDAO.buscarPorCriterio(criterio);
    }

    public Constancia obtenerDetalle(int idInscripcion) throws DAOException {
        if (!Utilidades.esEnteroPositivo(idInscripcion)) {
            return null;
        }
        return constanciaDAO.buscarPorInscripcion(idInscripcion);
    }

    public OperacionResultado actualizarValidacion(Constancia constancia,
            EstadoConstancia estado, String comentarios) throws DAOException {
        if (constancia == null || estado == null) {
            return new OperacionResultado(true, MENSAJE_SELECCION_INCOMPLETA);
        }
        if (estado == EstadoConstancia.RECHAZADA && Utilidades.esTextoVacio(comentarios)) {
            return new OperacionResultado(true, MENSAJE_COMENTARIO_RECHAZO);
        }
        if (comentarios != null && comentarios.trim().length() > LONGITUD_MAXIMA_COMENTARIOS) {
            return new OperacionResultado(true, MENSAJE_COMENTARIOS_EXTENSOS);
        }

        constancia.setEstado(estado);
        constancia.setComentarios(
                Utilidades.esTextoVacio(comentarios) ? null : comentarios.trim());

        if (constanciaDAO.actualizarEstado(constancia)) {
            return new OperacionResultado(false, MENSAJE_ACTUALIZACION_EXITOSA);
        }

        return new OperacionResultado(true, MENSAJE_ERROR_ACTUALIZACION);
    }

    public OperacionResultado actualizarDocumento(Constancia constancia, String nombreArchivo)
            throws DAOException {
        if (constancia == null || !Utilidades.esEnteroPositivo(constancia.getIdInscripcion())
                || Utilidades.esTextoVacio(nombreArchivo)) {
            return new OperacionResultado(true, MENSAJE_SELECCION_INCOMPLETA);
        }
        String documentoLimpio = nombreArchivo.trim();
        if (documentoLimpio.length() > LONGITUD_MAXIMA_COMENTARIOS) {
            return new OperacionResultado(true, MENSAJE_DOCUMENTO_EXTENSO);
        }

        if (constanciaDAO.actualizarDocumento(constancia.getIdInscripcion(), documentoLimpio)) {
            constancia.setDocumento(documentoLimpio);
            return new OperacionResultado(false, MENSAJE_PDF_ACTUALIZADO);
        }

        return new OperacionResultado(true, MENSAJE_ERROR_ACTUALIZACION);
    }
}
