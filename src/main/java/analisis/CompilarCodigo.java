package analisis;

import ast.ASTConstructor;
import ast.Nodo;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusLexer;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;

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
        lexer.removeErrorListeners();
        lexer.addErrorListener(recolector);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();

        for (Token token : tokens.getTokens()) {
            if (token.getType() == Token.EOF) continue;
            String nombreSimbolico = lexer.getVocabulary().getSymbolicName(token.getType());
            resultado.agregarToken(String.format("línea %d:%d  %-20s  '%s'", token.getLine(), token.getCharPositionInLine(),
                    nombreSimbolico != null ? nombreSimbolico : ("TIPO_" + token.getType()),
                    token.getText()
            ));
        }

        GramaticaCodexLatinusParser parser = new GramaticaCodexLatinusParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(recolector);

        ParseTree parseTree = parser.program();

        if (resultado.isCorrecto()) {
            ASTConstructor constructor = new ASTConstructor();
            Nodo raiz = constructor.visit(parseTree);
            resultado.setArbolAST(raiz);
        }
        return resultado;
    }
}
