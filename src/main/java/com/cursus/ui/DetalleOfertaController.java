package com.cursus.ui;
import com.cursus.model.Contacto;
import com.cursus.model.Entrevista;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;
import jakarta.persistence.PersistenceException;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
public class DetalleOfertaController {
    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSubtitulo;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblSalario;
    @FXML
    private Label lblEnlace;
    @FXML
    private Label lblDescripcion;
    @FXML
    private Label lblEmpresa;
    @FXML
    private Label lblSector;
    @FXML
    private Label lblWeb;
    @FXML
    private Tab tabEntrevistas;
    @FXML
    private TableView<Entrevista> tablaEntrevistas;
    @FXML
    private TableColumn<Entrevista, LocalDate> colFecha;
    @FXML
    private TableColumn<Entrevista, String> colTipo;
    @FXML
    private TableColumn<Entrevista, String> colResultado;
    @FXML
    private TableColumn<Entrevista, String> colNotasEntrevista;
    @FXML
    private Button btnEditarEntrevista;
    @FXML
    private Button btnBorrarEntrevista;
    @FXML
    private Tab tabNotas;
    @FXML
    private TableView<Nota> tablaNotas;
    @FXML
    private TableColumn<Nota, LocalDate> colFechaNota;
    @FXML
    private TableColumn<Nota, String> colContenidoNota;
    @FXML
    private Label lblFormNota;
    @FXML
    private DatePicker dpFechaNota;
    @FXML
    private TextArea txtNota;
    @FXML
    private Label lblErrorNota;
    @FXML
    private Button btnBorrarNota;
    @FXML
    private Tab tabContactos;
    @FXML
    private TableView<Contacto> tablaContactos;
    @FXML
    private TableColumn<Contacto, String> colNombreContacto;
    @FXML
    private TableColumn<Contacto, String> colPuestoContacto;
    @FXML
    private TableColumn<Contacto, String> colEmailContacto;
    @FXML
    private TableColumn<Contacto, String> colTelefonoContacto;
    private final ObservableList<Entrevista> entrevistas = FXCollections.observableArrayList();
    private final ObservableList<Nota> notas = FXCollections.observableArrayList();
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();
    private Oferta oferta;
    private Nota notaActual;
    @FXML
    private void initialize() {
        tablaEntrevistas.setItems(entrevistas);
        tablaNotas.setItems(notas);
        tablaContactos.setItems(contactos);
        tabEntrevistas.setText("Entrevistas (" + tablaEntrevistas.getItems().size() + ")");
        tabNotas.textProperty().bind(Bindings.size(notas).asString("Notas (%d)"));
        tabContactos.textProperty().bind(Bindings.size(contactos).asString("Contactos en la empresa (%d)"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colResultado.setCellValueFactory(new PropertyValueFactory<>("resultado"));
        colNotasEntrevista.setCellValueFactory(new PropertyValueFactory<>("notas"));
        colFecha.setCellFactory(columna -> celdaFecha());
        colFechaNota.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colContenidoNota.setCellValueFactory(new PropertyValueFactory<>("contenido"));
        colFechaNota.setCellFactory(columna -> celdaFecha());
        colNombreContacto.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPuestoContacto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        colEmailContacto.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelefonoContacto.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        BooleanBinding sinEntrevista = tablaEntrevistas.getSelectionModel().selectedItemProperty().isNull();
        btnEditarEntrevista.disableProperty().bind(sinEntrevista);
        btnBorrarEntrevista.disableProperty().bind(sinEntrevista);
        Campos.formatoFecha(dpFechaNota);
        tablaNotas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                mostrarNota(seleccionada);
            }
        });
        nuevaNota();
    }
    public void cargar(int idOferta) {
        try {
            oferta = Servicios.ofertas().ver(idOferta);
            entrevistas.setAll(Servicios.entrevistas().listarPorOferta(idOferta));
            notas.setAll(Servicios.notas().listarPorOferta(idOferta));
            contactos.setAll(Servicios.contactos().listarPorEmpresa(oferta.getEmpresa().getId()));
            mostrarDatos();
        } catch (IllegalArgumentException e) {
            Avisos.error(e.getMessage());
            volver();
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    private void mostrarDatos() {
        lblTitulo.setText(oferta.getTitulo());
        lblSubtitulo.setText(oferta.getEmpresa().getNombre() + " · Candidatura #" + oferta.getId());
        lblEstado.setText(oferta.getEstado().toString());
        lblEstado.getStyleClass().setAll("label", "pildora", "estado-" + oferta.getEstado());
        lblFecha.setText(Campos.fecha(oferta.getFechaPostulacion()));
        lblSalario.setText(Campos.salario(oferta.getSalario()));
        lblEnlace.setText(Campos.texto(oferta.getEnlace()));
        lblDescripcion.setText(Campos.texto(oferta.getDescripcion()));
        lblEmpresa.setText(oferta.getEmpresa().getNombre());
        lblSector.setText(Campos.texto(oferta.getEmpresa().getSector()));
        lblWeb.setText(Campos.texto(oferta.getEmpresa().getWeb()));
    }
    @FXML
    private void volver() {
        Navegador.mostrar("ofertas.fxml");
    }
    @FXML
    private void editar() {
        FormularioOfertaController formulario = Navegador.abrirDialogo("formulario-oferta.fxml",
                "Editar candidatura", (FormularioOfertaController c) -> c.editar(oferta.getId()));
        if (formulario.isGuardado()) {
            cargar(oferta.getId());
        }
    }
    @FXML
    private void borrar() {
        if (!Avisos.confirmar("¿Borrar esta candidatura con sus entrevistas y notas?", "Borrar")) {
            return;
        }
        try {
            Servicios.ofertas().borrar(oferta.getId());
            volver();
        } catch (IllegalArgumentException e) {
            Avisos.error(e.getMessage());
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    @FXML
    private void abrirAsistente() {
        Navegador.abrirDialogo("asistente-ia.fxml", "Asistente IA · Carta de presentación",
                (AsistenteController c) -> c.generar(oferta, notas, entrevistas));
    }
    @FXML
    private void nuevaEntrevista() {
        FormularioEntrevistaController formulario = Navegador.abrirDialogo("formulario-entrevista.fxml",
                "Nueva entrevista", (FormularioEntrevistaController c) -> c.nueva(oferta));
        if (formulario.isGuardado()) {
            cargar(oferta.getId());
        }
    }
    @FXML
    private void editarEntrevista() {
        Entrevista entrevista = tablaEntrevistas.getSelectionModel().getSelectedItem();
        FormularioEntrevistaController formulario = Navegador.abrirDialogo("formulario-entrevista.fxml",
                "Editar entrevista", (FormularioEntrevistaController c) -> c.editar(entrevista));
        if (formulario.isGuardado()) {
            cargar(oferta.getId());
        }
    }
    @FXML
    private void borrarEntrevista() {
        Entrevista entrevista = tablaEntrevistas.getSelectionModel().getSelectedItem();
        if (!Avisos.confirmar("¿Borrar la entrevista del " + Campos.fecha(entrevista.getFecha()) + "?",
                "Borrar")) {
            return;
        }
        try {
            Servicios.entrevistas().borrar(entrevista.getId());
            entrevistas.remove(entrevista);
        } catch (IllegalArgumentException e) {
            Avisos.error(e.getMessage());
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    @FXML
    private void nuevaNota() {
        tablaNotas.getSelectionModel().clearSelection();
        notaActual = new Nota();
        lblFormNota.setText("Nueva nota");
        dpFechaNota.setValue(LocalDate.now());
        txtNota.clear();
        lblErrorNota.setText("");
        btnBorrarNota.setDisable(true);
    }
    private void mostrarNota(Nota nota) {
        notaActual = nota;
        lblFormNota.setText("Editar nota");
        dpFechaNota.setValue(nota.getFecha());
        txtNota.setText(nota.getContenido());
        lblErrorNota.setText("");
        btnBorrarNota.setDisable(false);
    }
    @FXML
    private void guardarNota() {
        if (!Campos.requerido(txtNota)) {
            lblErrorNota.setText("Escribe el texto de la nota.");
            return;
        }
        try {
            notaActual.setContenido(txtNota.getText());
            notaActual.setFecha(dpFechaNota.getValue());
            Servicios.notas().guardar(notaActual, oferta.getId());
            notas.setAll(Servicios.notas().listarPorOferta(oferta.getId()));
            nuevaNota();
        } catch (IllegalArgumentException e) {
            lblErrorNota.setText(e.getMessage());
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    @FXML
    private void borrarNota() {
        if (!Avisos.confirmar("¿Borrar esta nota?", "Borrar")) {
            return;
        }
        try {
            Servicios.notas().borrar(notaActual.getId());
            notas.remove(notaActual);
            nuevaNota();
        } catch (IllegalArgumentException e) {
            Avisos.error(e.getMessage());
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    private static <T> TableCell<T, LocalDate> celdaFecha() {
        return new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia ? null : Campos.fecha(fecha));
            }
        };
    }
}
