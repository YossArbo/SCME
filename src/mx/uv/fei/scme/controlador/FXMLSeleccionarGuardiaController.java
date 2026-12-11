/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Controlador de la ventana que permite elegir la guardia que se desea
 * actualizar (CU-26).
 */

package mx.uv.fei.scme.controlador;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import mx.uv.fei.scme.dominio.GuardiaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLSeleccionarGuardiaController implements Initializable {

    private static final String RUTA_VENTANA_ACTUALIZAR =
            "/mx/uv/fei/scme/vista/FXMLActualizarGuardia.fxml";

    private static final String FORMATO_DIA = "dd/MM/yyyy";
    private static final String FORMATO_HORA = "HH:mm";
    private static final String TITULO_ACTUALIZACION = "Actualizar guardia";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_SELECCIONAR_GUARDIA =
            "Por favor, seleccione una guardia para continuar";
    private static final String MENSAJE_GUARDIA_NO_ENCONTRADA =
            "No se encontró la guardia indicada";
    private static final String MENSAJE_ERROR_VENTANA =
            "No fue posible abrir la ventana de actualización";

    @FXML
    private TableView<Guardia> tvGuardias;

    @FXML
    private TableColumn<Guardia, String> colDiaCubierto;

    @FXML
    private TableColumn<Guardia, String> colHoraEntrada;

    @FXML
    private TableColumn<Guardia, String> colHoraSalida;

    private final GuardiaServiceDM guardiaDM = new GuardiaServiceDM();

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        DateTimeFormatter formatoDia = DateTimeFormatter.ofPattern(FORMATO_DIA);
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern(FORMATO_HORA);

        colDiaCubierto.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getDiaCubierto().format(formatoDia)));
        colHoraEntrada.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getHoraEntrada().format(formatoHora)));
        colHoraSalida.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getHoraSalida().format(formatoHora)));
    }

    public void inicializarInformacion() {
        cargarGuardias();
    }

    @FXML
    private void clicBtnActualizar(ActionEvent evento) {
        Guardia seleccionada = tvGuardias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION,
                    MENSAJE_SELECCIONAR_GUARDIA, Alert.AlertType.WARNING);
        } else {
            recuperarGuardia(seleccionada.getIdGuardia());
        }
    }

    @FXML
    private void clicBtnCerrar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cargarGuardias() {
        try {
            List<Guardia> guardias = guardiaDM.consultarGuardiasActivas();
            tvGuardias.setItems(FXCollections.observableArrayList(guardias));
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void recuperarGuardia(int idGuardia) {
        try {
            Optional<Guardia> guardia = guardiaDM.consultarGuardia(idGuardia);
            if (guardia.isPresent()) {
                abrirVentanaActualizar(guardia.get());
            } else {
                Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION,
                        MENSAJE_GUARDIA_NO_ENCONTRADA, Alert.AlertType.WARNING);
                cargarGuardias();
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void abrirVentanaActualizar(Guardia guardia) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_VENTANA_ACTUALIZAR));
            Parent vista = cargador.load();
            FXMLActualizarGuardiaController controlador = cargador.getController();
            controlador.inicializarInformacion(guardia);

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_ACTUALIZACION);
            escenario.setResizable(false);
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

            notificarResultado(controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    private void notificarResultado(String mensaje) {
        if (mensaje != null) {
            Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION, mensaje,
                    Alert.AlertType.INFORMATION);
            cargarGuardias();
        }
    }

    private void cerrarVentana() {
        ((Stage) tvGuardias.getScene().getWindow()).close();
    }
}
