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

    private File archivoActual;

    private final Label estado = new Label();

    public ArchivoView(
            Supplier<String> obtenerCodigoFuente,
            Consumer<String> establecerCodigoFuente,
            Supplier<String> obtenerTraduccionPigLatin
    ) {

        this.obtenerCodigoFuente = obtenerCodigoFuente;
        this.establecerCodigoFuente = establecerCodigoFuente;
        this.obtenerTraduccionPigLatin = obtenerTraduccionPigLatin;

        setSpacing(12);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_LEFT);

        setStyle("-fx-background-color: transparent;");

        String estiloLabel =
                "-fx-text-fill: #ECECEC;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;";

        String estiloBoton =
                "-fx-background-color: #1E1E1E;" +
                        "-fx-text-fill: #ECECEC;" +
                        "-fx-border-color: #2A2A2A;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-cursor: hand;";


        Label tituloOrigen =
                new Label("Archivo fuente (.lat)");

        Button abrirLat =
                new Button("Abrir");

        Button guardarLat =
                new Button("Guardar");

        Button guardarComoLat =
                new Button("Guardar como...");



        abrirLat.setOnAction(
                e -> abrirArchivoLat()
        );

        guardarLat.setOnAction(
                e -> guardarArchivoLat()
        );

        guardarComoLat.setOnAction(
                e -> guardarComoLat()
        );


        tituloOrigen.setStyle(estiloLabel);

        abrirLat.setStyle(estiloBoton);
        guardarLat.setStyle(estiloBoton);
        guardarComoLat.setStyle(estiloBoton);

        estado.setWrapText(true);

        estilizarEstadoNormal();


        getChildren().addAll(
                tituloOrigen,
                abrirLat,
                guardarLat,
                guardarComoLat,
                new Separator(),
                estado
        );
    }


    private void abrirArchivoLat() {

        FileChooser selector =
                new FileChooser();

        selector.setTitle("Abrir archivo Codex Latinus");

        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Codex Latinus (*.lat)", "*.lat"));

        File archivo = selector.showOpenDialog(getScene() != null ? getScene().getWindow() : null);

        if (archivo == null) {
            return;
        }

        try {

            String contenido = Files.readString(archivo.toPath());

            establecerCodigoFuente.accept(
                    contenido
            );

            archivoActual = archivo;

            estilizarEstadoNormal();

            estado.setText("Archivo abierto: " + archivo.getName());

        } catch (IOException ex) {

            mostrarError("No se pudo abrir el archivo: " + ex.getMessage());
        }
    }


    private void guardarArchivoLat() {

        String codigo =
                obtenerCodigoFuente.get();

        if (codigo == null || codigo.isBlank()) {

            mostrarError("El editor está vacío, no hay nada que guardar.");

            return;
        }


        if (archivoActual != null) {

            escribirArchivoLat(
                    archivoActual,
                    codigo
            );

            return;
        }


        guardarComoLat();
    }

    private void guardarComoLat() {

        String codigo =
                obtenerCodigoFuente.get();

        if (codigo == null || codigo.isBlank()) {

            mostrarError("El editor está vacío, no hay nada que guardar.");

            return;
        }

        FileChooser selector =
                new FileChooser();

        selector.setTitle("Guardar archivo Codex Latinus");

        selector.setInitialFileName(
                archivoActual != null
                        ? archivoActual.getName()
                        : "programa.lat"
        );

        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Codex Latinus (*.lat)", "*.lat"));

        File archivo =
                selector.showSaveDialog(
                        getScene() != null
                                ? getScene().getWindow()
                                : null
                );

        if (archivo == null) {
            return;
        }



        if (!archivo.getName().toLowerCase().endsWith(".lat")) {

            archivo = new File(archivo.getAbsolutePath() + ".lat");
        }

        escribirArchivoLat(archivo, codigo);
    }


    private void escribirArchivoLat(File archivo, String codigo) {

        try {

            Files.writeString(archivo.toPath(), codigo);

            archivoActual = archivo;

            estilizarEstadoNormal();

            estado.setText("Guardado: " + archivo.getName());

        } catch (IOException ex) {

            mostrarError(
                    "No se pudo guardar el archivo: " +
                            ex.getMessage()
            );
        }
    }

    private void mostrarError(String mensaje) {

        estado.setStyle(
                "-fx-text-fill: #E05260;" +
                        "-fx-font-size: 11px;"
        );

        estado.setText(
                mensaje
        );
    }

    private void estilizarEstadoNormal() {

        estado.setStyle(
                "-fx-text-fill: #9A9A9A;" +
                        "-fx-font-size: 11px;"
        );
    }
}