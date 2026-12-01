/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Controlador de la ventana de inicio de sesión.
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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import mx.uv.fei.scme.dominio.AutenticacionServiceDM;
import mx.uv.fei.scme.dominio.pojo.Autenticacion;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AutenticacionDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLAutenticacionController {

    private static final String RUTA_VENTANA_PRINCIPAL =
            "/mx/uv/fei/scme/vista/FXMLPrincipal.fxml";
    private static final int LONGITUD_MAXIMA_USUARIO = 45;
    private static final int LONGITUD_MAXIMA_CONTRASENIA = 64;

    private static final String TITULO_ACCESO = "Inicio de sesión";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_PRINCIPAL = "SCME - Módulo de Gestión";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CAMPO_EXTENSO = "Excede la longitud permitida";
    private static final String MENSAJE_ERROR_VENTANA =
            "No fue posible abrir la ventana principal";

    @FXML
    private TextField tfUsuario;

    @FXML
    private PasswordField pfContrasenia;

    @FXML
    private Label lbErrorUsuario;

    @FXML
    private Label lbErrorContrasenia;

    @FXML
    private void clicBtnIngresar(ActionEvent evento) {
        boolean esUsuarioValido = validarCampo(tfUsuario.getText().trim(),
                LONGITUD_MAXIMA_USUARIO, lbErrorUsuario);
        boolean esContraseniaValida = validarCampo(pfContrasenia.getText(),
                LONGITUD_MAXIMA_CONTRASENIA, lbErrorContrasenia);

        if (esUsuarioValido && esContraseniaValida) {
            validarCredenciales(tfUsuario.getText(), pfContrasenia.getText());
        }
    }

    private boolean validarCampo(String texto, int longitudMaxima, Label etiquetaError) {
        String mensajeError = "";

        if (texto.trim().isEmpty()) {
            mensajeError = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (texto.length() > longitudMaxima) {
            mensajeError = MENSAJE_CAMPO_EXTENSO;
        }

        etiquetaError.setText(mensajeError);
        return mensajeError.isEmpty();
    }

    private void validarCredenciales(String nombreUsuario, String contrasenia) {
        AutenticacionServiceDM autenticacionDM =
                new AutenticacionServiceDM(new AutenticacionDAO());

        try {
            Autenticacion respuesta =
                    autenticacionDM.verificarCredenciales(nombreUsuario, contrasenia);
            if (respuesta.isCredencialesCorrectas()) {
                Utilidades.mostrarAlertaSimple(TITULO_ACCESO, respuesta.getMensaje(),
                        Alert.AlertType.INFORMATION);
                irVentanaPrincipal(respuesta.getPersonal());
            } else {
                pfContrasenia.clear();
                Utilidades.mostrarAlertaSimple(TITULO_ACCESO, respuesta.getMensaje(),
                        Alert.AlertType.WARNING);
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void irVentanaPrincipal(Personal personal) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_VENTANA_PRINCIPAL));
            Parent vista = cargador.load();
            FXMLPrincipalController controlador = cargador.getController();
            controlador.inicializarInformacion(personal);

            Stage escenarioPrincipal = new Stage();
            escenarioPrincipal.setScene(new Scene(vista));
            escenarioPrincipal.setTitle(TITULO_PRINCIPAL);
            escenarioPrincipal.initModality(Modality.APPLICATION_MODAL);
            tfUsuario.getScene().getWindow().hide();
            escenarioPrincipal.showAndWait();
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
}