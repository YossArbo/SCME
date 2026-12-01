/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Controlador de la ventana principal que se muestra al iniciar sesión.
 */

package mx.uv.fei.scme.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import mx.uv.fei.scme.dominio.pojo.Personal;

public class FXMLPrincipalController {

    private static final String FORMATO_USUARIO = "%s %s - %s";

    @FXML
    private Label lbUsuario;

    public void inicializarInformacion(Personal personal) {
        if (personal != null) {
            lbUsuario.setText(String.format(FORMATO_USUARIO, personal.getNombre(),
                    personal.getApellidos(), personal.getRol()));
        }
    }
}