package ui.button_option;

import analisis.ResultadoAnalisis;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;

public class ReportesView extends VBox {

    private final Label estado = new Label("Aún no se ha compilado nada.");
    private final ListView<String> listaTokens = new ListView<>();
    private final ListView<String> listaErrores = new ListView<>();

    public ReportesView() {
        setSpacing(10);
        setPadding(new Insets(10));

        estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TabPane pestañas = new TabPane();
        Tab tabTokens = new Tab("Tokens reconocidos", listaTokens);
        Tab tabErrores = new Tab("Errores", listaErrores);
        tabTokens.setClosable(false);
        tabErrores.setClosable(false);
        pestañas.getTabs().addAll(tabTokens, tabErrores);

        getChildren().addAll(estado, pestañas);
        setVgrow(pestañas, javafx.scene.layout.Priority.ALWAYS);
    }

    public void mostrarResultado(ResultadoAnalisis resultado) {
        listaTokens.getItems().setAll(resultado.getTokensReconocidos());
        listaErrores.getItems().setAll(resultado.getErrores());

        if (resultado.isCorrecto()) {
            estado.setText("✔ Compilación correcta — todos los tokens fueron reconocidos y la sintaxis es válida.");
            estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E8E3E;");
        } else {
            estado.setText("✘ Compilación incorrecta — revisa la pestaña de Errores.");
            estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D93025;");
        }
    }

    public static void setVgrow(javafx.scene.Node nodo, javafx.scene.layout.Priority prioridad) {
        VBox.setVgrow(nodo, prioridad);
    }
}
