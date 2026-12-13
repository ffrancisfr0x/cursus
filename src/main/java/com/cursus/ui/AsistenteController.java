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
    private Oferta oferta;
    private List<Nota> notas;
    private List<Entrevista> entrevistas;
    public void generar(Oferta oferta, List<Nota> notas, List<Entrevista> entrevistas) {
        this.oferta = oferta;
        this.notas = List.copyOf(notas);
        this.entrevistas = List.copyOf(entrevistas);
        lblCandidatura.setText(oferta.getTitulo() + " · " + oferta.getEmpresa().getNombre());
        lanzar();
    }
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
    @FXML
    private void regenerar() {
        txtCarta.clear();
        lanzar();
    }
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
    @FXML
    private void cerrar() {
        ((Stage) txtCarta.getScene().getWindow()).close();
    }
}
