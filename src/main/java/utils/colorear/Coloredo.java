package utils.colorear;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusLexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public class Coloredo {

    public List<TokenColor> colorear(String codigo) {

        List<TokenColor> colorear = new ArrayList<>();

        CharStream input = CharStreams.fromString(codigo);
        GramaticaCodexLatinusLexer lexer = new GramaticaCodexLatinusLexer(input);
        Token token;

        while ((token = lexer.nextToken()).getType() != Token.EOF) {

            String tipo = obtenerColor(token.getType());

            colorear.add(new TokenColor(token.getTokenIndex(), token.getStopIndex() - token.getStartIndex() + 1, tipo));
        }

        return colorear;
    }

    private String obtenerColor(int tipo){

        switch(tipo){

            case GramaticaCodexLatinusLexer.SECCIONVARIABLE:
            case GramaticaCodexLatinusLexer.SECCIONFUNCION:
            case GramaticaCodexLatinusLexer.SECCIONMAIN:
                return "seccion";

            case GramaticaCodexLatinusLexer.ESTO:
            case GramaticaCodexLatinusLexer.SERIES:
                return "variable";

            case GramaticaCodexLatinusLexer.NUMEROS:
            case GramaticaCodexLatinusLexer.TEXTUM:
            case GramaticaCodexLatinusLexer.DECIMALIS:
            case GramaticaCodexLatinusLexer.LITTERA:
                return "tipo";

            case GramaticaCodexLatinusLexer.VERUM:
            case GramaticaCodexLatinusLexer.FALSUS:
                return "boolean";

            case GramaticaCodexLatinusLexer.ACTIO:
            case GramaticaCodexLatinusLexer.RATIO:
            case GramaticaCodexLatinusLexer.REDDERE:
                return "funcion";

            case GramaticaCodexLatinusLexer.PER:
            case GramaticaCodexLatinusLexer.DUM:
            case GramaticaCodexLatinusLexer.FACERE:
                return "ciclo";

            case GramaticaCodexLatinusLexer.SI:
            case GramaticaCodexLatinusLexer.ALITER:
                return "condicional";

            case GramaticaCodexLatinusLexer.ENTERO:
            case GramaticaCodexLatinusLexer.DECIMAL:
                return "numero";

            case GramaticaCodexLatinusLexer.COMILLAS:
            case GramaticaCodexLatinusLexer.COMILLASSIMPLES:
                return "cadena";


            case GramaticaCodexLatinusLexer.MAS:
            case GramaticaCodexLatinusLexer.RESTA:
            case GramaticaCodexLatinusLexer.MULTIPLICACION:
            case GramaticaCodexLatinusLexer.DIVISION:
                return "operador";

            default:
                return "default";

        }

    }

}
