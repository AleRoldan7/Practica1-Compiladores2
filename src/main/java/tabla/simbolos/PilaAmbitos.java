package tabla.simbolos;

import java.util.EmptyStackException;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class PilaAmbitos<T> implements Iterable<T> {

    private NodoHash<T> tope;
    private int size;

    public void push(T valor) {
        tope = new NodoHash<>(valor, tope);
        size++;
    }

    public T pop() {

        if (tope == null) {
            throw new EmptyStackException();
        }

        T valor = tope.getValor();
        tope = tope.getSiguiente();
        size--;
        return valor;
    }

    public T peek() {

        if (tope == null) {
            throw new EmptyStackException();
        }

        return tope.getValor();
    }

    public boolean isEmpty() {
        return tope == null;
    }

    public int getSize() {
        return size;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private NodoHash<T> actual = tope;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T valor = actual.getValor();
                actual = actual.getSiguiente();
                return valor;
            }
        };
    }




}
