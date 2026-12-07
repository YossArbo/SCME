/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador del formulario de registro de estudiantes (CU-02).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.EstudianteServiceDM;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarEstudianteController implements Initializable {

    private static final int LONGITUD_MAXIMA_MATRICULA = 12;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 80;
    private static final int LONGITUD_MAXIMA_TELEFONO = 15;
    private static final int LONGITUD_MAXIMA_CORREO = 100;

    private static final String TITULO_REGISTRO = "Registrar Estudiante";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

    private final EstudianteServiceDM estudianteDM = new EstudianteServiceDM();

    @FXML
    private TextField tfMatricula;

    @FXML
    private TextField tfNombre;

    @FXML
    private TextField tfApellidos;

    @FXML
    private TextField tfTelefono;

    @FXML
    private TextField tfCorreo;

    @FXML
    private ComboBox<Area> cbArea;

    @FXML
    private Label lbErrorMatricula;

    @FXML
    private Label lbErrorNombre;

    @FXML
    private Label lbErrorApellidos;

    @FXML
    private Label lbErrorTelefono;

    @FXML
    private Label lbErrorCorreo;

    @FXML
    private Label lbErrorArea;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        configurarLimitesCampos();
        configurarComboAreas();
        cargarAreasDisponibles();
    }

    @FXML
    private void clicBtnRegistrar(ActionEvent evento) {
        actualizarIndicadoresVacios();

        Estudiante estudiante = construirEstudiante();

        try {
            OperacionResultado resultado = estudianteDM.registrarEstudiante(estudiante);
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

    private void configurarLimitesCampos() {
        Utilidades.limitarLongitud(tfMatricula, LONGITUD_MAXIMA_MATRICULA);
        Utilidades.limitarLongitud(tfNombre, LONGITUD_MAXIMA_NOMBRE);
        Utilidades.limitarLongitud(tfApellidos, LONGITUD_MAXIMA_APELLIDOS);
        Utilidades.limitarLongitud(tfTelefono, LONGITUD_MAXIMA_TELEFONO);
        Utilidades.limitarLongitud(tfCorreo, LONGITUD_MAXIMA_CORREO);
    }

    private void configurarComboAreas() {
        cbArea.setConverter(new StringConverter<Area>() {
            @Override
            public String toString(Area area) {
                if (area == null) {
                    return "";
                }
                return area.getNombre();
            }

            @Override
            public Area fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarAreasDisponibles() {
        try {
            List<Area> areas = estudianteDM.obtenerAreasDisponibles();
            cbArea.getItems().setAll(areas);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void actualizarIndicadoresVacios() {
        lbErrorMatricula.setText(
                Utilidades.esTextoVacio(tfMatricula.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorNombre.setText(
                Utilidades.esTextoVacio(tfNombre.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorApellidos.setText(
                Utilidades.esTextoVacio(tfApellidos.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorTelefono.setText(
                Utilidades.esTextoVacio(tfTelefono.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorCorreo.setText(
                Utilidades.esTextoVacio(tfCorreo.getText()) ? MENSAJE_CAMPO_OBLIGATORIO : "");
        lbErrorArea.setText(cbArea.getValue() == null ? MENSAJE_CAMPO_OBLIGATORIO : "");
    }

    private Estudiante construirEstudiante() {
        Estudiante estudiante = new Estudiante();
        estudiante.setMatricula(tfMatricula.getText());
        estudiante.setNombre(tfNombre.getText());
        estudiante.setApellidos(tfApellidos.getText());
        estudiante.setTelefono(tfTelefono.getText());
        estudiante.setCorreo(tfCorreo.getText());
        Area area = cbArea.getValue();
        if (area != null) {
            estudiante.setIdArea(area.getIdArea());
        }
        return estudiante;
    }

    private void cerrarVentana() {
        tfMatricula.getScene().getWindow().hide();
    }
}
