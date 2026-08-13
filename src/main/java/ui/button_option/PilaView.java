package ui.button_option;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import pila.EstadoPila;

import java.util.List;

public class PilaView extends BorderPane {

    private List<EstadoPila> estadosPila;
    private int indicePile = -1;

    private VBox contenedorPila = new VBox(4);
    private TextArea log  = new  TextArea();
    private Label etiquetaEstado = new Label();
    private Button buttonAnterior = new Button("<- Anterior");
    private Button buttonSiguiente = new Button("Siguiente ->");

    public PilaView(List<EstadoPila> estadosPila) {
        this.estadosPila = estadosPila;
        crearUi();
        actualizarUi();
    }

    public void crearUi() {

        contenedorPila.setAlignment(Pos.BOTTOM_CENTER);
        contenedorPila.setPadding(new Insets(10));
        ScrollPane scrollPila = new ScrollPane(contenedorPila);
        scrollPila.setFitToWidth(true);
        scrollPila.setPrefWidth(280);

        VBox panelIzquierdo = new VBox(8, new Label("Pila de llamadas (tope arriba)"), scrollPila);
        panelIzquierdo.setPadding(new Insets(10));

        log.setEditable(false);
        log.setWrapText(true);
        VBox panelDerecho = new VBox(8, new Label("Log de operaciones"), log);
        panelDerecho.setPadding(new Insets(10));
        VBox.setVgrow(log, Priority.ALWAYS);

        SplitPane splitPane = new SplitPane(panelIzquierdo, panelDerecho);
        splitPane.setDividerPositions(0.35);
        setCenter(splitPane);

        buttonAnterior.setOnAction(e -> retroceder());
        buttonSiguiente.setOnAction(e -> avanzar());
        etiquetaEstado.setFont(Font.font(13));

        HBox controles = new HBox(15, buttonAnterior, buttonSiguiente, etiquetaEstado);
        controles.setAlignment(Pos.CENTER_LEFT);
        controles.setPadding(new Insets(10));
        setBottom(controles);
    }

    private void avanzar() {
        if (indicePile < estadosPila.size() - 1) {
            indicePile++;
            actualizarUi();
        }
    }

    private void retroceder() {
        if (indicePile > -1) {
            indicePile--;
            actualizarUi();
        }
    }

    public void actualizarUi() {
        buttonAnterior.setDisable(indicePile <= -1);
        buttonSiguiente.setDisable(indicePile >= estadosPila.size() - 1);

        contenedorPila.getChildren().clear();
        log.clear();

        if (indicePile == -1) {
            etiquetaEstado.setText("Paso 0 / " + estadosPila.size() + "  Sin iniciar");
            return;
        }

        EstadoPila estado = estadosPila.get(indicePile);
        etiquetaEstado.setText("Paso " + (indicePile + 1) + " / " + estadosPila.size() + "  —  " + estado.getTipo());

        List<String> pila = estado.getPila();
        for (int i = pila.size() - 1; i >= 0; i--) {
            contenedorPila.getChildren().add(crearCajaRegla(pila.get(i), i == 0));
        }

        // Log acumulado hasta el paso actual
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i <= indicePile; i++) {
            EstadoPila e = estadosPila.get(i);
            texto.append(String.format("[%d] (L%d,C%d) %s%n",
                    i + 1, e.getLinea(), e.getColumna(), e.getDescripcion()));
        }
        log.setText(texto.toString());
        log.setScrollTop(Double.MAX_VALUE);
    }

    private Label crearCajaRegla(String nombre, boolean esTope) {
        Label caja = new Label(nombre);
        caja.setPrefWidth(220);
        caja.setAlignment(Pos.CENTER);
        caja.setPadding(new Insets(8));
        caja.setStyle("-fx-background-color: " + (esTope ? "#4CAF50" : "#90CAF9")
                + "; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-weight: bold;");
        return caja;
    }

}
