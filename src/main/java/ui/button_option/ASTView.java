package ui.button_option;

import ast.NodoAST;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import utils.GraficadorAST;


public class ASTView extends StackPane {

    private static final String TEXTO_SECUNDARIO = "#756B62";

    public ASTView() {
        mostrarPlaceholder();
    }

    public void actualizar(NodoAST raiz) {
        if (raiz == null) {
            mostrarPlaceholder();
            return;
        }
        Node arbolDibujado = GraficadorAST.crear(raiz);

        ScrollPane scroll = new ScrollPane(arbolDibujado);
        scroll.setPannable(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        getChildren().setAll(scroll);
    }

    private void mostrarPlaceholder() {
        Label placeholder = new Label("Compila el código para ver el AST");
        placeholder.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-family: 'Arial';"
        );
        getChildren().setAll(placeholder);
    }
}
