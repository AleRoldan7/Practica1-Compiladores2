package ast;

public class FuncionesAST extends NodoAST {

    public static final String FUNCION = "FUNCION";
    public static final String PARAMETRO = "PARAMETRO";
    public static final String LLAMADA_FUNCION = "LLAMADA_FUNCION";
    public static final String RETORNO = "RETORNO";

    private final String nombre;
    private final String tipoRetorno;

    public FuncionesAST(String tipo, String nombre, String tipoRetorno) {
        super(tipo);
        this.nombre = nombre;
        this.tipoRetorno = tipoRetorno;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipoRetorno() {
        return tipoRetorno;
    }

    @Override
    public String getEtiquetaNodo() {
        if (nombre == null) {
            return getTipo();
        }
        return tipoRetorno != null ? nombre + " -> " + tipoRetorno : nombre;
    }
}
