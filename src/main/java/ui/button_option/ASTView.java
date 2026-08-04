package ui.button_option;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;


public class ASTView extends VBox {

    public ASTView(){

        Label titulo = new Label("Árbol AST");

        ImageView imagen = new ImageView();

        getChildren().addAll(titulo, imagen);

    }
}
