package tabla.simbolos;

import estructuras.PilaAmbitos;
import estructuras.TablaHash;
import semantico.Simbolo;
import semantico.TipoFuncion;

import java.util.ArrayList;
import java.util.List;

public class TablaSimbolos {

    private PilaAmbitos<TablaHash<Simbolo>> pilaAmbitos = new PilaAmbitos<>();
    private TablaHash<TipoFuncion> funciones = new TablaHash<>();
    private final List<Simbolo> historialSimbolos = new ArrayList<>();


    public void entrarAmbito() {
        pilaAmbitos.push(new TablaHash<>());
    }

    public void finalizarAmbito() {
        pilaAmbitos.pop();
    }

    public boolean declarar(Simbolo simbolo) {
        TablaHash<Simbolo> actual = pilaAmbitos.peek();
        if (actual.containsKey(simbolo.getNombre())) {
            return false;
        }
        actual.put(simbolo.getNombre(), simbolo);
        historialSimbolos.add(simbolo);
        return true;
    }

    public Simbolo buscar(String nombre) {
        for (TablaHash<Simbolo> ambito : pilaAmbitos) {
            Simbolo simbolo = ambito.get(nombre);
            if (simbolo != null) return simbolo;
        }
        return null;
    }

    public boolean declaraFuncion(TipoFuncion tipoFuncion) {
        if (funciones.containsKey(tipoFuncion.getNombre())) return false;
        funciones.put(tipoFuncion.getNombre(), tipoFuncion);
        return true;
    }

    public TipoFuncion buscaFuncion(String nombre) {
        return funciones.get(nombre);
    }

    public List<Simbolo> obtenerHistorialSimbolos() {
        return historialSimbolos;
    }

    public List<TipoFuncion> obtenerFunciones() {
        return funciones.listarValores();
    }
    /*
    private PilaAmbitos<TablaHash<Simbolo>> pilaAmbitos = new PilaAmbitos<>();
    private TablaHash<TipoFuncion> funciones = new TablaHash<>();

    public void entrarAmbito() {
        pilaAmbitos.push(new TablaHash<>());
    }

    public void finalizarAmbito() {
        pilaAmbitos.pop();
    }

    public boolean declarar(Simbolo simbolo) {
        TablaHash<Simbolo> actual = pilaAmbitos.peek();
        if (actual.containsKey(simbolo.getNombre())) {
            return false;
        }
        actual.put(simbolo.getNombre(), simbolo);
        return true;
    }

    public Simbolo buscar(String nombre) {
        for (TablaHash<Simbolo> ambito : pilaAmbitos) {
            Simbolo simbolo = ambito.get(nombre);
            if (simbolo != null) return simbolo;
        }
        return null;
    }

    public boolean declaraFuncion(TipoFuncion tipoFuncion) {
        if (funciones.containsKey(tipoFuncion.getNombre())) return false;
        funciones.put(tipoFuncion.getNombre(), tipoFuncion);
        return true;
    }

    public TipoFuncion buscaFuncion(String nombre) {
        return funciones.get(nombre);
    }
     */
}
