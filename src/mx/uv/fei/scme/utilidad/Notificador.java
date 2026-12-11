/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 10/12/2026
 * Fecha de modificación: 11/12/2026
 * Descripción: Muestra los mensajes del sistema como una barra en la parte inferior de la
 * ventana activa, con el color según su tipo, y la confirmación con Aceptar y Cancelar.
 */

package mx.uv.fei.scme.utilidad;

import java.util.Iterator;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;

public final class Notificador {

    private static final String ID_CONTENEDOR = "contenedorNotificacion";
    private static final String LLAVE_ALTURA_BASE = "alturaBaseNotificacion";
    private static final String LLAVE_PENDIENTE = "notificacionPendiente";
    private static final String LLAVE_OYENTE = "oyenteNotificacion";
    private static final String TEXTO_CERRAR = "Cerrar";
    private static final String TEXTO_ACEPTAR = "Aceptar";
    private static final String TEXTO_CANCELAR = "Cancelar";
    private static final String ESTILO_BARRA =
            "-fx-background-color: %s; -fx-border-color: %s; -fx-border-width: 1 0 0 0;";
    private static final String ESTILO_BOTON = "-fx-font-size: 11px; -fx-padding: 3 10 3 10; "
            + "-fx-background-color: white; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 3; -fx-background-radius: 3; -fx-text-fill: #1f2937;";
    private static final String ESTILO_BOTON_PRINCIPAL = "-fx-font-size: 11px; "
            + "-fx-padding: 3 10 3 10; -fx-background-color: #1f4e8c; "
            + "-fx-background-radius: 3; -fx-text-fill: white;";
    private static final double TAMANIO_LETRA = 12;
    private static final double ALTURA_MINIMA = 36;
    private static final double RELLENO_VERTICAL = 20;
    private static final double ANCHO_RESERVADO = 220;
    private static final double ANCHO_MINIMO_TEXTO = 200;

    private enum Tipo {
        EXITO("#dcfce7", "#4ade80", "#166534"),
        ERROR("#fee2e2", "#f87171", "#991b1b"),
        INFORMACION("#e8eef6", "#94a3b8", "#1e40af"),
        ADVERTENCIA("#fef9c3", "#facc15", "#854d0e");

        private final String fondo;
        private final String borde;
        private final String texto;

        Tipo(String fondo, String borde, String texto) {
            this.fondo = fondo;
            this.borde = borde;
            this.texto = texto;
        }
    }

    private static final class Pendiente {
        private final String mensaje;
        private final Tipo tipo;

        private Pendiente(String mensaje, Tipo tipo) {
            this.mensaje = mensaje;
            this.tipo = tipo;
        }
    }

    private Notificador() {}

    public static void mostrarExito(String mensaje) {
        mostrarBarra(mensaje, Tipo.EXITO, null);
    }

    public static void mostrarError(String mensaje) {
        mostrarBarra(mensaje, Tipo.ERROR, null);
    }

    public static void mostrarInformacion(String mensaje) {
        mostrarBarra(mensaje, Tipo.INFORMACION, null);
    }

    public static void pedirConfirmacion(String mensaje, Runnable alAceptar) {
        mostrarBarra(mensaje, Tipo.ADVERTENCIA, TEXTO_ACEPTAR, alAceptar);
    }

    public static void mostrarInformacionConAccion(String mensaje, String textoAccion,
            Runnable alAceptar) {
        mostrarBarra(mensaje, Tipo.INFORMACION, textoAccion, alAceptar);
    }

    public static void ocultar() {
        Stage ventana = obtenerVentanaActiva();

        if (ventana != null && ventana.getScene() != null) {
            retirarBarra(ventana, obtenerContenedor(ventana.getScene()));
        }
    }

    private static void mostrarBarra(String mensaje, Tipo tipo, Runnable alAceptar) {
        mostrarBarra(mensaje, tipo, TEXTO_ACEPTAR, alAceptar);
    }

    private static void mostrarBarra(String mensaje, Tipo tipo, String textoAccion,
            Runnable alAceptar) {
        Stage ventana = obtenerVentanaActiva();

        if (ventana != null && ventana.getScene() != null) {
            BorderPane contenedor = obtenerContenedor(ventana.getScene());
            double alturaBase = obtenerAlturaBase(contenedor.getBottom(), ventana);
            double altura = calcularAltura(mensaje, ventana.getScene().getWidth());
            HBox barra = crearBarra(mensaje, tipo, textoAccion, alAceptar, altura,
                    ventana, contenedor);

            contenedor.setBottom(barra);
            barra.getProperties().put(LLAVE_ALTURA_BASE,
                    ajustarAltura(ventana, alturaBase, altura));
            recordarPendiente(ventana, mensaje, tipo, alAceptar == null);
        }
    }

    @SuppressWarnings("deprecation")
    private static Stage obtenerVentanaActiva() {
        Stage ultima = null;
        Iterator<Window> ventanas = Window.impl_getWindows();

        while (ventanas.hasNext()) {
            Window ventana = ventanas.next();
            if (ventana instanceof Stage && ventana.isShowing()) {
                ultima = (Stage) ventana;
            }
        }

        return ultima;
    }

    private static BorderPane obtenerContenedor(Scene escena) {
        Parent raiz = escena.getRoot();
        BorderPane contenedor;

        if (ID_CONTENEDOR.equals(raiz.getId())) {
            contenedor = (BorderPane) raiz;
        } else {
            contenedor = new BorderPane();
            contenedor.setId(ID_CONTENEDOR);
            escena.setRoot(contenedor);
            contenedor.setCenter(raiz);
        }

        return contenedor;
    }

    private static void retirarBarra(Stage ventana, BorderPane contenedor) {
        Node barra = contenedor.getBottom();

        if (barra != null) {
            contenedor.setBottom(null);
            double alturaBase = obtenerAlturaBase(barra, ventana);
            if (alturaBase > 0) {
                ventana.setHeight(alturaBase);
            }
        }
    }

    private static double obtenerAlturaBase(Node barra, Stage ventana) {
        double alturaBase = ventana.getHeight();

        if (barra != null) {
            Object guardada = barra.getProperties().get(LLAVE_ALTURA_BASE);
            alturaBase = guardada instanceof Double ? (Double) guardada : 0;
        }

        return alturaBase;
    }

    private static double ajustarAltura(Stage ventana, double alturaBase, double altura) {
        double alturaAjustada = 0;

        if (alturaBase > 0 && !ventana.isMaximized() && !ventana.isFullScreen()) {
            ventana.setHeight(alturaBase + altura);
            alturaAjustada = alturaBase;
        }

        return alturaAjustada;
    }

    private static double calcularAltura(String mensaje, double anchoVentana) {
        Text medida = new Text(mensaje);
        medida.setFont(Font.font(TAMANIO_LETRA));
        medida.setWrappingWidth(Math.max(ANCHO_MINIMO_TEXTO, anchoVentana - ANCHO_RESERVADO));

        return Math.max(ALTURA_MINIMA, medida.getLayoutBounds().getHeight() + RELLENO_VERTICAL);
    }

    private static HBox crearBarra(String mensaje, Tipo tipo, String textoAccion,
            Runnable alAceptar, double altura, Stage ventana, BorderPane contenedor) {
        Label etiqueta = new Label(mensaje);
        etiqueta.setWrapText(true);
        etiqueta.setMaxWidth(Double.MAX_VALUE);
        etiqueta.setTextFill(Color.web(tipo.texto));
        etiqueta.setStyle("-fx-font-size: " + TAMANIO_LETRA + "px;");
        HBox.setHgrow(etiqueta, Priority.ALWAYS);

        HBox acciones = new HBox(8);
        acciones.setAlignment(Pos.CENTER_RIGHT);
        acciones.setMinWidth(Region.USE_PREF_SIZE);
        llenarAcciones(acciones, textoAccion, alAceptar, ventana, contenedor);

        HBox barra = new HBox(12, etiqueta, acciones);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(0, 14, 0, 14));
        barra.setStyle(String.format(ESTILO_BARRA, tipo.fondo, tipo.borde));
        barra.setMinHeight(altura);
        barra.setPrefHeight(altura);
        barra.setMaxHeight(altura);

        return barra;
    }

    private static void llenarAcciones(HBox acciones, String textoAccion, Runnable alAceptar,
            Stage ventana, BorderPane contenedor) {
        if (alAceptar == null) {
            Button cerrar = crearBoton(TEXTO_CERRAR, ESTILO_BOTON);
            cerrar.setOnAction(evento -> retirarBarra(ventana, contenedor));
            acciones.getChildren().add(cerrar);
        } else {
            Button aceptar = crearBoton(textoAccion, ESTILO_BOTON_PRINCIPAL);
            aceptar.setOnAction(evento -> {
                retirarBarra(ventana, contenedor);
                alAceptar.run();
            });
            Button cancelar = crearBoton(TEXTO_CANCELAR, ESTILO_BOTON);
            cancelar.setOnAction(evento -> retirarBarra(ventana, contenedor));
            acciones.getChildren().addAll(aceptar, cancelar);
        }
    }

    private static Button crearBoton(String texto, String estilo) {
        Button boton = new Button(texto);
        boton.setStyle(estilo);
        boton.setMinWidth(Region.USE_PREF_SIZE);
        boton.setFocusTraversable(false);
        return boton;
    }

    private static void recordarPendiente(Stage ventana, String mensaje, Tipo tipo,
            boolean transferible) {
        Pendiente pendiente = transferible ? new Pendiente(mensaje, tipo) : null;

        if (pendiente == null) {
            ventana.getProperties().remove(LLAVE_PENDIENTE);
        } else {
            ventana.getProperties().put(LLAVE_PENDIENTE, pendiente);
            Platform.runLater(() -> ventana.getProperties().remove(LLAVE_PENDIENTE));
        }

        if (!ventana.getProperties().containsKey(LLAVE_OYENTE)) {
            ventana.getProperties().put(LLAVE_OYENTE, Boolean.TRUE);
            ventana.showingProperty().addListener(crearOyenteCierre(ventana));
        }
    }

    private static ChangeListener<Boolean> crearOyenteCierre(Stage ventana) {
        return new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> valor, Boolean anterior,
                    Boolean mostrandose) {
                Object pendiente = ventana.getProperties().get(LLAVE_PENDIENTE);

                if (!mostrandose && pendiente instanceof Pendiente) {
                    ventana.getProperties().remove(LLAVE_PENDIENTE);
                    Pendiente mensajePendiente = (Pendiente) pendiente;
                    mostrarBarra(mensajePendiente.mensaje, mensajePendiente.tipo, null);
                }
            }
        };
    }
}