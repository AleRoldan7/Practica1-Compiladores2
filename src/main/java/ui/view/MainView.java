package ui.view;

import analisis.CompilarCodigo;
import analisis.ResultadoAnalisis;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ui.button_option.*;

public class MainView extends BorderPane {

    private VBox menu;

    private SplitPane root;

    // Editor
    private TextArea editor;

    private StackPane contenido;

    public MainView() {
        menuCreado();
        contenidoMenu();

        setTop(menu);
        setCenter(root);
    }

    private void menuCreado() {

        menu = new VBox(10);
        menu.setPadding(new Insets(15));
        menu.setPrefWidth(180);
        menu.setStyle("-fx-background-color: #9C1464;");

        Label titulo = new Label("CODEX LATINUS");
        titulo.setStyle("-fx-text-fill:white;-fx-font-size:13px;-fx-font-weight:bold;");

        Separator separator = new Separator();

        MenuButton buttonArchivo = new MenuButton("Archivo");

        MenuItem abrir = new MenuItem("Abrir");
        MenuItem guardar = new MenuItem("Guardar");
        MenuItem descargar = new MenuItem("Descargar");

        buttonArchivo.getItems().addAll(abrir, guardar, descargar);

        Button buttonCompilar = new Button("Compilar");
        Button buttonReportes = new Button("Reportes");
        Button buttonAST = new Button("AST");
        Button buttonSimbolos = new Button("Tabla Símbolos");
        Button buttonPila = new Button("Pila Proceso");
        Button buttonTraducir = new Button("Traducir");

        buttonArchivo.setOnAction(e ->
                mostrarVista(new ArchivoView())
        );

        buttonCompilar.setOnAction(e -> compilarYMostrarReporte());
        buttonReportes.setOnAction(e -> mostrarVista(new CompilarView())); //
        buttonAST.setOnAction(e ->
                mostrarVista(new ASTView())
        );

        buttonSimbolos.setOnAction(e ->
                mostrarVista(new TablaSimbolosView())
        );

        buttonTraducir.setOnAction(e ->
                mostrarVista(new TraductorView())
        );

        menu.getChildren().addAll(
                titulo,
                separator,
                buttonArchivo,
                buttonCompilar,
                buttonReportes,
                buttonAST,
                buttonSimbolos,
                buttonPila,
                buttonTraducir
        );

    }

    private void contenidoMenu() {

        editor = new TextArea();
        editor.setPromptText("Escriba su programa aquí...");
        editor.setPrefWidth(700);

        contenido = new StackPane();
        contenido.getChildren().add(new Label("Seleccione una opción del menú"));

        root = new SplitPane();

        root.getItems().addAll(editor, contenido);

        root.setDividerPositions(0.70);

    }

    /**
     * Corre el lexer + parser de ANTLR4 sobre el código del editor y
     * muestra el resultado (correcto/incorrecto, tokens, errores) en
     * la pestaña de Reportes.
     */
    private void compilarYMostrarReporte() {
        ResultadoAnalisis resultado = CompilarCodigo.compilar(editor.getText());

        CompilarView vistaCompilar = new CompilarView();
        vistaCompilar.mostrarResultado(resultado);
        mostrarVista(vistaCompilar);
    }

    private void mostrarVista(Node node) {

        contenido.getChildren().setAll(node);

    }

    public String getCodigo() {
        return editor.getText();
    }

    public void setCodigo(String codigo) {
        editor.setText(codigo);
    }

}