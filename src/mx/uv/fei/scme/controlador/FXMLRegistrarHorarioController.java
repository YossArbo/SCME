/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Controlador de la ventana para registrar un horario formado por varios días
 * de la semana (CU-21).
 */

package mx.uv.fei.scme.controlador;

import java.net.URL;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.HorarioServiceDM;
import mx.uv.fei.scme.dominio.pojo.Horario;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRegistrarHorarioController implements Initializable {

    private static final int HORAS_POR_DIA = 24;
    private static final int MINUTOS_POR_HORA = 60;

    private static final String TITULO_REGISTRO = "Registrar horario";
    private static final String TITULO_ERROR = "Error";
    private static final String FORMATO_DOS_DIGITOS = "%02d";
    private static final String TEXTO_QUITAR = "Quitar";
    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_SALIDA_NO_POSTERIOR =
            "La hora de salida debe ser posterior a la hora de entrada";
    private static final String MENSAJE_DIA_REPETIDO =
            "No puede registrar el mismo día más de una vez";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";

    private final Map<String, String> etiquetasDias = crearEtiquetasDias();

    @FXML
    private ComboBox<String> cbDiaSemana;

    @FXML
    private ComboBox<Integer> cbHoraEntrada;

    @FXML
    private ComboBox<Integer> cbMinutoEntrada;

    @FXML
    private ComboBox<Integer> cbHoraSalida;

    @FXML
    private ComboBox<Integer> cbMinutoSalida;

    @FXML
    private TableView<Horario> tvDias;

    @FXML
    private TableColumn<Horario, String> colDia;

    @FXML
    private TableColumn<Horario, String> colEntrada;

    @FXML
    private TableColumn<Horario, String> colSalida;

    @FXML
    private TableColumn<Horario, Void> colAccion;

    private String mensajeNotificacion;
    private final HorarioServiceDM horarioDM = new HorarioServiceDM();

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        configurarSelectorDia();
        llenarSelectorNumerico(cbHoraEntrada, HORAS_POR_DIA);
        llenarSelectorNumerico(cbMinutoEntrada, MINUTOS_POR_HORA);
        llenarSelectorNumerico(cbHoraSalida, HORAS_POR_DIA);
        llenarSelectorNumerico(cbMinutoSalida, MINUTOS_POR_HORA);
        configurarTabla();
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    @FXML
    private void clicBtnAgregar(ActionEvent evento) {
        if (!esDiaCompleto()) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_CAMPOS_INVALIDOS,
                    Alert.AlertType.WARNING);
        } else if (!obtenerHoraSalida().isAfter(obtenerHoraEntrada())) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_SALIDA_NO_POSTERIOR,
                    Alert.AlertType.WARNING);
        } else if (estaDiaAgregado(cbDiaSemana.getValue())) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DIA_REPETIDO,
                    Alert.AlertType.WARNING);
        } else {
            tvDias.getItems().add(new Horario(cbDiaSemana.getValue(), obtenerHoraEntrada(),
                    obtenerHoraSalida()));
            limpiarCaptura();
        }
    }

    @FXML
    private void clicBtnRegistrar(ActionEvent evento) {
        if (tvDias.getItems().isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_CAMPOS_INVALIDOS,
                    Alert.AlertType.WARNING);
        } else {
            registrarHorario();
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        mensajeNotificacion = MENSAJE_OPERACION_CANCELADA;
        cerrarVentana();
    }

    private Map<String, String> crearEtiquetasDias() {
        Map<String, String> etiquetas = new LinkedHashMap<>();
        etiquetas.put("LUNES", "Lunes");
        etiquetas.put("MARTES", "Martes");
        etiquetas.put("MIERCOLES", "Miércoles");
        etiquetas.put("JUEVES", "Jueves");
        etiquetas.put("VIERNES", "Viernes");
        etiquetas.put("SABADO", "Sábado");
        etiquetas.put("DOMINGO", "Domingo");
        return etiquetas;
    }

    private void configurarSelectorDia() {
        cbDiaSemana.getItems().addAll(etiquetasDias.keySet());
        cbDiaSemana.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String dia) {
                return dia == null ? "" : etiquetasDias.get(dia);
            }

            @Override
            public String fromString(String texto) {
                return null;
            }
        });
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

    private void configurarTabla() {
        colDia.setCellValueFactory(datos -> new SimpleStringProperty(
                etiquetasDias.get(datos.getValue().getDiaSemana())));
        colEntrada.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getHoraEntrada().toString()));
        colSalida.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getHoraSalida().toString()));
        colAccion.setCellFactory(columna -> new TableCell<Horario, Void>() {
            private final Button botonQuitar = new Button(TEXTO_QUITAR);

            @Override
            protected void updateItem(Void elemento, boolean vacia) {
                super.updateItem(elemento, vacia);
                if (vacia) {
                    setGraphic(null);
                } else {
                    botonQuitar.setOnAction(evento ->
                            tvDias.getItems().remove(getTableRow().getItem()));
                    setGraphic(botonQuitar);
                }
            }
        });
    }

    private boolean esDiaCompleto() {
        boolean hayDia = cbDiaSemana.getValue() != null;
        boolean hayHoraEntrada = cbHoraEntrada.getValue() != null
                && cbMinutoEntrada.getValue() != null;
        boolean hayHoraSalida = cbHoraSalida.getValue() != null
                && cbMinutoSalida.getValue() != null;

        return hayDia && hayHoraEntrada && hayHoraSalida;
    }

    private boolean estaDiaAgregado(String dia) {
        boolean agregado = false;

        for (Horario horario : tvDias.getItems()) {
            agregado = agregado || horario.getDiaSemana().equals(dia);
        }

        return agregado;
    }

    private LocalTime obtenerHoraEntrada() {
        return LocalTime.of(cbHoraEntrada.getValue(), cbMinutoEntrada.getValue());
    }

    private LocalTime obtenerHoraSalida() {
        return LocalTime.of(cbHoraSalida.getValue(), cbMinutoSalida.getValue());
    }

    private void limpiarCaptura() {
        cbDiaSemana.setValue(null);
        cbHoraEntrada.setValue(null);
        cbMinutoEntrada.setValue(null);
        cbHoraSalida.setValue(null);
        cbMinutoSalida.setValue(null);
    }

    private void registrarHorario() {
        try {
            List<Horario> diasHorario = new ArrayList<>(tvDias.getItems());
            OperacionResultado resultado = horarioDM.registrarHorario(diasHorario);
            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                mensajeNotificacion = resultado.getMensaje();
                cerrarVentana();
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, excepcion.getMessage(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void cerrarVentana() {
        ((Stage) tvDias.getScene().getWindow()).close();
    }
}
