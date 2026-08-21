package ast;

import enums.TipoNodo;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class NodoAST {

    private final TipoNodo tipo;
    private final List<NodoAST> nodosHijos = new ArrayList<>();
    private String valor;
    private int linea;
    private int columna;

    public NodoAST(TipoNodo tipo) {
        this.tipo = tipo;
    }

    public NodoAST(TipoNodo tipo, String valor) {
        this(tipo);
        this.valor = valor;

    }

    public void agregarNodoHijo(NodoAST nodoHijo) {
        if (nodoHijo != null) {
            nodosHijos.add(nodoHijo);
        }
    }

    public void agregarNodosHijos(List<NodoAST> listaHijos) {

        if (listaHijos == null) {
            return;
        }

        for (NodoAST nodoHijo : listaHijos) {
            agregarNodoHijo(nodoHijo);
        }
    }

    public String getEtiquetaNodo() {
        return valor != null ? tipo + ":" + valor : tipo.toString();
    }

    @Override
    public String toString() {
        return imprimir(0);
    }

    private String imprimir(int indiceEtiqueta) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("  ".repeat(indiceEtiqueta)).append(getEtiquetaNodo()).append("\n");
        for (NodoAST hijo : nodosHijos) {
            stringBuilder.append(hijo.imprimir(indiceEtiqueta + 1));
        }
        return stringBuilder.toString();
    }

    public int getLinea() {
        return linea;
    }

    public void setLinea(int linea) {
        this.linea = linea;
    }

    public int getColumna() {
        return columna;
    }

    public void setColumna(int columna) {
        this.columna = columna;
    }


}
