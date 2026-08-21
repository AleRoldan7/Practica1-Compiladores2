package utils.traductor;

import ast.*;
import enums.TipoDato;
import enums.TipoNodo;

public class TraductorPigLatin {

    private final StringBuilder salida = new StringBuilder();
    private int indice = 0;

    public String traducir(NodoAST nodo) {

        salida.setLength(0);
        indice = 0;
        visitar(nodo);
        return salida.toString();
    }

    private void visitar(NodoAST nodo) {

        if (nodo == null) return;

        switch (nodo.getTipo()) {

            case PROGRAMA -> visitarHijos(nodo);

            case SECCION_VARIABLES -> {
                escribirLinea("variabiles {");
                indice++;
                visitarHijos(nodo);
                indice--;
                escribirLinea("}");
            }

            case SECCION_FUNCIONES -> {
                escribirLinea("functiones {");
                indice++;
                visitarHijos(nodo);
                indice--;
                escribirLinea("}");
            }

            case SECCION_MAIN -> {
                escribirLinea("main {");
                indice++;
                visitarHijos(nodo);
                indice--;
                escribirLinea("}");
            }

            case DECLARACION_VARIABLE -> traducirDeclaracionVariable((VariablesAST) nodo);
            case DECLARACION_ARREGLO -> traducirDeclaracionArreglo((VariablesAST) nodo);
            case ASIGNACION -> traducirAsignacion((AsignacionAST) nodo);
            case FUNCION -> traducirFuncion((FuncionesAST) nodo);
            case LLAMADA_FUNCION -> escribir(traducirLlamada((FuncionesAST) nodo));
            case RETORNO -> traducirRetorno(nodo);
            case OPERACION_BINARIA -> traducirBinaria((AsignacionAST) nodo);
            case OPERACION_UNARIA -> traducirUnaria((AsignacionAST) nodo);
            case IDENTIFICADOR -> escribir(traducirPalabra(((AsignacionAST) nodo).getNombre()));
            case INCREMENTO -> escribir(traducirPalabra(((AsignacionAST) nodo).getNombre()) + "++");
            case DECREMENTO -> escribir(traducirPalabra(((AsignacionAST) nodo).getNombre()) + "--");
            case ENTERO, DECIMAL, CADENA, CARACTER, BOOLEANO -> escribir(nodo.getValor());

            case CONDICIONAL -> traducirCondicional(nodo);
            case CICLO_DUM -> traducirCicloDum(nodo);
            case CICLO_FACERE -> traducirCicloFacere(nodo);
            case CICLO_PER -> traducirCicloPer(nodo);
            case IMPRIMIR -> traducirImprimir(nodo);
            case LEER -> traducirLeer(nodo);
            case INICIALIZACION_STRUCT -> traducirInicializacionStruct(nodo);
            case ASIGNACION_STRUCT -> traducirAsignacionStruct(nodo);
            default -> visitarHijos(nodo);

        }
    }

    private void visitarHijos(NodoAST nodo) {
        for (NodoAST hijo : nodo.getNodosHijos()) visitar(hijo);
    }


    /*
    private void traducirDeclaracionVariable(VariablesAST nodo) {
        String tipo = nodo.getTipoDato().name().toLowerCase(); // numerus, decimalis, etc. — no se traduce el tipo
        String nombre = traducirIdentificador(nodo.getNombreVariable());
        escribirIndentado(tipo + " " + nombre);
        if (!nodo.getNodosHijos().isEmpty()) {
            escribir(" = ");
            visitar(nodo.getNodosHijos().get(0));
        }
        escribir(";\n");
    }
     */

    private void traducirDeclaracionVariable(VariablesAST nodo) {

        escribirIndentado(traducirTipo(nodo.getTipoDato()) + " " + traducirPalabra(nodo.getNombreVariable()));

        if (!nodo.getNodosHijos().isEmpty()) {
            escribir(" = ");
            visitar(nodo.getNodosHijos().get(0));
        }

        escribir(";\n");
    }
    /*
    private void traducirDeclaracionArreglo(VariablesAST nodo) {

        escribirIndentado("// TODO arreglo: " + traducirPalabra(nodo.getNombreVariable()));
    }
     */

    private void traducirDeclaracionArreglo(VariablesAST nodo) {

        escribirIndentado(traducirTipo(nodo.getTipoDato()) + " " + traducirPalabra(nodo.getNombreVariable()));

        escribir("[");


        escribir(String.valueOf(nodo.getSize()));

        escribir("]");

        if (!nodo.getNodosHijos().isEmpty()) {

            escribir(" = {");

            for (int i = 0; i < nodo.getNodosHijos().size(); i++) {

                if (i > 0) {
                    escribir(", ");
                }

                visitar(nodo.getNodosHijos().get(i));
            }

            escribir("}");
        }

        escribir(";\n");
    }
    /*
    private void traducirAsignacion(AsignacionAST nodo) {
        escribirIndentado(traducirPalabra(nodo.getNombre()) + " = ");
        NodoAST expr = nodo.getNodosHijos().get(nodo.getNodosHijos().size() - 1);
        visitar(expr);
        escribir(";\n");
    }
     */

    private void traducirAsignacion(AsignacionAST nodo) {

        escribirIndentado(
                traducirPalabra(nodo.getNombre())
        );

        // Accesos: [indice], .campo, etc.
        for (NodoAST hijo : nodo.getNodosHijos()) {

            if (hijo.getTipo() == TipoNodo.ACCESO_ARREGLO) {
                escribir("[");
                visitar(hijo.getNodosHijos().get(0));
                escribir("]");
            }

            else if (hijo.getTipo() == TipoNodo.ACCESO_CAMPO) {
                escribir(".");
                escribir(
                        traducirPalabra(
                                ((AsignacionAST) hijo).getNombre()
                        )
                );
            }
        }

        escribir(" = ");

        NodoAST expresion =
                nodo.getNodosHijos()
                        .get(nodo.getNodosHijos().size() - 1);

        visitar(expresion);

        escribir(";\n");
    }

    private void traducirBinaria(AsignacionAST nodo) {

        visitar(nodo.getNodosHijos().get(0));

        escribir(" ");
        escribir(nodo.getOperador());
        escribir(" ");

        visitar(nodo.getNodosHijos().get(1));
    }

    /*
    private void traducirBinaria(AsignacionAST nodo) {
        visitar(nodo.getNodosHijos().get(0));
        escribir(" " + nodo.getOperador() + " ");
        visitar(nodo.getNodosHijos().get(1));
    }
     */

    private void traducirUnaria(AsignacionAST nodo) {
        escribir(nodo.getOperador() + " ");
        visitar(nodo.getNodosHijos().get(0));
    }

    private void traducirRetorno(NodoAST nodo) {

        escribirIndentado(
                traducirPalabra("reddere")
        );

        escribir(" ");

        if (!nodo.getNodosHijos().isEmpty()) {
            visitar(nodo.getNodosHijos().get(0));
        }

        escribir(";\n");
    }
    /*
    private void traducirRetorno(NodoAST nodo) {
        escribirIndentado("reddere ");
        visitar(nodo.getNodosHijos().get(0));
        escribir(";\n");
    }
     */
/*
   private void traducirFuncion(FuncionesAST nodo) {
        escribirIndentado( traducirPalabra(nodo.getNombre()));
    }
*/
    private void traducirFuncion(FuncionesAST nodo) {

        escribirIndentado(
                traducirTipoRetorno(nodo)
        );

        escribir(" ");

        escribir(
                traducirPalabra(nodo.getNombre())
        );

        escribir("(");

        boolean primero = true;

        // Parámetros
        for (NodoAST hijo : nodo.getNodosHijos()) {

            if (hijo instanceof ParametrosAST parametro) {

                if (!primero) {
                    escribir(", ");
                }

                traducirParametro(parametro);

                primero = false;
            }
        }

        escribir(") {\n");

        indice++;

        // Contenido de la función
        for (NodoAST hijo : nodo.getNodosHijos()) {

            // El bloque de la función también tiene TipoNodo.FUNCION
            if (hijo.getTipo() == TipoNodo.FUNCION) {
                visitarHijos(hijo);
            }
        }

        indice--;

        escribirLinea("}");
    }
    private void traducirParametro(ParametrosAST parametro) {

        escribir(
                traducirTipo(parametro.getTipoDato())
        );

        escribir(" ");

        escribir(
                traducirPalabra(parametro.getNombre())
        );
    }

    private String traducirTipoRetorno(FuncionesAST nodo) {

        if (nodo.getTipoRetorno() == TipoDato.STRUCTURA) {

            return traducirPalabra(
                    nodo.getNombreTipoRetorno()
            );
        }

        return traducirTipo(nodo.getTipoRetorno());
    }

    private String traducirLlamada(FuncionesAST nodo) {
        return traducirPalabra(nodo.getNombre()) + "(...)";
    }


    private void traducirImprimir(NodoAST nodo) {
        escribirIndentado(DiccionarioPigLatin.traducirFuncionEspecial("imprimir"));
        escribir("; \n");
    }

    private void traducirLeer(NodoAST nodo) {
        escribirIndentado(DiccionarioPigLatin.traducirFuncionEspecial("leer") );
        escribir(";\n");
    }


    private void traducirCondicional(NodoAST nodo) {

        for (NodoAST rama : nodo.getNodosHijos()) {

            switch (rama.getTipo()) {

                case RAMA_SI -> {

                    escribirIndentado(
                            traducirPalabra("si")
                    );

                    escribir(" (");

                    if (!rama.getNodosHijos().isEmpty()) {
                        visitar(rama.getNodosHijos().get(0));
                    }

                    escribir(") {\n");

                    indice++;

                    for (int i = 1;
                         i < rama.getNodosHijos().size();
                         i++) {

                        visitar(
                                rama.getNodosHijos().get(i)
                        );
                    }

                    indice--;

                    escribirLinea("}");
                }

                case RAMA_ALITER_SI -> {

                    escribirIndentado(
                            traducirPalabra("aliter")
                    );

                    escribir(" (");

                    visitar(
                            rama.getNodosHijos().get(0)
                    );

                    escribir(") {\n");

                    indice++;

                    for (int i = 1;
                         i < rama.getNodosHijos().size();
                         i++) {

                        visitar(
                                rama.getNodosHijos().get(i)
                        );
                    }

                    indice--;

                    escribirLinea("}");
                }

                case RAMA_ALITER -> {

                    escribirIndentado(
                            traducirPalabra("aliter")
                    );

                    escribir(" {\n");

                    indice++;

                    visitarHijos(rama);

                    indice--;

                    escribirLinea("}");
                }
            }
        }
    }

    private void traducirCicloDum(NodoAST nodo) {

        escribirIndentado(
                traducirPalabra("dum")
        );

        escribir(" (");

        visitar(nodo.getNodosHijos().get(0));

        escribir(") {\n");

        indice++;

        for (int i = 1;
             i < nodo.getNodosHijos().size();
             i++) {

            visitar(
                    nodo.getNodosHijos().get(i)
            );
        }

        indice--;

        escribirLinea("}");
    }

    private void traducirCicloFacere(NodoAST nodo) {

        escribirIndentado(
                traducirPalabra("facere")
        );

        escribir(" {\n");

        indice++;

        for (int i = 0;
             i < nodo.getNodosHijos().size() - 1;
             i++) {

            visitar(
                    nodo.getNodosHijos().get(i)
            );
        }

        indice--;

        escribirLinea("} ");

        escribir(
                traducirPalabra("dum")
        );

        escribir(" (");

        visitar(
                nodo.getNodosHijos()
                        .get(nodo.getNodosHijos().size() - 1)
        );

        escribir(");\n");
    }

    private void traducirCicloPer(NodoAST nodo) {

        escribirIndentado(
                traducirPalabra("per")
        );

        escribir(" (");

        // Inicialización
        traducirSinSalto(
                nodo.getNodosHijos().get(0)
        );

        escribir("; ");

        // Condición
        visitar(
                nodo.getNodosHijos().get(1)
        );

        escribir("; ");

        // Incremento
        visitar(
                nodo.getNodosHijos().get(2)
        );

        escribir(") {\n");

        indice++;

        for (int i = 3;
             i < nodo.getNodosHijos().size();
             i++) {

            visitar(
                    nodo.getNodosHijos().get(i)
            );
        }

        indice--;

        escribirLinea("}");
    }

    /*
    private String traducirIdentificador(String nombre) {
        if (nombre == null) return "";
        if (DiccionarioPigLatin.esPalabraReservada(nombre)) {
            return ReglasPigLatin.traducirPalabras(nombre);
        }
        return ReglasPigLatin.traducirPalabras(nombre);
    }
     */

    private String traducirPalabra(String texto) {
        if (texto == null) {
            return "";
        }

        return ReglasPigLatin.traducirPalabras(texto);
    }

    private String traducirTipo(TipoDato tipo) {
        if (tipo == null) {
            return "";
        }

        return ReglasPigLatin.traducirPalabras(
                tipo.name().toLowerCase()
        );
    }
    private void escribir(String texto) {
        salida.append(texto);
    }

    private void escribirLinea(String texto) {
        escribirIndentado(texto);
        salida.append("\n");
    }

    private void escribirIndentado(String texto) {
        salida.append("    ".repeat(indice)).append(texto);
    }

    private void traducirSinSalto(NodoAST nodo) {

        if (nodo instanceof VariablesAST variable) {

            escribir(
                    traducirTipo(variable.getTipoDato())
            );

            escribir(" ");

            escribir(
                    traducirPalabra(
                            variable.getNombreVariable()
                    )
            );

            if (!variable.getNodosHijos().isEmpty()) {

                escribir(" = ");

                visitar(
                        variable.getNodosHijos().get(0)
                );
            }
        }
    }

    private void traducirInicializacionStruct(NodoAST nodo) {

        escribir("{ ");

        for (int i = 0; i < nodo.getNodosHijos().size(); i++) {

            if (i > 0) {
                escribir(", ");
            }

            visitar(nodo.getNodosHijos().get(i));
        }

        escribir(" }");
    }

    private void traducirAsignacionStruct(NodoAST nodo) {

        EstructurasAST asignacion = (EstructurasAST) nodo;

        escribir(
                traducirPalabra(asignacion.getNombre())
        );

        escribir(": ");

        if (!asignacion.getNodosHijos().isEmpty()) {
            visitar(asignacion.getNodosHijos().get(0));
        }
    }
}
