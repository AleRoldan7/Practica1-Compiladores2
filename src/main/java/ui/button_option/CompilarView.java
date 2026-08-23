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

    private static final String EXITO = "#4CAF7D";
    private static final String ERROR = "#E05260";
    private static final String TEXTO = "#ECECEC";

    private final Label estado = new Label("Aún no se ha compilado nada.");
    private final ListView<String> listaTokens = new ListView<>();
    private final ListView<String> listaErrores = new ListView<>();

    public CompilarView() {
        setSpacing(10);
        setPadding(new Insets(10));
        setStyle("-fx-background-color: transparent;");

        estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXTO + ";");

        TabPane pestañas = new TabPane();
        pestañas.setStyle("-fx-background-color: #1E1E1E;");

        Tab tabTokens = new Tab("Tokens reconocidos", listaTokens);
        Tab tabErrores = new Tab("Errores", listaErrores);
        tabTokens.setClosable(false);
        tabErrores.setClosable(false);
        pestañas.getTabs().addAll(tabTokens, tabErrores);

        listaTokens.setStyle("-fx-control-inner-background: #141414; -fx-text-fill: " + TEXTO + ";");
        listaErrores.setStyle("-fx-control-inner-background: #141414; -fx-text-fill: " + TEXTO + ";");

        getChildren().addAll(estado, pestañas);
        VBox.setVgrow(pestañas, Priority.ALWAYS);
    }

    public void mostrarResultado(ResultadoAnalisis resultado) {
        listaTokens.getItems().setAll(resultado.getTokensReconocidos());
        listaErrores.getItems().setAll(resultado.getErrores());

        if (resultado.isCorrecto()) {
            estado.setText("Compilación correcta");
            estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + EXITO + ";");
        } else {
            estado.setText("Compilación incorrecta");
            estado.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + ERROR + ";");
        }
    }
}