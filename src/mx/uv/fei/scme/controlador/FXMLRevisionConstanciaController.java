/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Controlador del detalle y actualización de estado de una constancia (CU-29).
 */

package mx.uv.fei.scme.controlador;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import mx.uv.fei.scme.dominio.ConstanciaServiceDM;
import mx.uv.fei.scme.dominio.pojo.Constancia;
import mx.uv.fei.scme.dominio.pojo.EstadoConstancia;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.utilidad.Utilidades;

public class FXMLRevisionConstanciaController implements Initializable {

    private static final int LONGITUD_MAXIMA_COMENTARIOS = 255;
    private static final float DPI_VISTA_PREVIA = 130f;
    private static final String CARPETA_CONSTANCIAS = "constancias";

    private static final String TITULO_REVISION = "Revisión de Constancia";

    private final ConstanciaServiceDM constanciaDM = new ConstanciaServiceDM();
    private Constancia constanciaActual;
    private boolean actualizada;
    private String mensajeNotificacion;

    @FXML
    private Label lbDocumento;

    @FXML
    private Label lbEstudiante;

    @FXML
    private Label lbCurso;

    @FXML
    private Label lbFolio;

    @FXML
    private ScrollPane spVistaPrevia;

    @FXML
    private VBox vbPaginasPdf;

    @FXML
    private ComboBox<EstadoConstancia> cbEstado;

    @FXML
    private TextArea taComentarios;

    @FXML
    private Label lbErrorEstado;

    @FXML
    private Label lbErrorComentarios;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Utilidades.limitarLongitud(taComentarios, LONGITUD_MAXIMA_COMENTARIOS);
        cbEstado.getItems().setAll(EstadoConstancia.values());
    }

    public String getMensajeNotificacion() {
        return mensajeNotificacion;
    }

    public void inicializarConstancia(Constancia constancia) {
        this.constanciaActual = constancia;
        if (constancia != null) {
            lbDocumento.setText("Documento: " + constancia.getDocumento());
            lbEstudiante.setText("Estudiante: " + constancia.getMatriculaEstudiante()
                    + " - " + constancia.getNombreEstudiante());
            lbCurso.setText("Curso: " + constancia.getNombreCurso());
            String folio = Utilidades.esTextoVacio(constancia.getFolio())
                    ? "Sin folio asignado" : constancia.getFolio();
            lbFolio.setText("Folio: " + folio);
            cargarVistaPreviaPdf(resolverArchivoPdf(constancia.getDocumento()));
            cbEstado.setValue(constancia.getEstado());
            if (constancia.getComentarios() != null) {
                taComentarios.setText(constancia.getComentarios());
            }
        }
    }

    public boolean seActualizo() {
        return actualizada;
    }

    private void cargarVistaPreviaPdf(File archivoPdf) {
        vbPaginasPdf.getChildren().clear();

        if (archivoPdf == null || !archivoPdf.isFile()) {
            Label aviso = new Label("El archivo PDF aún no se ha cargado localmente.\n"
                    + "Use \"Agregar PDF\" en Validar Constancias para cargarlo.");
            aviso.setWrapText(true);
            vbPaginasPdf.getChildren().add(aviso);
            return;
        }

        try (PDDocument documento = PDDocument.load(archivoPdf)) {
            PDFRenderer renderizador = new PDFRenderer(documento);
            for (int pagina = 0; pagina < documento.getNumberOfPages(); pagina++) {
                BufferedImage imagenAwt =
                        renderizador.renderImageWithDPI(pagina, DPI_VISTA_PREVIA);
                Image imagenFx = SwingFXUtils.toFXImage(imagenAwt, null);
                ImageView visorPagina = new ImageView(imagenFx);
                visorPagina.setPreserveRatio(true);
                visorPagina.fitWidthProperty().bind(spVistaPrevia.widthProperty().subtract(32));
                vbPaginasPdf.getChildren().add(visorPagina);
            }
        } catch (IOException excepcion) {
            Label error = new Label("No fue posible mostrar la vista previa del PDF.");
            error.setWrapText(true);
            vbPaginasPdf.getChildren().add(error);
        }
    }

    @FXML
    private void clicBtnGuardar(ActionEvent evento) {
        lbErrorEstado.setText("");
        lbErrorComentarios.setText("");

        try {
            OperacionResultado resultado = constanciaDM.actualizarValidacion(
                    constanciaActual, cbEstado.getValue(), taComentarios.getText());
            if (resultado.isError()) {
                if (cbEstado.getValue() == null) {
                    lbErrorEstado.setText(resultado.getMensaje());
                } else {
                    lbErrorComentarios.setText(resultado.getMensaje());
                }
                Utilidades.mostrarAlertaSimple(TITULO_REVISION, resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                actualizada = true;
                mensajeNotificacion = resultado.getMensaje();
                cerrarVentana();
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error", excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent evento) {
        mensajeNotificacion = Utilidades.MENSAJE_OPERACION_CANCELADA;
        cerrarVentana();
    }

    private File resolverArchivoPdf(String documento) {
        if (Utilidades.esTextoVacio(documento)) {
            return null;
        }
        File directo = new File(documento.trim());
        if (directo.isFile()) {
            return directo;
        }
        return Paths.get(CARPETA_CONSTANCIAS, documento.trim()).toFile();
    }

    private void cerrarVentana() {
        cbEstado.getScene().getWindow().hide();
    }
}
