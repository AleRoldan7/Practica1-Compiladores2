package utils.graficar;


import ast.NodoAST;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.HashMap;
import java.util.Map;

public class GraficadorAST {

    private static final double ANCHO_NODO = 140;
    private static final double ALTO_NODO = 44;
    private static final double MARGEN_H = 16;
    private static final double ESPACIO_V = 90;

    public static Node crear(NodoAST raiz) {
        Pane lienzo = new Pane();
        Map<NodoAST, Double> anchos = new HashMap<>();
        calcularAncho(raiz, anchos);
        dibujar(raiz, 20, 0, anchos, lienzo);
        return lienzo;
    }

    private static double calcularAncho(NodoAST nodo, Map<NodoAST, Double> anchos) {
        double ancho;
        if (nodo.getNodosHijos().isEmpty()) {
            ancho = ANCHO_NODO + MARGEN_H;
        } else {
            ancho = 0;
            for (NodoAST hijo : nodo.getNodosHijos()) {
                ancho += calcularAncho(hijo, anchos);
            }
        }
        anchos.put(nodo, ancho);
        return ancho;
    }

    private static void dibujar(NodoAST nodo, double xInicio, int nivel,
                                Map<NodoAST, Double> anchos, Pane lienzo) {
        double anchoTotal = anchos.get(nodo);
        double xCentro = xInicio + anchoTotal / 2;
        double y = nivel * ESPACIO_V + 20;

        double xHijo = xInicio;
        for (NodoAST hijo : nodo.getNodosHijos()) {
            double anchoHijo = anchos.get(hijo);
            double xCentroHijo = xHijo + anchoHijo / 2;
            Line linea = new Line(xCentro, y + ALTO_NODO, xCentroHijo, y + ESPACIO_V);
            linea.setStroke(Color.web("#adb5bd"));
            lienzo.getChildren().add(linea);
            xHijo += anchoHijo;
        }

        Rectangle caja = new Rectangle(ANCHO_NODO, ALTO_NODO);
        caja.setArcWidth(12);
        caja.setArcHeight(12);
        caja.setFill(Color.web("#eef3ff"));
        caja.setStroke(Color.web("#3b5bdb"));

        Text texto = new Text(nodo.getEtiquetaNodo());
        texto.setWrappingWidth(ANCHO_NODO - 12);
        texto.setTextAlignment(TextAlignment.CENTER);

        StackPane caja_con_texto = new StackPane(caja, texto);
        caja_con_texto.setLayoutX(xCentro - ANCHO_NODO / 2);
        caja_con_texto.setLayoutY(y);
        lienzo.getChildren().add(caja_con_texto);

        xHijo = xInicio;
        for (NodoAST hijo : nodo.getNodosHijos()) {
            double anchoHijo = anchos.get(hijo);
            dibujar(hijo, xHijo, nivel + 1, anchos, lienzo);
            xHijo += anchoHijo;
        }
    }
}