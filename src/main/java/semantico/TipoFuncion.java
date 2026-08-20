package semantico;

import enums.TipoDato;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class TipoFuncion {

    /*
    private String nombre;
    private String tipoRetorno;
    private List<TipoDato> parametros;
    */

    private String nombre;
    private TipoDato tipoRetorno;
    private List<TipoDato> tiposParametros;
    private int linea;
    private int columna;

    public TipoFuncion(String nombre, TipoDato tipoRetorno,  List<TipoDato> tiposParametros) {
        this.nombre = nombre;
        this.tipoRetorno = tipoRetorno;
        this.tiposParametros = tiposParametros;
    }

}
