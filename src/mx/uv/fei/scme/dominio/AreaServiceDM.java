/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Reglas de negocio y coordinación de datos para las áreas clínicas.
 */

package mx.uv.fei.scme.dominio;

import mx.uv.fei.scme.dominio.contrato.IAreaDAO;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AreaDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class AreaServiceDM {

    private static final int LONGITUD_MAXIMA_CODIGO = 10;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_AREA_DUPLICADA =
            "Ya existe un área con el nombre ingresado";
    private static final String MENSAJE_REGISTRO_EXITOSO =
            "El área ha sido registrada exitosamente";
    private static final String MENSAJE_ERROR_GUARDADO =
            "No fue posible registrar el área";

    private final IAreaDAO areaDAO;

    public AreaServiceDM() {
        this(new AreaDAO());
    }

    public AreaServiceDM(IAreaDAO areaDAO) {
        if (areaDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.areaDAO = areaDAO;
    }

    public OperacionResultado registrarArea(Area area) throws DAOException {
        if (!esAreaValida(area)) {
            return new OperacionResultado(true, MENSAJE_DATOS_INVALIDOS);
        }

        area.setCodigo(area.getCodigo().trim().toUpperCase());
        area.setNombre(area.getNombre().trim());

        if (areaDAO.existeArea(area.getCodigo(), area.getNombre())) {
            return new OperacionResultado(true, MENSAJE_AREA_DUPLICADA);
        }

        if (areaDAO.registrarArea(area)) {
            return new OperacionResultado(false, MENSAJE_REGISTRO_EXITOSO);
        }

        return new OperacionResultado(true, MENSAJE_ERROR_GUARDADO);
    }

    private boolean esAreaValida(Area area) {
        if (area == null) {
            return false;
        }
        boolean codigoValido = Utilidades.esCodigoValido(area.getCodigo())
                && area.getCodigo().trim().length() <= LONGITUD_MAXIMA_CODIGO;
        boolean nombreValido = !Utilidades.esTextoVacio(area.getNombre())
                && area.getNombre().trim().length() <= LONGITUD_MAXIMA_NOMBRE;
        boolean cupoValido = Utilidades.esEnteroPositivo(area.getCupo());

        return codigoValido && nombreValido && cupoValido;
    }
}
