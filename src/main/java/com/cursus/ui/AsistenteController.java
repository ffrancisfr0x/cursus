package com.cursus.ui;
import com.cursus.model.Entrevista;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;
import com.cursus.service.AsistenteException;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.util.List;


/**
 * Controlador del diálogo del asistente IA, que genera una carta de presentación
 * para una candidatura.
 * <p>
 * La generación se ejecuta en un hilo aparte para no bloquear la interfaz.
 *
 * @author Antonio Tienda Díaz
 * @version 3.0
 */
public class AsistenteController {
    @FXML
    private Label lblCandidatura;
    @FXML
    private HBox panelEspera;
    @FXML
    private ProgressIndicator indicador;
    @FXML
    private Label lblEstado;
    @FXML
    private TextArea txtCarta;
    @FXML
    private Button btnRegenerar;
    @FXML
    private Button btnCopiar;



    /** Candidatura para la que se escribe la carta. */
    private Oferta oferta;
    /** Copia de las notas de la candidatura. */
    private List<Nota> notas;
    /** Copia de las entrevistas de la candidatura. */
    private List<Entrevista> entrevistas;

    /**
     * Recibe los datos de la candidatura y empieza a generar la carta.
     *
     * @param oferta      candidatura elegida
     * @param notas       notas de la candidatura
     * @param entrevistas entrevistas de la candidatura
     */
    public void generar(Oferta oferta, List<Nota> notas, List<Entrevista> entrevistas) {
        this.oferta = oferta;
        this.notas = List.copyOf(notas);
        this.entrevistas = List.copyOf(entrevistas);
        lblCandidatura.setText(oferta.getTitulo() + " · " + oferta.getEmpresa().getNombre());
        lanzar();
    }


    /**
     * Lanza en segundo plano la tarea que pide la carta al asistente y actualiza
     * la ventana según el resultado.
     */
    private void lanzar() {
        Task<String> tarea = new Task<>() {
            @Override
            protected String call() throws AsistenteException {
                return Servicios.asistente().generarCarta(oferta, notas, entrevistas);
            }
        };
        indicador.visibleProperty().bind(tarea.runningProperty());
        indicador.managedProperty().bind(tarea.runningProperty());
        btnRegenerar.disableProperty().bind(tarea.runningProperty());
        btnCopiar.disableProperty().bind(tarea.runningProperty().or(txtCarta.textProperty().isEmpty()));
        txtCarta.editableProperty().bind(tarea.runningProperty().not());
        lblEstado.getStyleClass().setAll("label");
        lblEstado.setText("Generando la carta con el modelo local… puede tardar un poco.");
        panelEspera.setVisible(true);
        panelEspera.setManaged(true);
        tarea.setOnSucceeded(evento -> {
            txtCarta.setText(tarea.getValue());
            panelEspera.setVisible(false);
            panelEspera.setManaged(false);
        });
        tarea.setOnFailed(evento -> {
            Throwable error = tarea.getException();
            lblEstado.getStyleClass().setAll("label", "texto-error");
            lblEstado.setText(error instanceof AsistenteException
                    ? error.getMessage()
                    : "Error inesperado del asistente: " + Avisos.causa(error));
        });
        Thread hilo = new Thread(tarea, "asistente-ia");
        hilo.setDaemon(true); // no impide cerrar la aplicación
        hilo.start();
    }

    /** Borra la carta actual y genera otra. */
    @FXML
    private void regenerar() {
        txtCarta.clear();
        lanzar();
    }


    /** Copia la carta al portapapeles y muestra un mensaje de confirmación. */
    @FXML
    private void copiar() {
        ClipboardContent contenido = new ClipboardContent();
        contenido.putString(txtCarta.getText());
        Clipboard.getSystemClipboard().setContent(contenido);
        lblEstado.getStyleClass().setAll("label", "texto-ok");
        lblEstado.setText("Carta copiada al portapapeles.");
        panelEspera.setVisible(true);
        panelEspera.setManaged(true);
    }

    /** Cierra el diálogo. */
    @FXML
    private void cerrar() {
        ((Stage) txtCarta.getScene().getWindow()).close();
    }
}
