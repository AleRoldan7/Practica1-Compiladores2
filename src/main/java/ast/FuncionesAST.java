package ast;

import enums.TipoDato;
import enums.TipoNodo;

import java.util.ArrayList;
import java.util.List;

public class FuncionesAST extends NodoAST {

    /*
    public static final String FUNCION = "FUNCION";
    public static final String PARAMETRO = "PARAMETRO";
    public static final String LLAMADA_FUNCION = "LLAMADA_FUNCION";
    public static final String RETORNO = "RETORNO";
    */

    private final String nombre;
    private final TipoDato tipoRetorno;
    private final List<TipoDato> parametros;

    public FuncionesAST(
            TipoNodo tipo,
            String nombre,
            TipoDato tipoRetorno,
            List<TipoDato> parametros) {

        super(tipo);

        this.nombre = nombre;
        this.tipoRetorno = tipoRetorno;

        this.parametros = parametros != null
                ? new ArrayList<>(parametros)
                : new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public TipoDato getTipoRetorno() {
        return tipoRetorno;
    }

    public List<TipoDato> getParametros() {
        return parametros;
    }

    @Override
    public String getEtiquetaNodo() {

        if (nombre == null) {
            return getTipo().toString();
        }

        return tipoRetorno != null
                ? nombre + " -> " + tipoRetorno
                : nombre;
    }
}
