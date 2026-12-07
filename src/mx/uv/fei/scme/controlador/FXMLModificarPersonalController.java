/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 06/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Controlador de la ventana para actualizar o eliminar personal (CU-06).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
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
public class FXMLModificarPersonalController {
    
    private static final int LONGITUD_MAXIMA_NO_PERSONAL = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 80;
    private static final int LONGITUD_MAXIMA_TELEFONO = 10;
    private static final int LONGITUD_MAXIMA_CORREO = 100;
    private static final int LONGITUD_MAXIMA_ESPECIALIDAD = 60;
    
    private static final String TITULO_ACTUALIZACION = "Actualizar personal";
    private static final String TITULO_ELIMINACION = "Eliminar personal";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_CONFIRMAR_ELIMINACION =
            "¿Está seguro de que desea eliminar este usuario? "
            + "Esta acción no podrá ser revertida.";
    private static final String TEXTO_ESPECIALIDAD_NO_APLICA =
            "No aplica para personal administrativo";
    private static final String TEXTO_ESPECIALIDAD_EJEMPLO = "Ej. Pediatría";
    private static final String PATRON_ESPACIOS = "\\s+";
    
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
    private CheckBox chkTutor;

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
    
    private int idUsuario;
    private Rol rolOriginal;
    private Rol rolSesion;
    private String mensajeNotificacion;
    
public void inicializarInformacion(Personal personal, Rol rolSesion) {
        this.idUsuario = personal.getIdUsuario();
        this.rolOriginal = personal.getRol();
        this.rolSesion = rolSesion;

        tfNoPersonal.setText(personal.getNoPersonal());
        tfNombre.setText(personal.getNombre());
        tfApellidos.setText(personal.getApellidos());
        tfTelefono.setText(personal.getTelefono());
        tfCorreo.setText(personal.getCorreo());
        configurarEspecialidad(personal);
        configurarCasillaTutor();
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    @FXML
    private void clicBtnGuardar(ActionEvent evento) {
        if (validarFormulario()) {
            actualizarPersonal();
        } else {
            Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION, MENSAJE_CAMPOS_INVALIDOS,
                    Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void clicBtnEliminar(ActionEvent evento) {
        boolean confirmada = Utilidades.mostrarAlertaConfirmacion(TITULO_ELIMINACION,
                MENSAJE_CONFIRMAR_ELIMINACION);

        if (confirmada) {
            eliminarPersonal();
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        mensajeNotificacion = MENSAJE_OPERACION_CANCELADA;
        cerrarVentana();
    }
    
    private void configurarEspecialidad(Personal personal) {
        boolean aplicaEspecialidad = personal.getRol() == Rol.DOCENTE
                || personal.getRol() == Rol.TUTOR;

        if (aplicaEspecialidad) {
            tfEspecialidad.setText(personal.getEspecialidad());
            tfEspecialidad.setPromptText(TEXTO_ESPECIALIDAD_EJEMPLO);
        } else {
            tfEspecialidad.clear();
            tfEspecialidad.setPromptText(TEXTO_ESPECIALIDAD_NO_APLICA);
        }
        tfEspecialidad.setDisable(!aplicaEspecialidad);
    }
    
    /* Solo la coordinadora puede asignar el rol TUTOR, y solo a un DOCENTE.
        Un TUTOR conserva el rol.*/
    private void configurarCasillaTutor() {
        chkTutor.setSelected(rolOriginal == Rol.TUTOR);
        chkTutor.setDisable(!(rolOriginal == Rol.DOCENTE && rolSesion == Rol.COORDINADORA));
    }
    
    private boolean validarFormulario() {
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

        return esNoPersonalValido && esNombreValido && sonApellidosValidos
                && esTelefonoValido && esCorreoValido && esEspecialidadValida;
    }
    
    private boolean validarEspecialidad() {
        boolean esValida = true;

        if (!tfEspecialidad.isDisable()) {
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
    
    private void actualizarPersonal() {
        PersonalServiceDM personalDM = new PersonalServiceDM(new PersonalDAO());

        try {
            OperacionResultado resultado = personalDM.actualizarPersonal(
                    construirPersonal(), rolOriginal, rolSesion);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION, resultado.getMensaje(),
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
    
    private void eliminarPersonal() {
        PersonalServiceDM personalDM = new PersonalServiceDM(new PersonalDAO());

        try {
            OperacionResultado resultado = personalDM.eliminarPersonal(idUsuario);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_ELIMINACION, resultado.getMensaje(),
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
        personal.setIdUsuario(idUsuario);
        personal.setRol(chkTutor.isSelected() ? Rol.TUTOR : rolOriginal);
        personal.setNoPersonal(tfNoPersonal.getText().trim());
        personal.setNombre(tfNombre.getText().trim());
        personal.setApellidos(tfApellidos.getText().trim());
        personal.setTelefono(obtenerTelefono());
        personal.setCorreo(tfCorreo.getText().trim());
        if (!tfEspecialidad.isDisable()) {
            personal.setEspecialidad(tfEspecialidad.getText().trim());
        }
        return personal;
    }
    
        private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
}
