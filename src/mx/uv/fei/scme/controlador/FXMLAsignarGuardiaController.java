/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Controlador de la ventana para asignar una guardia a uno o varios
 * estudiantes (CU-28).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
import javafx.stage.Stage;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.AsignacionGuardiaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLAsignarGuardiaController implements Initializable {

    private static final String FORMATO_DIA = "dd/MM/yyyy";
    private static final String FORMATO_HORA = "HH:mm";
    private static final String TITULO_ASIGNACION = "Asignar guardia";
    private static final String TITULO_ERROR = "Error";
    private static final String SEPARADOR_GUARDIA = "  ·  ";
    private static final String SEPARADOR_HORAS = " - ";
    private static final String TEXTO_SELECCIONADOS = " seleccionado(s)";
    private static final String MENSAJE_SELECCION_INVALIDA =
            "Por favor, seleccione al menos un estudiante y una guardia para continuar";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";

    @FXML
    private TableView<FilaEstudiante> tvEstudiantes;

    @FXML
    private TableColumn<FilaEstudiante, Boolean> colSeleccion;

    @FXML
    private TableColumn<FilaEstudiante, String> colMatricula;

    @FXML
    private TableColumn<FilaEstudiante, String> colNombre;

    @FXML
    private TableColumn<FilaEstudiante, String> colApellidos;

    @FXML
    private TableColumn<FilaEstudiante, Number> colGuardiasAsignadas;

    @FXML
    private CheckBox chbSeleccionarTodos;

    @FXML
    private Label lbSeleccionados;

    @FXML
    private ComboBox<Guardia> cbGuardia;

    private String mensajeNotificacion;
    private final AsignacionGuardiaServiceDM asignacionDM = new AsignacionGuardiaServiceDM();

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        tvEstudiantes.setEditable(true);
        colSeleccion.setEditable(true);
        colSeleccion.setCellValueFactory(datos -> datos.getValue().seleccionadoProperty());
        colSeleccion.setCellFactory(CheckBoxTableCell.forTableColumn(colSeleccion));
        colMatricula.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getEstudiante().getMatricula()));
        colNombre.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getEstudiante().getNombre()));
        colApellidos.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getEstudiante().getApellidos()));
        colGuardiasAsignadas.setCellValueFactory(datos -> new SimpleIntegerProperty(
                datos.getValue().getTotalGuardias()));
        cbGuardia.setConverter(crearConvertidorGuardia());
    }

    public boolean inicializarInformacion() {
        return cargarDatos();
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    @FXML
    private void clicBtnAsignar(ActionEvent evento) {
        List<Integer> idsEstudiantes = obtenerIdsSeleccionados();
        Guardia guardia = cbGuardia.getValue();

        if (idsEstudiantes.isEmpty() || guardia == null) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_SELECCION_INVALIDA,
                    Alert.AlertType.WARNING);
        } else {
            asignarGuardia(idsEstudiantes, guardia.getIdGuardia());
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        mensajeNotificacion = MENSAJE_OPERACION_CANCELADA;
        cerrarVentana();
    }

    @FXML
    private void accionSeleccionarTodos(ActionEvent evento) {
        boolean seleccionar = chbSeleccionarTodos.isSelected();

        for (FilaEstudiante fila : tvEstudiantes.getItems()) {
            fila.setSeleccionado(seleccionar);
        }
    }

    private StringConverter<Guardia> crearConvertidorGuardia() {
        DateTimeFormatter formatoDia = DateTimeFormatter.ofPattern(FORMATO_DIA);
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern(FORMATO_HORA);

        return new StringConverter<Guardia>() {
            @Override
            public String toString(Guardia guardia) {
                return guardia == null ? "" : guardia.getDiaCubierto().format(formatoDia)
                        + SEPARADOR_GUARDIA + guardia.getHoraEntrada().format(formatoHora)
                        + SEPARADOR_HORAS + guardia.getHoraSalida().format(formatoHora);
            }

            @Override
            public Guardia fromString(String texto) {
                return null;
            }
        };
    }

    private boolean cargarDatos() {
        boolean cargado = false;

        try {
            List<FilaEstudiante> filas = new ArrayList<>();
            for (Estudiante estudiante : asignacionDM.consultarEstudiantesActivos()) {
                int total = asignacionDM.consultarTotalGuardiasAsignadas(
                        estudiante.getIdUsuario());
                FilaEstudiante fila = new FilaEstudiante(estudiante, total);
                fila.seleccionadoProperty().addListener(
                        (observable, anterior, actual) -> actualizarSeleccion());
                filas.add(fila);
            }
            tvEstudiantes.setItems(FXCollections.observableArrayList(filas));
            cbGuardia.setItems(FXCollections.observableArrayList(
                    asignacionDM.consultarGuardiasActivas()));
            cbGuardia.setValue(null);
            actualizarSeleccion();
            cargado = true;
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }

        return cargado;
    }

    private void actualizarSeleccion() {
        int seleccionados = obtenerIdsSeleccionados().size();

        lbSeleccionados.setText(seleccionados + TEXTO_SELECCIONADOS);
        chbSeleccionarTodos.setSelected(
                seleccionados > 0 && seleccionados == tvEstudiantes.getItems().size());
    }

    private List<Integer> obtenerIdsSeleccionados() {
        List<Integer> ids = new ArrayList<>();

        for (FilaEstudiante fila : tvEstudiantes.getItems()) {
            if (fila.isSeleccionado()) {
                ids.add(fila.getEstudiante().getIdUsuario());
            }
        }

        return ids;
    }

    private void asignarGuardia(List<Integer> idsEstudiantes, int idGuardia) {
        try {
            OperacionResultado resultado = asignacionDM.asignarGuardia(idsEstudiantes, idGuardia);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                if (!cargarDatos()) {
                    cerrarVentana();
                }
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void cerrarVentana() {
        ((Stage) tvEstudiantes.getScene().getWindow()).close();
    }

    private static class FilaEstudiante {

        private final Estudiante estudiante;
        private final int totalGuardias;
        private final BooleanProperty seleccionado = new SimpleBooleanProperty(false);

        public FilaEstudiante(Estudiante estudiante, int totalGuardias) {
            this.estudiante = estudiante;
            this.totalGuardias = totalGuardias;
        }

        public Estudiante getEstudiante() {
            return estudiante;
        }

        public int getTotalGuardias() {
            return totalGuardias;
        }

        public BooleanProperty seleccionadoProperty() {
            return seleccionado;
        }

        public boolean isSeleccionado() {
            return seleccionado.get();
        }

        public void setSeleccionado(boolean valor) {
            seleccionado.set(valor);
        }
    }
}
