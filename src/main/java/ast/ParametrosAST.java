package ast;

import enums.TipoDato;
import enums.TipoNodo;

public class ParametrosAST extends NodoAST{

    private final String nombre;
    private final TipoDato tipoDato;
    private final String nombreTipoStruct;

    public ParametrosAST(String nombre, TipoDato tipoDato) {

        super(TipoNodo.PARAMETRO);

        this.nombre = nombre;
        this.tipoDato = tipoDato;
        this.nombreTipoStruct = tipoDato.toString();
    }

    public ParametrosAST(TipoNodo tipo, String nombre, TipoDato tipoDato, String nombreTipoStruct) {
        super(tipo);
        this.nombre = nombre;
        this.tipoDato = tipoDato;
        this.nombreTipoStruct = nombreTipoStruct;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoDato getTipoDato() {
        return tipoDato;
    }

    public String getNombreTipoStruct() {
        return nombreTipoStruct;
    }

    @Override
    public String getEtiquetaNodo() {
        String base = nombre + ":" + tipoDato;
        return base;
    }
}
