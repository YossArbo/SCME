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
import mx.uv.fei.scme.dominio.AreaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarAreaController implements Initializable {

    private static final int LONGITUD_MAXIMA_CODIGO = 10;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_CUPO = 4;

    private static final String TITULO_REGISTRO = "Registrar Área";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    private final AreaServiceDM areaDM = new AreaServiceDM();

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
        actualizarIndicadoresVacios();

        Area area = construirArea();

        try {
            OperacionResultado resultado = areaDM.registrarArea(area);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, resultado.getMensaje(),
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

    private void actualizarIndicadoresVacios() {
        lbErrorCodigo.setText(
                Utilidades.esTextoVacio(tfCodigo.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorNombre.setText(
                Utilidades.esTextoVacio(tfNombre.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorCupo.setText(
                Utilidades.esTextoVacio(tfCupo.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
    }

    private Area construirArea() {
        Area area = new Area();
        area.setCodigo(tfCodigo.getText());
        area.setNombre(tfNombre.getText());
        String textoCupo = tfCupo.getText();
        if (!Utilidades.esTextoVacio(textoCupo)) {
            try {
                area.setCupo(Integer.parseInt(textoCupo.trim()));
            } catch (NumberFormatException excepcion) {
                area.setCupo(0);
            }
        }
        return area;
    }

    private void cerrarVentana() {
        tfCodigo.getScene().getWindow().hide();
    }
}
