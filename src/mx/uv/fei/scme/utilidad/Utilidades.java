/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 28/11/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Operaciones comunes de cifrado, validación y alertas para el usuario.
 */

package mx.uv.fei.scme.utilidad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import javafx.scene.control.Alert;

public final class Utilidades {

    private static final String ALGORITMO_CIFRADO = "SHA-256";
    private static final int MASCARA_BYTE = 0xff;
    private static final char RELLENO_HEXADECIMAL = '0';
    private static final String MENSAJE_DATO_NULO = "El dato a cifrar es obligatorio";
    private static final String MENSAJE_ERROR_CIFRADO = "Error al cifrar la información";

    private Utilidades() {}

    public static String generarCifradoSHA256(String dato) {
        if (dato == null) {
            throw new IllegalArgumentException(MENSAJE_DATO_NULO);
        }

        StringBuilder cadenaHexadecimal = new StringBuilder();

        try {
            MessageDigest resumen = MessageDigest.getInstance(ALGORITMO_CIFRADO);
            byte[] bytesCifrados = resumen.digest(dato.getBytes(StandardCharsets.UTF_8));
            for (byte byteCifrado : bytesCifrados) {
                String hexadecimal = Integer.toHexString(MASCARA_BYTE & byteCifrado);
                if (hexadecimal.length() == 1) {
                    cadenaHexadecimal.append(RELLENO_HEXADECIMAL);
                }
                cadenaHexadecimal.append(hexadecimal);
            }
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException(MENSAJE_ERROR_CIFRADO, excepcion);
        }

        return cadenaHexadecimal.toString();
    }

    public static void mostrarAlertaSimple(String titulo, String contenido,
            Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    public static boolean esTextoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean sonTextosValidos(String... textos) {
        if (textos == null) {
            return false;
        }
        boolean validos = true;
        for (String texto : textos) {
            if (esTextoVacio(texto)) {
                validos = false;
                break;
            }
        }
        return validos;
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
}