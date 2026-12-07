/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador de la ventana para registrar la asistencia extemporánea de un
 * estudiante (CU-19).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.AsistenciaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AsistenciaDAO;
import mx.uv.fei.scme.modelo.dao.EstudianteDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarAsistenciaExtemporaneaController implements Initializable {

    private static final int LONGITUD_MAXIMA_BUSQUEDA = 60;
    private static final int HORAS_POR_DIA = 24;
    private static final int MINUTOS_POR_HORA = 60;

    private static final String TITULO_REGISTRO = "Registrar asistencia extemporánea";
    private static final String TITULO_ERROR = "Error";
    private static final String TEXTO_ENTRADA = "Entrada";
    private static final String TEXTO_SALIDA = "Salida";
    private static final String TEXTO_SIN_RESULTADOS = "Sin resultados";
    private static final String FORMATO_DOS_DIGITOS = "%02d";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_SELECCIONAR_ESTUDIANTE = "Seleccione un estudiante";
    private static final String MENSAJE_SELECCIONAR_DIA = "Seleccione un día";
    private static final String MENSAJE_SELECCIONAR_TIPO = "Seleccione entrada o salida";
    private static final String MENSAJE_SELECCIONAR_HORA = "Seleccione la hora y el minuto";

    @FXML
    private TextField tfBusqueda;

    @FXML
    private TableView<Estudiante> tvEstudiantes;

    @FXML
    private TableColumn<Estudiante, String> tcMatricula;

    @FXML
    private TableColumn<Estudiante, String> tcNombre;

    @FXML
    private TableColumn<Estudiante, String> tcApellidos;

    @FXML
    private DatePicker dpDia;

    @FXML
    private ComboBox<String> cbTipo;

    @FXML
    private ComboBox<Integer> cbHora;

    @FXML
    private ComboBox<Integer> cbMinuto;

    @FXML
    private Label lbErrorEstudiante;

    @FXML
    private Label lbErrorDia;

    @FXML
    private Label lbErrorTipo;

    @FXML
    private Label lbErrorHora;

    private String mensajeNotificacion;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        Utilidades.limitarLongitud(tfBusqueda, LONGITUD_MAXIMA_BUSQUEDA);
        configurarTabla();
        configurarSelectores();
    }

    // Carga los estudiantes activos. Devuelve falso si hubo error de conexión (EX01),
    // en cuyo caso quien abre la ventana no debe mostrarla.
    public boolean inicializarInformacion() {
        return cargarEstudiantes();
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    @FXML
    private void clicBtnBuscar(ActionEvent evento) {
        cargarEstudiantes();
    }

    @FXML
    private void clicBtnRegistrar(ActionEvent evento) {
        if (validarFormulario()) {
            registrarAsistencia();
        } else {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_CAMPOS_INVALIDOS,
                    Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        mensajeNotificacion = MENSAJE_OPERACION_CANCELADA;
        cerrarVentana();
    }

    private void configurarTabla() {
        tcMatricula.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getMatricula()));
        tcNombre.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        tcApellidos.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getApellidos()));
        tvEstudiantes.setPlaceholder(new Label(TEXTO_SIN_RESULTADOS));
    }

    private void configurarSelectores() {
        cbTipo.getItems().addAll(TEXTO_ENTRADA, TEXTO_SALIDA);
        llenarSelectorNumerico(cbHora, HORAS_POR_DIA);
        llenarSelectorNumerico(cbMinuto, MINUTOS_POR_HORA);
        dpDia.setEditable(false);
        dpDia.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setDisable(!vacia && fecha.isAfter(LocalDate.now()));
            }
        });
    }

    private void llenarSelectorNumerico(ComboBox<Integer> selector, int cantidad) {
        for (int valor = 0; valor < cantidad; valor++) {
            selector.getItems().add(valor);
        }
        selector.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer valor) {
                return valor == null ? "" : String.format(FORMATO_DOS_DIGITOS, valor);
            }

            @Override
            public Integer fromString(String texto) {
                return null;
            }
        });
    }

    private boolean cargarEstudiantes() {
        boolean cargados = true;
        AsistenciaServiceDM asistenciaDM =
                new AsistenciaServiceDM(new AsistenciaDAO(), new EstudianteDAO());

        try {
            tvEstudiantes.setItems(FXCollections.observableArrayList(
                    asistenciaDM.buscarEstudiantes(tfBusqueda.getText())));
        } catch (DAOException excepcion) {
            cargados = false;
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }

        return cargados;
    }

    private boolean validarFormulario() {
        boolean hayEstudiante = tvEstudiantes.getSelectionModel().getSelectedItem() != null;
        boolean hayDia = dpDia.getValue() != null;
        boolean hayTipo = cbTipo.getValue() != null;
        boolean hayHora = cbHora.getValue() != null && cbMinuto.getValue() != null;

        lbErrorEstudiante.setText(hayEstudiante ? "" : MENSAJE_SELECCIONAR_ESTUDIANTE);
        lbErrorDia.setText(hayDia ? "" : MENSAJE_SELECCIONAR_DIA);
        lbErrorTipo.setText(hayTipo ? "" : MENSAJE_SELECCIONAR_TIPO);
        lbErrorHora.setText(hayHora ? "" : MENSAJE_SELECCIONAR_HORA);

        return hayEstudiante && hayDia && hayTipo && hayHora;
    }

    private void registrarAsistencia() {
        AsistenciaServiceDM asistenciaDM =
                new AsistenciaServiceDM(new AsistenciaDAO(), new EstudianteDAO());
        int idEstudiante = tvEstudiantes.getSelectionModel().getSelectedItem().getIdUsuario();
        LocalTime hora = LocalTime.of(cbHora.getValue(), cbMinuto.getValue());

        try {
            OperacionResultado resultado;
            if (TEXTO_ENTRADA.equals(cbTipo.getValue())) {
                resultado = asistenciaDM.registrarEntradaExtemporanea(
                        idEstudiante, dpDia.getValue(), hora);
            } else {
                resultado = asistenciaDM.registrarSalidaExtemporanea(
                        idEstudiante, dpDia.getValue(), hora);
            }
            mostrarResultado(resultado);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void mostrarResultado(OperacionResultado resultado) {
        if (resultado.isError()) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, resultado.getMensaje(),
                    Alert.AlertType.WARNING);
        } else {
            mensajeNotificacion = resultado.getMensaje();
            cerrarVentana();
        }
    }

    private void cerrarVentana() {
        ((Stage) tfBusqueda.getScene().getWindow()).close();
    }
}
