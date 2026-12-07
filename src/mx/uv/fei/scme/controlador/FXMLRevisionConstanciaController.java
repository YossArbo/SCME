/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador del detalle y actualización de estado de una constancia (CU-29).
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
import javafx.scene.control.TextArea;
import mx.uv.fei.scme.dominio.ConstanciaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.dominio.pojo.EstadoConstancia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRevisionConstanciaController implements Initializable {

    private static final int LONGITUD_MAXIMA_COMENTARIOS = 255;

    private static final String TITULO_REVISION = "Revisión de Constancia";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    private final ConstanciaServiceDM constanciaDM = new ConstanciaServiceDM();
    private Constancia constanciaActual;
    private boolean actualizada;

    @FXML
    private Label lbDocumento;

    @FXML
    private Label lbEstudiante;

    @FXML
    private Label lbCurso;

    @FXML
    private Label lbFolio;

    @FXML
    private Label lbVistaPreviaDetalle;

    @FXML
    private ComboBox<EstadoConstancia> cbEstado;

    @FXML
    private TextArea taComentarios;

    @FXML
    private Label lbErrorEstado;

    @FXML
    private Label lbErrorComentarios;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Utilidades.limitarLongitud(taComentarios, LONGITUD_MAXIMA_COMENTARIOS);
        cbEstado.getItems().setAll(EstadoConstancia.values());
    }

    public void inicializarConstancia(Constancia constancia) {
        this.constanciaActual = constancia;
        if (constancia != null) {
            lbDocumento.setText("Documento: " + constancia.getDocumento());
            lbEstudiante.setText("Estudiante: " + constancia.getMatriculaEstudiante()
                    + " - " + constancia.getNombreEstudiante());
            lbCurso.setText("Curso: " + constancia.getNombreCurso());
            String folio = Utilidades.esTextoVacio(constancia.getFolio())
                    ? "Sin folio asignado" : constancia.getFolio();
            lbFolio.setText("Folio: " + folio);
            lbVistaPreviaDetalle.setText("Se hace constar que el estudiante "
                    + constancia.getNombreEstudiante() + " ("
                    + constancia.getMatriculaEstudiante() + ") cursó "
                    + constancia.getNombreCurso() + ".\nArchivo: "
                    + constancia.getDocumento());
            cbEstado.setValue(constancia.getEstado());
            if (constancia.getComentarios() != null) {
                taComentarios.setText(constancia.getComentarios());
            }
        }
    }

    public boolean seActualizo() {
        return actualizada;
    }

    @FXML
    private void clicBtnGuardar(ActionEvent evento) {
        lbErrorEstado.setText("");
        lbErrorComentarios.setText("");

        try {
            OperacionResultado resultado = constanciaDM.actualizarValidacion(
                    constanciaActual, cbEstado.getValue(), taComentarios.getText());
            if (resultado.isError()) {
                if (cbEstado.getValue() == null) {
                    lbErrorEstado.setText(resultado.getMensaje());
                } else {
                    lbErrorComentarios.setText(resultado.getMensaje());
                }
                Utilidades.mostrarAlertaSimple(TITULO_REVISION, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                actualizada = true;
                Utilidades.mostrarAlertaSimple(TITULO_REVISION, resultado.getMensaje(),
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
        Utilidades.mostrarAlertaSimple(TITULO_REVISION, MENSAJE_CANCELADO,
                Alert.AlertType.INFORMATION);
        cerrarVentana();
    }

    private void cerrarVentana() {
        cbEstado.getScene().getWindow().hide();
    }
}
