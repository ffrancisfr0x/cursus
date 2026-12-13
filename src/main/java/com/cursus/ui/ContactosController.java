package com.cursus.ui;
import com.cursus.model.Contacto;
import com.cursus.model.Empresa;
import jakarta.persistence.PersistenceException;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
public class ContactosController {
    @FXML
    private Label lblTotal;
    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Contacto> tabla;
    @FXML
    private TableColumn<Contacto, String> colNombre;
    @FXML
    private TableColumn<Contacto, String> colEmpresa;
    @FXML
    private TableColumn<Contacto, String> colPuesto;
    @FXML
    private TableColumn<Contacto, String> colEmail;
    @FXML
    private TableColumn<Contacto, LocalDate> colFecha;
    @FXML
    private Label lblFormulario;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<Empresa> cbEmpresa;
    @FXML
    private TextField txtPuesto;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTelefono;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextArea txtNotas;
    @FXML
    private Label lblMensaje;
    @FXML
    private Button btnBorrar;
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();
    private final FilteredList<Contacto> filtrados = new FilteredList<>(contactos);
    private Contacto actual;
    @FXML
    private void initialize() {
        tabla.setItems(filtrados);
        lblTotal.textProperty().bind(Bindings.size(filtrados).asString("%d contacto(s)"));

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> filtrados.setPredicate(c -> coincide(c,
                texto)));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmpresa.setCellValueFactory(fila -> new SimpleStringProperty(
                fila.getValue().getEmpresaActual() == null ? "—" :
                        fila.getValue().getEmpresaActual().getNombre()));
        colPuesto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaContacto"));
        colFecha.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia ? null : Campos.fecha(fecha));
            }
        });
        Campos.formatoFecha(dpFecha);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                mostrarEnFormulario(seleccionado);
            }
        });
        cargar();
        nuevo();
    }
    private void cargar() {
        try {
            contactos.setAll(Servicios.contactos().listar());
            cbEmpresa.getItems().setAll(Servicios.empresas().listar());
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    private boolean coincide(Contacto contacto, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        String empresa = contacto.getEmpresaActual() == null ? "" : contacto.getEmpresaActual().getNombre();
        return (contacto.getNombre() + " " + empresa + " " + Campos.texto(contacto.getPuesto()))
                .toLowerCase().contains(buscado);
    }
    @FXML
    private void nuevo() {
        tabla.getSelectionModel().clearSelection();
        actual = new Contacto();
        lblFormulario.setText("Nuevo contacto");
        txtNombre.clear();
        cbEmpresa.setValue(null);
        txtPuesto.clear();
        txtEmail.clear();
        txtTelefono.clear();
        dpFecha.setValue(LocalDate.now());
        txtNotas.clear();
        btnBorrar.setDisable(true);
        mensaje("", false);
        txtNombre.requestFocus();
    }
    private void mostrarEnFormulario(Contacto contacto) {
        actual = contacto;
        lblFormulario.setText("Editar contacto");
        txtNombre.setText(contacto.getNombre());
        cbEmpresa.setValue(null);
        for (Empresa empresa : cbEmpresa.getItems()) {
            if (contacto.getEmpresaActual() != null &&
                    empresa.getId().equals(contacto.getEmpresaActual().getId())) {
                cbEmpresa.setValue(empresa);
            }
        }
        txtPuesto.setText(contacto.getPuesto());
        txtEmail.setText(contacto.getEmail());
        txtTelefono.setText(contacto.getTelefono());
        dpFecha.setValue(contacto.getFechaContacto());
        txtNotas.setText(contacto.getNotas());
        btnBorrar.setDisable(false);
        mensaje("", false);
    }
    @FXML
    private void guardar() {
        if (!Campos.requerido(txtNombre)) {
            mensaje("El nombre es obligatorio.", true);
            return;
        }
        Contacto datos = new Contacto();
        datos.setId(actual.getId());
        datos.setNombre(txtNombre.getText());
        datos.setEmpresaActual(cbEmpresa.getValue());
        datos.setPuesto(txtPuesto.getText());
        datos.setEmail(txtEmail.getText());
        datos.setTelefono(txtTelefono.getText());
        datos.setFechaContacto(dpFecha.getValue());
        datos.setNotas(txtNotas.getText());
        try {
            Servicios.contactos().guardar(datos);
            cargar();
            nuevo();
            mensaje("Contacto «" + datos.getNombre() + "» guardado.", false);
        } catch (IllegalArgumentException e) {
            mensaje(e.getMessage(), true);
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    @FXML
    private void borrar() {
        if (!Avisos.confirmar("¿Borrar el contacto «" + actual.getNombre() + "»?", "Borrar")) {
            return;
        }
        try {
            Servicios.contactos().borrar(actual.getId());
            contactos.remove(actual);
            nuevo();
            mensaje("Contacto borrado.", false);
        } catch (IllegalArgumentException e) {
            mensaje(e.getMessage(), true);
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }
    private void mensaje(String texto, boolean error) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().setAll("label", error ? "texto-error" : "texto-ok");
    }
}
