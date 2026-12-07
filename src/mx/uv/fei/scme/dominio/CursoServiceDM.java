/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Reglas de negocio y coordinación de datos para los cursos del catálogo.
 */

package mx.uv.fei.scme.dominio;

import mx.uv.fei.scme.dominio.contrato.ICursoDAO;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.CursoDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class CursoServiceDM {

    private static final int LONGITUD_MAXIMA_CODIGO = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 80;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final int CUPO_MINIMO = 1;
    private static final int CUPO_MAXIMO = 200;

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_DATO_DUPLICADO =
            "Ya existe un registro con los datos ingresados";
    private static final String MENSAJE_REGISTRO_EXITOSO =
            "El curso ha sido registrado exitosamente";
    private static final String MENSAJE_ERROR_GUARDADO =
            "No fue posible registrar el curso";

    private final ICursoDAO cursoDAO;

    public CursoServiceDM() {
        this(new CursoDAO());
    }

    public CursoServiceDM(ICursoDAO cursoDAO) {
        if (cursoDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.cursoDAO = cursoDAO;
    }

    public OperacionResultado registrarCurso(Curso curso) throws DAOException {
        if (!esCursoValido(curso)) {
            return new OperacionResultado(true, MENSAJE_DATOS_INVALIDOS);
        }

        curso.setCodigo(curso.getCodigo().trim().toUpperCase());
        curso.setNombre(curso.getNombre().trim());
        curso.setDescripcion(curso.getDescripcion().trim());

        if (cursoDAO.existeCurso(curso.getCodigo(), curso.getNombre())) {
            return new OperacionResultado(true, MENSAJE_DATO_DUPLICADO);
        }

        if (cursoDAO.registrarCurso(curso)) {
            return new OperacionResultado(false, MENSAJE_REGISTRO_EXITOSO);
        }

        return new OperacionResultado(true, MENSAJE_ERROR_GUARDADO);
    }

    private boolean esCursoValido(Curso curso) {
        if (curso == null) {
            return false;
        }
        boolean codigoValido = Utilidades.esCodigoValido(curso.getCodigo())
                && curso.getCodigo().trim().length() <= LONGITUD_MAXIMA_CODIGO;
        boolean nombreValido = !Utilidades.esTextoVacio(curso.getNombre())
                && curso.getNombre().trim().length() <= LONGITUD_MAXIMA_NOMBRE;
        boolean descripcionValida = !Utilidades.esTextoVacio(curso.getDescripcion())
                && curso.getDescripcion().trim().length() <= LONGITUD_MAXIMA_DESCRIPCION;
        boolean cupoValido = curso.getCupo() >= CUPO_MINIMO && curso.getCupo() <= CUPO_MAXIMO;

        return codigoValido && nombreValido && descripcionValida && cupoValido;
    }
}
