package ui.button_option;

import analisis.ResultadoAnalisis;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ReportesView extends VBox {

    private static final String FONDO = "#121212";
    private static final String SUPERFICIE = "#1A1A1A";
    private static final String PANEL = "#1E1E1E";
    private static final String PRIMARIO = "#D9A15C";
    private static final String SECUNDARIO = "#4FD1C5";
    private static final String TEXTO = "#ECECEC";
    private static final String TEXTO_SECUNDARIO = "#9A9A9A";
    private static final String BORDE = "#2A2A2A";
    private static final String EXITO = "#4CAF7D";
    private static final String ERROR = "#E05260";

    private final Label estado = new Label("Aún no se ha compilado nada.");
    private final Label contadorTokens = new Label("0 tokens");
    private final Label contadorErrores = new Label("0 errores");

    private final ListView<String> listaTokens = new ListView<>();
    private final ListView<String> listaErrores = new ListView<>();

    public ReportesView() {
        setSpacing(12);
        setPadding(new Insets(16));
        setStyle("-fx-background-color: transparent;");

        estado.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";"
        );
        estado.setWrapText(true);

        TabPane pestañas = new TabPane();
        pestañas.getStyleClass().add("reportes-tabs");
        pestañas.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        Tab tabTokens = new Tab("Tokens reconocidos", envolverConContador(listaTokens, contadorTokens));
        Tab tabErrores = new Tab("Errores", envolverConContador(listaErrores, contadorErrores));
        tabTokens.setClosable(false);
        tabErrores.setClosable(false);

        pestañas.getTabs().addAll(tabTokens, tabErrores);

        estilizarLista(listaTokens, false);
        estilizarLista(listaErrores, true);

        getChildren().addAll(estado, pestañas);
        VBox.setVgrow(pestañas, Priority.ALWAYS);
    }

    private VBox envolverConContador(ListView<String> lista, Label contador) {
        contador.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-padding: 6 4 6 4;"
        );
        VBox contenedor = new VBox(4, contador, lista);
        contenedor.setStyle("-fx-background-color: " + SUPERFICIE + ";");
        contenedor.setPadding(new Insets(8, 10, 8, 10));
        VBox.setVgrow(lista, Priority.ALWAYS);
        return contenedor;
    }

    private void estilizarLista(ListView<String> lista, boolean esErrores) {
        lista.setStyle(
                "-fx-control-inner-background: " + PANEL + ";" +
                        "-fx-background-color: " + PANEL + ";" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );

        lista.setPlaceholder(crearPlaceholder(esErrores
                ? "Sin errores por el momento"
                : "Aún no hay tokens reconocidos"));

        lista.setCellFactory(v -> new ListCell<>() {
            @Override
            protected void updateItem(String texto, boolean vacio) {
                super.updateItem(texto, vacio);
                if (vacio || texto == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                setText((esErrores ? "⚠  " : "") + texto);
                setFont(javafx.scene.text.Font.font("Consolas", 12));
                setStyle(
                        "-fx-background-color: " + PANEL + ";" +
                                "-fx-text-fill: " + (esErrores ? ERROR : TEXTO) + ";" +
                                "-fx-padding: 5 8 5 8;"
                );
            }
        });
    }

    private Label crearPlaceholder(String texto) {
        Label label = new Label(texto);
        label.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-style: italic;"
        );
        return label;
    }

    public void mostrarResultado(ResultadoAnalisis resultado) {
        listaTokens.getItems().setAll(resultado.getTokensReconocidos());
        listaErrores.getItems().setAll(resultado.getErrores());

        contadorTokens.setText(resultado.getTokensReconocidos().size() + " tokens");
        contadorErrores.setText(resultado.getErrores().size() + " errores");

        if (resultado.isCorrecto()) {
            estado.setText("✓ Compilación correcta — todos los tokens fueron reconocidos y la sintaxis es válida.");
            estado.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + EXITO + ";"
            );
        } else {
            estado.setText("✗ Compilación incorrecta — revisa la pestaña de Errores.");
            estado.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + ERROR + ";"
            );
        }
    }
}