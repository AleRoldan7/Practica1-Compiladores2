package ui.button_option;

import ast.Nodo;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;


public class ASTView extends BorderPane {

    private final TreeView<String> arbol = new TreeView<>();
    private final Label mensajeVacio = new Label("Compila un programa válido para ver el AST");

    public ASTView() {
        setPadding(new Insets(10));
        mensajeVacio.setStyle("-fx-text-fill:#6B7280;-fx-font-size:14px;");
        setCenter(mensajeVacio);
    }

    public void actualizar(Nodo raiz) {
        if (raiz == null) {
            setCenter(mensajeVacio);
            return;
        }
        TreeItem<String> raizVisual = construirItem(raiz);
        raizVisual.setExpanded(true);
        arbol.setRoot(raizVisual);
        expandirRecursivo(raizVisual);
        setCenter(arbol);
    }

    private TreeItem<String> construirItem(Nodo nodo) {
        TreeItem<String> item = new TreeItem<>(nodo.toString());
        for (Nodo hijo : nodo.getHijos()) {
            item.getChildren().add(construirItem(hijo));
        }
        return item;
    }

    private void expandirRecursivo(TreeItem<String> item) {
        item.setExpanded(true);
        for (TreeItem<String> hijo : item.getChildren()) {
            expandirRecursivo(hijo);
        }
    }

}
