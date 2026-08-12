package ast;

import enums.TipoDato;
import enums.TipoNodo;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VariablesAST extends NodoAST {

    //public static final String DECLARACION_VARIABLE = "DECLARACION_VARIABLE";
    //public static final String DECLARACION_ARREGLO = "DECLARACION_ARREGLO";

    private String nombreVariable;
    private TipoDato tipoDato;
    private boolean esArreglo;
    private final Integer size;

    public VariablesAST(TipoNodo tipo, String nombre, TipoDato tipoDato) {
        this(tipo, nombre, tipoDato, false, null);
    }

    public VariablesAST(TipoNodo tipo, String nombreVariable, TipoDato tipoDato, boolean esArreglo, Integer size) {
        super(tipo);
        this.nombreVariable = nombreVariable;
        this.tipoDato = tipoDato;
        this.esArreglo = esArreglo;
        this.size = size;
    }

    @Override
    public String toString() {
        String base = nombreVariable + ":" + tipoDato;
        return esArreglo ? base + "[" + size + "]" : base;
    }

}
