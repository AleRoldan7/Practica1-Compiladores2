package ui.view;

import analisis.CompilarCodigo;
import analisis.ResultadoAnalisis;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.SplitPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import ui.button_option.*;
import utils.colorear.SintaxColoreado;

import java.io.File;
import java.util.List;

public class MainView extends BorderPane {

    private HBox menu;
    private SplitPane root;
    private StackPane escenario;
    private Pane capaImagenes;

    private CodeArea editor;
    private StackPane contenido;

    private Label insigniaEstado;

    private ResultadoAnalisis ultimoResultado;
    private String ultimaTraduccionPigLatin = "";

    private SintaxColoreado sintaxColoreado;

    private static final String FONDO = "#121212";
    private static final String SUPERFICIE = "#1A1A1A";
    private static final String PANEL = "#1E1E1E";
    private static final String PRIMARIO = "#D9A15C";
    private static final String SECUNDARIO = "#4FD1C5";
    private static final String ACENTO = "#C88A3D";
    private static final String TEXTO = "#ECECEC";
    private static final String TEXTO_SECUNDARIO = "#9A9A9A";
    private static final String BORDE = "#2A2A2A";
    private static final String EXITO = "#4CAF7D";
    private static final String ERROR = "#E05260";
    private static final String ADVERTENCIA = "#E0A83C";


    public MainView() {

        menuCreado();
        contenidoMenu();

        setTop(menu);
        setCenter(escenario);

        setStyle("-fx-background-color: " + FONDO + ";");
    }


    private void menuCreado() {

        menu = new HBox(6);

        menu.setPadding(
                new Insets(9, 16, 9, 16)
        );

        menu.setAlignment(
                Pos.CENTER_LEFT
        );

        menu.setStyle(
                "-fx-background-color: #151515;" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 0 0 2 0;"
        );

        VBox tituloBox = new VBox(0);

        tituloBox.setAlignment(
                Pos.CENTER_LEFT
        );

        Label titulo = new Label(
                "Codex Latinus"
        );

        titulo.setStyle(
                "-fx-text-fill: " + TEXTO + ";" +
                        "-fx-font-size: 17px;" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-font-weight: bold;"
        );


        Label subtitulo = new Label(
                "Compilador"
        );

        subtitulo.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-family: 'Arial';"
        );

        tituloBox.getChildren().addAll(
                titulo,
                subtitulo
        );


        Separator separador = new Separator();

        separador.setOrientation(
                javafx.geometry.Orientation.VERTICAL
        );

        separador.setPadding(
                new Insets(0, 8, 0, 8)
        );

        separador.setStyle(
                "-fx-background-color: " + BORDE + ";"
        );


        Button buttonArchivo =
                new Button("Archivo");

        MenuItem abrir =
                new MenuItem("Abrir");

        MenuItem guardar =
                new MenuItem("Guardar");

        MenuItem descargar =
                new MenuItem("Descargar");


        Button buttonCompilar =
                new Button("Compilar");

        Button buttonReportes =
                new Button("Reportes");

        Button buttonAST =
                new Button("AST");

        Button buttonSimbolos =
                new Button("Símbolos");

        Button buttonPila =
                new Button("Pila");

        Button buttonTraducir =
                new Button("Traducir");


        estilizarBoton(buttonArchivo);
        estilizarBoton(buttonReportes);
        estilizarBoton(buttonAST);
        estilizarBoton(buttonSimbolos);
        estilizarBoton(buttonPila);

        estilizarBotonPrincipal(buttonCompilar);
        estilizarBotonPrincipal(buttonTraducir);


        buttonArchivo.setOnAction(
                e -> mostrarVista(new ArchivoView(this::getCodigo, this::setCodigoEnEditor, this::getUltimaTraduccionPigLatin))
        );

        buttonCompilar.setOnAction(
                e -> compilarYMostrarReporte()
        );

        buttonReportes.setOnAction(
                e -> mostrarVista(new CompilarView())
        );

        buttonAST.setOnAction(
                e -> mostrarAST()
        );

        buttonSimbolos.setOnAction(
                e -> mostrarSimbolos()
        );

        buttonTraducir.setOnAction(
                e -> mostrarTraduccion()
        );


        buttonPila.setOnAction(
                e -> mostrarPila()
        );


        Region espaciador =
                new Region();

        HBox.setHgrow(
                espaciador,
                Priority.ALWAYS
        );

        insigniaEstado =
                new Label("Sin compilar");

        estilizarInsignia(
                insigniaEstado,
                TEXTO_SECUNDARIO,
                "#EEE7DC"
        );


        menu.getChildren().addAll(
                tituloBox,
                separador,
                buttonArchivo,
                buttonCompilar,
                buttonReportes,
                buttonAST,
                buttonSimbolos,
                buttonPila,
                buttonTraducir,
                espaciador,
                insigniaEstado
        );
    }

    private void estilizarBoton(ButtonBase boton) {

        String base =
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + TEXTO + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 8 13 8 13;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;";

        String hover =
                "-fx-background-color: #2A2A2A;" +
                        "-fx-text-fill: " + SECUNDARIO + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 8 13 8 13;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;";

        boton.setStyle(base);
        boton.setOnMouseEntered(e -> boton.setStyle(hover));
        boton.setOnMouseExited(e -> boton.setStyle(base));
    }

    private void estilizarBotonPrincipal(Button boton) {

        String base =
                "-fx-background-color: " + PRIMARIO + ";" +
                        "-fx-text-fill: #121212;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 8 15 8 15;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;";

        String hover =
                "-fx-background-color: " + SECUNDARIO + ";" +
                        "-fx-text-fill: #121212;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 8 15 8 15;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;";

        boton.setStyle(base);
        boton.setOnMouseEntered(e -> boton.setStyle(hover));
        boton.setOnMouseExited(e -> boton.setStyle(base));
    }

    private void estilizarInsignia(
            Label label,
            String colorTexto,
            String colorFondo
    ) {

        label.setStyle(
                "-fx-text-fill: " + colorTexto + ";" +
                        "-fx-background-color: " + colorFondo + ";" +
                        "-fx-background-radius: 4;" +
                        "-fx-padding: 5 10 5 10;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-weight: bold;"
        );
    }


    private void contenidoMenu() {

        editor = new CodeArea();

        editor.setAccessibleText(
                "Escriba su programa aquí"
        );

        editor.setWrapText(false);

        editor.setParagraphGraphicFactory(
                LineNumberFactory.get(editor)
        );

        sintaxColoreado =
                new SintaxColoreado(editor);

        editor.setStyle(
                "-fx-font-family: 'Consolas', 'Courier New', monospace;" +
                        "-fx-font-size: 14px;" +
                        "-fx-control-inner-background: #141414;" +
                        "-fx-background-color: #141414;" +
                        "-fx-text-fill: " + TEXTO + ";" +
                        "-fx-highlight-fill: #3A2F1D;" +
                        "-fx-highlight-text-fill: " + PRIMARIO + ";"
        );

        //editor.setCursor(Color.web(PRIMARIO));




        Label indicadorPosicion =
                new Label("Línea 1, Columna 1");

        indicadorPosicion.setPadding(
                new Insets(5, 12, 5, 12)
        );

        indicadorPosicion.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-family: 'Consolas', 'Courier New', monospace;" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 1 0 0 0;"
        );

        indicadorPosicion.setMaxWidth(
                Double.MAX_VALUE
        );




        Label textoIrLinea =
                new Label("Ir a línea:");

        textoIrLinea.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-family: 'Arial';"
        );


        TextField campoLinea =
                new TextField();

        campoLinea.setPromptText(
                "Línea"
        );

        campoLinea.setPrefWidth(
                70
        );

        campoLinea.setMaxWidth(
                70
        );

        campoLinea.setStyle(
                "-fx-background-color: #141414;" +
                        "-fx-text-fill: " + TEXTO + ";" +
                        "-fx-prompt-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-radius: 4;" +
                        "-fx-background-radius: 4;" +
                        "-fx-font-family: 'Consolas', monospace;" +
                        "-fx-font-size: 11px;"
        );




        Button botonIrLinea =
                new Button("Ir");

        botonIrLinea.setStyle(
                "-fx-background-color: " + PRIMARIO + ";" +
                        "-fx-text-fill: #121212;" +
                        "-fx-background-radius: 4;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );


        campoLinea.setOnKeyPressed(e -> {

            if (e.getCode() == KeyCode.ENTER) {

                irALinea(
                        campoLinea
                );
            }
        });


        botonIrLinea.setOnAction(
                e -> irALinea(campoLinea)
        );



        indicadorPosicion.setAlignment(
                Pos.CENTER_LEFT
        );

        editor.caretPositionProperty()
                .addListener(
                        (obs, anterior, nuevaPosicion) ->
                                actualizarIndicadorPosicion(
                                        indicadorPosicion,
                                        nuevaPosicion.intValue()
                                )
                );



        HBox barraInferior =
                new HBox(8);

        barraInferior.setAlignment(
                Pos.CENTER_LEFT
        );

        barraInferior.setPadding(
                new Insets(5, 8, 5, 8)
        );

        barraInferior.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 1 0 0 0;"
        );



        HBox.setHgrow(
                indicadorPosicion,
                Priority.ALWAYS
        );


        barraInferior.getChildren().addAll(
                indicadorPosicion,
                textoIrLinea,
                campoLinea,
                botonIrLinea
        );



        VBox columnaEditor =
                new VBox(
                        editor,
                        barraInferior
                );

        VBox.setVgrow(
                editor,
                Priority.ALWAYS
        );

        columnaEditor.setFillWidth(
                true
        );

        columnaEditor.setStyle(
                "-fx-background-color: " + SUPERFICIE + ";" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 0 1 0 0;"
        );



        contenido =
                new StackPane();

        Label placeholder =
                new Label(
                        "Codex Latinus\n\nSelecciona una herramienta para comenzar"
                );

        placeholder.setStyle(
                "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-text-alignment: center;" +
                        "-fx-alignment: center;"
        );

        contenido.setStyle(
                "-fx-background-color: " + SUPERFICIE + ";" +
                        "-fx-border-color: " + BORDE + ";" +
                        "-fx-border-width: 1;"
        );

        contenido.getChildren().add(
                placeholder
        );

        contenido.setPadding(
                new Insets(16)
        );



        StackPane contenidoConMargen =
                new StackPane(
                        contenido
                );

        contenidoConMargen.setPadding(
                new Insets(12)
        );

        contenidoConMargen.setStyle(
                "-fx-background-color: " + FONDO + ";"
        );



        root =
                new SplitPane();

        root.getItems().addAll(
                columnaEditor,
                contenidoConMargen
        );

        root.setDividerPositions(
                0.52
        );

        root.setStyle(
                "-fx-background-color: " + FONDO + ";" +
                        "-fx-box-border: transparent;"
        );

        SplitPane.setResizableWithParent(
                columnaEditor,
                true
        );

        SplitPane.setResizableWithParent(
                contenidoConMargen,
                true
        );




        capaImagenes =
                new Pane();

        capaImagenes.setPickOnBounds(
                false
        );




        escenario =
                new StackPane(
                        root,
                        capaImagenes
                );

        escenario.setStyle(
                "-fx-background-color: " + FONDO + ";"
        );
    }

    private void actualizarIndicadorPosicion(
            Label indicador,
            int posicionCursor
    ) {

        String texto =
                editor.getText();

        int limite =
                Math.min(
                        posicionCursor,
                        texto.length()
                );

        int linea = 1;

        int inicioLineaActual = 0;

        for (int i = 0; i < limite; i++) {

            if (texto.charAt(i) == '\n') {

                linea++;

                inicioLineaActual =
                        i + 1;
            }
        }

        int columna =
                limite -
                        inicioLineaActual +
                        1;

        indicador.setText(
                "Línea " +
                        linea +
                        ", Columna " +
                        columna
        );
    }


    private void compilarYMostrarReporte() {

        try {

            ultimoResultado =
                    CompilarCodigo.compilar(
                            editor.getText()
                    );

            System.out.println(
                    "Compilación terminó OK. isCorrecto=" +
                            ultimoResultado.isCorrecto()
            );

        } catch (Exception ex) {

            System.out.println(
                    "!!! EXCEPCION al compilar !!!"
            );

            ex.printStackTrace();

            ultimoResultado = null;

            insigniaEstado.setText(
                    "Error inesperado"
            );

            estilizarInsignia(
                    insigniaEstado,
                    "#FFFFFF",
                    ERROR
            );

            return;
        }


        if (ultimoResultado.isCorrecto()) {

            insigniaEstado.setText(
                    "Compilación exitosa"
            );

            estilizarInsignia(
                    insigniaEstado,
                    "#FFFFFF",
                    EXITO
            );

        } else {

            insigniaEstado.setText(
                    "Errores encontrados"
            );

            estilizarInsignia(
                    insigniaEstado,
                    "#FFFFFF",
                    ERROR
            );
        }


        CompilarView vistaCompilar = new CompilarView();

        vistaCompilar.mostrarResultado(ultimoResultado);

        mostrarVista(vistaCompilar);
    }


    private void mostrarAST() {
        System.out.println("Si se presionaaaaa");
        ASTView vistaAST = new ASTView();
        if (ultimoResultado != null && ultimoResultado.getArbolAST() != null) {
            vistaAST.actualizar(ultimoResultado.getArbolAST());
        } else {
            System.out.println("No hay AST para mostrar (probablemente el visitor falló con errores sintácticos).");

        }
        mostrarVista(vistaAST);
    }

    private void mostrarPila() {
        if (ultimoResultado == null || ultimoResultado.getEstadosPila() == null
                || ultimoResultado.getEstadosPila().isEmpty()) {
            mostrarVista(new Label("Compila un programa para ver la pila de llamadas"));
            return;
        }
        PilaView vistaPila = new PilaView(ultimoResultado.getEstadosPila());
        mostrarVista(vistaPila);
    }

    /*
    private void mostrarTraduccion() {
        TraductorView vista = new TraductorView();
        if (ultimoResultado != null && ultimoResultado.isCorrecto()) {
            vista.actualizar(ultimoResultado.getArbolAST());
        }
        mostrarVista(vista);
    }
     */

    private void mostrarTraduccion() {
        TraductorView vista = new TraductorView();
        if (ultimoResultado != null && ultimoResultado.isCorrecto()) {
            vista.actualizar(ultimoResultado.getArbolAST());
            ultimaTraduccionPigLatin = vista.getTextoTraducido();
        }
        mostrarVista(vista);
    }

    private void mostrarSimbolos() {
        TablaSimbolosView vista = new TablaSimbolosView();
        if (ultimoResultado != null && ultimoResultado.isCorrecto()) {
            vista.actualizar(ultimoResultado.getTablaSimbolos(), ultimoResultado.getEstructuras());
        }
        mostrarVista(vista);
    }

    private void mostrarVista(
            Node node
    ) {

        contenido
                .getChildren()
                .setAll(node);
    }


    private void elegirImagen() {

        FileChooser selector =
                new FileChooser();

        selector.setTitle(
                "Elegir imagen"
        );

        selector.getExtensionFilters()
                .add(
                        new FileChooser.ExtensionFilter(
                                "Imágenes",
                                "*.png",
                                "*.jpg",
                                "*.jpeg",
                                "*.gif"
                        )
                );

        List<File> archivos =
                selector.showOpenMultipleDialog(
                        getScene() != null
                                ? getScene().getWindow()
                                : null
                );

        if (archivos == null) {
            return;
        }

        double offset = 0;

        for (File archivo : archivos) {

            agregarImagenFlotante(
                    archivo,
                    40 + offset,
                    40 + offset
            );

            offset += 25;
        }
    }


    private void agregarImagenFlotante(
            File archivo,
            double x,
            double y
    ) {

        Image imagen =
                new Image(
                        archivo.toURI().toString()
                );

        ImageView vista =
                new ImageView(imagen);

        vista.setPreserveRatio(
                true
        );

        vista.setFitWidth(
                160
        );

        vista.setPickOnBounds(
                true
        );

        vista.setEffect(
                new DropShadow(
                        6,
                        Color.rgb(
                                60,
                                45,
                                35,
                                0.20
                        )
                )
        );

        vista.setLayoutX(x);
        vista.setLayoutY(y);


        Label cerrar =
                new Label("×");

        cerrar.setStyle(
                "-fx-background-color: " +
                        ERROR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 1 6 1 6;" +
                        "-fx-cursor: hand;"
        );

        cerrar.setVisible(false);

        Group grupo =
                agruparConCierre(
                        vista,
                        cerrar
                );

        grupo.setLayoutX(x);
        grupo.setLayoutY(y);

        grupo.setOnMouseEntered(
                e -> cerrar.setVisible(true)
        );

        grupo.setOnMouseExited(
                e -> cerrar.setVisible(false)
        );

        cerrar.setOnMouseClicked(
                e ->
                        capaImagenes
                                .getChildren()
                                .remove(grupo)
        );


        final double[] arrastreInicial =
                new double[2];

        grupo.setOnMousePressed(
                (MouseEvent e) -> {

                    arrastreInicial[0] =
                            e.getSceneX() -
                                    grupo.getLayoutX();

                    arrastreInicial[1] =
                            e.getSceneY() -
                                    grupo.getLayoutY();
                }
        );

        grupo.setOnMouseDragged(
                (MouseEvent e) -> {

                    grupo.setLayoutX(
                            e.getSceneX() -
                                    arrastreInicial[0]
                    );

                    grupo.setLayoutY(
                            e.getSceneY() -
                                    arrastreInicial[1]
                    );
                }
        );

        capaImagenes
                .getChildren()
                .add(grupo);
    }


    private Group agruparConCierre(
            ImageView vista,
            Label cerrar
    ) {

        Group grupo =
                new Group(
                        vista,
                        cerrar
                );

        cerrar.layoutXProperty()
                .bind(
                        vista.fitWidthProperty()
                                .subtract(16)
                );

        cerrar.setLayoutY(
                -4
        );

        return grupo;
    }

    public String getCodigo() {

        return editor.getText();
    }

    private void irALinea(TextField campoLinea) {

        try {

            int linea = Integer.parseInt(
                    campoLinea.getText().trim()
            );

            String texto = editor.getText();

            int totalLineas = 1;

            for (int i = 0; i < texto.length(); i++) {

                if (texto.charAt(i) == '\n') {
                    totalLineas++;
                }
            }

            if (linea < 1 || linea > totalLineas) {

                campoLinea.setStyle(
                        "-fx-background-color: #141414;" +
                                "-fx-text-fill: " + TEXTO + ";" +
                                "-fx-border-color: " + ERROR + ";" +
                                "-fx-border-radius: 4;" +
                                "-fx-background-radius: 4;"
                );

                return;
            }


            int posicion = 0;
            int lineaActual = 1;

            while (
                    lineaActual < linea &&
                            posicion < texto.length()
            ) {

                if (texto.charAt(posicion) == '\n') {
                    lineaActual++;
                }

                posicion++;
            }

            editor.moveTo(posicion);

            editor.showParagraphAtTop(linea - 1);

            editor.requestFocus();

            campoLinea.setStyle(
                    "-fx-background-color: #141414;" +
                            "-fx-text-fill: " + TEXTO + ";" +
                            "-fx-border-color: " + BORDE + ";" +
                            "-fx-border-radius: 4;" +
                            "-fx-background-radius: 4;"
            );

        } catch (NumberFormatException ex) {

            campoLinea.setStyle(
                    "-fx-background-color: #141414;" +
                            "-fx-text-fill: " + TEXTO + ";" +
                            "-fx-border-color: " + ERROR + ";" +
                            "-fx-border-radius: 4;" +
                            "-fx-background-radius: 4;"
            );
        }
    }
    public void setCodigoEnEditor(String texto) {
        editor.replaceText(texto);
    }

    public String getUltimaTraduccionPigLatin() {
        return ultimaTraduccionPigLatin;
    }
}
