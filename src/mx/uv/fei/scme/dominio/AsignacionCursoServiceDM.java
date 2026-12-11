/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 11/12/2026
 * Descripción: Reglas de negocio y coordinación para asignar cursos a estudiantes.
 */

package mx.uv.fei.scme.dominio;

import java.util.List;
import mx.uv.fei.scme.dominio.contrato.IAsignacionCursoDAO;
import mx.uv.fei.scme.dominio.contrato.ICursoDAO;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AsignacionCursoDAO;
import mx.uv.fei.scme.modelo.dao.CursoDAO;
import mx.uv.fei.scme.modelo.dao.EstudianteDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class AsignacionCursoServiceDM {

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_SELECCION_INCOMPLETA =
            "Por favor, seleccione al menos un estudiante y un curso para continuar";
    private static final String MENSAJE_CURSO_ASIGNADO =
            "El curso seleccionado ya se encuentra asignado al estudiante";
    private static final String MENSAJE_ASIGNACION_EXITOSA =
            "El curso ha sido asignado correctamente";

    private final IAsignacionCursoDAO asignacionCursoDAO;
    private final IEstudianteDAO estudianteDAO;
    private final ICursoDAO cursoDAO;

    public AsignacionCursoServiceDM() {
        this(new AsignacionCursoDAO(), new EstudianteDAO(), new CursoDAO());
    }

    public AsignacionCursoServiceDM(IAsignacionCursoDAO asignacionCursoDAO,
            IEstudianteDAO estudianteDAO, ICursoDAO cursoDAO) {
        if (asignacionCursoDAO == null || estudianteDAO == null || cursoDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.asignacionCursoDAO = asignacionCursoDAO;
        this.estudianteDAO = estudianteDAO;
        this.cursoDAO = cursoDAO;
    }

    public List<Estudiante> obtenerEstudiantesActivos() throws DAOException {
        return estudianteDAO.obtenerEstudiantesActivos();
    }

    public List<Curso> obtenerCursosDisponibles() throws DAOException {
        return cursoDAO.obtenerCursos();
    }

    public OperacionResultado asignarCurso(List<Integer> idsEstudiantes, Curso curso)
            throws DAOException {
        if (!Utilidades.esListaValida(idsEstudiantes) || curso == null) {
            return new OperacionResultado(true, MENSAJE_SELECCION_INCOMPLETA);
        }

        if (tieneCursoPrevio(idsEstudiantes, curso.getIdCurso())) {
            return new OperacionResultado(true, MENSAJE_CURSO_ASIGNADO);
        }

        OperacionResultado resultado = asignacionCursoDAO.asignarCurso(
                idsEstudiantes, curso.getIdCurso());
        if (!resultado.isError()) {
            resultado = new OperacionResultado(false, MENSAJE_ASIGNACION_EXITOSA);
        }

        return resultado;
    }

    private boolean tieneCursoPrevio(List<Integer> idsEstudiantes, int idCurso)
            throws DAOException {
        boolean existePrevio = false;

        for (Integer idEstudiante : idsEstudiantes) {
            if (asignacionCursoDAO.existeAsignacion(idEstudiante, idCurso)) {
                existePrevio = true;
                break;
            }
        }

        return existePrevio;
    }
}
