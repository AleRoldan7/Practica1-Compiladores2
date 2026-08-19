package estructuras;

import java.util.ArrayList;
import java.util.List;

public class TablaHash<T> {

    private static final int CAPACIDAD = 16;
    private static final double FACTOR_CARGA = 0.75;

    private NodoHash<T>[] buckets;
    private int size;


    public TablaHash() {
        this.buckets = new NodoHash[CAPACIDAD];
        this.size = 0;
    }

    private int calcularIndice(String clave) {
        int codigo = clave.hashCode();
        return Math.abs(codigo) % buckets.length;
    }

    private NodoHash<T> getBucket(int indice) {
        return buckets[indice];
    }

    public boolean containsKey(String clave) {
        return buscarNodo(clave) != null;
    }

    public T get(String clave) {
        NodoHash<T> nodo = buscarNodo(clave);
        return (nodo != null) ? nodo.getValor() : null;
    }

    public void put(String clave, T valor) {
        int indice = calcularIndice(clave);
        NodoHash<T> actual = getBucket(indice);

        while (actual != null) {
            if (actual.getClave().equals(clave)) {
                actual.setValor(valor);
                return;
            }
            actual = actual.getSiguiente();
        }

        NodoHash<T> nuevo = new NodoHash<>(clave, valor);
        nuevo.setSiguiente(getBucket(indice));
        buckets[indice] = nuevo;
        size++;
    }

    private NodoHash<T> buscarNodo(String clave) {
        int indice = calcularIndice(clave);
        NodoHash<T> actual = getBucket(indice);

        while (actual != null) {
            if (actual.getClave().equals(clave)) {
                return actual;
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    public int getTamanio() {
        return size;
    }

    public List<T> listarValores() {
        List<T> resultado = new ArrayList<>();
        for (int i = 0; i < buckets.length; i++) {
            NodoHash<T> actual = getBucket(i);
            while (actual != null) {
                resultado.add(actual.getValor());
                actual = actual.getSiguiente();
            }
        }
        return resultado;
    }

}
