/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Cifrado SHA-256 de datos, como las contraseñas.
 */

package mx.uv.fei.scme.utilidad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Cifrado {

    public static String generarCifradoSHA256(String dato) {
        StringBuilder hexadecimal = new StringBuilder();

        try {
            MessageDigest resumen = MessageDigest.getInstance("SHA-256");
            byte[] hash = resumen.digest(dato.getBytes(StandardCharsets.UTF_8));
            for (byte byteCifrado : hash) {
                String parte = Integer.toHexString(0xff & byteCifrado);
                if (parte.length() == 1) {
                    hexadecimal.append('0');
                }
                hexadecimal.append(parte);
            }
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException(excepcion);
        }

        return hexadecimal.toString();
    }
}
