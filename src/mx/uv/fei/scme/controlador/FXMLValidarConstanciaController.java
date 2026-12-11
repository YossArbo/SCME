/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador de la consulta y selección de constancias para validar (CU-29).
 */

package mx.uv.fei.scme.controlador;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import mx.uv.fei.scme.dominio.ConstanciaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Notificador;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLValidarConstanciaController implements Initializable {

    private static final int LONGITUD_MAXIMA_CRITERIO = 100;
    private static final String RUTA_REVISION_CONSTANCIA =
            "/mx/uv/fei/scme/vista/FXMLRevisionConstancia.fxml";

    private static final String TITULO_VALIDAR = "Validar Constancia";
    private static final String TITULO_REVISION = "Revisión de Constancia";
    private static final String MENSAJE_SELECCION_INCOMPLETA =
            "Seleccione una constancia y un estado válido para continuar";
    private static final String MENSAJE_SELECCION_PDF =
            "Seleccione una constancia de la tabla para agregar un PDF";
    private static final String MENSAJE_ERROR_ARCHIVO =
            "No fue posible guardar el archivo PDF seleccionado";
    private static final String MENSAJE_ERROR_VENTANA =
            "No fue posible abrir la ventana de revisión";

    private final ConstanciaServiceDM constanciaDM = new ConstanciaServiceDM();

    @FXML
    private TextField tfCriterio;

    @FXML
    private TableView<Constancia> tvConstancias;

    @FXML
    private TableColumn<Constancia, Number> colId;

    @FXML
    private TableColumn<Constancia, String> colDocumento;

    @FXML
    private TableColumn<Constancia, String> colEstudiante;

    @FXML
    private TableColumn<Constancia, String> colArea;

    @FXML
    private TableColumn<Constancia, String> colEstado;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Utilidades.limitarLongitud(tfCriterio, LONGITUD_MAXIMA_CRITERIO);
        configurarTabla();
        cargarConstancias();
    }

    @FXML
    private void clicBtnBuscar(ActionEvent evento) {
        try {
            List<Constancia> constancias = constanciaDM.buscarPorCriterio(tfCriterio.getText());
            tvConstancias.getItems().setAll(constancias);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnAgregarPdf(ActionEvent evento) {
        Constancia seleccionada = tvConstancias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(TITULO_VALIDAR, MENSAJE_SELECCION_PDF,
                    Alert.AlertType.WARNING);
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar constancia en PDF");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos PDF (*.pdf)", "*.pdf"));
        File archivo = selector.showOpenDialog(tvConstancias.getScene().getWindow());
        if (archivo == null) {
            return;
        }

        try {
            byte[] contenidoPdf = Files.readAllBytes(archivo.toPath());
            OperacionResultado resultado =
                    constanciaDM.actualizarDocumento(seleccionada, contenidoPdf);
            Alert.AlertType tipo = resultado.isError()
                    ? Alert.AlertType.WARNING : Alert.AlertType.INFORMATION;
            Utilidades.mostrarAlertaSimple(TITULO_VALIDAR, resultado.getMensaje(), tipo);
            if (!resultado.isError()) {
                clicBtnBuscar(null);
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_ARCHIVO,
                    Alert.AlertType.ERROR);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnValidar(ActionEvent evento) {
        Constancia seleccionada = tvConstancias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(TITULO_VALIDAR, MENSAJE_SELECCION_INCOMPLETA,
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            Constancia detalle = constanciaDM.obtenerDetalle(seleccionada.getIdInscripcion());
            if (detalle == null) {
                Utilidades.mostrarAlertaSimple(TITULO_VALIDAR, "Sin resultados",
                        Alert.AlertType.WARNING);
                return;
            }
            abrirRevision(detalle);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnRegresar(ActionEvent evento) {
        tvConstancias.getScene().getWindow().hide();
    }

    private void configurarTabla() {
        tvConstancias.setPlaceholder(new Label("Sin resultados"));
        colId.setCellValueFactory(
                celda -> new SimpleIntegerProperty(celda.getValue().getIdInscripcion()));
        colDocumento.setCellValueFactory(celda -> {
            byte[] documento = celda.getValue().getDocumento();
            String etiqueta = documento != null && documento.length > 0
                    ? "PDF (" + Math.max(1, documento.length / 1024) + " KB)"
                    : "Sin PDF";
            return new SimpleStringProperty(etiqueta);
        });
        colEstudiante.setCellValueFactory(celda -> {
            Constancia constancia = celda.getValue();
            String etiqueta = constancia.getMatriculaEstudiante() + " - "
                    + constancia.getNombreEstudiante();
            return new SimpleStringProperty(etiqueta);
        });
        colArea.setCellValueFactory(celda -> {
            String area = celda.getValue().getAreaEstudiante();
            return new SimpleStringProperty(
                    Utilidades.esTextoVacio(area) ? "Sin área" : area);
        });
        colEstado.setCellValueFactory(
                celda -> new SimpleStringProperty(celda.getValue().getEstado().name()));
    }

    private void cargarConstancias() {
        try {
            tvConstancias.getItems().setAll(constanciaDM.obtenerConstancias());
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void abrirRevision(Constancia constancia) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_REVISION_CONSTANCIA));
            Parent vista = cargador.load();
            FXMLRevisionConstanciaController controlador = cargador.getController();
            controlador.inicializarConstancia(constancia);

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_REVISION);
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setResizable(true);
            escenario.setMinWidth(740);
            escenario.setMinHeight(480);
            Notificador.ocultar();
            escenario.showAndWait();

            if (controlador.getMensajeNotificacion() != null) {
                Utilidades.mostrarAlertaSimple(TITULO_REVISION,
                        controlador.getMensajeNotificacion(), Alert.AlertType.INFORMATION);
            }
            if (controlador.seActualizo()) {
                clicBtnBuscar(null);
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
}
