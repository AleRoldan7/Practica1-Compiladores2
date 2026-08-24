package semantico;

import enums.TipoDato;
import enums.TipoSimbolo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Simbolo {

    private String nombre;
    private TipoDato tipo;
    private TipoSimbolo tipoSimbolo;
    private boolean isArreglo;
    private int linea;
    private int columna;
    private String ambito;
    private String nombreTipoStruct;
    private Integer sizeArreglo;

    public  Simbolo(String nombre, TipoDato tipo, boolean isArreglo,  int linea ) {
        this.nombre = nombre;
        this.tipo = tipo;
       this.isArreglo = isArreglo;
        this.linea = linea;
        this.sizeArreglo = null;
    }

    public Simbolo(String nombre, TipoDato tipo, TipoSimbolo tipoSimbolo, boolean isArreglo, int linea, String ambito) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.tipoSimbolo = tipoSimbolo;
        this.isArreglo = isArreglo;
        this.linea = linea;
        this.ambito = "global";
        this.sizeArreglo = null;
    }
}
