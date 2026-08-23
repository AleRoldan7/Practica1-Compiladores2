package ui.button_option;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import semantico.AnalisisSemantico;
import semantico.Simbolo;
import semantico.TipoFuncion;
import tabla.simbolos.TablaSimbolos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TablaSimbolosView extends BorderPane {

    private static final String FONDO = "#121212";
    private static final String SUPERFICIE = "#1A1A1A";
    private static final String PANEL = "#1E1E1E";
    private static final String PRIMARIO = "#D9A15C";
    private static final String TEXTO = "#ECECEC";
    private static final String TEXTO_SECUNDARIO = "#9A9A9A";
    private static final String BORDE = "#2A2A2A";

    public TablaSimbolosView() {
        setPadding(new Insets(16));
        setStyle("-fx-background-color: transparent;");
        setCenter(crearPlaceholder("Compila un programa para ver la tabla de símbolos"));
    }

    public void actualizar(TablaSimbolos tabla) {
        if (tabla == null) {
            setCenter(crearPlaceholder("No hay tabla de símbolos disponible"));
            return;
        }

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("simbolos-tabs");
        tabs.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        Tab tabVariables = new Tab("Variables", crearTablaSimbolos(tabla));
        Tab tabEstructuras = new Tab("Estructuras", crearTablaEstructuras(tabla));
        Tab tabFunciones = new Tab("Funciones", crearTablaFunciones(tabla));

        for (Tab t : List.of(tabVariables, tabEstructuras, tabFunciones)) {
            t.setClosable(false);
        }

        tabs.getTabs().addAll(tabVariables, tabEstructuras, tabFunciones);
        setCenter(tabs);
    }


    private VBox crearTablaSimbolos(TablaSimbolos tabla) {
        TableView<Simbolo> tableView = new TableView<>();
        estilizarTabla(tableView);
        tableView.setItems(FXCollections.observableArrayList(tabla.obtenerHistorialSimbolos()));

        TableColumn<Simbolo, String> colNombre = columna("Nombre", d -> d.getValue().getNombre());
        TableColumn<Simbolo, String> colTipo = columna("Tipo", d ->
                d.getValue().getTipo() == null ? "—" : d.getValue().getTipo().name());
        TableColumn<Simbolo, String> colTipoStruct = columna("Estructura", d ->
                d.getValue().getNombreTipoStruct() != null ? d.getValue().getNombreTipoStruct() : "—");
        TableColumn<Simbolo, String> colArreglo = columna("Arreglo", d ->
                d.getValue().isArreglo() ? "Sí" : "No");
        TableColumn<Simbolo, String> colAmbito = columna("Ámbito", d ->
                d.getValue().getAmbito() != null ? d.getValue().getAmbito() : "—");
        TableColumn<Simbolo, String> colLinea = columna("Línea", d ->
                String.valueOf(d.getValue().getLinea()));

        tableView.getColumns().addAll(colNombre, colTipo, colTipoStruct, colArreglo, colAmbito, colLinea);
        tableView.setPrefHeight(400);

        tableView.setPlaceholder(crearPlaceholder("No se registraron variables"));

        return envolver(tableView, tabla.obtenerHistorialSimbolos().size() + " variable(s) registradas");
    }


    private VBox crearTablaEstructuras(TablaSimbolos tablaSimbolos) {

        TableView<FilaEstructura> tableView = new TableView<>();
        estilizarTabla(tableView);
        tableView.setItems(FXCollections.observableArrayList(filasEstructuras));

        TableColumn<FilaEstructura, String> colEstructura = columnaEstructura("Estructura", f -> f.nombreEstructura);
        TableColumn<FilaEstructura, String> colCampo = columnaEstructura("Campo", f -> f.nombreCampo);
        TableColumn<FilaEstructura, String> colTipo = columnaEstructura("Tipo", f -> f.tipo);
        TableColumn<FilaEstructura, String> colTipoStruct = columnaEstructura("Estructura anidada", f -> f.nombreTipoStruct);

        tableView.getColumns().addAll(colEstructura, colCampo, colTipo, colTipoStruct);
        tableView.setPrefHeight(400);
        tableView.setPlaceholder(crearPlaceholder("No se declararon estructuras"));

        long totalEstructuras = filasEstructuras.stream().map(f -> f.nombreEstructura).distinct().count();
        return envolver(tableView, totalEstructuras + " estructura(s) registradas");
    }


    private VBox crearTablaFunciones(TablaSimbolos tabla) {
        TableView<TipoFuncion> tableView = new TableView<>();
        estilizarTabla(tableView);
        tableView.setItems(FXCollections.observableArrayList(tabla.obtenerFunciones()));

        TableColumn<TipoFuncion, String> colNombre = columna("Nombre", d -> d.getValue().getNombre());
        TableColumn<TipoFuncion, String> colRetorno = columna("Tipo retorno", d ->
                d.getValue().getTipoRetorno() != null ? d.getValue().getTipoRetorno().name() : "vacío");
        TableColumn<TipoFuncion, String> colParametros = columna("Parámetros", d ->
                d.getValue().getTiposParametros().toString());

        tableView.getColumns().addAll(colNombre, colRetorno, colParametros);
        tableView.setPrefHeight(400);
        tableView.setPlaceholder(crearPlaceholder("No se declararon funciones"));

        return envolver(tableView, tabla.obtenerFunciones().size() + " función(es) registradas");
    }


    private List<FilaEstructura> filasEstructuras = new ArrayList<>();


    public void actualizar(TablaSimbolos tabla, Map<String, AnalisisSemantico.DefinicionStruct> estructuras) {
        filasEstructuras = new ArrayList<>();
        if (estructuras != null) {
            for (AnalisisSemantico.DefinicionStruct def : estructuras.values()) {
                for (AnalisisSemantico.CampoStruct campo : def.getCampos()) {
                    filasEstructuras.add(new FilaEstructura(
                            def.getNombre(),
                            campo.nombre(),
                            campo.tipo() != null ? campo.tipo().name() : "—",
                            campo.nombreTipoStruct() != null ? campo.nombreTipoStruct() : "—"
                    ));
                }
            }
        }
        actualizar(tabla);
    }

    private record FilaEstructura(String nombreEstructura, String nombreCampo, String tipo, String nombreTipoStruct) {}


    private <S> TableColumn<S, String> columna(String titulo, java.util.function.Function<TableColumn.CellDataFeatures<S, String>, String> extractor) {
        TableColumn<S, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(d -> new SimpleStringProperty(extractor.apply(d)));
        return col;
    }

    private TableColumn<FilaEstructura, String> columnaEstructura(String titulo, java.util.function.Function<FilaEstructura, String> extractor) {
        TableColumn<FilaEstructura, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(d -> new SimpleStringProperty(extractor.apply(d.getValue())));
        return col;
    }

    private void estilizarTabla(TableView<?> tableView) {
        tableView.setStyle(
                "-fx-control-inner-background: " + PANEL + ";" +
                        "-fx-background-color: " + PANEL + ";" +
                        "-fx-table-cell-border-color: " + BORDE + ";" +
                        "-fx-text-fill: " + TEXTO + ";"
        );
    }

    private VBox envolver(TableView<?> tabla, String contador) {
        Label label = new Label(contador);
        label.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 11px;"
        );
        VBox contenedor = new VBox(8, label, tabla);
        contenedor.setPadding(new Insets(10));
        contenedor.setStyle("-fx-background-color: " + SUPERFICIE + ";");
        return contenedor;
    }

    private Label crearPlaceholder(String texto) {
        Label label = new Label(texto);
        label.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-family: 'Arial';"
        );
        return label;
    }
}