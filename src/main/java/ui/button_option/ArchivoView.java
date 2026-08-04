package ui.button_option;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class ArchivoView extends VBox {

    public ArchivoView(){

        setSpacing(10);
        setPadding(new Insets(20));

        Button abrir = new Button("Abrir Archivo");
        Button guardar = new Button("Guardar");
        Button descargar = new Button("Descargar");

        getChildren().addAll(abrir, guardar, descargar);
    }

}
