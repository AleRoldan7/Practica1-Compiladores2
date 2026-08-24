package ui.button_option;

import ast.NodoAST;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import utils.traductor.TraductorPigLatin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class TraductorView extends BorderPane {

    private static final String PRIMARIO = "#D9A15C";
    private static final String SECUNDARIO = "#4FD1C5";

    private final TextArea areaTraduccion = new TextArea();
    private String textoTraducido = "";

    public TraductorView() {
        crearUi();
    }

    private void crearUi() {
        setPadding(new Insets(16));
        setStyle("-fx-background-color: transparent;");

        areaTraduccion.setEditable(false);
        areaTraduccion.setWrapText(true);
        areaTraduccion.setStyle(
                "-fx-font-family: 'Consolas', 'Courier New', monospace;" +
                        "-fx-font-size: 13px;" +
                        "-fx-control-inner-background: #141414;" +
                        "-fx-text-fill: #ECECEC;"
        );
        setCenter(areaTraduccion);

        Button btnDescargar = new Button("Guardar .pig");
        btnDescargar.setStyle(
                "-fx-background-color: " + PRIMARIO + ";" +
                        "-fx-text-fill: #121212;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );
        btnDescargar.setOnMouseEntered(e -> btnDescargar.setStyle(
                "-fx-background-color: " + SECUNDARIO + ";" +
                        "-fx-text-fill: #121212;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        ));
        btnDescargar.setOnMouseExited(e -> btnDescargar.setStyle(
                "-fx-background-color: " + PRIMARIO + ";" +
                        "-fx-text-fill: #121212;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        ));
        btnDescargar.setOnAction(e -> descargar());

        HBox controles = new HBox(10, btnDescargar);
        controles.setAlignment(Pos.CENTER_RIGHT);
        controles.setPadding(new Insets(10, 0, 0, 0));
        setBottom(controles);

        areaTraduccion.setText("Compila un programa correcto para ver la traducción a PigLatin.");
    }

    public void actualizar(NodoAST raiz) {
        if (raiz == null) {
            areaTraduccion.setText("No hay AST disponible. Compila primero un programa sin errores.");
            return;
        }
        TraductorPigLatin traductor = new TraductorPigLatin();
        textoTraducido = traductor.traducir(raiz);
        areaTraduccion.setText(textoTraducido);
    }

    private void descargar() {

        if (textoTraducido == null || textoTraducido.isBlank()) {
            return;
        }

        FileChooser selector = new FileChooser();

        selector.setTitle("Guardar programa PigLatin");

        selector.setInitialFileName("programa.pig");

        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PigLatin (*.pig)", "*.pig"));

        File archivo = selector.showSaveDialog(getScene() != null ? getScene().getWindow() : null);

        if (archivo == null) {
            return;
        }

        if (!archivo.getName().toLowerCase().endsWith(".pig")) {

            archivo = new File(archivo.getAbsolutePath() + ".pig");
        }

        try {

            Files.writeString(archivo.toPath(), textoTraducido);

        } catch (IOException ex) {

            areaTraduccion.setText("Error al guardar: " + ex.getMessage());
        }
    }

    public TextArea getAreaTraduccion() {
        return areaTraduccion;
    }
    public String getTextoTraducido() { return textoTraducido; }
    public void setTextoTraducido(String textoTraducido) { this.textoTraducido = textoTraducido; }
}