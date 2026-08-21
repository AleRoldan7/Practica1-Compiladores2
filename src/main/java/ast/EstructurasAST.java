package ast;

import enums.TipoNodo;

public class EstructurasAST extends NodoAST{


    private final String nombre;

    public EstructurasAST(TipoNodo tipo, String nombre) {
        super(tipo);
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String getEtiquetaNodo() {
        return nombre != null ? getTipo() + ": " + nombre : getTipo().toString();
    }
}
