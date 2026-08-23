package analisis;

import ast.ArbolAST;
import ast.NodoAST;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusLexer;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import pila.EstadoPila;
import pila.RegistroPila;
import semantico.AnalisisSemantico;

import java.util.ArrayList;
import java.util.List;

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

        RegistroPila registroPila = new RegistroPila(parser);
        parser.addParseListener(registroPila);
        ParseTree parseTree = parser.program();

        if (parser.getNumberOfSyntaxErrors() == 0) {
            registroPila.registrarAccept();
        }

        List<EstadoPila> estadosPila = registroPila.getEstadosPila();
        resultado.setEstadosPila(estadosPila);

        NodoAST raiz = null;

        try {

            raiz = new ArbolAST().visit(parseTree);
            resultado.setArbolAST(raiz);

        } catch (Exception e) {
            e.printStackTrace();
            resultado.agregarError("No se puede mostrar el AST completo por algunos errores sintacticos");
        }

        if (resultado.isCorrecto()) {
            //NodoAST raiz = new ArbolAST().visit(parseTree);
            //resultado.setArbolAST(raiz);

            //RegistradorPila registrador = new RegistradorPila();
            //ParseTreeWalker.DEFAULT.walk(registrador, parseTree);
            //resultado.setEventosPila(registrador.getEventos());

            AnalisisSemantico analizador = new AnalisisSemantico();
            List<String> erroresSemanticos = analizador.analizar(raiz);
            resultado.setTablaSimbolos(analizador.getTablaSimbolos());
            resultado.setEstructuras(analizador.getEstructuras());
            for (String error : erroresSemanticos) {
                resultado.agregarError(error);
            }
        }


        return resultado;
    }
}
