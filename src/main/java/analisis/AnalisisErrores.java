package analisis;

import org.antlr.v4.runtime.*;

public class AnalisisErrores extends BaseErrorListener {

    private final ResultadoAnalisis resultadoAnalisis;

    public AnalisisErrores(ResultadoAnalisis resultado) {
        this.resultadoAnalisis = resultado;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int linea, int columna, String mensaje, RecognitionException excepcion) {

        if (recognizer instanceof Lexer lexer) {

            manejarErrorLexico(lexer, linea, columna, mensaje);

        } else {

            manejarErrorSintactico(offendingSymbol, linea, columna, mensaje, excepcion);
        }
    }

    private void manejarErrorLexico(Lexer lexer, int linea, int columna, String mensaje) {

        String simbolo = lexer.getText();

        StringBuilder error = new StringBuilder();

        error.append("LÉXICO\n");
        error.append("Línea ").append(linea).append(", columna ")
                .append(columna)
                .append("\n\n");

        error.append("Símbolo no reconocido");

        if (simbolo != null && !simbolo.isBlank()) {

            error.append(": '").append(simbolo).append("'");
        }

        error.append("\n\n");

        error.append("Sugerencia: verifica que el símbolo ").append("pertenezca al lenguaje Codex Latinus.");

        resultadoAnalisis.agregarError(error.toString());
    }


    private void manejarErrorSintactico(Object offendingSymbol, int linea, int columna, String mensaje, RecognitionException excepcion) {

        Token token = null;

        if (offendingSymbol instanceof Token) {
            token = (Token) offendingSymbol;
        }

        String encontrado = token != null ? token.getText() : "desconocido";

        StringBuilder error = new StringBuilder();

        error.append("SINTÁCTICO\n");

        error.append("Línea ").append(linea).append(", columna ")
                .append(columna)
                .append("\n\n");


        if (mensaje.contains("mismatched input")) {

            error.append("Se encontró: '").append(encontrado).append("'\n");

            String esperado = obtenerEsperado(mensaje);

            if (!esperado.isBlank()) {

                error.append("Se esperaba: ").append(esperado).append("\n");
            }

            error.append("\n");

            agregarSugerencia(error, encontrado, esperado);
        }


        else if (mensaje.contains("no viable alternative")) {

            error.append("La estructura de la instrucción no es válida.\n\n");

            error.append("Se encontró: '").append(encontrado).append("'\n\n");

            error.append("Sugerencia: revisa el orden de las palabras, " + "operadores y símbolos de la instrucción.");
        }


        else if (mensaje.contains("missing")) {

            error.append("Falta un elemento en la instrucción.\n\n");

            String esperado = obtenerEsperado(mensaje);

            if (!esperado.isBlank()) {

                error.append("Se esperaba: ").append(esperado).append("\n\n");
            }

            error.append("Sugerencia: revisa la estructura de la instrucción.");
        }


        else {

            error.append("La estructura de la instrucción contiene " + "un error.\n\n");

            error.append("Se encontró: '").append(encontrado).append("'\n\n");

            error.append("Mensaje del analizador: ").append(mensaje);
        }

        resultadoAnalisis.agregarError(error.toString());
    }



    private String obtenerEsperado(String mensaje) {

        int posicion = mensaje.indexOf("expecting");

        if (posicion == -1) {
            return "";
        }

        String esperado = mensaje.substring(posicion + "expecting".length()).trim();

        return limpiarEsperado(esperado);
    }



    private String limpiarEsperado(String esperado) {

        if (esperado == null || esperado.isBlank()) {
            return "";
        }

        esperado = esperado.replace("<EOF>", "el final del archivo");

        return esperado;
    }


    private void agregarSugerencia(StringBuilder error, String encontrado, String esperado) {

        if (":".equals(esperado)) {

            error.append("Probablemente falta ':' " + "en esta instrucción.");

            return;
        }

        if ("';'".equals(esperado) || ";".equals(esperado)) {

            error.append("Probablemente falta ';' " + "al final de la instrucción.");

            return;
        }

        if (")".equals(esperado) || "')'".equals(esperado)) {

            error.append("Verifica que hayas cerrado " + "el paréntesis correctamente.");

            return;
        }

        if ("}".equals(esperado) || "'}'".equals(esperado)) {

            error.append("Verifica que hayas cerrado " + "el bloque correctamente.");

            return;
        }

        error.append("Revisa la estructura de " + "la instrucción.");
    }
}