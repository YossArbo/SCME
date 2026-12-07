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
import mx.uv.fei.scme.dominio.contrato.IAreaDAO;
import mx.uv.fei.scme.dominio.contrato.IEstudianteDAO;
import mx.uv.fei.scme.dominio.pojo.Area;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AreaDAO;
import mx.uv.fei.scme.modelo.dao.EstudianteDAO;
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
    private static final String MENSAJE_CAMPO_EXTENSO = "Excede la longitud permitida";
    private static final String MENSAJE_MATRICULA_INVALIDA = "Formato de matrícula inválido";
    private static final String MENSAJE_TELEFONO_INVALIDO = "Formato de teléfono inválido";
    private static final String MENSAJE_CORREO_INVALIDO = "Formato de correo inválido";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_DATO_DUPLICADO =
            "Ya existe un registro con los datos ingresados";
    private static final String MENSAJE_REGISTRO_EXITOSO =
            "El estudiante ha sido registrado exitosamente";
    private static final String MENSAJE_CANCELADO = "Operación cancelada";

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
        if (!validarFormulario()) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DATOS_INVALIDOS,
                    Alert.AlertType.WARNING);
            return;
        }

        Estudiante estudiante = construirEstudiante();
        IEstudianteDAO estudianteDAO = new EstudianteDAO();

        try {
            if (estudianteDAO.existeDatoRegistrado(estudiante)) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DATO_DUPLICADO,
                        Alert.AlertType.WARNING);
                return;
            }
            OperacionResultado resultado = estudianteDAO.registrarEstudiante(estudiante);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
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
        IAreaDAO areaDAO = new AreaDAO();

        try {
            List<Area> areas = areaDAO.obtenerAreas();
            cbArea.getItems().setAll(areas);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private boolean validarFormulario() {
        boolean matriculaValida = validarMatricula();
        boolean nombreValido = Utilidades.validarLongitudCampo(tfNombre.getText(),
                LONGITUD_MAXIMA_NOMBRE, lbErrorNombre, MENSAJE_CAMPO_OBLIGATORIO,
                MENSAJE_CAMPO_EXTENSO);
        boolean apellidosValidos = Utilidades.validarLongitudCampo(tfApellidos.getText(),
                LONGITUD_MAXIMA_APELLIDOS, lbErrorApellidos, MENSAJE_CAMPO_OBLIGATORIO,
                MENSAJE_CAMPO_EXTENSO);
        boolean telefonoValido = validarTelefono();
        boolean correoValido = validarCorreo();
        boolean areaValida = validarArea();

        return matriculaValida && nombreValido && apellidosValidos
                && telefonoValido && correoValido && areaValida;
    }

    private boolean validarMatricula() {
        String matricula = tfMatricula.getText();
        String mensaje = "";

        if (Utilidades.esTextoVacio(matricula)) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (matricula.trim().length() > LONGITUD_MAXIMA_MATRICULA) {
            mensaje = MENSAJE_CAMPO_EXTENSO;
        } else if (!Utilidades.esMatriculaValida(matricula)) {
            mensaje = MENSAJE_MATRICULA_INVALIDA;
        }

        lbErrorMatricula.setText(mensaje);
        return mensaje.isEmpty();
    }

    private boolean validarTelefono() {
        String telefono = tfTelefono.getText();
        String mensaje = "";

        if (Utilidades.esTextoVacio(telefono)) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (telefono.trim().length() > LONGITUD_MAXIMA_TELEFONO) {
            mensaje = MENSAJE_CAMPO_EXTENSO;
        } else if (!Utilidades.esTelefonoValido(telefono)) {
            mensaje = MENSAJE_TELEFONO_INVALIDO;
        }

        lbErrorTelefono.setText(mensaje);
        return mensaje.isEmpty();
    }

    private boolean validarCorreo() {
        String correo = tfCorreo.getText();
        String mensaje = "";

        if (Utilidades.esTextoVacio(correo)) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (correo.trim().length() > LONGITUD_MAXIMA_CORREO) {
            mensaje = MENSAJE_CAMPO_EXTENSO;
        } else if (!Utilidades.esCorreoValido(correo)) {
            mensaje = MENSAJE_CORREO_INVALIDO;
        }

        lbErrorCorreo.setText(mensaje);
        return mensaje.isEmpty();
    }

    private boolean validarArea() {
        String mensaje = "";

        if (cbArea.getValue() == null) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        }

        lbErrorArea.setText(mensaje);
        return mensaje.isEmpty();
    }

    private Estudiante construirEstudiante() {
        Estudiante estudiante = new Estudiante();
        estudiante.setMatricula(tfMatricula.getText().trim().toUpperCase());
        estudiante.setNombre(tfNombre.getText().trim());
        estudiante.setApellidos(tfApellidos.getText().trim());
        estudiante.setTelefono(tfTelefono.getText().trim());
        estudiante.setCorreo(tfCorreo.getText().trim());
        estudiante.setIdArea(cbArea.getValue().getIdArea());
        return estudiante;
    }

    private void cerrarVentana() {
        tfMatricula.getScene().getWindow().hide();
    }
}
