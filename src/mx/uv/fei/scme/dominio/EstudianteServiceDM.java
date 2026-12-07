/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Reglas de negocio y coordinación de datos para el registro de estudiantes.
 */

package mx.uv.fei.scme.dominio;

import java.util.List;
import mx.uv.fei.scme.dominio.contrato.IAreaDAO;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AreaDAO;
import mx.uv.fei.scme.modelo.dao.EstudianteDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class EstudianteServiceDM {

    private static final int LONGITUD_MAXIMA_MATRICULA = 12;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 80;
    private static final int LONGITUD_MAXIMA_TELEFONO = 15;
    private static final int LONGITUD_MAXIMA_CORREO = 100;

    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_DATO_DUPLICADO =
            "Ya existe un registro con los datos ingresados";
    private static final String MENSAJE_REGISTRO_EXITOSO =
            "El estudiante ha sido registrado exitosamente";

    private final IEstudianteDAO estudianteDAO;
    private final IAreaDAO areaDAO;

    public EstudianteServiceDM() {
        this(new EstudianteDAO(), new AreaDAO());
    }

    public EstudianteServiceDM(IEstudianteDAO estudianteDAO, IAreaDAO areaDAO) {
        if (estudianteDAO == null || areaDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.estudianteDAO = estudianteDAO;
        this.areaDAO = areaDAO;
    }

    public List<Area> obtenerAreasDisponibles() throws DAOException {
        return areaDAO.obtenerAreas();
    }

    public OperacionResultado registrarEstudiante(Estudiante estudiante) throws DAOException {
        if (!esEstudianteValido(estudiante)) {
            return new OperacionResultado(true, MENSAJE_DATOS_INVALIDOS);
        }

        normalizarDatos(estudiante);

        if (estudianteDAO.existeDatoRegistrado(estudiante)) {
            return new OperacionResultado(true, MENSAJE_DATO_DUPLICADO);
        }

        OperacionResultado resultado = estudianteDAO.registrarEstudiante(estudiante);
        if (!resultado.isError()) {
            resultado = new OperacionResultado(false, MENSAJE_REGISTRO_EXITOSO);
        }

        return resultado;
    }

    private boolean esEstudianteValido(Estudiante estudiante) {
        if (estudiante == null || estudiante.getIdArea() == null
                || !Utilidades.esEnteroPositivo(estudiante.getIdArea())) {
            return false;
        }
        boolean matriculaValida = Utilidades.esMatriculaValida(estudiante.getMatricula())
                && estudiante.getMatricula().trim().length() <= LONGITUD_MAXIMA_MATRICULA;
        boolean nombreValido = !Utilidades.esTextoVacio(estudiante.getNombre())
                && estudiante.getNombre().trim().length() <= LONGITUD_MAXIMA_NOMBRE;
        boolean apellidosValidos = !Utilidades.esTextoVacio(estudiante.getApellidos())
                && estudiante.getApellidos().trim().length() <= LONGITUD_MAXIMA_APELLIDOS;
        boolean telefonoValido = Utilidades.esTelefonoValido(estudiante.getTelefono())
                && estudiante.getTelefono().trim().length() <= LONGITUD_MAXIMA_TELEFONO;
        boolean correoValido = Utilidades.esCorreoValido(estudiante.getCorreo())
                && estudiante.getCorreo().trim().length() <= LONGITUD_MAXIMA_CORREO;

        return matriculaValida && nombreValido && apellidosValidos
                && telefonoValido && correoValido;
    }

    private void normalizarDatos(Estudiante estudiante) {
        estudiante.setMatricula(estudiante.getMatricula().trim().toUpperCase());
        estudiante.setNombre(estudiante.getNombre().trim());
        estudiante.setApellidos(estudiante.getApellidos().trim());
        estudiante.setTelefono(estudiante.getTelefono().trim());
        estudiante.setCorreo(estudiante.getCorreo().trim());
    }
}
