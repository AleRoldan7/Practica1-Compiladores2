package ui.button_option;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import semantico.Simbolo;
import semantico.TipoFuncion;
import tabla.simbolos.TablaSimbolos;

public class TablaSimbolosView extends BorderPane {

    public TablaSimbolosView() {
        setPadding(new Insets(16));
        setCenter(new Label("Compila un programa para ver la tabla de símbolos"));
    }

    public void actualizar(TablaSimbolos tabla) {
        if (tabla == null) {
            setCenter(new Label("No hay tabla de símbolos disponible"));
            return;
        }


        TabPane tabs = new TabPane();

        Tab tabSimbolos = new Tab("Variables", crearTablaSimbolos(tabla));
        tabSimbolos.setClosable(false);

        Tab tabFunciones = new Tab("Funciones", crearTablaFunciones(tabla));
        tabFunciones.setClosable(false);

        tabs.getTabs().addAll(tabSimbolos, tabFunciones);
        setCenter(tabs);
    }

    private VBox crearTablaSimbolos(TablaSimbolos tabla) {
        TableView<Simbolo> tableView = new TableView<>();
        tableView.setItems(FXCollections.observableArrayList(tabla.obtenerHistorialSimbolos()));

        TableColumn<Simbolo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNombre()));

        TableColumn<Simbolo, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTipo().name()));

        TableColumn<Simbolo, String> colArreglo = new TableColumn<>("Arreglo");
        colArreglo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().isArreglo() ? "Sí" : "No"));

        TableColumn<Simbolo, String> colLinea = new TableColumn<>("Línea");
        colLinea.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getLinea())));

        tableView.getColumns().addAll(colNombre, colTipo, colArreglo, colLinea);
        tableView.setPrefHeight(400);

        return new VBox(10, tableView);
    }

    private VBox crearTablaFunciones(TablaSimbolos tabla) {
        TableView<TipoFuncion> tableView = new TableView<>();
        tableView.setItems(FXCollections.observableArrayList(tabla.obtenerFunciones()));

        TableColumn<TipoFuncion, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNombre()));

        TableColumn<TipoFuncion, String> colRetorno = new TableColumn<>("Tipo retorno");
        colRetorno.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getTipoRetorno() != null ? d.getValue().getTipoRetorno().name() : "vacio"));

        TableColumn<TipoFuncion, String> colParametros = new TableColumn<>("Parámetros");
        colParametros.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getTiposParametros().toString()));

        tableView.getColumns().addAll(colNombre, colRetorno, colParametros);
        tableView.setPrefHeight(400);

        return new VBox(10, tableView);
    }

}