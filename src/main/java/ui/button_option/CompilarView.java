package ui.button_option;

import analisis.ResultadoAnalisis;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CompilarView extends VBox {

    private final Label estado = new Label("Aún no se ha compilado nada.");
    private final ListView<String> listaTokens = new ListView<>();
    private final ListView<String> listaErrores = new ListView<>();

    public CompilarView() {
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
        VBox.setVgrow(pestañas, Priority.ALWAYS);
    }

    public void mostrarResultado(ResultadoAnalisis resultado) {
        listaTokens.getItems().setAll(resultado.getTokensReconocidos());
        listaErrores.getItems().setAll(resultado.getErrores());

        if (resultado.isCorrecto()) {
            estado.setText("Compilacion correcta");
            estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E8E3E;");
        } else {
            estado.setText("Compilacion incorrecta");
            estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D93025;");
        }
    }
}
