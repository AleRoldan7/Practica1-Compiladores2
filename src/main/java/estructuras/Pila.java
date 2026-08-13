package estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Pila {

    private NodoPila tope;
    private int size;

    public void push(String valor) {
        tope = new NodoPila(valor, tope);
        size++;
    }

    public String pop() {

        if (tope == null) {
            throw new NoSuchElementException("La pila esta vacia");
        }
        String valor = tope.getValor();
        tope = tope.getSiguiente();
        size--;
        return valor;
    }

    public String peek() {

        if (tope == null) {
            throw new NoSuchElementException("La pila esta vacia");
        }

        return tope.getValor();
    }

    public boolean isEmpty() {
        return tope == null;
    }

    public int getSize() {
        return size;
    }

    public List<String> llenaLista() {

        List<String> lista = new ArrayList<>();
        NodoPila aux = tope;
        while (aux != null) {
            lista.add(aux.getValor());
            aux = aux.getSiguiente();
        }
        return lista;
    }
}
