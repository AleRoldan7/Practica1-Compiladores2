package ui.button_option;

import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class TraductorView extends VBox {

    public TraductorView(){

        TextArea salida = new TextArea();

        salida.setPromptText("Código PigLatin");

        getChildren().add(salida);

    }

}
