package semantico;

import ast.*;
import enums.TipoDato;
import enums.TipoNodo;
import estructuras.TablaHash;
import tabla.simbolos.TablaSimbolos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static enums.TipoDato.DECIMALIS;

public class AnalisisSemantico {

    private List<String> errores = new ArrayList<>();
    private TipoDato tipoRetorno;
    private String nombreTipoRetorno;
    private TablaSimbolos tabla = new TablaSimbolos();


    private final Map<String, DefinicionStruct> structs = new HashMap<>();

    public List<String> analizar(NodoAST nodoAST) {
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
            case DECLARACION_STRUCT -> registrarStruct((EstructurasAST) nodo);
            case ASIGNACION -> visitarAsignacion((AsignacionAST) nodo);
            case CONDICIONAL -> visitarCondicional(nodo);
            case CICLO_DUM, CICLO_FACERE -> visitarCicloConCondicion(nodo);
            case CICLO_PER -> visitarCicloPer(nodo);
            case RETORNO -> visitarReturn(nodo);
            case LLAMADA_FUNCION -> inferirTipo(nodo);
            case IMPRIMIR -> visitarImprimir(nodo);
            case LEER -> visitarLeer(nodo);
            case INCREMENTO, DECREMENTO -> visitarIncrementoDecremento(nodo);
            default -> visitarHijos(nodo);
        }
    }

    private void visitarHijos(NodoAST nodo) {
        for (NodoAST hijo : nodo.getNodosHijos()) visitar(hijo);
    }


    private void visitarDeclaracion(VariablesAST nodoVariable) {
        Simbolo simbolo = new Simbolo(nodoVariable.getNombreVariable(), nodoVariable.getTipoDato(), nodoVariable.isEsArreglo(), nodoVariable.getLinea());
        if (nodoVariable.getTipoDato() == TipoDato.STRUCTURA) {
            simbolo.setNombreTipoStruct(nodoVariable.getNombreTipoStruct());
        }
        if (!tabla.declarar(simbolo)) {
            agregarError("Variable '" + nodoVariable.getNombreVariable() + "' ya fue declarada en este ámbito.", nodoVariable);
            return;
        }

        if (nodoVariable.isEsArreglo()) {
            simbolo.setSizeArreglo(nodoVariable.getSize());
            visitarInicializacionArreglo(nodoVariable, simbolo);
            return;
        }

        if (nodoVariable.getNodosHijos().isEmpty()) {
            return;
        }

        NodoAST expresion = nodoVariable.getNodosHijos().get(0);

        if (nodoVariable.getTipoDato() == TipoDato.STRUCTURA) {
            if (expresion.getTipo() == TipoNodo.INICIALIZACION_STRUCT) {
                validarInicializacionStruct(nodoVariable.getNombreVariable(), nodoVariable.getNombreTipoStruct(), expresion);
            } else {
                TipoDato tipoObtenido = inferirTipo(expresion);
                String structObtenido = nombreStructResultante;
                if (tipoObtenido != TipoDato.STRUCTURA || structObtenido == null
                        || !structObtenido.equals(nodoVariable.getNombreTipoStruct())) {
                    agregarError("No se puede inicializar '" + nodoVariable.getNombreVariable() + "' (tipo " +
                            nodoVariable.getNombreTipoStruct() + ") con un valor de tipo " +
                            (structObtenido != null ? structObtenido : tipoObtenido) + ".", expresion);
                }
            }
            return;
        }

        TipoDato tipoExpr = inferirTipo(expresion);
        if (!tiposCompatibles(nodoVariable.getTipoDato(), tipoExpr)) {
            agregarError("No se puede inicializar '" + nodoVariable.getNombreVariable() +
                    "' (tipo " + nodoVariable.getTipoDato() + ") con un valor de tipo " + tipoExpr + ".", expresion);
        }
    }

    private void visitarInicializacionArreglo(VariablesAST nodoArreglo, Simbolo simbolo) {
        List<NodoAST> valores = nodoArreglo.getNodosHijos();
        if (valores.isEmpty()) return;

        Integer tamanioDeclarado = nodoArreglo.getSize();
        if (tamanioDeclarado != null && valores.size() != tamanioDeclarado) {
            agregarError("El arreglo '" + nodoArreglo.getNombreVariable() + "' se declaró con tamaño " +
                    tamanioDeclarado + " pero recibió " + valores.size() + " valor(es)", nodoArreglo);
        }

        for (NodoAST valor : valores) {
            if (esNumeroLiteralNegativo(valor)) {
                agregarError("El arreglo '" + nodoArreglo.getNombreVariable() +
                        "' no puede contener valores negativos (línea " + valor.getLinea() + ")", nodoArreglo);
                continue;
            }
            if (nodoArreglo.getTipoDato() == TipoDato.STRUCTURA) {
                validarInicializacionStruct(nodoArreglo.getNombreVariable(), nodoArreglo.getNombreTipoStruct(), valor);
            } else {
                TipoDato tipoValor = inferirTipo(valor);
                if (!tiposCompatibles(nodoArreglo.getTipoDato(), tipoValor)) {
                    agregarError("Elemento de '" + nodoArreglo.getNombreVariable() + "' (tipo " +
                            nodoArreglo.getTipoDato() + ") recibió un valor de tipo " + tipoValor + ".", nodoArreglo);
                }
            }
        }
    }


    private boolean esNumeroLiteralNegativo(NodoAST nodo) {
        if (nodo.getTipo() == TipoNodo.OPERACION_UNARIA && "-".equals(nodo.getValor())) {
            NodoAST operando = nodo.getNodosHijos().get(0);
            return operando.getTipo() == TipoNodo.ENTERO || operando.getTipo() == TipoNodo.DECIMAL;
        }
        return false;
    }


    private void registrarStruct(EstructurasAST nodo) {

        String nombreStruct = nodo.getNombre();

        if (structs.containsKey(nombreStruct)) {
            agregarError("La estructura '" + nombreStruct + "' ya fue declarada", nodo);
            return;
        }

        DefinicionStruct def =
                new DefinicionStruct(nombreStruct);

        for (NodoAST campo : nodo.getNodosHijos()) {

            ParametrosAST campoAST =
                    (ParametrosAST) campo;

            def.agregarCampo(
                    campoAST.getNombre(),
                    campoAST.getTipoDato(),
                    campoAST.getNombreTipoStruct()
            );
        }

        structs.put(nombreStruct, def);
    }

    private void validarInicializacionStruct(String nombreVariable, String nombreStruct, NodoAST literal) {
        DefinicionStruct def = structs.get(nombreStruct);
        if (def == null) {
            agregarError("Tipo de estructura '" + nombreStruct + "' no existe (usado en '" + nombreVariable + "')", literal);
            return;
        }
        if (literal.getTipo() != TipoNodo.INICIALIZACION_STRUCT) {
            agregarError("Se esperaba un literal de '" + nombreStruct + "' para inicializar '" + nombreVariable, literal);
            return;
        }
        for (NodoAST hijoCampo : literal.getNodosHijos()) {
            EstructurasAST asignacionCampo = (EstructurasAST) hijoCampo;
            String nombreCampo = asignacionCampo.getNombre();

            TipoDato tipoDeclaradoCampo = def.getTipoCampo(nombreCampo);
            if (tipoDeclaradoCampo == null) {
                agregarError("La estructura '" + nombreStruct + "' no tiene el campo '" + nombreCampo, literal);
                continue;
            }
            NodoAST valorCampo = asignacionCampo.getNodosHijos().get(0);
            TipoDato tipoValor = tipoDeclaradoCampo == TipoDato.STRUCTURA
                    ? TipoDato.STRUCTURA
                    : inferirTipo(valorCampo);
            if (tipoDeclaradoCampo != TipoDato.STRUCTURA && !tiposCompatibles(tipoDeclaradoCampo, tipoValor)) {
                agregarError("Campo '" + nombreCampo + "' de '" + nombreStruct + "' espera " +
                        tipoDeclaradoCampo + " pero recibió " + tipoValor, literal);
            }
        }
        for (String campoObligatorio : def.getNombresCampos()) {
            boolean presente = literal.getNodosHijos().stream()
                    .anyMatch(c -> campoObligatorio.equals(((EstructurasAST) c).getNombre()));
            if (!presente) {
                agregarError("Falta el campo '" + campoObligatorio + "' al inicializar '" + nombreVariable + "' (" + nombreStruct + ")", literal);
            }
        }
    }



    private void visitarAsignacion(AsignacionAST nodo) {

        Simbolo simbolo = tabla.buscar(nodo.getNombre());

        if (simbolo == null) {
            agregarError("Variable '" + nodo.getNombre() + "' no ha sido declarada", nodo);
            return;
        }

        if (simbolo.isArreglo()) {

            for (NodoAST hijo : nodo.getNodosHijos()) {

                if (hijo.getTipo() == TipoNodo.ACCESO_ARREGLO) {

                    if (hijo.getNodosHijos().isEmpty()) {
                        agregarError("El arreglo '" + nodo.getNombre() + "' requiere un índice.", hijo);
                        continue;
                    }

                    NodoAST indice = hijo.getNodosHijos().get(0);

                    validarIndiceArreglo(nodo.getNombre(), simbolo.getSizeArreglo(), indice);
                }
            }
        }

        if (nodo.getNodosHijos().isEmpty()) {
            return;
        }

        NodoAST expr = nodo.getNodosHijos().get(nodo.getNodosHijos().size() - 1);

        TipoDato tipoExpr = inferirTipo(expr);

        boolean esAsignacionAArreglo = nodo.getNodosHijos().stream().anyMatch(h -> h.getTipo() == TipoNodo.ACCESO_ARREGLO);

        if (esAsignacionAArreglo) {

            if (!tiposCompatibles(simbolo.getTipo(), tipoExpr)) {
                agregarError("Tipo incompatible al asignar al elemento de '" + nodo.getNombre() + "': se esperaba " + simbolo.getTipo() +
                                " y se obtuvo " + tipoExpr, expr);
            }

            return;
        }

        if (!tiposCompatibles(simbolo.getTipo(), tipoExpr)) {

            agregarError(
                    "Tipo incompatible al asignar a '" + nodo.getNombre() + "': se esperaba " + simbolo.getTipo() +
                            " y se obtuvo " + tipoExpr, nodo);
        }
    }



    private void visitarImprimir(NodoAST nodo) {
        for (NodoAST expr : nodo.getNodosHijos()) {
            TipoDato tipo = inferirTipo(expr);
            if (tipo == TipoDato.VOID) {
                agregarError("No se puede imprimir el resultado de una función sin retorno (línea " + expr.getLinea() + ")", nodo);
            } else if (tipo == TipoDato.STRUCTURA) {
                agregarError("No se puede imprimir una estructura completa directamente (línea " + expr.getLinea() + "); imprime sus campos", nodo);
            }
        }
    }

    private void visitarLeer(NodoAST nodo) {
        if (nodo.getNodosHijos().isEmpty()) return;
        NodoAST destino = nodo.getNodosHijos().get(0);

        TipoDato tipo = inferirTipo(destino);
        if (tipo == TipoDato.ERROR) {
            agregarError("Destino de lectura inválido (línea " + nodo.getLinea() + ")", nodo);
        } else if (tipo == TipoDato.STRUCTURA) {
            agregarError("No se puede leer directamente sobre una estructura completa (línea " + nodo.getLinea() + ")", nodo);
        }
    }


    private void visitarIncrementoDecremento(NodoAST nodo) {
        TipoDato tipo = inferirTipo(nodo.getNodosHijos().get(0));
        if (!esNumerico(tipo)) {
            agregarError("'++'/'--' requiere una variable numérica (línea " + nodo.getLinea() + ", se obtuvo " + tipo + ")", nodo);
        }
    }


    private TipoDato inferirTipo(NodoAST nodo) {
        return switch (nodo.getTipo()) {
            case ENTERO -> TipoDato.NUMERUS;
            case DECIMAL -> DECIMALIS;
            case CADENA -> TipoDato.TEXTUM;
            case CARACTER -> TipoDato.LITTERA;
            case BOOLEANO -> TipoDato.BOOLEANO;

            case IDENTIFICADOR -> {
                AsignacionAST ref = (AsignacionAST) nodo;
                Simbolo simbolo = tabla.buscar(ref.getNombre());
                if (simbolo == null) {
                    agregarError("Variable '" + ref.getNombre() + "' no ha sido declarada", nodo);
                    nombreStructResultante = null;
                    yield TipoDato.ERROR;
                }

                if (nodo.getNodosHijos().isEmpty()) {
                    nombreStructResultante = simbolo.getNombreTipoStruct();
                    yield simbolo.getTipo();
                }

                boolean tieneAccesoArreglo = nodo.getNodosHijos().stream().anyMatch( h -> h.getTipo() == TipoNodo.ACCESO_ARREGLO);
                if (simbolo.isArreglo() && tieneAccesoArreglo) {
                    validarAccesoArreglo(nodo, simbolo);

                    nombreStructResultante = simbolo.getNombreTipoStruct();
                    yield simbolo.getTipo();
                }

                List<String> campos = new ArrayList<>();
                for (NodoAST acceso : nodo.getNodosHijos()) {
                    if (acceso instanceof AsignacionAST accesoAST && accesoAST.getNombre() != null) {
                        campos.add(accesoAST.getNombre());
                    }
                }
                yield resolverAccesoStruct(nodo, ref.getNombre(), campos);
            }

            case OPERACION_BINARIA -> inferirTipoBinaria((AsignacionAST) nodo);

            case OPERACION_UNARIA -> inferirTipoUnaria(nodo);

            case INCREMENTO, DECREMENTO -> {
                TipoDato t = inferirTipo(nodo.getNodosHijos().get(0));
                if (!esNumerico(t)) {
                    agregarError("'++'/'--' requiere un operando numérico (línea " + nodo.getLinea() + ", se obtuvo " + t + ")", nodo);
                    yield TipoDato.ERROR;
                }
                yield t;
            }

            case LLAMADA_FUNCION -> inferirTipoLlamada((FuncionesAST) nodo);

            default -> TipoDato.ERROR;
        };
    }

    private TipoDato inferirTipoUnaria(NodoAST nodo) {
        String operador = nodo.getValor();
        TipoDato tipoOperando = inferirTipo(nodo.getNodosHijos().get(0));

        if ("non".equals(operador)) {
            if (tipoOperando != TipoDato.BOOLEANO) {
                agregarError("'non' requiere un operando booleano (línea " + nodo.getLinea() + ", se obtuvo " + tipoOperando + ")", nodo);
                return TipoDato.ERROR;
            }
            return TipoDato.BOOLEANO;
        }

        if (!esNumerico(tipoOperando)) {
            agregarError("El signo '-' requiere un operando numérico (línea " + nodo.getLinea() + ", se obtuvo " + tipoOperando + ")", nodo);
            return TipoDato.ERROR;
        }
        return tipoOperando;
    }

    private TipoDato inferirTipoBinaria(AsignacionAST nodo) {
        String operador = nodo.getOperador();
        TipoDato tipoIzq = inferirTipo(nodo.getNodosHijos().get(0));
        TipoDato tipoDer = inferirTipo(nodo.getNodosHijos().get(1));

        boolean esRelacionalOLogico = List.of("==", "!=", "<", ">", "<=", ">=", "&&", "||").contains(operador);
        if (esRelacionalOLogico) {
            if (!tiposCompatibles(tipoIzq, tipoDer)) {
                agregarError("Operandos de tipos distintos en '" + operador + "': " + tipoIzq + " vs " + tipoDer, nodo);
            }
            return TipoDato.BOOLEANO;
        }

        if (operador.equals("+") && (tipoIzq == TipoDato.TEXTUM || tipoDer == TipoDato.TEXTUM)) {
            return TipoDato.TEXTUM;
        }

        if (!esNumerico(tipoIzq) || !esNumerico(tipoDer)) {
            agregarError("El operador '" + operador + "' requiere operandos numéricos (se recibió " + tipoIzq + " y " + tipoDer + ")", nodo);
            return TipoDato.ERROR;
        }

        return tipoIzq.getPrioridad() >= tipoDer.getPrioridad() ? tipoIzq : tipoDer;
    }

    private boolean esNumerico(TipoDato tipo) {
        return tipo == TipoDato.NUMERUS || tipo == TipoDato.DECIMALIS;
    }

    private boolean tiposCompatibles(TipoDato esperado, TipoDato obtenido) {
        if (esperado == TipoDato.ERROR || obtenido == TipoDato.ERROR) return false;
        if (esperado == obtenido) return true;
        if (esperado == TipoDato.DECIMALIS && obtenido == TipoDato.NUMERUS) return true;
        return false;
    }


    private void visitarCondicional(NodoAST nodo) {
        for (NodoAST rama : nodo.getNodosHijos()) {
            List<NodoAST> hijosRama = rama.getNodosHijos();
            int inicioSentencias = 0;
            if (rama.getTipo() != TipoNodo.RAMA_ALITER) {
                TipoDato tipoCondicion = inferirTipo(hijosRama.get(0));
                if (tipoCondicion != TipoDato.BOOLEANO) {
                    agregarError("La condición debe ser booleana (se obtuvo " + tipoCondicion + ")", nodo);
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
            agregarError("La condición del ciclo debe ser booleana (se obtuvo " + tipoCondicion + ")", nodo);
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
            agregarError("La condición del 'per' debe ser booleana (se obtuvo " + tipoCondicion + ")", nodo);
        }
        inferirTipo(hijos.get(2));
        for (int i = 3; i < hijos.size(); i++) {
            prohibirDeclaracionesDentroDe(hijos.get(i));
            visitar(hijos.get(i));
        }
        tabla.finalizarAmbito();
    }


    private void registrarFuncionesYVisitar(NodoAST seccionFunciones) {
        for (NodoAST funcionNodo : seccionFunciones.getNodosHijos()) {
            FuncionesAST funcionAST = (FuncionesAST) funcionNodo;
            List<TipoDato> tiposParametros = new ArrayList<>();
            for (NodoAST hijo : funcionAST.getNodosHijos()) {
                if (hijo.getTipo() == TipoNodo.PARAMETRO) {
                    ParametrosAST parametro = (ParametrosAST) hijo;
                    tiposParametros.add(parametro.getTipoDato());
                }
            }
            if (!tabla.declaraFuncion(new TipoFuncion(funcionAST.getNombre(), funcionAST.getTipoRetorno(), funcionAST.getNombreTipoRetorno(),tiposParametros))) {
                agregarError("Función '" + funcionAST.getNombre() + "' ya fue declarada", seccionFunciones);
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
            Simbolo simboloParametro = new Simbolo(parametro.getNombre(), parametro.getTipoDato(), false, parametro.getLinea());
            if (parametro.getTipoDato() == TipoDato.STRUCTURA) {
                simboloParametro.setNombreTipoStruct(parametro.getNombreTipoStruct());
            }
            if (!tabla.declarar(simboloParametro)) {
                agregarError("Parámetro duplicado '" + parametro.getNombre() + "' en función '" + nodo.getNombre() + "'", nodo);
            }
            i++;
        }

        TipoDato tipoRetornoAnterior = tipoRetorno;
        String nombreTipoRetornoAnterior = nombreTipoRetorno;

        tipoRetorno = nodo.getTipoRetorno();
        nombreTipoRetorno = nodo.getNombreTipoRetorno();

        NodoAST cuerpo = hijos.get(i);
        visitar(cuerpo);

        List<NodoAST> sentenciasReales = cuerpo.getNodosHijos().stream()
                .filter(n -> n.getTipo() != TipoNodo.SECCION_VARIABLES)
                .toList();
        boolean siempreRetorna = analizarBloque(sentenciasReales);

        boolean requiereRetorno = tipoRetorno != null && tipoRetorno != TipoDato.VOID;
        if (requiereRetorno && !siempreRetorna) {
            agregarError("La función '" + nodo.getNombre() + "' no siempre retorna un valor en todos los caminos posibles", nodo);
        }

        tipoRetorno = tipoRetornoAnterior;
        nombreTipoRetorno = nombreTipoRetornoAnterior;
        tabla.finalizarAmbito();
    }

    /*
    private void visitarReturn(NodoAST nodo) {
        NodoAST expr = nodo.getNodosHijos().get(0);
        if (tipoRetorno == null) {
            agregarError("'reddere' usado dentro de una función sin tipo de retorno (actio).", nodo);
            return;
        }
        if (tipoRetorno == TipoDato.STRUCTURA) {
            return;
        }
        TipoDato tipoExpr = inferirTipo(expr);
        if (!tiposCompatibles(tipoRetorno, tipoExpr)) {
            agregarError("Se retorna " + tipoExpr + " pero la función espera " + tipoRetorno, nodo);
        }
    }
     */

    private void visitarReturn(NodoAST nodo) {

        if (nodo.getNodosHijos().isEmpty()) {
            agregarError("La sentencia 'reddere' debe retornar un valor.", nodo);
            return;
        }

        NodoAST expr = nodo.getNodosHijos().get(0);

        if (tipoRetorno == null) {
            agregarError("'reddere' usado dentro de una función sin tipo de retorno (actio).", nodo);
            return;
        }


        if (tipoRetorno == TipoDato.STRUCTURA) {

            if (nombreTipoRetorno == null) {
                agregarError("No se pudo determinar la estructura que debe retornar la función.", nodo);
                return;
            }

            if (expr.getTipo() != TipoNodo.INICIALIZACION_STRUCT) {

                agregarError("La función debe retornar una estructura de tipo '" + nombreTipoRetorno + "'.", expr);

                return;
            }

            validarInicializacionStruct("retorno", nombreTipoRetorno, expr);

            return;
        }


        TipoDato tipoExpr = inferirTipo(expr);

        if (!tiposCompatibles(tipoRetorno, tipoExpr)) {

            agregarError("Se retorna " + tipoExpr + " pero la función espera " + tipoRetorno, expr);
        }
    }
    private TipoDato inferirTipoLlamada(FuncionesAST nodo) {
        TipoFuncion info = tabla.buscaFuncion(nodo.getNombre());
        if (info == null) {
            agregarError("Función '" + nodo.getNombre() + "' no ha sido declarada", nodo);
            return TipoDato.ERROR;
        }

        List<NodoAST> argumentos = nodo.getNodosHijos();
        if (argumentos.size() != info.getTiposParametros().size()) {
            agregarError("'" + nodo.getNombre() + "' espera " + info.getTiposParametros().size() +
                    " argumento(s), se recibieron " + argumentos.size(), nodo);
        } else {
            for (int i = 0; i < argumentos.size(); i++) {
                TipoDato tipoArg = inferirTipo(argumentos.get(i));
                TipoDato tipoEsperado = info.getTiposParametros().get(i);
                if (tipoEsperado != TipoDato.STRUCTURA && !tiposCompatibles(tipoEsperado, tipoArg)) {
                    agregarError("Argumento " + (i + 1) + " de '" + nodo.getNombre() + "': se esperaba " + tipoEsperado + ", se obtuvo " + tipoArg, nodo);
                }
            }
        }

        TipoDato retorno = info.getTipoRetorno();
        return retorno != null ? retorno : TipoDato.VOID;
    }


    private void prohibirDeclaracionesDentroDe(NodoAST nodo) {
        if (nodo.getTipo() == TipoNodo.DECLARACION_VARIABLE || nodo.getTipo() == TipoNodo.DECLARACION_ARREGLO) {
            agregarError("No se pueden declarar variables dentro de estructuras de control (línea "
                    + nodo.getLinea() + "). Las variables solo se declaran al inicio de la función", nodo);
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
                        + actual.getLinea() + ")");
                break;
            }
            switch (actual.getTipo()) {
                case RETORNO -> bloqueSiempreRetorna = true;
                case CONDICIONAL -> {
                    if (todasLasRamasRetornan(actual)) bloqueSiempreRetorna = true;
                }
                case CICLO_FACERE -> {
                    List<NodoAST> hijos = actual.getNodosHijos();
                    List<NodoAST> cuerpo = hijos.subList(0, hijos.size() - 1);
                    if (analizarBloque(cuerpo)) bloqueSiempreRetorna = true;
                }
                default -> { }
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
            if (rama.getTipo() == TipoNodo.RAMA_ALITER) tieneRamaAliterFinal = true;
            if (!analizarBloque(sentenciasRama)) return false;
        }
        return tieneRamaAliterFinal;
    }

    public TablaSimbolos getTablaSimbolos() {
        return tabla;
    }

    public Map<String, DefinicionStruct> getEstructuras() {
        return structs;
    }
    public static class DefinicionStruct {

        private final String nombre;
        private final Map<String, TipoDato> tiposCampos = new java.util.LinkedHashMap<>();
        private final Map<String, String> structsCampos = new java.util.LinkedHashMap<>();

        DefinicionStruct(String nombre) {
            this.nombre = nombre;
        }

        public String getNombre() {
            return nombre;
        }

        void agregarCampo(String nombreCampo, TipoDato tipo, String nombreStruct) {
            tiposCampos.put(nombreCampo, tipo);
            if (tipo == TipoDato.STRUCTURA && nombreStruct != null) {
                structsCampos.put(nombreCampo, nombreStruct);
            }
        }

        TipoDato getTipoCampo(String nombreCampo) {
            return tiposCampos.get(nombreCampo);
        }

        String getNombreStructCampo(String nombreCampo) {
            return structsCampos.get(nombreCampo);
        }

        java.util.Set<String> getNombresCampos() {
            return tiposCampos.keySet();
        }

        public List<CampoStruct> getCampos() {
            List<CampoStruct> resultado = new ArrayList<>();
            for (String nombreCampo : tiposCampos.keySet()) {
                resultado.add(new CampoStruct(nombreCampo, tiposCampos.get(nombreCampo), structsCampos.get(nombreCampo)));
            }
            return resultado;
        }
    }

    public record CampoStruct(String nombre, TipoDato tipo, String nombreTipoStruct) {}

    private void agregarError(String mensaje, NodoAST nodo) {
        if (nodo == null) {
            errores.add("Error semántico: " + mensaje);
            return;
        }

        errores.add("Error semántico en línea " + nodo.getLinea() + ", columna " + nodo.getColumna() + ": " + mensaje);
    }

    private void agregarError(String mensaje, int linea, int columna) {
        errores.add(
                "Error semántico en línea " + linea +
                        ", columna " + columna +
                        ": " + mensaje
        );
    }

    private String nombreStructResultante;

    private TipoDato resolverAccesoStruct(NodoAST nodo, String nombreBase, List<String> campos) {
        Simbolo simbolo = tabla.buscar(nombreBase);
        if (simbolo == null) {
            agregarError("Variable '" + nombreBase + "' no ha sido declarada", nodo);
            nombreStructResultante = null;
            return TipoDato.ERROR;
        }

        TipoDato tipoActual = simbolo.getTipo();
        String nombreStructActual = simbolo.getNombreTipoStruct();

        for (String campo : campos) {
            if (tipoActual != TipoDato.STRUCTURA) {
                agregarError("El tipo '" + tipoActual + "' no tiene propiedades", nodo);
                nombreStructResultante = null;
                return TipoDato.ERROR;
            }
            if (nombreStructActual == null) {
                agregarError("No se pudo determinar la estructura asociada", nodo);
                nombreStructResultante = null;
                return TipoDato.ERROR;
            }
            DefinicionStruct def = structs.get(nombreStructActual);
            if (def == null) {
                agregarError("La estructura '" + nombreStructActual + "' no existe", nodo);
                nombreStructResultante = null;
                return TipoDato.ERROR;
            }
            TipoDato tipoCampo = def.getTipoCampo(campo);
            if (tipoCampo == null) {
                agregarError("La estructura '" + nombreStructActual + "' no tiene el campo '" + campo + "'", nodo);
                nombreStructResultante = null;
                return TipoDato.ERROR;
            }
            tipoActual = tipoCampo;
            nombreStructActual = (tipoActual == TipoDato.STRUCTURA) ? def.getNombreStructCampo(campo) : null;
        }

        nombreStructResultante = nombreStructActual;
        return tipoActual;

    }

    private void validarAccesoArreglo(NodoAST nodo, Simbolo simbolo) {

        if (!simbolo.isArreglo()) {
            return;
        }

        if (simbolo.getSizeArreglo() == null) {
            return;
        }

        for (NodoAST acceso : nodo.getNodosHijos()) {

            if (acceso.getTipo() != TipoNodo.ACCESO_ARREGLO) {
                continue;
            }

            if (acceso.getNodosHijos().isEmpty()) {
                agregarError("El arreglo '" + simbolo.getNombre() +"' no tiene indice", acceso);
                continue;
            }

            NodoAST indice = acceso.getNodosHijos().get(0);
            validarIndiceArreglo(simbolo.getNombre(), simbolo.getSizeArreglo(), indice);
        }
    }

    private void validarIndiceArreglo(String nombreArreglo, int sizeArreglo, NodoAST indice) {

        TipoDato tipoIndice = inferirTipo(indice);

        if (tipoIndice != TipoDato.NUMERUS) {

            agregarError("El índice del arreglo '" + nombreArreglo + "' debe ser un entero (numerus), pero se obtuvo " + tipoIndice + ".", indice);

            return;
        }

        if (esNumeroLiteralNegativo(indice)) {

            agregarError("Índice fuera de rango en el arreglo '" + nombreArreglo + "': el índice no puede ser negativo", indice);

            return;
        }

        if (indice.getTipo() == TipoNodo.ENTERO) {

            try {

                int valor = Integer.parseInt(indice.getValor());

                if (valor < 0 || valor >= sizeArreglo) {

                    agregarError("Índice fuera de rango en el arreglo '" + nombreArreglo + "': el índice " + valor +
                                    " no es válido. El rango permitido es 0.." + (sizeArreglo - 1) , indice);
                }

            } catch (NumberFormatException e) {
                agregarError("El índice '" + indice.getValor() + "' del arreglo '" + nombreArreglo + "' no es un entero válido", indice);
            }
        }
    }
}