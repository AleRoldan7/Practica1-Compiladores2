package ui.view;

import analisis.CompilarCodigo;
import analisis.ResultadoAnalisis;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.*;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import ui.button_option.ASTView;
import ui.button_option.ArchivoView;
import ui.button_option.CompilarView;
import ui.button_option.TablaSimbolosView;
import ui.button_option.TraductorView;
import utils.SintaxColoreado;

public class MainView extends BorderPane {

    private HBox menu;
    private SplitPane root;

    private CodeArea editor;
    private StackPane contenido;

    private ResultadoAnalisis ultimoResultado;

    private SintaxColoreado sintaxColoreado;

    private static final String COLOR_BARRA = "#2E3A59";
    private static final String COLOR_BOTON = "#3E4C71";
    private static final String COLOR_BOTON_HOVER = "#4F5F8C";
    private static final String COLOR_TEXTO = "#F2F4F8";
    private static final String COLOR_FONDO_CONTENIDO = "#F7F8FA";

    public MainView() {
        menuCreado();
        contenidoMenu();
        setTop(menu);
        setCenter(root);
    }

    private void menuCreado() {
        menu = new HBox(12);
        menu.setPadding(new Insets(10, 15, 10, 15));
        menu.setAlignment(Pos.CENTER_LEFT);
        menu.setStyle("-fx-background-color: " + COLOR_BARRA + ";");

        Label titulo = new Label("CODEX LATINUS");
        titulo.setStyle("-fx-text-fill:" + COLOR_TEXTO + ";-fx-font-size:15px;-fx-font-weight:bold;");

        Separator separador = new Separator();
        separador.setOrientation(javafx.geometry.Orientation.VERTICAL);
        separador.setPadding(new Insets(0, 6, 0, 6));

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

        estilizarBoton(buttonArchivo);
        estilizarBoton(buttonCompilar);
        estilizarBoton(buttonReportes);
        estilizarBoton(buttonAST);
        estilizarBoton(buttonSimbolos);
        estilizarBoton(buttonPila);
        estilizarBoton(buttonTraducir);

        buttonArchivo.setOnAction(e -> mostrarVista(new ArchivoView()));
        buttonCompilar.setOnAction(e -> compilarYMostrarReporte());
        buttonReportes.setOnAction(e -> mostrarVista(new CompilarView()));
        buttonAST.setOnAction(e -> mostrarAST());
        buttonSimbolos.setOnAction(e -> mostrarVista(new TablaSimbolosView()));
        buttonTraducir.setOnAction(e -> mostrarVista(new TraductorView()));

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        menu.getChildren().addAll(
                titulo,
                separador,
                buttonArchivo,
                buttonCompilar,
                buttonReportes,
                buttonAST,
                buttonSimbolos,
                buttonPila,
                buttonTraducir
        );
    }

    private void estilizarBoton(ButtonBase boton) {
        String base = "-fx-background-color: " + COLOR_BOTON + ";"
                + "-fx-text-fill: " + COLOR_TEXTO + ";"
                + "-fx-background-radius: 6;"
                + "-fx-padding: 6 14 6 14;"
                + "-fx-font-size: 12px;"
                + "-fx-cursor: hand;";
        String hover = "-fx-background-color: " + COLOR_BOTON_HOVER + ";"
                + "-fx-text-fill: " + COLOR_TEXTO + ";"
                + "-fx-background-radius: 6;"
                + "-fx-padding: 6 14 6 14;"
                + "-fx-font-size: 12px;"
                + "-fx-cursor: hand;";
        boton.setStyle(base);
        boton.setOnMouseEntered(e -> boton.setStyle(hover));
        boton.setOnMouseExited(e -> boton.setStyle(base));
    }

    private void contenidoMenu() {
        editor = new CodeArea();
        editor.setAccessibleText("Escriba su programa aquí");
        editor.setParagraphGraphicFactory(LineNumberFactory.get(editor));

        sintaxColoreado = new SintaxColoreado(editor);

        editor.setStyle(
                "-fx-font-family:'Consolas','Courier New',monospace;"
                        + "-fx-font-size: 14px;"
                        + "-fx-control-inner-background: #FFFFFF;"
        );

        Label indicadorPosicion = new Label("Línea 1, Columna 1");
        indicadorPosicion.setPadding(new Insets(4, 10, 4, 10));
        indicadorPosicion.setStyle(
                "-fx-background-color: #E8EAF0;"
                        + "-fx-text-fill: #3E4C71;"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-family: 'Consolas','Courier New',monospace;"
        );
        indicadorPosicion.setMaxWidth(Double.MAX_VALUE);
        indicadorPosicion.setAlignment(Pos.CENTER_RIGHT);

        editor.caretPositionProperty().addListener((obs, anterior, nuevaPosicion) ->
                actualizarIndicadorPosicion(indicadorPosicion, nuevaPosicion.intValue())
        );

        VBox columnaEditor = new VBox(editor, indicadorPosicion);
        VBox.setVgrow(editor, Priority.ALWAYS);

        contenido = new StackPane();
        Label placeholder = new Label("Seleccione una opción del menú");
        placeholder.setStyle("-fx-text-fill:#6B7280;-fx-font-size:14px;");
        contenido.getChildren().add(placeholder);
        contenido.setStyle("-fx-background-color: " + COLOR_FONDO_CONTENIDO + ";");
        contenido.setPadding(new Insets(15));

        root = new SplitPane();
        root.getItems().addAll(columnaEditor, contenido);

        root.setDividerPositions(0.5);
        SplitPane.setResizableWithParent(columnaEditor, true);
        SplitPane.setResizableWithParent(contenido, true);
    }

    private void actualizarIndicadorPosicion(Label indicador, int posicionCursor) {
        String texto = editor.getText();
        int limite = Math.min(posicionCursor, texto.length());

        int linea = 1;
        int inicioLineaActual = 0;
        for (int i = 0; i < limite; i++) {
            if (texto.charAt(i) == '\n') {
                linea++;
                inicioLineaActual = i + 1;
            }
        }
        int columna = limite - inicioLineaActual + 1;

        indicador.setText("Línea " + linea + ", Columna " + columna);
    }

    private void compilarYMostrarReporte() {
        try {
            ultimoResultado = CompilarCodigo.compilar(editor.getText());
            System.out.println("Compilación terminó OK. isCorrecto=" + ultimoResultado.isCorrecto());
        } catch (Exception ex) {
            System.out.println("!!! EXCEPCION al compilar !!!");
            ex.printStackTrace();
            ultimoResultado = null;
            return;
        }

        CompilarView vistaCompilar = new CompilarView();
        vistaCompilar.mostrarResultado(ultimoResultado);
        mostrarVista(vistaCompilar);
    }

    private void mostrarAST() {

        ASTView vistaAST = new ASTView();
        if (ultimoResultado != null && ultimoResultado.isCorrecto()) {
            vistaAST.actualizar(ultimoResultado.getArbolAST());
        }
        mostrarVista(vistaAST);
    }

    private void mostrarVista(Node node) {
        contenido.getChildren().setAll(node);
    }

    public String getCodigo() {
        return editor.getText();
    }


}