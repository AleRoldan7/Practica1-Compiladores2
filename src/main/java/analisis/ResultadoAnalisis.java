package analisis;

import ast.NodoAST;
import pila.EstadoPila;
import tabla.simbolos.TablaSimbolos;

import java.util.ArrayList;
import java.util.List;

public class ResultadoAnalisis {

    private boolean correcto = true;
    private final List<String> tokensReconocidos = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();
    private NodoAST arbolAST;
    private List<EstadoPila> estadosPila = new ArrayList<>();
    private TablaSimbolos tablaSimbolos;


    public boolean isCorrecto() {
        return correcto;
    }

    public void marcarComoIncorrecto() {
        this.correcto = false;
    }

    public List<String> getTokensReconocidos() {
        return tokensReconocidos;
    }

    public List<String> getErrores() {
        return errores;
    }

    public void agregarToken(String descripcionToken) {
        tokensReconocidos.add(descripcionToken);
    }

    public void agregarError(String mensaje) {
        errores.add(mensaje);
        marcarComoIncorrecto();
    }

    public NodoAST getArbolAST() {
        return arbolAST;
    }

    public void setArbolAST(NodoAST arbolAST) {
        this.arbolAST = arbolAST;
    }

    public List<EstadoPila> getEstadosPila() {
        return estadosPila;
    }

    public void setEstadosPila(List<EstadoPila> estadosPila) {
        this.estadosPila = estadosPila;
    }

    public TablaSimbolos getTablaSimbolos() {
        return tablaSimbolos;
    }

    public void setTablaSimbolos(TablaSimbolos tablaSimbolos) {
        this.tablaSimbolos = tablaSimbolos;
    }
}
