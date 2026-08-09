package ast;

public class TiposDatosAST extends NodoAST {


    public static final String ENTERO = "ENTERO";
    public static final String DECIMAL = "DECIMAL";
    public static final String CADENA = "CADENA";
    public static final String CARACTER = "CARACTER";
    public static final String BOOLEANO = "BOOLEANO";
    public static final String TIPO_DATO = "TIPO_DATO";

    public TiposDatosAST(String tipo, String valor) {
        super(tipo, valor);
    }
}
