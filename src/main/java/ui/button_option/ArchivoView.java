package ui.button_option;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ArchivoView extends VBox {

    private final Supplier<String> obtenerCodigoFuente;
    private final Consumer<String> establecerCodigoFuente;
    private final Supplier<String> obtenerTraduccionPigLatin;

    private final Label estado = new Label();

    public ArchivoView(Supplier<String> obtenerCodigoFuente,
                       Consumer<String> establecerCodigoFuente,
                       Supplier<String> obtenerTraduccionPigLatin) {
        this.obtenerCodigoFuente = obtenerCodigoFuente;
        this.establecerCodigoFuente = establecerCodigoFuente;
        this.obtenerTraduccionPigLatin = obtenerTraduccionPigLatin;

        setSpacing(12);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_LEFT);

        setStyle("-fx-background-color: transparent;");

        String estiloLabel = "-fx-text-fill: #ECECEC; -fx-font-size: 12px; -fx-font-weight: bold;";


        String estiloBoton =
                "-fx-background-color: #1E1E1E;" +
                        "-fx-text-fill: #ECECEC;" +
                        "-fx-border-color: #2A2A2A;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-cursor: hand;";


        Label tituloOrigen = new Label("Archivo fuente (.lat)");
        Button abrirLat = new Button("Abrir código (.lat)");
        Button guardarLat = new Button("Guardar código (.lat)");

        Label tituloPig = new Label("Traducción PigLatin (.pig)");
        Button descargarPig = new Button("Descargar traducción (.pig)");

        abrirLat.setOnAction(e -> abrirArchivoLat());
        guardarLat.setOnAction(e -> guardarArchivoLat());
        descargarPig.setOnAction(e -> descargarArchivoPig());

        tituloOrigen.setStyle(estiloLabel);
        tituloPig.setStyle(estiloLabel);
        abrirLat.setStyle(estiloBoton);
        guardarLat.setStyle(estiloBoton);
        descargarPig.setStyle(estiloBoton);

        estado.setWrapText(true);
        estilizarEstadoNormal();

        getChildren().addAll(
                tituloOrigen, abrirLat, guardarLat,
                new Separator(),
                tituloPig, descargarPig,
                new Separator(),
                estado
        );
    }

    private void abrirArchivoLat() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Abrir archivo Codex Latinus");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Codex Latinus (*.lat)", "*.lat")
        );
        File archivo = selector.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
        if (archivo == null) return;

        try {
            String contenido = Files.readString(archivo.toPath());
            establecerCodigoFuente.accept(contenido);
            estilizarEstadoNormal();
            estado.setText("Archivo cargado: " + archivo.getName());
        } catch (IOException ex) {
            mostrarError("No se pudo abrir el archivo: " + ex.getMessage());
        }
    }

    private void guardarArchivoLat() {
        String codigo = obtenerCodigoFuente.get();
        if (codigo == null || codigo.isBlank()) {
            mostrarError("El editor está vacío, no hay nada que guardar.");
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar código fuente");
        selector.setInitialFileName("programa.lat");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Codex Latinus (*.lat)", "*.lat")
        );
        File archivo = selector.showSaveDialog(getScene() != null ? getScene().getWindow() : null);
        if (archivo == null) return;

        try {
            Files.writeString(archivo.toPath(), codigo);
            estilizarEstadoNormal();
            estado.setText("Guardado: " + archivo.getName());
        } catch (IOException ex) {
            mostrarError("No se pudo guardar el archivo: " + ex.getMessage());
        }
    }

    private void descargarArchivoPig() {
        String traduccion = obtenerTraduccionPigLatin.get();
        if (traduccion == null || traduccion.isBlank()) {
            mostrarError("Aún no hay una traducción generada. Ve a 'Traducir' primero.");
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Descargar traducción PigLatin");
        selector.setInitialFileName("traduccion.pig");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PigLatin (*.pig)", "*.pig")
        );
        File archivo = selector.showSaveDialog(getScene() != null ? getScene().getWindow() : null);
        if (archivo == null) return;

        try {
            Files.writeString(archivo.toPath(), traduccion);
            estilizarEstadoNormal();
            estado.setText("Descargado: " + archivo.getName());
        } catch (IOException ex) {
            mostrarError("No se pudo guardar el archivo: " + ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        estado.setStyle("-fx-text-fill: #E05260; -fx-font-size: 11px;");
        estado.setText(mensaje);
    }

    private void estilizarEstadoNormal() {
        estado.setStyle("-fx-text-fill: #9A9A9A; -fx-font-size: 11px;");
    }

}
