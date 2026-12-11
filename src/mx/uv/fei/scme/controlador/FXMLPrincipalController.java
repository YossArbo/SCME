/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 10/12/2026
 * Descripción: Controlador de la ventana principal que se muestra al iniciar sesión.
 */

package mx.uv.fei.scme.controlador;

import java.io.IOException;
import java.time.LocalTime;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import mx.uv.fei.scme.dominio.AsistenciaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Notificador;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLPrincipalController {
    
    private static final String RUTA_REGISTRAR_PERSONAL =
            "/mx/uv/fei/scme/vista/FXMLRegistrarPersonal.fxml";
    private static final String RUTA_SELECCIONAR_PERSONAL =
            "/mx/uv/fei/scme/vista/FXMLSeleccionarPersonal.fxml";
    private static final String RUTA_ASISTENCIA_EXTEMPORANEA =
            "/mx/uv/fei/scme/vista/FXMLRegistrarAsistenciaExtemporanea.fxml";
    private static final String RUTA_REGISTRAR_GUARDIA =
            "/mx/uv/fei/scme/vista/FXMLRegistrarGuardia.fxml";
    private static final String RUTA_AUTENTICACION =
            "/mx/uv/fei/scme/vista/FXMLAutenticacion.fxml";
    private static final String RUTA_REGISTRAR_ESTUDIANTE =
            "/mx/uv/fei/scme/vista/FXMLRegistrarEstudiante.fxml";
    private static final String RUTA_REGISTRAR_AREA =
            "/mx/uv/fei/scme/vista/FXMLRegistrarArea.fxml";
    private static final String RUTA_REGISTRAR_CURSO =
            "/mx/uv/fei/scme/vista/FXMLRegistrarCurso.fxml";
    private static final String RUTA_ASIGNAR_CURSO =
            "/mx/uv/fei/scme/vista/FXMLAsignarCurso.fxml";
    private static final String RUTA_VALIDAR_CONSTANCIA =
            "/mx/uv/fei/scme/vista/FXMLValidarConstancia.fxml";
    private static final String RUTA_ESTATUS_ASISTENCIA =
            "/mx/uv/fei/scme/vista/FXMLEstatusAsistencia.fxml";
   private static final String RUTA_SELECCIONAR_GUARDIA =
            "/mx/uv/fei/scme/vista/FXMLSeleccionarGuardia.fxml";
    private static final String RUTA_ASIGNAR_GUARDIA =
            "/mx/uv/fei/scme/vista/FXMLAsignarGuardia.fxml";
        private static final String RUTA_REGISTRAR_HORARIO =
            "/mx/uv/fei/scme/vista/FXMLRegistrarHorario.fxml";

    private static final String FORMATO_USUARIO = "%s %s - %s";
    private static final String TITULO_AUTENTICACION = "Inicio de sesión";
    private static final String TITULO_REGISTRAR_PERSONAL = "Registrar Personal";
    private static final String TITULO_ACTUALIZAR_PERSONAL = "Actualizar Personal";
    private static final String TITULO_ASISTENCIA_EXTEMPORANEA =
            "Registrar Asistencia Extemporánea";
    private static final String TITULO_REGISTRAR_GUARDIA = "Registrar Guardia";
    private static final String TITULO_ACTUALIZAR_GUARDIA = "Actualizar Guardia";
    private static final String TITULO_ASIGNAR_GUARDIA = "Asignar Guardia";
    private static final String TITULO_REGISTRAR_HORARIO = "Registrar Horario";


    private static final String TITULO_REGISTRAR_ESTUDIANTE = "Registrar Estudiante";
    private static final String TITULO_REGISTRAR_AREA = "Registrar Área";
    private static final String TITULO_REGISTRAR_CURSO = "Registrar Curso";
    private static final String TITULO_ASIGNAR_CURSO = "Asignar Curso";
    private static final String TITULO_VALIDAR_CONSTANCIA = "Validar Constancias";
    private static final String TITULO_ESTATUS_ASISTENCIA = "Estatus de Asistencia";
    private static final String BOTON_REGISTRAR_SALIDA = "Registrar salida";
    private static final String MENSAJE_ERROR_VENTANA =
            "No fue posible abrir la ventana solicitada";

    @FXML
    private Label lbUsuario;

    @FXML
    private Button btnRegistrarPersonal;

    @FXML
    private Button btnActualizarPersonal;

    @FXML
    private Button btnRegistrarEstudiante;

    @FXML
    private Button btnRegistrarArea;

    @FXML
    private Button btnRegistrarCurso;

    @FXML
    private Button btnAsignarCurso;

    @FXML
    private Button btnRegistrarAsistenciaExtemporanea;

    @FXML
    private Button btnEstatusAsistencia;

    @FXML
    private Button btnRegistrarHorario;

    @FXML
    private Button btnRegistrarGuardia;

    @FXML
    private Button btnActualizarGuardia;

    @FXML
    private Button btnAsignarGuardia;

    @FXML
    private Button btnValidarConstancias;

    private final AsistenciaServiceDM asistenciaDM = new AsistenciaServiceDM();
    private Personal personalSesion;
    private Estudiante estudianteSesion;

    public void inicializarInformacion(Personal personal) {
        this.personalSesion = personal;
        this.estudianteSesion = null;
        configurarVisibilidadMenu(false);
        if (personal != null) {
            lbUsuario.setText(String.format(FORMATO_USUARIO, personal.getNombre(),
                    personal.getApellidos(), personal.getRol()));
        }
    }

    public void inicializarEstudiante(Estudiante estudiante) {
        this.estudianteSesion = estudiante;
        this.personalSesion = null;
        configurarVisibilidadMenu(true);
        if (estudiante != null) {
            lbUsuario.setText(String.format(FORMATO_USUARIO, estudiante.getNombre(),
                    estudiante.getApellidos(), estudiante.getMatricula()));
            Platform.runLater(this::evaluarAsistenciaInicioSesion);
        }
    }
    
    @FXML
    private void clicBtnRegistrarPersonal(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_REGISTRAR_PERSONAL));
            Parent vista = cargador.load();
            FXMLRegistrarPersonalController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_REGISTRAR_PERSONAL);
            notificarResultado(TITULO_REGISTRAR_PERSONAL, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void clicBtnActualizarPersonal(ActionEvent evento) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_SELECCIONAR_PERSONAL));
            Parent vista = cargador.load();
            FXMLSeleccionarPersonalController controlador = cargador.getController();
            controlador.inicializarInformacion(personalSesion);
            mostrarVentanaModal(vista, TITULO_ACTUALIZAR_PERSONAL);
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void clicBtnRegistrarAsistenciaExtemporanea(ActionEvent evento) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_ASISTENCIA_EXTEMPORANEA));
            Parent vista = cargador.load();
            FXMLRegistrarAsistenciaExtemporaneaController controlador = cargador.getController();
            if (controlador.inicializarInformacion()) {
                mostrarVentanaModal(vista, TITULO_ASISTENCIA_EXTEMPORANEA);
                notificarResultado(TITULO_ASISTENCIA_EXTEMPORANEA,
                        controlador.getMensajeNotificacion());
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
        @FXML
    private void clicBtnRegistrarHorario(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_REGISTRAR_HORARIO));
            Parent vista = cargador.load();
            FXMLRegistrarHorarioController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_REGISTRAR_HORARIO);
            notificarResultado(TITULO_REGISTRAR_HORARIO, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void clicBtnRegistrarGuardia(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_REGISTRAR_GUARDIA));
            Parent vista = cargador.load();
            FXMLRegistrarGuardiaController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_REGISTRAR_GUARDIA);
            notificarResultado(TITULO_REGISTRAR_GUARDIA, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
        @FXML
    private void clicBtnActualizarGuardia(ActionEvent evento) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_SELECCIONAR_GUARDIA));
            Parent vista = cargador.load();
            FXMLSeleccionarGuardiaController controlador = cargador.getController();
            controlador.inicializarInformacion();
            mostrarVentanaModal(vista, TITULO_ACTUALIZAR_GUARDIA);
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
        @FXML
    private void clicBtnAsignarGuardia(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_ASIGNAR_GUARDIA));
            Parent vista = cargador.load();
            FXMLAsignarGuardiaController controlador = cargador.getController();
            if (controlador.inicializarInformacion()) {
                mostrarVentanaModal(vista, TITULO_ASIGNAR_GUARDIA);
                notificarResultado(TITULO_ASIGNAR_GUARDIA, controlador.getMensajeNotificacion());
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnRegistrarEstudiante(ActionEvent evento) {
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_REGISTRAR_ESTUDIANTE));
            Parent vista = cargador.load();
            FXMLRegistrarEstudianteController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_REGISTRAR_ESTUDIANTE);
            notificarResultado(TITULO_REGISTRAR_ESTUDIANTE, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnRegistrarArea(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_REGISTRAR_AREA));
            Parent vista = cargador.load();
            FXMLRegistrarAreaController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_REGISTRAR_AREA);
            notificarResultado(TITULO_REGISTRAR_AREA, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnRegistrarCurso(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_REGISTRAR_CURSO));
            Parent vista = cargador.load();
            FXMLRegistrarCursoController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_REGISTRAR_CURSO);
            notificarResultado(TITULO_REGISTRAR_CURSO, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnAsignarCurso(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_ASIGNAR_CURSO));
            Parent vista = cargador.load();
            FXMLAsignarCursoController controlador = cargador.getController();
            mostrarVentanaModal(vista, TITULO_ASIGNAR_CURSO);
            notificarResultado(TITULO_ASIGNAR_CURSO, controlador.getMensajeNotificacion());
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnValidarConstancias(ActionEvent evento) {
        abrirVentanaModal(RUTA_VALIDAR_CONSTANCIA, TITULO_VALIDAR_CONSTANCIA);
    }

    @FXML
    private void clicBtnEstatusAsistencia(ActionEvent evento) {
        if (estudianteSesion == null) {
            return;
        }
        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(RUTA_ESTATUS_ASISTENCIA));
            Parent vista = cargador.load();
            FXMLEstatusAsistenciaController controlador = cargador.getController();
            controlador.inicializarEstudiante(estudianteSesion);
            mostrarVentanaModal(vista, TITULO_ESTATUS_ASISTENCIA);
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnCerrarSesion(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(RUTA_AUTENTICACION));
            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_AUTENTICACION);
            escenario.setResizable(false);
            lbUsuario.getScene().getWindow().hide();
            escenario.show();
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }

    private void abrirVentanaModal(String rutaFxml, String titulo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaFxml));
            mostrarVentanaModal(vista, titulo);
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_VENTANA,
                    Alert.AlertType.ERROR);
        }
    }
    
    private void mostrarVentanaModal(Parent vista, String titulo) {
        Stage escenario = new Stage();
        escenario.setScene(new Scene(vista));
        escenario.setTitle(titulo);
        escenario.initModality(Modality.APPLICATION_MODAL);
        escenario.setResizable(false);
        Notificador.ocultar();
        escenario.showAndWait();
    }
    
    private void notificarResultado(String titulo, String mensaje) {
        if (mensaje != null) {
            Utilidades.mostrarAlertaSimple(titulo, mensaje, Alert.AlertType.INFORMATION);
        }
    }

    private void configurarVisibilidadMenu(boolean esEstudiante) {
        boolean esPersonal = !esEstudiante;
        configurarBotonMenu(btnRegistrarPersonal, esPersonal);
        configurarBotonMenu(btnActualizarPersonal, esPersonal);
        configurarBotonMenu(btnRegistrarEstudiante, esPersonal);
        configurarBotonMenu(btnRegistrarArea, esPersonal);
        configurarBotonMenu(btnRegistrarCurso, esPersonal);
        configurarBotonMenu(btnAsignarCurso, esPersonal);
        configurarBotonMenu(btnRegistrarAsistenciaExtemporanea, esPersonal);
        configurarBotonMenu(btnRegistrarHorario, esPersonal);
        configurarBotonMenu(btnRegistrarGuardia, esPersonal);
        configurarBotonMenu(btnActualizarGuardia, esPersonal);
        configurarBotonMenu(btnAsignarGuardia, esPersonal);
        configurarBotonMenu(btnValidarConstancias, esPersonal);
        configurarBotonMenu(btnEstatusAsistencia, esEstudiante);
    }

    private void configurarBotonMenu(Button boton, boolean visible) {
        if (boton != null) {
            boton.setVisible(visible);
            boton.setManaged(visible);
        }
    }

    private void evaluarAsistenciaInicioSesion() {
        try {
            AsistenciaServiceDM.ResultadoInicioAsistencia resultado =
                    asistenciaDM.evaluarAsistenciaAutomatica(
                            estudianteSesion, LocalTime.now().withNano(0));
            if (resultado.getEstado()
                    == AsistenciaServiceDM.EstadoAsistenciaInicio.ENTRADA_REGISTRADA) {
                Notificador.mostrarExito(resultado.getMensaje());
            } else if (resultado.getEstado()
                    == AsistenciaServiceDM.EstadoAsistenciaInicio.PENDIENTE_SALIDA) {
                Notificador.mostrarInformacionConAccion(
                        resultado.getMensaje(), BOTON_REGISTRAR_SALIDA,
                        this::registrarSalidaEstudiante);
            }
        } catch (DAOException excepcion) {
            Notificador.mostrarError(excepcion.getMessage());
        }
    }

    private void registrarSalidaEstudiante() {
        try {
            OperacionResultado resultado = asistenciaDM.registrarSalidaHoy(
                    estudianteSesion, LocalTime.now().withNano(0));
            if (resultado.isError()) {
                Notificador.mostrarError(resultado.getMensaje());
            } else {
                Notificador.mostrarExito(resultado.getMensaje());
            }
        } catch (DAOException excepcion) {
            Notificador.mostrarError(excepcion.getMessage());
        }
    }
}
