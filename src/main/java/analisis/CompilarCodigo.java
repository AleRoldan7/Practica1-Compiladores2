package analisis;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusLexer;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

public class CompilarCodigo {

    public static ResultadoAnalisis compilar(String codigoFuente) {
        ResultadoAnalisis resultado = new ResultadoAnalisis();

        if (codigoFuente == null || codigoFuente.isBlank()) {
            resultado.agregarError("El editor está vacío, no hay nada que compilar.");
            return resultado;
        }

        AnalisisErrores recolector = new AnalisisErrores(resultado);

        CharStream entrada = CharStreams.fromString(codigoFuente);

        GramaticaCodexLatinusLexer lexer = new GramaticaCodexLatinusLexer(entrada);
        lexer.removeErrorListeners();      // quita el listener por defecto (que imprime a consola)
        lexer.addErrorListener(recolector); // captura tokens no reconocidos

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill(); // fuerza a tokenizar todo de una vez, así detectamos errores léxicos ya

        // Listamos los tokens reconocidos (para el requisito "reconoce los tokens o no")
        for (Token token : tokens.getTokens()) {
            if (token.getType() == Token.EOF) continue;
            String nombreSimbolico = lexer.getVocabulary().getSymbolicName(token.getType());
            resultado.agregarToken(String.format(
                    "línea %d:%d  %-20s  '%s'",
                    token.getLine(), token.getCharPositionInLine(),
                    nombreSimbolico != null ? nombreSimbolico : ("TIPO_" + token.getType()),
                    token.getText()
            ));
        }

        GramaticaCodexLatinusParser parser = new GramaticaCodexLatinusParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(recolector); // captura errores sintácticos

        // "program" es la regla inicial definida en la gramática
        parser.program();

        return resultado;
    }
}
