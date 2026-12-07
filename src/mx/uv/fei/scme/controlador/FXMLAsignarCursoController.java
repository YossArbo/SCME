6/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador de la pantalla para asignar un curso a estudiantes (CU-15).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.util.StringConverter;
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

public class FXMLAsignarCursoController implements Initializable {

    private static final int LONGITUD_MAXIMA_PERIODO = 20;

    private static final String TITULO_ASIGNACION = "Asignar Curso";
    private static final String TITULO_ERROR = "Error";
    private static final String FORMATO_SELECCIONADOS = "%d seleccionado(s)";
    private static final String MENSAJE_SELECCION_INCOMPLETA =
            "Por favor, seleccione al menos un estudiante y un curso para continuar";
    private static final String MENSAJE_CURSO_ASIGNADO =
            "El curso seleccionado ya se encuentra asignado al estudiante";
    private static final String MENSAJE_ASIGNACION_EXITOSA =
            "El curso ha sido asignado exitosamente al estudiante";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    private final Map<Integer, SimpleBooleanProperty> selecciones = new HashMap<>();

    @FXML
    private TableView<Estudiante> tvEstudiantes;

    @FXML
    private TableColumn<Estudiante, Boolean> colSeleccion;

    @FXML
    private TableColumn<Estudiante, String> colMatricula;

    @FXML
    private TableColumn<Estudiante, String> colNombre;

    @FXML
    private TableColumn<Estudiante, String> colApellidos;

    @FXML
    private CheckBox chkSeleccionarTodos;

    @FXML
    private Label lbSeleccionados;

    @FXML
    private ComboBox<Curso> cbCurso;

    @FXML
    private TextField tfPeriodo;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Utilidades.limitarLongitud(tfPeriodo, LONGITUD_MAXIMA_PERIODO);
        configurarTablaEstudiantes();
        configurarComboCursos();
        cargarDatosIniciales();
    }

    @FXML
    private void accionChkSeleccionarTodos(ActionEvent evento) {
        boolean seleccionar = chkSeleccionarTodos.isSelected();
        for (SimpleBooleanProperty propiedad : selecciones.values()) {
            propiedad.set(seleccionar);
        }
        actualizarConteoSeleccionados();
    }

    @FXML
    private void clicBtnAsignar(ActionEvent evento) {
        List<Integer> idsSeleccionados = obtenerIdsSeleccionados();
        Curso cursoSeleccionado = cbCurso.getValue();
        String periodo = tfPeriodo.getText();

        if (!Utilidades.esListaValida(idsSeleccionados) || cursoSeleccionado == null
                || Utilidades.esTextoVacio(periodo)
                || periodo.trim().length() > LONGITUD_MAXIMA_PERIODO) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_SELECCION_INCOMPLETA,
                    Alert.AlertType.WARNING);
            return;
        }

        IAsignacionCursoDAO asignacionDAO = new AsignacionCursoDAO();

        try {
            if (tieneCursoPrevio(asignacionDAO, idsSeleccionados, cursoSeleccionado.getIdCurso())) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_CURSO_ASIGNADO,
                        Alert.AlertType.WARNING);
                return;
            }
            OperacionResultado resultado = asignacionDAO.asignarCurso(
                    idsSeleccionados, cursoSeleccionado.getIdCurso(), periodo.trim());
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_ASIGNACION_EXITOSA,
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_CANCELADO,
                Alert.AlertType.INFORMATION);
        cerrarVentana();
    }

    private void configurarTablaEstudiantes() {
        tvEstudiantes.setEditable(true);
        colSeleccion.setEditable(true);
        colSeleccion.setCellValueFactory(celda -> {
            Estudiante estudiante = celda.getValue();
            return selecciones.computeIfAbsent(estudiante.getIdUsuario(), llave -> {
                SimpleBooleanProperty propiedad = new SimpleBooleanProperty(false);
                propiedad.addListener((obs, anterior, actual) -> actualizarEstadoSeleccion());
                return propiedad;
            });
        });
        colSeleccion.setCellFactory(CheckBoxTableCell.forTableColumn(colSeleccion));
        colMatricula.setCellValueFactory(
                celda -> new SimpleStringProperty(celda.getValue().getMatricula()));
        colNombre.setCellValueFactory(
                celda -> new SimpleStringProperty(celda.getValue().getNombre()));
        colApellidos.setCellValueFactory(
                celda -> new SimpleStringProperty(celda.getValue().getApellidos()));
    }

    private void configurarComboCursos() {
        cbCurso.setConverter(new StringConverter<Curso>() {
            @Override
            public String toString(Curso curso) {
                if (curso == null) {
                    return "";
                }
                return curso.getCodigo() + " - " + curso.getNombre();
            }

            @Override
            public Curso fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarDatosIniciales() {
        IEstudianteDAO estudianteDAO = new EstudianteDAO();
        ICursoDAO cursoDAO = new CursoDAO();

        try {
            List<Estudiante> estudiantes = estudianteDAO.obtenerEstudiantesActivos();
            tvEstudiantes.getItems().setAll(estudiantes);
            List<Curso> cursos = cursoDAO.obtenerCursos();
            cbCurso.getItems().setAll(cursos);
            actualizarConteoSeleccionados();
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void actualizarEstadoSeleccion() {
        actualizarConteoSeleccionados();
        int totalEstudiantes = tvEstudiantes.getItems().size();
        int totalSeleccionados = obtenerIdsSeleccionados().size();
        chkSeleccionarTodos.setSelected(
                totalEstudiantes > 0 && totalSeleccionados == totalEstudiantes);
    }

    private void actualizarConteoSeleccionados() {
        int totalSeleccionados = obtenerIdsSeleccionados().size();
        lbSeleccionados.setText(String.format(FORMATO_SELECCIONADOS, totalSeleccionados));
    }

    private List<Integer> obtenerIdsSeleccionados() {
        List<Integer> ids = new ArrayList<>();

        for (Estudiante estudiante : tvEstudiantes.getItems()) {
            SimpleBooleanProperty propiedad = selecciones.get(estudiante.getIdUsuario());
            if (propiedad != null && propiedad.get()) {
                ids.add(estudiante.getIdUsuario());
            }
        }

        return ids;
    }

    private boolean tieneCursoPrevio(IAsignacionCursoDAO asignacionDAO,
            List<Integer> idsEstudiantes, int idCurso) throws DAOException {
        boolean existePrevio = false;

        for (Integer idEstudiante : idsEstudiantes) {
            if (asignacionDAO.existeAsignacion(idEstudiante, idCurso)) {
                existePrevio = true;
                break;
            }
        }

        return existePrevio;
    }

    private void cerrarVentana() {
        tvEstudiantes.getScene().getWindow().hide();
    }
}
