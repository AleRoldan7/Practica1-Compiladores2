package ast;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

public class GraphvizAST {

    public static void exportar(NodoAST raiz, String rutaSalida) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph AST {\n");
        sb.append("  node [shape=box, fontname=\"Consolas\"];\n");
        AtomicInteger contador = new AtomicInteger(0);
        agregarNodo(raiz, sb, contador);
        sb.append("}\n");
        Files.writeString(Path.of(rutaSalida), sb.toString());
    }

    private static int agregarNodo(NodoAST nodo, StringBuilder sb, AtomicInteger contador) {
        int idPropio = contador.getAndIncrement();
        sb.append("  n").append(idPropio)
                .append(" [label=\"").append(escapar(nodo.getEtiquetaNodo())).append("\"];\n");

        for (NodoAST hijo : nodo.getNodosHijos()) {
            int idHijo = agregarNodo(hijo, sb, contador);
            sb.append("  n").append(idPropio).append(" -> n").append(idHijo).append(";\n");
        }
        return idPropio;
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
