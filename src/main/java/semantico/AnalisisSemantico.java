package semantico;

import ast.*;
import enums.TipoDato;
import enums.TipoNodo;
import tabla.simbolos.TablaSimbolos;

import java.util.ArrayList;
import java.util.List;

import static enums.TipoDato.DECIMALIS;


/*FALTA VALIDACION DE CONCATENACIONES POR EL MOMENTO FUE LO QUE NO FUNCIONO, FALTA REVISAR MÁS ERRORES
 * 12-08-2026 2:54 AM
 * */

public class AnalisisSemantico {

    /*TABLA SIMBOLOS*/
    //private TablaSImbolos tablaSImbolos = new TablaSImbolos();
    private List<String> errores = new ArrayList<>();
    private TipoDato tipoRetorno;

    private TablaSimbolos tabla = new TablaSimbolos();

    public List<String> analizar(NodoAST nodoAST) {
        //tablaSImbolos.entrarAmbito();
        //visitar(nodoAST);
        //tablaSImbolos.finalizarAmbito();
        tabla.entrarAmbito();
        visitar(nodoAST);
        tabla.finalizarAmbito();
        return errores;
    }

    private void visitar(NodoAST nodo) {
        switch (nodo.getTipo()) {
            case PROGRAMA, SECCION_VARIABLES, SECCION_MAIN -> visitarHijos(nodo);
            case SECCION_FUNCIONES -> registrarFuncionesYVisitar(nodo);
            case DECLARACION_VARIABLE, DECLARACION_ARREGLO -> visitarDeclaracion((VariablesAST) nodo);
            case ASIGNACION -> visitarAsignacion((AsignacionAST) nodo);
            case CONDICIONAL -> visitarCondicional(nodo);
            case CICLO_DUM, CICLO_FACERE -> visitarCicloConCondicion(nodo);
            case CICLO_PER -> visitarCicloPer(nodo);
            case RETORNO -> visitarReturn(nodo);
            case LLAMADA_FUNCION -> inferirTipo(nodo);
            default -> visitarHijos(nodo);
        }
    }

    private void visitarHijos(NodoAST nodo) {
        for (NodoAST hijo : nodo.getNodosHijos()) visitar(hijo);
    }


    private void visitarDeclaracion(VariablesAST nodoVariable) {
        Simbolo simbolo = new Simbolo(nodoVariable.getNombreVariable(), nodoVariable.getTipoDato(), nodoVariable.isEsArreglo(), nodoVariable.getLinea());
        if (!tabla.declarar(simbolo)) {
            errores.add("Variable '" + nodoVariable.getNombreVariable() + "' ya fue declarada en este ámbito.");
        }
        if (!nodoVariable.getNodosHijos().isEmpty()) {

            NodoAST expresion = nodoVariable.getNodosHijos().get(0);

            TipoDato tipoExpr = inferirTipo(expresion);

            System.out.println("========== DEBUG ==========");
            System.out.println("Variable: " + nodoVariable.getNombreVariable());
            System.out.println("Tipo declarado: " + nodoVariable.getTipoDato());
            System.out.println("Nodo expresión: " + expresion.getTipo());
            System.out.println("Valor expresión: " + expresion.getValor());
            System.out.println("Tipo expresión: " + tipoExpr);
            System.out.println(
                    "¿Compatibles? " +
                            tiposCompatibles(nodoVariable.getTipoDato(), tipoExpr)
            );
            System.out.println("===========================");

            if (!tiposCompatibles(nodoVariable.getTipoDato(), tipoExpr)) {
                errores.add(
                        "No se puede inicializar '" +
                                nodoVariable.getNombreVariable() +
                                "' (tipo " +
                                nodoVariable.getTipoDato() +
                                ") con un valor de tipo " +
                                tipoExpr +
                                "."
                );
            }
        }
    }

    private void visitarAsignacion(AsignacionAST nodo) {
        Simbolo simbolo = tabla.buscar(nodo.getNombre());
        if (simbolo == null) {
            errores.add("Variable '" + nodo.getNombre() + "' no ha sido declarada.");
            return;
        }
        NodoAST expr = nodo.getNodosHijos().get(nodo.getNodosHijos().size() - 1);
        TipoDato tipoExpr = inferirTipo(expr);
        if (!tiposCompatibles(simbolo.getTipo(), tipoExpr)) {
            errores.add("Tipo incompatible al asignar a '" + nodo.getNombre() + "': se esperaba "
                    + simbolo.getTipo() + " y se obtuvo " + tipoExpr + ".");
        }
    }


    /*
    private TipoDato inferirTipo(NodoAST nodo) {
        return switch (nodo.getTipo()) {

            case ENTERO -> TipoDato.NUMERUS;
            case DECIMAL -> TipoDato.DECIMALIS;
            case CADENA -> TipoDato.TEXTUM;
            case CARACTER -> TipoDato.LITTERA;
            case BOOLEANO -> TipoDato.BOOLEANO;


        };
    }
     */

    private TipoDato inferirTipo(NodoAST nodo) {

        return switch (nodo.getTipo()) {

            case ENTERO -> TipoDato.NUMERUS;

            case DECIMAL -> DECIMALIS;

            case CADENA -> TipoDato.TEXTUM;

            case CARACTER -> TipoDato.LITTERA;

            case BOOLEANO -> TipoDato.BOOLEANO;

            case IDENTIFICADOR -> {

                AsignacionAST asignacion = (AsignacionAST) nodo;

                String nombreVariable = asignacion.getNombre();

                Simbolo simbolo = tabla.buscar(nombreVariable);

                if (simbolo == null) {

                    errores.add(
                            "Variable '" + nombreVariable +
                                    "' no ha sido declarada."
                    );

                    yield TipoDato.ERROR;
                }

                yield simbolo.getTipo();
            }

            case OPERACION_BINARIA -> inferirTipoBinaria((AsignacionAST) nodo);

            case OPERACION_UNARIA,
                 INCREMENTO,
                 DECREMENTO -> inferirTipo(nodo.getNodosHijos().get(0));

            case LLAMADA_FUNCION -> inferirTipoLlamada((FuncionesAST) nodo);

            default -> TipoDato.ERROR;
        };
    }

    private TipoDato inferirTipoBinaria(AsignacionAST nodo) {

        String operador = nodo.getOperador();

        TipoDato tipoIzq = inferirTipo(nodo.getNodosHijos().get(0));

        TipoDato tipoDer = inferirTipo(nodo.getNodosHijos().get(1));

        boolean esRelacionalOLogico = List.of("==", "!=", "<", ">", "<=", ">=", "&&", "||").contains(operador);

        if (esRelacionalOLogico) {

            if (!tiposCompatibles(tipoIzq, tipoDer)) {

                errores.add("Operandos de tipos distintos en '" + operador + "': " + tipoIzq + " vs " + tipoDer + ".");
            }

            return TipoDato.BOOLEANO;
        }

        if (operador.equals("+") && (tipoIzq == TipoDato.TEXTUM || tipoDer == TipoDato.TEXTUM)) {
            return TipoDato.TEXTUM;
        }

        if (!esNumerico(tipoIzq) || !esNumerico(tipoDer)) {

            errores.add("El operador '" + operador + "' requiere operandos numéricos (se recibió " + tipoIzq + " y " + tipoDer + ").");

            return TipoDato.ERROR;
        }

        return tipoIzq.getPrioridad() >= tipoDer.getPrioridad() ? tipoIzq : tipoDer;
    }

    private boolean esNumerico(TipoDato tipo) {
        return tipo == TipoDato.NUMERUS || tipo == TipoDato.DECIMALIS;
    }

    private boolean tiposCompatibles(TipoDato esperado, TipoDato obtenido) {
        if (esperado == TipoDato.ERROR || obtenido == TipoDato.ERROR) {
            return false;
        }

        if (esperado == obtenido) {
            return true;
        }

        if (esperado == TipoDato.DECIMALIS && obtenido == TipoDato.NUMERUS) {
            return true;
        }

        return false;
    }

    /*
    private void visitarCondicional(NodoAST nodo) {
        for (NodoAST rama : nodo.getNodosHijos()) {
            List<NodoAST> hijosRama = rama.getNodosHijos();
            int inicioSentencias = 0;
            if (!rama.getTipo().equals("RAMA_ALITER")) {
                TipoDato tipoCondicion = inferirTipo(hijosRama.get(0));
                if (tipoCondicion != TipoDato.BOOLEANO) {
                    errores.add("La condición de '" + rama.getTipo() + "' debe ser booleana (se obtuvo " + tipoCondicion + ").");
                }
                inicioSentencias = 1;
            }
            tabla.entrarAmbito();
            for (int i = inicioSentencias; i < hijosRama.size(); i++) visitar(hijosRama.get(i));
            tabla.finalizarAmbito();
        }
    }
     */

    private void visitarCondicional(NodoAST nodo) {
        for (NodoAST rama : nodo.getNodosHijos()) {
            List<NodoAST> hijosRama = rama.getNodosHijos();
            int inicioSentencias = 0;
            if (rama.getTipo() != TipoNodo.RAMA_ALITER) {
                TipoDato tipoCondicion = inferirTipo(hijosRama.get(0));
                if (tipoCondicion != TipoDato.BOOLEANO) {
                    errores.add("Corrupción de Flujo: la condición debe ser estrictamente booleana (se obtuvo " + tipoCondicion + ").");
                }
                inicioSentencias = 1;
            }
            tabla.entrarAmbito();
            for (int i = inicioSentencias; i < hijosRama.size(); i++) {
                prohibirDeclaracionesDentroDe(hijosRama.get(i));
                visitar(hijosRama.get(i));
            }
            tabla.finalizarAmbito();
        }
    }

    private void visitarCicloConCondicion(NodoAST nodo) {
        boolean esDum = nodo.getTipo() == TipoNodo.CICLO_DUM;
        NodoAST condicion = nodo.getNodosHijos().get(esDum ? 0 : 1);
        TipoDato tipoCondicion = inferirTipo(condicion);
        if (tipoCondicion != TipoDato.BOOLEANO) {
            errores.add("Corrupción de Flujo: la condición del ciclo debe ser booleana (se obtuvo " + tipoCondicion + ").");
        }
        tabla.entrarAmbito();
        for (NodoAST hijo : nodo.getNodosHijos()) {
            if (hijo != condicion) prohibirDeclaracionesDentroDe(hijo);
        }
        visitarHijos(nodo);
        tabla.finalizarAmbito();
    }

    private void visitarCicloPer(NodoAST nodo) {
        tabla.entrarAmbito();
        List<NodoAST> hijos = nodo.getNodosHijos();
        visitar(hijos.get(0));
        TipoDato tipoCondicion = inferirTipo(hijos.get(1));
        if (tipoCondicion != TipoDato.BOOLEANO) {
            errores.add("Corrupción de Flujo: la condición del 'per' debe ser booleana (se obtuvo " + tipoCondicion + ").");
        }
        inferirTipo(hijos.get(2));
        for (int i = 3; i < hijos.size(); i++) {
            prohibirDeclaracionesDentroDe(hijos.get(i));
            visitar(hijos.get(i));
        }
        tabla.finalizarAmbito();
    }

    /*
    private void visitarCicloConCondicion(NodoAST nodo) {
        boolean esDum = nodo.getTipo().equals(TipoNodo.CICLO_DUM);
        NodoAST condicion = nodo.getNodosHijos().get(esDum ? 0 : 1);
        TipoDato tipoCondicion = inferirTipo(condicion);
        if (tipoCondicion != TipoDato.BOOLEANO) {
            errores.add("La condición del ciclo debe ser booleana (se obtuvo " + tipoCondicion + ").");
        }
        tabla.entrarAmbito();
        visitarHijos(nodo);
        tabla.finalizarAmbito();
    }


    private void visitarCicloPer(NodoAST nodo) {
        tabla.entrarAmbito();
        List<NodoAST> hijos = nodo.getNodosHijos();
        visitar(hijos.get(0));
        TipoDato tipoCondicion = inferirTipo(hijos.get(1));
        if (tipoCondicion != TipoDato.BOOLEANO) {
            errores.add("La condición del 'per' debe ser booleana (se obtuvo " + tipoCondicion + ")");
        }
        inferirTipo(hijos.get(2));
        for (int i = 3; i < hijos.size(); i++) visitar(hijos.get(i));
        tabla.finalizarAmbito();
    }
     */

    private void registrarFuncionesYVisitar(
            NodoAST seccionFunciones) {

        for (NodoAST funcionNodo : seccionFunciones.getNodosHijos()) {
            FuncionesAST funcionAST = (FuncionesAST) funcionNodo;
            List<TipoDato> tiposParametros = new ArrayList<>();

            for (NodoAST hijo : funcionAST.getNodosHijos()) {

                if (hijo.getTipo() == TipoNodo.PARAMETRO) {

                    ParametrosAST parametro = (ParametrosAST) hijo;

                    tiposParametros.add(parametro.getTipoDato());
                }
            }

            if (!tabla.declaraFuncion(new TipoFuncion(funcionAST.getNombre(), funcionAST.getTipoRetorno(), tiposParametros))) {

                errores.add("Función '" + funcionAST.getNombre() + "' ya fue declarada");
            }
        }

        for (NodoAST funcionNodo : seccionFunciones.getNodosHijos()) {

            visitarFuncion((FuncionesAST) funcionNodo);
        }
    }

    private void visitarFuncion(FuncionesAST nodo) {
        tabla.entrarAmbito();
        List<NodoAST> hijos = nodo.getNodosHijos();
        int i = 0;
        while (i < hijos.size() && hijos.get(i).getTipo() == TipoNodo.PARAMETRO) {
            ParametrosAST parametro = (ParametrosAST) hijos.get(i);
            if (!tabla.declarar(new Simbolo(parametro.getNombre(), parametro.getTipoDato(), false, parametro.getLinea()))) {
                errores.add("Parámetro duplicado '" + parametro.getNombre() + "' en función '" + nodo.getNombre() + "'.");
            }
            i++;
        }

        TipoDato tipoRetornoAnterior = tipoRetorno;
        tipoRetorno = nodo.getTipoRetorno();

        NodoAST cuerpo = hijos.get(i);
        visitar(cuerpo);

        List<NodoAST> sentenciasReales = cuerpo.getNodosHijos().stream()
                .filter(n -> n.getTipo() != TipoNodo.SECCION_VARIABLES)
                .toList();
        boolean siempreRetorna = analizarBloque(sentenciasReales);

        if (tipoRetorno != null && !siempreRetorna) {
            errores.add("La función '" + nodo.getNombre() + "' no siempre retorna un valor en todos los caminos posibles.");
        }

        tipoRetorno = tipoRetornoAnterior;
        tabla.finalizarAmbito();
    }
    /*
    private void visitarFuncion(FuncionesAST nodo) {
        tabla.entrarAmbito();
        List<NodoAST> hijos = nodo.getNodosHijos();
        int i = 0;
        while (i < hijos.size() && hijos.get(i).getTipo() == TipoNodo.PARAMETRO) {
            ParametrosAST parametro = (ParametrosAST) hijos.get(i);
            if (!tabla.declarar(new Simbolo(parametro.getNombre(), parametro.getTipoDato(), false, parametro.getLinea()))) {
                errores.add("Parámetro duplicado '" + parametro.getNombre() + "' en función '" + nodo.getNombre() + "'.");
            }
            i++;
        }
        TipoDato tipoRetornoAnterior = tipoRetorno;
        tipoRetorno = nodo.getTipoRetorno();
        visitar(hijos.get(i));
        tipoRetorno = tipoRetornoAnterior;
        tabla.finalizarAmbito();
    }
     */

    private void visitarReturn(NodoAST nodo) {
        TipoDato tipoExpr = inferirTipo(nodo.getNodosHijos().get(0));
        if (tipoRetorno == null) {
            errores.add("'reddere' usado dentro de una función sin tipo de retorno (actio).");
        } else if (!tiposCompatibles(tipoRetorno, tipoExpr)) {
            errores.add("Se retorna " + tipoExpr + " pero la función espera " + tipoRetorno + ".");
        }
    }

    private TipoDato inferirTipoLlamada(FuncionesAST nodo) {

        TipoFuncion info = tabla.buscaFuncion(nodo.getNombre());

        if (info == null) {

            errores.add("Función '" + nodo.getNombre() + "' no ha sido declarada");

            return TipoDato.ERROR;
        }

        List<NodoAST> argumentos = nodo.getNodosHijos();

        if (argumentos.size() != info.getTiposParametros().size()) {

            errores.add("'" + nodo.getNombre() + "' espera " +
                    info.getTiposParametros().size() +
                    " argumento(s), se recibieron " +
                    argumentos.size() +
                    "."
            );

        } else {

            for (int i = 0; i < argumentos.size(); i++) {

                TipoDato tipoArg = inferirTipo(argumentos.get(i));

                TipoDato tipoEsperado = info.getTiposParametros().get(i);

                if (!tiposCompatibles(tipoEsperado, tipoArg)) {

                    errores.add("Argumento " + (i + 1) + " de '" + nodo.getNombre() + "': se esperaba " + tipoEsperado + ", se obtuvo " + tipoArg + ".");
                }
            }
        }

        TipoDato tipoRetorno = info.getTipoRetorno();

        return tipoRetorno != null ? tipoRetorno : TipoDato.VOID;
    }

    private void prohibirDeclaracionesDentroDe(NodoAST nodo) {
        if (nodo.getTipo() == TipoNodo.DECLARACION_VARIABLE || nodo.getTipo() == TipoNodo.DECLARACION_ARREGLO) {
            errores.add("No se pueden declarar variables dentro de estructuras de control (línea "
                    + nodo.getLinea() + "). Las variables solo se declaran al inicio de la función.");
        }
        for (NodoAST hijo : nodo.getNodosHijos()) {
            prohibirDeclaracionesDentroDe(hijo);
        }
    }

    private boolean analizarBloque(List<NodoAST> sentencias) {
        boolean bloqueSiempreRetorna = false;

        for (NodoAST actual : sentencias) {
            if (bloqueSiempreRetorna) {
                errores.add("Código inalcanzable: ya se garantizó un valor de retorno antes de esta instrucción (línea "
                        + actual.getLinea() + ").");
                break;
            }

            switch (actual.getTipo()) {
                case RETORNO -> bloqueSiempreRetorna = true;
                case CONDICIONAL -> {
                    if (todasLasRamasRetornan(actual)) {
                        bloqueSiempreRetorna = true;
                    }
                }
                case CICLO_FACERE -> {
                    List<NodoAST> hijos = actual.getNodosHijos();
                    List<NodoAST> cuerpo = hijos.subList(0, hijos.size() - 1);
                    if (analizarBloque(cuerpo)) {
                        bloqueSiempreRetorna = true;
                    }
                }
                default -> {
                }
            }
        }
        return bloqueSiempreRetorna;
    }

    private boolean todasLasRamasRetornan(NodoAST condicional) {
        boolean tieneRamaAliterFinal = false;

        for (NodoAST rama : condicional.getNodosHijos()) {
            List<NodoAST> hijosRama = rama.getNodosHijos();
            List<NodoAST> sentenciasRama = (rama.getTipo() == TipoNodo.RAMA_ALITER)
                    ? hijosRama
                    : hijosRama.subList(1, hijosRama.size());

            if (rama.getTipo() == TipoNodo.RAMA_ALITER) {
                tieneRamaAliterFinal = true;
            }
            if (!analizarBloque(sentenciasRama)) {
                return false;
            }
        }
        return tieneRamaAliterFinal;
    }

    public TablaSimbolos getTablaSimbolos() {
        return tabla;
    }

}
