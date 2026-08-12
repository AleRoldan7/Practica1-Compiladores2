package ast;

import enums.TipoNodo;

public class AsignacionAST extends NodoAST {

    /*
    public static final String ASIGNACION = "ASIGNACION";
    public static final String OPERACION_BINARIA = "OPERACION_BINARIA";
    public static final String OPERACION_UNARIA = "OPERACION_UNARIA";
    public static final String ACCESO_ARREGLO = "ACCESO_ARREGLO";
    public static final String ACCESO_CAMPO = "ACCESO_CAMPO";
    public static final String INCREMENTO = "INCREMENTO";
    public static final String DECREMENTO = "DECREMENTO";
    public static final String IDENTIFICADOR = "IDENTIFICADOR";
*/
    private final String operador;
    private final String nombre;

    public AsignacionAST(TipoNodo tipo, String operador, String nombre) {
        super(tipo);
        this.operador = operador;
        this.nombre = nombre;
    }

    public String getOperador() {
        return operador;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String getEtiquetaNodo() {
        if (operador != null) {
            return operador;
        }
        if (nombre != null) {
            return getTipo() + ": " + nombre;
        }
        return getTipo().toString();
    }
}
