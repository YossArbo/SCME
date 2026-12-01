/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Clase principal que muestra la ventana de inicio de sesión.
 */

package mx.uv.fei.scme;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SCME extends Application {

    private static final String RUTA_VENTANA_AUTENTICACION =
            "/mx/uv/fei/scme/vista/FXMLAutenticacion.fxml";
    private static final String TITULO_VENTANA = "Inicio de sesión";

    @Override
    public void start(Stage escenario) throws IOException {
        Parent vista = FXMLLoader.load(getClass().getResource(RUTA_VENTANA_AUTENTICACION));
        escenario.setScene(new Scene(vista));
        escenario.setTitle(TITULO_VENTANA);
        escenario.setResizable(false);
        escenario.show();
    }

    public static void main(String[] argumentos) {
        launch(argumentos);
    }
}