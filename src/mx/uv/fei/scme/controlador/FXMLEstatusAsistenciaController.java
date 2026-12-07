/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador de la vista para consultar y registrar el estatus diario de asistencia.
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.AsistenciaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Asistencia;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLEstatusAsistenciaController implements Initializable {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final String TITULO_ASISTENCIA = "Estatus de Asistencia";
    private static final String TITULO_ERROR = "Error";
    private static final String PREFIJO_FECHA = "Fecha: ";
    private static final String SIN_DATO = "--";
    private static final String ESTATUS_SIN_ESTUDIANTE = "Seleccione un estudiante";
    private static final String ESTATUS_SIN_ENTRADA = "Sin registro de entrada";
    private static final String ESTATUS_ENTRADA_REGISTRADA =
            "Entrada registrada — Recuerde registrar su hora de salida";
    private static final String ESTATUS_COMPLETA = "Asistencia completa";
    private static final String TIPO_NORMAL = "Normal";
    private static final String TIPO_EXTEMPORANEA = "Extemporánea";

    private final AsistenciaServiceDM asistenciaDM = new AsistenciaServiceDM();
    private Asistencia asistenciaActual;

    @FXML
    private Label lbFecha;

    @FXML
    private ComboBox<Estudiante> cbEstudiante;

    @FXML
    private Label lbEstatus;

    @FXML
    private Label lbHoraEntrada;

    @FXML
    private Label lbHoraSalida;

    @FXML
    private Label lbTipo;

    @FXML
    private CheckBox chkExtemporanea;

    @FXML
    private Button btnRegistrarEntrada;

    @FXML
    private Button btnRegistrarSalida;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        lbFecha.setText(PREFIJO_FECHA + LocalDate.now().format(FORMATO_FECHA));
        configurarComboEstudiantes();
        cargarEstudiantes();
        limpiarEstado();
    }

    public void inicializarEstudiante(Estudiante estudiante) {
        if (estudiante != null) {
            cbEstudiante.getSelectionModel().select(estudiante);
            consultarEstatusHoy();
        }
    }

    @FXML
    private void accionCbEstudiante(ActionEvent evento) {
        consultarEstatusHoy();
    }

    @FXML
    private void clicBtnConsultar(ActionEvent evento) {
        consultarEstatusHoy();
    }

    @FXML
    private void clicBtnRegistrarEntrada(ActionEvent evento) {
        Estudiante estudiante = cbEstudiante.getValue();
        LocalTime horaActual = LocalTime.now().withNano(0);

        try {
            OperacionResultado resultado = asistenciaDM.registrarEntrada(
                    estudiante, horaActual, chkExtemporanea.isSelected());
            mostrarResultadoYRefrescar(resultado);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnRegistrarSalida(ActionEvent evento) {
        LocalTime horaActual = LocalTime.now().withNano(0);

        try {
            OperacionResultado resultado = asistenciaDM.registrarSalida(
                    asistenciaActual, horaActual, chkExtemporanea.isSelected());
            mostrarResultadoYRefrescar(resultado);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnRegresar(ActionEvent evento) {
        lbFecha.getScene().getWindow().hide();
    }

    private void mostrarResultadoYRefrescar(OperacionResultado resultado) {
        if (resultado.isError()) {
            Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, resultado.getMensaje(),
                    Alert.AlertType.WARNING);
        } else {
            Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, resultado.getMensaje(),
                    Alert.AlertType.INFORMATION);
            consultarEstatusHoy();
        }
    }

    private void configurarComboEstudiantes() {
        cbEstudiante.setConverter(new StringConverter<Estudiante>() {
            @Override
            public String toString(Estudiante estudiante) {
                if (estudiante == null) {
                    return "";
                }
                return estudiante.getMatricula() + " - "
                        + estudiante.getNombre() + " " + estudiante.getApellidos();
            }

            @Override
            public Estudiante fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarEstudiantes() {
        try {
            cbEstudiante.getItems().setAll(asistenciaDM.obtenerEstudiantesActivos());
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void consultarEstatusHoy() {
        Estudiante estudiante = cbEstudiante.getValue();
        if (estudiante == null) {
            limpiarEstado();
            return;
        }

        try {
            Optional<Asistencia> resultado =
                    asistenciaDM.consultarAsistenciaHoy(estudiante.getIdUsuario());
            if (!resultado.isPresent()) {
                mostrarSinEntrada();
            } else {
                mostrarAsistencia(resultado.get());
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void limpiarEstado() {
        asistenciaActual = null;
        lbEstatus.setText(ESTATUS_SIN_ESTUDIANTE);
        lbHoraEntrada.setText(SIN_DATO);
        lbHoraSalida.setText(SIN_DATO);
        lbTipo.setText(SIN_DATO);
        btnRegistrarEntrada.setDisable(true);
        btnRegistrarSalida.setDisable(true);
    }

    private void mostrarSinEntrada() {
        asistenciaActual = null;
        lbEstatus.setText(ESTATUS_SIN_ENTRADA);
        lbHoraEntrada.setText(SIN_DATO);
        lbHoraSalida.setText(SIN_DATO);
        lbTipo.setText(SIN_DATO);
        btnRegistrarEntrada.setDisable(false);
        btnRegistrarSalida.setDisable(true);
    }

    private void mostrarAsistencia(Asistencia asistencia) {
        asistenciaActual = asistencia;
        lbHoraEntrada.setText(asistencia.getHoraEntrada().format(FORMATO_HORA));
        lbTipo.setText(asistencia.isExtemporanea() ? TIPO_EXTEMPORANEA : TIPO_NORMAL);
        btnRegistrarEntrada.setDisable(true);

        if (asistencia.getHoraSalida() == null) {
            lbEstatus.setText(ESTATUS_ENTRADA_REGISTRADA);
            lbHoraSalida.setText("Pendiente");
            btnRegistrarSalida.setDisable(false);
        } else {
            lbEstatus.setText(ESTATUS_COMPLETA);
            lbHoraSalida.setText(asistencia.getHoraSalida().format(FORMATO_HORA));
            btnRegistrarSalida.setDisable(true);
        }
    }
}
