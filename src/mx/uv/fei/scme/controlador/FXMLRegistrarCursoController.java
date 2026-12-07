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
import mx.uv.fei.scme.dominio.contrato.ICursoDAO;
import mx.uv.fei.scme.dominio.pojo.Curso;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.CursoDAO;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarCursoController implements Initializable {

    private static final int LONGITUD_MAXIMA_CODIGO = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 80;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final int LONGITUD_MAXIMA_CUPO = 3;
    private static final int CUPO_MINIMO = 1;
    private static final int CUPO_MAXIMO = 200;

    private static final String TITULO_REGISTRO = "Registrar Curso";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CAMPO_EXTENSO = "Excede la longitud permitida";
    private static final String MENSAJE_CODIGO_INVALIDO = "Código inválido";
    private static final String MENSAJE_CUPO_INVALIDO = "Debe estar entre 1 y 200";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_DATO_DUPLICADO =
            "Ya existe un registro con los datos ingresados";
    private static final String MENSAJE_REGISTRO_EXITOSO =
            "El curso ha sido registrado exitosamente";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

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
        if (!validarFormulario()) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DATOS_INVALIDOS,
                    Alert.AlertType.WARNING);
            return;
        }

        Curso curso = construirCurso();
        ICursoDAO cursoDAO = new CursoDAO();

        try {
            if (cursoDAO.existeCurso(curso.getCodigo(), curso.getNombre())) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DATO_DUPLICADO,
                        Alert.AlertType.WARNING);
                return;
            }
            if (cursoDAO.registrarCurso(curso)) {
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
        boolean cupoValido = validarCupo();
        boolean nombreValido = Utilidades.validarLongitudCampo(tfNombre.getText(),
                LONGITUD_MAXIMA_NOMBRE, lbErrorNombre, MENSAJE_CAMPO_OBLIGATORIO,
                MENSAJE_CAMPO_EXTENSO);
        boolean descripcionValida = Utilidades.validarLongitudCampo(taDescripcion.getText(),
                LONGITUD_MAXIMA_DESCRIPCION, lbErrorDescripcion, MENSAJE_CAMPO_OBLIGATORIO,
                MENSAJE_CAMPO_EXTENSO);

        return codigoValido && cupoValido && nombreValido && descripcionValida;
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
                if (cupo < CUPO_MINIMO || cupo > CUPO_MAXIMO) {
                    mensaje = MENSAJE_CUPO_INVALIDO;
                }
            } catch (NumberFormatException excepcion) {
                mensaje = MENSAJE_CUPO_INVALIDO;
            }
        }

        lbErrorCupo.setText(mensaje);
        return mensaje.isEmpty();
    }

    private Curso construirCurso() {
        Curso curso = new Curso();
        curso.setCodigo(tfCodigo.getText().trim().toUpperCase());
        curso.setCupo(Integer.parseInt(tfCupo.getText().trim()));
        curso.setNombre(tfNombre.getText().trim());
        curso.setDescripcion(taDescripcion.getText().trim());
        return curso;
    }

    private void cerrarVentana() {
        tfCodigo.getScene().getWindow().hide();
    }
}
