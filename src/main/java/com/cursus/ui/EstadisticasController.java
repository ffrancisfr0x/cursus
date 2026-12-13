package com.cursus.ui;
import com.cursus.model.Recuento;
import com.cursus.service.EstadisticaService;
import jakarta.persistence.PersistenceException;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import java.util.List;
import java.util.Locale;


/**
 * Controlador de la pantalla de estadísticas: indicadores, gráficos por empresa y
 * por mes, y tabla por estado.
 *
 * @author Antonio Tienda Díaz
 * @version 3.0
 */
public class EstadisticasController {
    @FXML
    private Label lblTotal;
    @FXML
    private Label lblExito;
    @FXML
    private Label lblEmpresas;
    @FXML
    private BarChart<String, Number> graficoEmpresas;
    @FXML
    private BarChart<String, Number> graficoMeses;
    @FXML
    private TableView<Recuento> tablaEstados;
    @FXML
    private TableColumn<Recuento, String> colEstado;
    @FXML
    private TableColumn<Recuento, Number> colCantidad;
    @FXML
    private TableColumn<Recuento, String> colPorcentaje;



    /** Barras del gráfico por empresa. */
    private final ObservableList<XYChart.Data<String, Number>> datosEmpresas =
            FXCollections.observableArrayList();
    /** Barras del gráfico por mes. */
    private final ObservableList<XYChart.Data<String, Number>> datosMeses =
            FXCollections.observableArrayList();
    /** Filas de la tabla por estado. */
    private final ObservableList<Recuento> estados = FXCollections.observableArrayList();
    /** Número total de candidaturas. */
    private final SimpleIntegerProperty total = new SimpleIntegerProperty();
    /** Porcentaje de candidaturas aceptadas. */
    private final SimpleObjectProperty<Double> exito = new SimpleObjectProperty<>(0.0);

    /** Enlaza los datos con los indicadores, gráficos y tabla, y hace la primera carga. */
    @FXML
    private void initialize() {
        graficoEmpresas.getData().add(new XYChart.Series<>(datosEmpresas));
        graficoMeses.getData().add(new XYChart.Series<>(datosMeses));
        tablaEstados.setItems(estados);
        lblTotal.textProperty().bind(total.asString());
        lblEmpresas.textProperty().bind(Bindings.size(datosEmpresas).asString());
        lblExito.textProperty().bind(Bindings.createStringBinding(
                () -> String.format(Locale.forLanguageTag("es-ES"), "%.1f %%", exito.get()), exito));

        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().etiqueta()));
        colCantidad.setCellValueFactory(fila -> new SimpleIntegerProperty((int) fila.getValue().cantidad()));
        colPorcentaje.setCellValueFactory(fila -> new SimpleStringProperty(
                String.format(Locale.forLanguageTag("es-ES"), "%.1f %%", fila.getValue().porcentaje())));
        tablaEstados.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(Recuento recuento, boolean vacia) {
                super.updateItem(recuento, vacia);
                getStyleClass().removeAll("fila-pendiente", "fila-entrevista", "fila-rechazado", "fila-aceptado");
                if (!vacia && recuento != null) {
                    getStyleClass().add("fila-" + recuento.etiqueta());
                }
            }
        });
        actualizar();
    }


    /** Vuelve a consultar las estadísticas y refresca la pantalla. */
    @FXML
    private void actualizar() {
        try {
            EstadisticaService servicio = Servicios.estadisticas();
            List<Recuento> porEstado = servicio.porEstado();
            estados.setAll(porEstado);
            total.set((int) porEstado.stream().mapToLong(Recuento::cantidad).sum());
            exito.set(EstadisticaService.tasaExito(porEstado));
            datosEmpresas.setAll(barras(servicio.porEmpresa()));
            datosMeses.setAll(barras(servicio.porMes()));
            ajustarEje(graficoEmpresas, datosEmpresas);
            ajustarEje(graficoMeses, datosMeses);
        } catch (PersistenceException e) {
            Avisos.errorBD(e);
        }
    }


    /**
     * Ajusta el eje vertical para que empiece en cero y avance de uno en uno.
     *
     * @param grafico gráfico que se ajusta
     * @param datos   barras que muestra el gráfico
     */
    private void ajustarEje(BarChart<String, Number> grafico, List<XYChart.Data<String, Number>> datos) {
        NumberAxis eje = (NumberAxis) grafico.getYAxis();
        int maximo = datos.stream().mapToInt(d -> d.getYValue().intValue()).max().orElse(0);
        eje.setAutoRanging(false);
        eje.setLowerBound(0);
        eje.setUpperBound(maximo + 1);
        eje.setTickUnit(1);
    }


    /**
     * Convierte los recuentos en datos para un gráfico de barras.
     *
     * @param recuentos recuentos que se quieren representar
     * @return un dato por cada recuento, con su etiqueta y cantidad
     */
    private List<XYChart.Data<String, Number>> barras(List<Recuento> recuentos) {
        return recuentos.stream()
                .map(r -> new XYChart.Data<String, Number>(r.etiqueta(), r.cantidad()))
                .toList();
    }
}
