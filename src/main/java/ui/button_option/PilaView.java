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
    private Label etiquetaOperacion = new Label();
    private Label etiquetaToken = new Label();
    private Label etiquetaTipoToken = new Label();
    private Label etiquetaIndiceToken = new Label();
    private Label etiquetaEstadoParser = new Label();
    private Label etiquetaPosicion = new Label();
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

        VBox informacion = new VBox(
                5,
                new Label("Información del paso"),
                etiquetaOperacion,
                etiquetaToken,
                etiquetaTipoToken,
                etiquetaIndiceToken,
                etiquetaEstadoParser,
                etiquetaPosicion
        );

        informacion.setPadding(new Insets(10));
        VBox panelIzquierdo = new VBox(8, new Label("Pila de llamadas (tope arriba)"), scrollPila);
        panelIzquierdo.setPadding(new Insets(10));

        log.setEditable(false);
        log.setWrapText(true);
        VBox panelDerecho = new VBox(
                10,
                informacion,
                new Label("Log de operaciones"),
                log
        );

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
        buttonSiguiente.setDisable(
                indicePile >= estadosPila.size() - 1
        );

        contenedorPila.getChildren().clear();
        log.clear();

        if (indicePile == -1) {

            etiquetaEstado.setText(
                    "Paso 0 / " +
                            estadosPila.size() +
                            " — Sin iniciar"
            );

            limpiarInformacion();

            return;
        }


        EstadoPila estado =
                estadosPila.get(indicePile);

        contenedorPila.getChildren().add(
                crearTokenActual(estado)
        );

        etiquetaEstado.setText(
                "Paso " +
                        (indicePile + 1) +
                        " / " +
                        estadosPila.size()
        );

        /*
         * ==========================================
         * INFORMACIÓN DEL ESTADO
         * ==========================================
         */

        etiquetaOperacion.setText(
                "Operación: " + estado.getTipo()
        );

        etiquetaToken.setText(
                "Token: " +
                        (estado.getToken() == null
                                ? ""
                                : "'" + estado.getToken() + "'")
        );

        etiquetaTipoToken.setText(
                "Tipo de token: " +
                        estado.getTipoToken()
        );

        etiquetaIndiceToken.setText(
                "Índice token: " +
                        estado.getIndiceToken()
        );

        etiquetaEstadoParser.setText(
                "Estado ANTLR: " +
                        estado.getEstadoParser()
        );

        etiquetaPosicion.setText(
                "Posición: línea " +
                        estado.getLinea() +
                        ", columna " +
                        estado.getColumna()
        );

        /*
         * ==========================================
         * PILA
         * ==========================================
         */

        List<String> pila =
                estado.getPila();

        for (int i = pila.size() - 1; i >= 0; i--) {

            boolean esTope = i == 0;

            contenedorPila.getChildren().add(
                    crearCajaRegla(
                            pila.get(i),
                            esTope
                    )
            );
        }

        /*
         * ==========================================
         * LOG
         * ==========================================
         */

        StringBuilder texto =
                new StringBuilder();

        for (int i = 0; i <= indicePile; i++) {

            EstadoPila e =
                    estadosPila.get(i);

            texto.append(
                    String.format(
                            "[%d] %s | token='%s' | tipo=%s | L%d:C%d%n" +
                                    "    %s%n%n",

                            i + 1,

                            e.getTipo(),

                            e.getToken(),

                            e.getTipoToken(),

                            e.getLinea(),

                            e.getColumna(),

                            e.getDescripcion()
                    )
            );
        }

        log.setText(texto.toString());

        log.setScrollTop(Double.MAX_VALUE);
    }

    private void limpiarInformacion() {

        etiquetaOperacion.setText(
                "Operación: -"
        );

        etiquetaToken.setText(
                "Token: -"
        );

        etiquetaTipoToken.setText(
                "Tipo de token: -"
        );

        etiquetaIndiceToken.setText(
                "Índice token: -"
        );

        etiquetaEstadoParser.setText(
                "Estado ANTLR: -"
        );

        etiquetaPosicion.setText(
                "Posición: -"
        );
    }
    private Label crearCajaRegla(
            String nombre,
            boolean esTope) {

        Label caja = new Label(nombre);

        caja.setPrefWidth(220);
        caja.setAlignment(Pos.CENTER);
        caja.setPadding(new Insets(8));

        String color;

        if (esTope) {
            color = "#4CAF50";
        } else {
            color = "#90CAF9";
        }

        caja.setStyle(
                "-fx-background-color: " + color +
                        "; -fx-text-fill: white;" +
                        " -fx-background-radius: 6;" +
                        " -fx-font-weight: bold;"
        );

        return caja;
    }

    private VBox crearTokenActual(EstadoPila estado) {

        Label titulo =
                new Label("TOKEN ACTUAL");

        titulo.setStyle(
                "-fx-font-weight: bold;"
        );

        Label token =
                new Label(
                        estado.getToken() == null
                                ? "EOF"
                                : estado.getToken()
                );

        token.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label tipo =
                new Label(
                        estado.getTipoToken()
                );

        Label indice =
                new Label(
                        "Token #" +
                                estado.getIndiceToken()
                );

        VBox box =
                new VBox(
                        4,
                        titulo,
                        token,
                        tipo,
                        indice
                );

        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10));

        return box;
    }

}
