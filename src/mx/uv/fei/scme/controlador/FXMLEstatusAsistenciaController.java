/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 11/12/2026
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
import javafx.scene.control.Label;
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
    private static final String PREFIJO_FECHA = "Fecha: ";
    private static final String SIN_DATO = "--";
    private static final String ESTATUS_SIN_ESTUDIANTE = "Sin sesión de estudiante";
    private static final String ESTATUS_SIN_ENTRADA = "Sin registro de entrada";
    private static final String ESTATUS_ENTRADA_REGISTRADA =
            "Entrada registrada — Recuerde registrar su hora de salida";
    private static final String ESTATUS_COMPLETA = "Asistencia completa";
    private static final String TIPO_NORMAL = "Normal";
    private static final String TIPO_EXTEMPORANEA = "Extemporánea";

    private final AsistenciaServiceDM asistenciaDM = new AsistenciaServiceDM();
    private Estudiante estudianteActual;
    private Asistencia asistenciaActual;

    @FXML
    private Label lbFecha;

    @FXML
    private Label lbEstudiante;

    @FXML
    private Label lbEstatus;

    @FXML
    private Label lbHoraEntrada;

    @FXML
    private Label lbHoraSalida;

    @FXML
    private Label lbTipo;

    @FXML
    private Button btnRegistrarSalida;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        lbFecha.setText(PREFIJO_FECHA + LocalDate.now().format(FORMATO_FECHA));
        limpiarEstado();
    }

    public void inicializarEstudiante(Estudiante estudiante) {
        this.estudianteActual = estudiante;
        if (estudiante != null) {
            lbEstudiante.setText(estudiante.getMatricula() + " - "
                    + estudiante.getNombre() + " " + estudiante.getApellidos());
            consultarEstatusHoy();
        } else {
            lbEstudiante.setText("");
            limpiarEstado();
        }
    }

    @FXML
    private void clicBtnRegistrarSalida(ActionEvent evento) {
        LocalTime horaActual = LocalTime.now().withNano(0);

        try {
            OperacionResultado resultado = asistenciaDM.registrarSalida(
                    asistenciaActual, horaActual, false);
            mostrarResultadoYRefrescar(resultado);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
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

    private void consultarEstatusHoy() {
        if (estudianteActual == null) {
            limpiarEstado();
            return;
        }

        try {
            Optional<Asistencia> resultado =
                    asistenciaDM.consultarAsistenciaHoy(estudianteActual.getIdUsuario());
            if (!resultado.isPresent()) {
                mostrarSinEntrada();
            } else {
                mostrarAsistencia(resultado.get());
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void limpiarEstado() {
        asistenciaActual = null;
        lbEstatus.setText(ESTATUS_SIN_ESTUDIANTE);
        lbHoraEntrada.setText(SIN_DATO);
        lbHoraSalida.setText(SIN_DATO);
        lbTipo.setText(SIN_DATO);
        btnRegistrarSalida.setDisable(true);
    }

    private void mostrarSinEntrada() {
        asistenciaActual = null;
        lbEstatus.setText(ESTATUS_SIN_ENTRADA);
        lbHoraEntrada.setText(SIN_DATO);
        lbHoraSalida.setText(SIN_DATO);
        lbTipo.setText(SIN_DATO);
        btnRegistrarSalida.setDisable(true);
    }

    private void mostrarAsistencia(Asistencia asistencia) {
        asistenciaActual = asistencia;
        lbHoraEntrada.setText(asistencia.getHoraEntrada().format(FORMATO_HORA));
        lbTipo.setText(asistencia.isExtemporanea() ? TIPO_EXTEMPORANEA : TIPO_NORMAL);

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
