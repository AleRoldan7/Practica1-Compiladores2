package ast;

import enums.TipoDato;
import enums.TipoNodo;

public class ParametrosAST extends NodoAST{

    private final String nombre;
    private final TipoDato tipoDato;

    public ParametrosAST(String nombre, TipoDato tipoDato) {

        super(TipoNodo.PARAMETRO);

        this.nombre = nombre;
        this.tipoDato = tipoDato;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoDato getTipoDato() {
        return tipoDato;
    }

    @Override
    public String getEtiquetaNodo() {
        String base = nombre + ":" + tipoDato;
        return base;
    }
}
