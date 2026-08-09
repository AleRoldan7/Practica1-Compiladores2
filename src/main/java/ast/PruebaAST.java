package ast;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusLexer;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import org.antlr.v4.runtime.*;

import java.nio.file.Path;

public class PruebaAST {

    public static void main(String[] args) throws Exception {
        String ruta = args.length > 0 ? args[0] : "/home/alejandro/Descargas/ejemplo.cl";
        CharStream entrada = CharStreams.fromPath(Path.of(ruta));

        GramaticaCodexLatinusLexer lexer = new GramaticaCodexLatinusLexer(entrada);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        GramaticaCodexLatinusParser parser = new GramaticaCodexLatinusParser(tokens);

        BaseErrorListener listenerQueLanza = new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int linea, int columna, String mensaje, RecognitionException e) {
                throw new IllegalStateException("Error de sintaxis [" + linea + ":" + columna + "] " + mensaje);
            }
        };
        lexer.removeErrorListeners();
        lexer.addErrorListener(listenerQueLanza);
        parser.removeErrorListeners();
        parser.addErrorListener(listenerQueLanza);

        var arbolParse = parser.program();

        ArbolAST constructor = new ArbolAST();
        NodoAST raiz = constructor.visit(arbolParse);

        System.out.println("=== AST (texto) ===");
        System.out.println(raiz);

        GraphvizAST.exportar(raiz, "arbol.dot");
        System.out.println("Generado arbol.dot — ábrelo con Graphviz (ver instrucciones).");
    }
}
