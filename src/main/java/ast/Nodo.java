package ast;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Nodo {

    private TipoNodo tipo;
    private String tipoDato;
    private Object valor;
    private String dato;
    private int linea;
    private int columna;
    private List<Nodo> hijos = new ArrayList<>();

    public Nodo(TipoNodo tipo, String tipoDato, int linea, int columna) {
        this.tipo = tipo;
        this.tipoDato = tipoDato;
        this.linea = linea;
        this.columna = columna;
    }

    public Nodo agregarHijo(Nodo nodo){
        if(hijos != null) hijos.add(nodo);
        return this;
    }

    public Nodo agregarHijos(List<Nodo> nuevosHijos) {
        for (Nodo hijo : nuevosHijos) agregarHijo(hijo);
        return this;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(tipo != null ? tipo.name() : "?");
        if (dato != null && !dato.isBlank()) sb.append(" (").append(dato).append(")");
        if (valor != null) sb.append(" = ").append(valor);
        if (tipoDato != null) sb.append("  :").append(tipoDato);
        return sb.toString();
    }

}
