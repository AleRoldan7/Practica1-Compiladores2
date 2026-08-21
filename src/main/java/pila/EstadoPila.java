package pila;

import enums.TipoOperacionPila;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class EstadoPila {

    /*
    private List<String> pila;
    private TipoOperacionPila tipo;
    private String elementoPila;
    private String descripcion;
    private int linea;
    private int columna;
     */

    private List<String> pila;

    private TipoOperacionPila tipo;

    private String elementoPila;

    private String token;

    private String tipoToken;

    private int indiceToken;

    private int estadoParser;

    private String descripcion;

    private int linea;
    private int columna;


}
