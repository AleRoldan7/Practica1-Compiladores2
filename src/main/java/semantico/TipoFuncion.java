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

    private String nombre;
    private TipoDato tipoRetorno;
    private String nombreTipoRetorno;
    private List<TipoDato> tiposParametros;
    private int linea;
    private int columna;

    public TipoFuncion(String nombre, TipoDato tipoRetorno,  String nombreTipoRetorno, List<TipoDato> tiposParametros) {
        this.nombre = nombre;
        this.tipoRetorno = tipoRetorno;
        this.nombreTipoRetorno = nombreTipoRetorno;
        this.tiposParametros = tiposParametros;
    }

    @Override
    public String toString() {
       return nombre;
    }
}
