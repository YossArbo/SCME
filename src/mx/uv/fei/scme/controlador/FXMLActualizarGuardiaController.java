/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Controlador de la ventana para actualizar o eliminar una guardia (CU-26).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.GuardiaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Guardia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLActualizarGuardiaController implements Initializable {

    private static final int HORAS_POR_DIA = 24;
    private static final int MINUTOS_POR_HORA = 60;

    private static final String TITULO_ACTUALIZACION = "Actualizar guardia";
    private static final String TITULO_ELIMINACION = "Eliminar guardia";
    private static final String TITULO_ERROR = "Error";
    private static final String FORMATO_DOS_DIGITOS = "%02d";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_CONFIRMAR_ELIMINACION =
            "¿Está seguro de que desea eliminar esta guardia? Esta acción no podrá ser revertida.";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_DIA_PASADO = "Seleccione un día a partir de hoy";
    private static final String MENSAJE_HORA_PASADA = "Seleccione una hora posterior a la actual";
    private static final String MENSAJE_SALIDA_POSTERIOR = "Debe ser posterior a la entrada";
    private static final String MENSAJE_HORARIO_TRASLAPADO =
            "Ya existe una guardia registrada con ese horario";
    private static final String MENSAJE_HORARIO_OCUPADO = "Horario ocupado";

    @FXML
    private DatePicker dpDiaCubierto;

    @FXML
    private ComboBox<Integer> cbHoraEntrada;

    @FXML
    private ComboBox<Integer> cbMinutoEntrada;

    @FXML
    private ComboBox<Integer> cbHoraSalida;

    @FXML
    private ComboBox<Integer> cbMinutoSalida;

    @FXML
    private Label lbErrorDia;

    @FXML
    private Label lbErrorHoraEntrada;

    @FXML
    private Label lbErrorHoraSalida;

    private int idGuardia;
    private String mensajeNotificacion;
    private final GuardiaServiceDM guardiaDM = new GuardiaServiceDM();

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        dpDiaCubierto.setEditable(false);
        dpDiaCubierto.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setDisable(!vacia && fecha.isBefore(LocalDate.now()));
            }
        });
        llenarSelectorNumerico(cbHoraEntrada, HORAS_POR_DIA);
        llenarSelectorNumerico(cbMinutoEntrada, MINUTOS_POR_HORA);
        llenarSelectorNumerico(cbHoraSalida, HORAS_POR_DIA);
        llenarSelectorNumerico(cbMinutoSalida, MINUTOS_POR_HORA);
    }

    public void inicializarInformacion(Guardia guardia) {
        idGuardia = guardia.getIdGuardia();
        dpDiaCubierto.setValue(guardia.getDiaCubierto());
        cbHoraEntrada.setValue(guardia.getHoraEntrada().getHour());
        cbMinutoEntrada.setValue(guardia.getHoraEntrada().getMinute());
        cbHoraSalida.setValue(guardia.getHoraSalida().getHour());
        cbMinutoSalida.setValue(guardia.getHoraSalida().getMinute());
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    @FXML
    private void clicBtnGuardar(ActionEvent evento) {
        if (validarFormulario()) {
            actualizarGuardia();
        } else {
            Utilidades.mostrarAlertaSimple(TITULO_ACTUALIZACION, MENSAJE_CAMPOS_INVALIDOS,
                    Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void clicBtnEliminar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_ELIMINACION,
                MENSAJE_CONFIRMAR_ELIMINACION)) {
            eliminarGuardia();
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        mensajeNotificacion = MENSAJE_OPERACION_CANCELADA;
        cerrarVentana();
    }

    private void llenarSelectorNumerico(ComboBox<Integer> selector, int cantidad) {
        for (int valor = 0; valor < cantidad; valor++) {
            selector.getItems().add(valor);
        }
        selector.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer valor) {
                return valor == null ? "" : String.format(FORMATO_DOS_DIGITOS, valor);
            }

            @Override
            public Integer fromString(String texto) {
                return null;
            }
        });
    }

    private boolean validarFormulario() {
        boolean hayDia = dpDiaCubierto.getValue() != null;
        boolean hayHoraEntrada = cbHoraEntrada.getValue() != null
                && cbMinutoEntrada.getValue() != null;
        boolean hayHoraSalida = cbHoraSalida.getValue() != null
                && cbMinutoSalida.getValue() != null;
        boolean esDiaVigente = !hayDia || !dpDiaCubierto.getValue().isBefore(LocalDate.now());
        boolean esEntradaVigente = !hayDia || !hayHoraEntrada || !esEntradaPasada();
        boolean esSalidaPosterior = !hayHoraEntrada || !hayHoraSalida
                || obtenerHoraSalida().isAfter(obtenerHoraEntrada());

        lbErrorDia.setText(obtenerError(hayDia, esDiaVigente, MENSAJE_DIA_PASADO));
        lbErrorHoraEntrada.setText(
                obtenerError(hayHoraEntrada, esEntradaVigente, MENSAJE_HORA_PASADA));
        lbErrorHoraSalida.setText(
                obtenerError(hayHoraSalida, esSalidaPosterior, MENSAJE_SALIDA_POSTERIOR));

        return hayDia && hayHoraEntrada && hayHoraSalida && esDiaVigente
                && esEntradaVigente && esSalidaPosterior;
    }

    private boolean esEntradaPasada() {
        return dpDiaCubierto.getValue().equals(LocalDate.now())
                && obtenerHoraEntrada().isBefore(LocalTime.now().truncatedTo(ChronoUnit.MINUTES));
    }

    private String obtenerError(boolean hayValor, boolean esValido, String mensajeInvalido) {
        String mensaje = "";

        if (!hayValor) {
            mensaje = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (!esValido) {
            mensaje = mensajeInvalido;
        }

        return mensaje;
    }

    private LocalTime obtenerHoraEntrada() {
        return LocalTime.of(cbHoraEntrada.getValue(), cbMinutoEntrada.getValue());
    }

    private LocalTime obtenerHoraSalida() {
        return LocalTime.of(cbHoraSalida.getValue(), cbMinutoSalida.getValue());
    }

    private void actualizarGuardia() {
        try {
            OperacionResultado resultado = guardiaDM.actualizarGuardia(construirGuardia());
            if (resultado.isError()) {
                mostrarErrorNegocio(TITULO_ACTUALIZACION, resultado.getMensaje());
            } else {
                mensajeNotificacion = resultado.getMensaje();
                cerrarVentana();
            }
        } catch (DAOException excepcion) {
            mostrarErrorConexion(excepcion);
        }
    }

    private void eliminarGuardia() {
        try {
            OperacionResultado resultado = guardiaDM.eliminarGuardia(idGuardia);
            if (resultado.isError()) {
                mostrarErrorNegocio(TITULO_ELIMINACION, resultado.getMensaje());
            } else {
                mensajeNotificacion = resultado.getMensaje();
                cerrarVentana();
            }
        } catch (DAOException excepcion) {
            mostrarErrorConexion(excepcion);
        }
    }

    private Guardia construirGuardia() {
        Guardia guardia = new Guardia();
        guardia.setIdGuardia(idGuardia);
        guardia.setDiaCubierto(dpDiaCubierto.getValue());
        guardia.setHoraEntrada(obtenerHoraEntrada());
        guardia.setHoraSalida(obtenerHoraSalida());
        return guardia;
    }

    private void mostrarErrorNegocio(String titulo, String mensaje) {
        if (MENSAJE_HORARIO_TRASLAPADO.equals(mensaje)) {
            lbErrorHoraEntrada.setText(MENSAJE_HORARIO_OCUPADO);
            lbErrorHoraSalida.setText(MENSAJE_HORARIO_OCUPADO);
        }
        Utilidades.mostrarAlertaSimple(titulo, mensaje, Alert.AlertType.WARNING);
    }

    private void mostrarErrorConexion(DAOException excepcion) {
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) dpDiaCubierto.getScene().getWindow()).close();
    }
}
