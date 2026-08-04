package analisis;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class AnalisisErrores extends BaseErrorListener {

    private ResultadoAnalisis resultadoAnalisis;

    public AnalisisErrores (ResultadoAnalisis resultado) {
        this.resultadoAnalisis = resultado;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int linea,
                            int columna,
                            String mensaje,
                            RecognitionException excepcion) {

        String origen = (recognizer instanceof org.antlr.v4.runtime.Lexer) ? "LEXICO" : "SINTACTICO";
        resultadoAnalisis.agregarError(String.format("[%s] línea %d:%d -> %s", origen, linea, columna, mensaje));
    }
}
