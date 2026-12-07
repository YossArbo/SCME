/*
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
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.AsignacionCursoServiceDM;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Periodo;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLAsignarCursoController implements Initializable {

    private static final String TITULO_ASIGNACION = "Asignar Curso";
    private static final String TITULO_ERROR = "Error";
    private static final String FORMATO_SELECCIONADOS = "%d seleccionado(s)";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    private final AsignacionCursoServiceDM asignacionCursoDM = new AsignacionCursoServiceDM();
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
    private ComboBox<Periodo> cbPeriodo;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        configurarTablaEstudiantes();
        configurarComboCursos();
        configurarComboPeriodos();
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
        Periodo periodoSeleccionado = cbPeriodo.getValue();

        try {
            OperacionResultado resultado = asignacionCursoDM.asignarCurso(
                    idsSeleccionados, cursoSeleccionado, periodoSeleccionado);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, resultado.getMensaje(),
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

    private void configurarComboPeriodos() {
        cbPeriodo.setConverter(new StringConverter<Periodo>() {
            @Override
            public String toString(Periodo periodo) {
                if (periodo == null) {
                    return "";
                }
                return periodo.getNombre();
            }

            @Override
            public Periodo fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarDatosIniciales() {
        try {
            tvEstudiantes.getItems().setAll(asignacionCursoDM.obtenerEstudiantesActivos());
            cbCurso.getItems().setAll(asignacionCursoDM.obtenerCursosDisponibles());
            List<Periodo> periodos = asignacionCursoDM.obtenerPeriodosDisponibles();
            cbPeriodo.getItems().setAll(periodos);
            Periodo periodoReciente = asignacionCursoDM.obtenerPeriodoMasReciente(periodos);
            if (periodoReciente != null) {
                cbPeriodo.setValue(periodoReciente);
            }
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

    private void cerrarVentana() {
        tvEstudiantes.getScene().getWindow().hide();
    }
}
