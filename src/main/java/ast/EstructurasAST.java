package ast;

import enums.TipoNodo;

public class EstructurasAST extends NodoAST{

    //public static final String DECLARACION_STRUCT = "DECLARACION_STRUCT";
    //public static final String CONTENIDO_STRUCT = "CONTENIDO_STRUCT";
    //public static final String INICIALIZACION_STRUCT = "INICIALIZACION_STRUCT";
    //public static final String ASIGNACION_CAMPO = "ASIGNACION_CAMPO";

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
