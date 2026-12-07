/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 06/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Controlador de la ventana para registrar personal (CU-05).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.PersonalServiceDM;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.dominio.pojo.Rol;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.PersonalDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author heyoa
 */
public class FXMLRegistrarPersonalController implements Initializable {
    
    private static final int LONGITUD_MAXIMA_NO_PERSONAL = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 80;
    private static final int LONGITUD_MAXIMA_TELEFONO = 10;
    private static final int LONGITUD_MAXIMA_CORREO = 100;
    private static final int LONGITUD_MAXIMA_ESPECIALIDAD = 60;
    
    private static final String TITULO_REGISTRO = "Registrar personal";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_ROL_OBLIGATORIO = "Seleccione un rol";
    private static final String TEXTO_ESPECIALIDAD_NO_APLICA =
            "No aplica para personal administrativo";
    private static final String TEXTO_ESPECIALIDAD_EJEMPLO = "Ej. Pediatría";
    private static final String PATRON_ESPACIOS = "\\s+";
    
    @FXML
    private ComboBox<Rol> cbRol;

    @FXML
    private TextField tfNoPersonal;

    @FXML
    private TextField tfNombre;

    @FXML
    private TextField tfApellidos;

    @FXML
    private TextField tfTelefono;

    @FXML
    private TextField tfCorreo;

    @FXML
    private TextField tfEspecialidad;

    @FXML
    private Label lbErrorRol;

    @FXML
    private Label lbErrorNoPersonal;

    @FXML
    private Label lbErrorNombre;

    @FXML
    private Label lbErrorApellidos;

    @FXML
    private Label lbErrorTelefono;

    @FXML
    private Label lbErrorCorreo;

    @FXML
    private Label lbErrorEspecialidad;
    
    private String mensajeNotificacion;
   
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        cbRol.getItems().addAll(Rol.DOCENTE, Rol.ADMINISTRATIVO);
        cbRol.setConverter(new StringConverter<Rol>() {
            @Override
            public String toString(Rol rol) {
                return Utilidades.formatearRol(rol);
            }

            @Override
            public Rol fromString(String texto) {
                return null;
            }
        });
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    @FXML
    private void accionSeleccionarRol(ActionEvent evento) {
        boolean esAdministrativo = cbRol.getValue() == Rol.ADMINISTRATIVO;

        if (esAdministrativo) {
            tfEspecialidad.clear();
            tfEspecialidad.setPromptText(TEXTO_ESPECIALIDAD_NO_APLICA);
        } else {
            tfEspecialidad.setPromptText(TEXTO_ESPECIALIDAD_EJEMPLO);
        }
        lbErrorEspecialidad.setText("");
        tfEspecialidad.setDisable(esAdministrativo);
    }

    @FXML
    private void clicBtnGuardar(ActionEvent evento) {
        if (validarFormulario()) {
            registrarPersonal();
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

    private boolean validarFormulario() {
        boolean esRolValido = validarRol();
        boolean esNoPersonalValido = Utilidades.validarCampo(tfNoPersonal.getText(),
                LONGITUD_MAXIMA_NO_PERSONAL,
                Utilidades.esNumeroPersonalValido(tfNoPersonal.getText()), lbErrorNoPersonal);
        boolean esNombreValido = Utilidades.validarCampo(tfNombre.getText(),
                LONGITUD_MAXIMA_NOMBRE, Utilidades.esNombreValido(tfNombre.getText()),
                lbErrorNombre);
        boolean sonApellidosValidos = Utilidades.validarCampo(tfApellidos.getText(),
                LONGITUD_MAXIMA_APELLIDOS, Utilidades.esNombreValido(tfApellidos.getText()),
                lbErrorApellidos);
        boolean esTelefonoValido = Utilidades.validarCampo(obtenerTelefono(),
                LONGITUD_MAXIMA_TELEFONO, Utilidades.esTelefonoValido(obtenerTelefono()),
                lbErrorTelefono);
        boolean esCorreoValido = Utilidades.validarCampo(tfCorreo.getText(),
                LONGITUD_MAXIMA_CORREO, Utilidades.esCorreoValido(tfCorreo.getText()),
                lbErrorCorreo);
        boolean esEspecialidadValida = validarEspecialidad();

        return esRolValido && esNoPersonalValido && esNombreValido && sonApellidosValidos
                && esTelefonoValido && esCorreoValido && esEspecialidadValida;
    }

    private boolean validarRol() {
        boolean esValido = cbRol.getValue() != null;

        lbErrorRol.setText(esValido ? "" : MENSAJE_ROL_OBLIGATORIO);
        return esValido;
    }

    private boolean validarEspecialidad() {
        boolean esValida = true;

        if (cbRol.getValue() == Rol.DOCENTE) {
            esValida = Utilidades.validarCampo(tfEspecialidad.getText(),
                    LONGITUD_MAXIMA_ESPECIALIDAD,
                    Utilidades.esNombreValido(tfEspecialidad.getText()), lbErrorEspecialidad);
        } else {
            lbErrorEspecialidad.setText("");
        }

        return esValida;
    }

    private String obtenerTelefono() {
        return tfTelefono.getText().replaceAll(PATRON_ESPACIOS, "");
    }

    private void registrarPersonal() {
        PersonalServiceDM personalDM = new PersonalServiceDM(new PersonalDAO());

        try {
            OperacionResultado resultado = personalDM.registrarPersonal(construirPersonal());
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                mensajeNotificacion = resultado.getMensaje();
                cerrarVentana();
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private Personal construirPersonal() {
        Personal personal = new Personal();
        personal.setRol(cbRol.getValue());
        personal.setNoPersonal(tfNoPersonal.getText().trim());
        personal.setNombre(tfNombre.getText().trim());
        personal.setApellidos(tfApellidos.getText().trim());
        personal.setTelefono(obtenerTelefono());
        personal.setCorreo(tfCorreo.getText().trim());
        if (cbRol.getValue() == Rol.DOCENTE) {
            personal.setEspecialidad(tfEspecialidad.getText().trim());
        }
        return personal;
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
    
}
