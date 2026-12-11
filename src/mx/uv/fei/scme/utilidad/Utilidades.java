/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 28/11/2026
 * Fecha de modificación: 11/12/2026
 * Descripción: Operaciones comunes de alertas y validación de datos.
 */

package mx.uv.fei.scme.utilidad;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.util.StringConverter;
import mx.uv.fei.scme.dominio.pojo.Rol;

public final class Utilidades {

    public static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";

    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Campo obligatorio";
    private static final String MENSAJE_CAMPO_EXTENSO = "Excede la longitud permitida";
    private static final String MENSAJE_FORMATO_INVALIDO = "Formato incorrecto";
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_MATRICULA =
            Pattern.compile("^[A-Za-z0-9]{1,12}$");
    private static final Pattern PATRON_CODIGO =
            Pattern.compile("^[A-Za-z0-9\\-_]{1,20}$");
    private static final Pattern PATRON_SOLO_DIGITOS =
            Pattern.compile("\\d*");
    private static final Pattern PATRON_NUMERO_PERSONAL =
            Pattern.compile("^[A-Za-z0-9-]+$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{10}$");
    private static final Pattern PATRON_NOMBRE =
            Pattern.compile("^\\p{L}+([ '.-]\\p{L}+)*$");

    private Utilidades() {}

    public static void mostrarAlertaSimple(String titulo, String contenido,
            Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    public static boolean mostrarAlertaConfirmacion(String titulo, String contenido) {
        ButtonType botonConfirmar =
                new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        ButtonType botonCancelar =
                new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, contenido,
                botonConfirmar, botonCancelar);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonConfirmar;
    }

    public static boolean validarCampo(String texto, int longitudMaxima,
            boolean formatoValido, Label etiquetaError) {
        String mensajeError = "";

        if (esTextoVacio(texto)) {
            mensajeError = MENSAJE_CAMPO_OBLIGATORIO;
        } else if (texto.trim().length() > longitudMaxima) {
            mensajeError = MENSAJE_CAMPO_EXTENSO;
        } else if (!formatoValido) {
            mensajeError = MENSAJE_FORMATO_INVALIDO;
        }

        etiquetaError.setText(mensajeError);
        return mensajeError.isEmpty();
    }

    public static String formatearRol(Rol rol) {
        String texto = "";

        if (rol != null) {
            String nombre = rol.name();
            texto = nombre.charAt(0) + nombre.substring(1).toLowerCase(Locale.ROOT);
        }

        return texto;
    }

    public static boolean esTextoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean sonTextosValidos(String... textos) {
        boolean validos = textos != null;

        if (validos) {
            for (String texto : textos) {
                if (esTextoVacio(texto)) {
                    validos = false;
                    break;
                }
            }
        }

        return validos;
    }

    public static boolean esCorreoValido(String correo) {
        return !esTextoVacio(correo) && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    public static boolean esNumeroPersonalValido(String numeroPersonal) {
        return numeroPersonal != null
                && PATRON_NUMERO_PERSONAL.matcher(numeroPersonal.trim()).matches();
    }

    public static boolean esTelefonoValido(String telefono) {
        return !esTextoVacio(telefono) && PATRON_TELEFONO.matcher(telefono.trim()).matches();
    }

    public static boolean esMatriculaValida(String matricula) {
        return !esTextoVacio(matricula)
                && PATRON_MATRICULA.matcher(matricula.trim()).matches();
    }

    public static boolean esCodigoValido(String codigo) {
        return !esTextoVacio(codigo) && PATRON_CODIGO.matcher(codigo.trim()).matches();
    }

    public static boolean esNombreValido(String nombre) {
        return nombre != null && PATRON_NOMBRE.matcher(nombre.trim()).matches();
    }

    public static boolean esEnteroPositivo(int valor) {
        return valor > 0;
    }

    public static boolean esListaValida(List<?> elementos) {
        return elementos != null && !elementos.isEmpty();
    }

    public static String escaparComodines(String texto) {
        return texto.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    public static void asignarEnteroOpcional(PreparedStatement sentencia, int indice,
            Integer valor) throws SQLException {
        if (valor == null || valor <= 0) {
            sentencia.setNull(indice, Types.INTEGER);
        } else {
            sentencia.setInt(indice, valor);
        }
    }

    public static void asignarTextoOpcional(PreparedStatement sentencia, int indice,
            String valor) throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, valor);
        }
    }

    public static void limitarLongitud(TextInputControl campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<>(cambio -> {
            if (cambio.getControlNewText().length() <= longitudMaxima) {
                return cambio;
            }
            return null;
        }));
    }

    public static void configurarCampoNumerico(TextField campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<>(cambio -> {
            String nuevoTexto = cambio.getControlNewText();
            if (nuevoTexto.length() <= longitudMaxima
                    && PATRON_SOLO_DIGITOS.matcher(nuevoTexto).matches()) {
                return cambio;
            }
            return null;
        }));
    }

    public static boolean validarLongitudCampo(String texto, int longitudMaxima,
            Label etiquetaError, String mensajeVacio, String mensajeExtenso) {
        String mensaje = "";

        if (esTextoVacio(texto)) {
            mensaje = mensajeVacio;
        } else if (texto.trim().length() > longitudMaxima) {
            mensaje = mensajeExtenso;
        }

        etiquetaError.setText(mensaje);
        return mensaje.isEmpty();
    }

    public static <T> void configurarComboBox(ComboBox<T> comboBox,
            Function<T, String> extractorTexto) {
        comboBox.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T elemento) {
                String texto = "";

                if (elemento != null) {
                    String resultado = extractorTexto.apply(elemento);
                    texto = resultado != null ? resultado : "";
                }

                return texto;
            }

            @Override
            public T fromString(String texto) {
                return null;
            }
        });
    }
}
