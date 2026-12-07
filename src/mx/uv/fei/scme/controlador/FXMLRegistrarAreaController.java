/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador del formulario de registro de áreas clínicas (CU-09).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import mx.uv.fei.scme.dominio.contrato.IAreaDAO;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AreaDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarAreaController implements Initializable {

    private static final int LONGITUD_MAXIMA_CODIGO = 10;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_CUPO = 4;

    private static final String TITULO_REGISTRO = "Registrar Área";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CAMPO_EXTENSO = "Excede la longitud permitida";
    private static final String MENSAJE_CODIGO_INVALIDO = "Código inválido";
    private static final String MENSAJE_CUPO_INVALIDO = "Debe ser un número mayor a 0";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_AREA_DUPLICADA =
            "Ya existe un área con el nombre ingresado";
    private static final String MENSAJE_REGISTRO_EXITOSO =
            "El área ha sido registrada exitosamente";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    @FXML
    private TextField tfCodigo;

    @FXML
    private TextField tfNombre;

    @FXML
    private TextField tfCupo;

    @FXML
    private Label lbErrorCodigo;

    @FXML
    private Label lbErrorNombre;

    @FXML
    private Label lbErrorCupo;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Utilidades.limitarLongitud(tfCodigo, LONGITUD_MAXIMA_CODIGO);
        Utilidades.limitarLongitud(tfNombre, LONGITUD_MAXIMA_NOMBRE);
        Utilidades.configurarCampoNumerico(tfCupo, LONGITUD_MAXIMA_CUPO);
    }

    @FXML
    private void clicBtnRegistrar(ActionEvent evento) {
        if (!validarFormulario()) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DATOS_INVALIDOS,
                    Alert.AlertType.WARNING);
            return;
        }

        Area area = construirArea();
        IAreaDAO areaDAO = new AreaDAO();

        try {
            if (areaDAO.existeArea(area.getCodigo(), area.getNombre())) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_AREA_DUPLICADA,
                        Alert.AlertType.WARNING);
                return;
            }
            if (areaDAO.registrarArea(area)) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_REGISTRO_EXITOSO,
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
        Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_CANCELADO,
                Alert.AlertType.INFORMATION);
        cerrarVentana();
    }

    private boolean validarFormulario() {
        boolean codigoValido = validarCodigo();
        boolean nombreValido = Utilidades.validarLongitudCampo(tfNombre.getText(),
                LONGITUD_MAXIMA_NOMBRE, lbErrorNombre, MENSAJE_CAMPO_OBLIGATORIO,
                MENSAJE_CAMPO_EXTENSO);
        boolean cupoValido = validarCupo();

        return codigoValido && nombreValido && cupoValido;
    }

    private boolean validarCodigo() {
        String codigo = tfCodigo.getText();
        String mensaje = "";

        if (Utilidades.esTextoVacio(codigo)) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (codigo.trim().length() > LONGITUD_MAXIMA_CODIGO) {
            mensaje = MENSAJE_CAMPO_EXTENSO;
        } else if (!Utilidades.esCodigoValido(codigo)) {
            mensaje = MENSAJE_CODIGO_INVALIDO;
        }

        lbErrorCodigo.setText(mensaje);
        return mensaje.isEmpty();
    }

    private boolean validarCupo() {
        String textoCupo = tfCupo.getText();
        String mensaje = "";

        if (Utilidades.esTextoVacio(textoCupo)) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        } else {
            try {
                int cupo = Integer.parseInt(textoCupo.trim());
                if (!Utilidades.esEnteroPositivo(cupo)) {
                    mensaje = MENSAJE_CUPO_INVALIDO;
                }
            } catch (NumberFormatException excepcion) {
                mensaje = MENSAJE_CUPO_INVALIDO;
            }
        }

        lbErrorCupo.setText(mensaje);
        return mensaje.isEmpty();
    }

    private Area construirArea() {
        Area area = new Area();
        area.setCodigo(tfCodigo.getText().trim().toUpperCase());
        area.setNombre(tfNombre.getText().trim());
        area.setCupo(Integer.parseInt(tfCupo.getText().trim()));
        return area;
    }

    private void cerrarVentana() {
        tfCodigo.getScene().getWindow().hide();
    }
}
