/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador del formulario de registro de cursos del catálogo (CU-13).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import mx.uv.fei.scme.dominio.CursoServiceDM;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarCursoController implements Initializable {

    private static final int LONGITUD_MAXIMA_CODIGO = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 80;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final int LONGITUD_MAXIMA_CUPO = 3;

    private static final String TITULO_REGISTRO = "Registrar Curso";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    private final CursoServiceDM cursoDM = new CursoServiceDM();

    @FXML
    private TextField tfCodigo;

    @FXML
    private TextField tfCupo;

    @FXML
    private TextField tfNombre;

    @FXML
    private TextArea taDescripcion;

    @FXML
    private Label lbErrorCodigo;

    @FXML
    private Label lbErrorCupo;

    @FXML
    private Label lbErrorNombre;

    @FXML
    private Label lbErrorDescripcion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Utilidades.limitarLongitud(tfCodigo, LONGITUD_MAXIMA_CODIGO);
        Utilidades.configurarCampoNumerico(tfCupo, LONGITUD_MAXIMA_CUPO);
        Utilidades.limitarLongitud(tfNombre, LONGITUD_MAXIMA_NOMBRE);
        Utilidades.limitarLongitud(taDescripcion, LONGITUD_MAXIMA_DESCRIPCION);
    }

    @FXML
    private void clicBtnRegistrar(ActionEvent evento) {
        actualizarIndicadoresVacios();

        Curso curso = construirCurso();

        try {
            OperacionResultado resultado = cursoDM.registrarCurso(curso);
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
        lbErrorCupo.setText(
                Utilidades.esTextoVacio(tfCupo.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorNombre.setText(
                Utilidades.esTextoVacio(tfNombre.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorDescripcion.setText(Utilidades.esTextoVacio(taDescripcion.getText())
                ? MENSAJE_CAMPO_OBLIGATORIO : "");
    }

    private Curso construirCurso() {
        Curso curso = new Curso();
        curso.setCodigo(tfCodigo.getText());
        curso.setNombre(tfNombre.getText());
        curso.setDescripcion(taDescripcion.getText());
        String textoCupo = tfCupo.getText();
        if (!Utilidades.esTextoVacio(textoCupo)) {
            try {
                curso.setCupo(Integer.parseInt(textoCupo.trim()));
            } catch (NumberFormatException excepcion) {
                curso.setCupo(0);
            }
        }
        return curso;
    }

    private void cerrarVentana() {
        tfCodigo.getScene().getWindow().hide();
    }
}
