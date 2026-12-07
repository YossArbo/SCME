/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Controlador de la ventana principal que se muestra al iniciar sesión.
 */

package mx.uv.fei.scme.controlador;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLPrincipalController {
    
    private static final String RUTA_VENTANA_REGISTRAR_PERSONAL =
            "/mx/uv/fei/scme/vista/FXMLRegistrarPersonal.fxml";
    private static final String RUTA_VENTANA_SELECCIONAR_PERSONAL =
            "/mx/uv/fei/scme/vista/FXMLSeleccionarPersonal.fxml";
    private static final String RUTA_VENTANA_ASISTENCIA_EXTEMPORANEA =
            "/mx/uv/fei/scme/vista/FXMLRegistrarAsistenciaExtemporanea.fxml";

    private static final String FORMATO_USUARIO = "%s %s - %s";
    private static final String TITULO_REGISTRAR_PERSONAL = "Registrar personal";
    private static final String TITULO_ACTUALIZAR_PERSONAL = "Actualizar personal";
    private static final String TITULO_ASISTENCIA_EXTEMPORANEA =
            "Registrar asistencia extemporánea";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_ERROR_VENTANA = "No fue posible abrir la ventana";

    @FXML
    private Label lbUsuario;
    
    private Personal personalSesion;

    public void inicializarInformacion(Personal personal) {
        this.personalSesion = personal;
        if (personal != null) {
            lbUsuario.setText(String.format(FORMATO_USUARIO, personal.getNombre(),
                    personal.getApellidos(), personal.getRol()));
        }
    }
    
    @FXML
    private void clicBtnRegistrarPersonal(ActionEvent evento) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_VENTANA_REGISTRAR_PERSONAL));
            Parent vista = cargador.load();
            FXMLRegistrarPersonalController controlador = cargador.getController();

            mostrarVentanaModal(vista, TITULO_REGISTRAR_PERSONAL);

            notificarResultado(TITULO_REGISTRAR_PERSONAL, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnActualizarPersonal(ActionEvent evento) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_VENTANA_SELECCIONAR_PERSONAL));
            Parent vista = cargador.load();
            FXMLSeleccionarPersonalController controlador = cargador.getController();
            controlador.inicializarInformacion(personalSesion);

            mostrarVentanaModal(vista, TITULO_ACTUALIZAR_PERSONAL);
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void clicBtnRegistrarAsistenciaExtemporanea(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource(RUTA_VENTANA_ASISTENCIA_EXTEMPORANEA));
            Parent vista = cargador.load();
            FXMLRegistrarAsistenciaExtemporaneaController controlador =
                    cargador.getController();

            if (controlador.inicializarInformacion()) {
                mostrarVentanaModal(vista, TITULO_ASISTENCIA_EXTEMPORANEA);
                notificarResultado(TITULO_ASISTENCIA_EXTEMPORANEA,
                        controlador.getMensajeNotificacion());
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarVentanaModal(Parent vista, String titulo) {
        Stage escenario = new Stage();
        escenario.setScene(new Scene(vista));
        escenario.setTitle(titulo);
        escenario.setResizable(false);
        escenario.initModality(Modality.APPLICATION_MODAL);
        escenario.showAndWait();
    }

    private void notificarResultado(String titulo, String mensaje) {
        if (mensaje != null) {
            Utilidades.mostrarAlertaSimple(titulo, mensaje, Alert.AlertType.INFORMATION);
        }
    }
}