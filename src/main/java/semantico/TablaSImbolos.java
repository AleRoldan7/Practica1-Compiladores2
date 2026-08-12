package semantico;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class TablaSImbolos {

    private Deque<Map<String, Simbolo>> ambitos = new ArrayDeque<>();
    private Map<String, TipoFuncion> funciones = new HashMap<>();

    public void entrarAmbito() {
        ambitos.push(new HashMap<>());
    }

    public void finalizarAmbito() {
        ambitos.pop();
    }

    public boolean declarar(Simbolo simbolo) {
        Map<String, Simbolo> actual =  ambitos.peek();

        if (actual.containsKey(simbolo.getNombre())) {
            return false;
        }

        actual.put(simbolo.getNombre(), simbolo);
        return true;
    }

    public Simbolo buscar(String nombre) {
        for (Map<String, Simbolo> ambito : ambitos) {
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
}
