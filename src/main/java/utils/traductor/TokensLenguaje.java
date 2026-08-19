package utils.traductor;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusLexer;
import org.antlr.v4.runtime.Vocabulary;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TokensLenguaje {


    public static Set<String> obtenerPalabrasReservadas() {
        Vocabulary vocabulario = GramaticaCodexLatinusLexer.VOCABULARY;
        Set<String> palabras = new LinkedHashSet<>();

        int maxTipoToken = vocabulario.getMaxTokenType();
        for (int tipo = 1; tipo <= maxTipoToken; tipo++) {
            String literal = vocabulario.getLiteralName(tipo);
            if (literal == null) continue;

            String texto = literal.replace("'", "");

            if (esPalabraAlfabetica(texto)) {
                palabras.add(texto);
            }
        }
        return palabras;
    }

    private static boolean esPalabraAlfabetica(String texto) {
        return !texto.isEmpty() && texto.chars().allMatch(Character::isLetter);
    }
}
