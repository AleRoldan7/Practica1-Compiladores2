package utils.traductor;

import java.util.Set;

public class DiccionarioPigLatin {

    private static final Set<String> PALABRAS_RESERVADAS = TokensLenguaje.obtenerPalabrasReservadas();

    public static String traducirFuncionEspecial(String texto) {

        return switch (texto) {

            case "leer" -> "%OINK_OINK";
            case "imprimir" -> "%OINK";
            default ->  texto;
        };
    }

    public static boolean esPalabraReservada(String palabra) {
        return PALABRAS_RESERVADAS.contains(palabra);
    }
}
