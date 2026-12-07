/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 06/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador de la ventana que permite elegir al personal que se desea
 * actualizar (CU-06).
 */

package mx.uv.fei.scme.controlador;

import java.io.IOException;
import java.net.URL;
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
import mx.uv.fei.scme.dominio.PersonalServiceDM;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.PersonalDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLSeleccionarPersonalController implements Initializable {

    private static final String RUTA_VENTANA_MODIFICAR =
            "/mx/uv/fei/scme/vista/FXMLModificarPersonal.fxml";

    private static final String TITULO_ACTUALIZACION = "Actualizar personal";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_VENTANA_MODIFICAR = "Actualizar personal";
    private static final String MENSAJE_SELECCIONAR_PERSONAL =
            "Por favor, seleccione un integrante del personal para continuar";
    private static final String MENSAJE_PERSONAL_NO_ENCONTRADO =
            "No se encontró el registro de personal indicado";
    private static final String MENSAJE_ERROR_VENTANA =
            "No fue posible abrir la ventana de actualización";

    @FXML
    private TableView<Personal> tvPersonal;

    @FXML
    private TableColumn<Personal, String> tcNoPersonal;

    @FXML
    private TableColumn<Personal, String> tcNombre;

    @FXML
    private TableColumn<Personal, String> tcApellidos;

    @FXML
    private TableColumn<Personal, String> tcCorreo;

    @FXML
    private TableColumn<Personal, String> tcTelefono;

    @FXML
    private TableColumn<Personal, String> tcRol;

    private Personal personalSesion;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        tcNoPersonal.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getNoPersonal()));
        tcNombre.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        tcApellidos.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getApellidos()));
        tcCorreo.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getCorreo()));
        tcTelefono.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getTelefono()));
        tcRol.setCellValueFactory(datos -> new SimpleStringProperty(
                Utilidades.formatearRol(datos.getValue().getRol())));
    }

    public void inicializarInformacion(Personal personalSesion) {
        this.personalSesion = personalSesion;
        cargarPersonal();
    }

    @FXML
    private void clicBtnActualizar(ActionEvent evento) {
        Personal seleccionado = tvPersonal.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION,
                    MENSAJE_SELECCIONAR_PERSONAL, Alert.AlertType.WARNING);
        } else {
            recuperarPersonal(seleccionado.getIdUsuario());
        }
    }

    @FXML
    private void clicBtnCerrar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cargarPersonal() {
        PersonalServiceDM personalDM = new PersonalServiceDM(new PersonalDAO());

        try {
            List<Personal> personalActivo = personalDM.consultarPersonalActivo();
            tvPersonal.setItems(FXCollections.observableArrayList(personalActivo));
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void recuperarPersonal(int idUsuario) {
        PersonalServiceDM personalDM = new PersonalServiceDM(new PersonalDAO());

        try {
            Optional<Personal> personal = personalDM.consultarPersonal(idUsuario);
            if (personal.isPresent()) {
                abrirVentanaModificar(personal.get());
            } else {
                Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION,
                        MENSAJE_PERSONAL_NO_ENCONTRADO, Alert.AlertType.WARNING);
                cargarPersonal();
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void abrirVentanaModificar(Personal personal) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_VENTANA_MODIFICAR));
            Parent vista = cargador.load();
            FXMLModificarPersonalController controlador = cargador.getController();
            controlador.inicializarInformacion(personal, personalSesion.getRol());

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_VENTANA_MODIFICAR);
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
            cargarPersonal();
        }
    }

    private void cerrarVentana() {
        ((Stage) tvPersonal.getScene().getWindow()).close();
    }
}
