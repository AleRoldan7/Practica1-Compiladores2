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

    // ---- Registro de structs (nombre -> definición de campos) ----
    // CONFIRMAR: nombre real del TipoNodo para 'structura X {...} finis;'
    // y la clase AST real que ANTLR/tu visitor genera para esa regla.
    // Asumo aquí TipoNodo.DECLARACION_STRUCT y una clase EstructurasAST con:
    //   - getNombre(): String                -> nombre del struct ("Coordenadas")
    //   - getNodosHijos(): List<NodoAST>      -> uno por campo
    // y que cada nodo-campo expone nombre + tipo (asumo mismo patrón que ParametrosAST:
    // getNombre() y getTipoDato(), y si el campo es struct/arreglo, getNombreTipoStruct()/isEsArreglo()).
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
            case DECLARACION_STRUCT -> registrarStruct((EstructurasAST) nodo); // CONFIRMAR nombres reales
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

    // ================== DECLARACIONES ==================

    private void visitarDeclaracion(VariablesAST nodoVariable) {
        Simbolo simbolo = new Simbolo(nodoVariable.getNombreVariable(), nodoVariable.getTipoDato(), nodoVariable.isEsArreglo(), nodoVariable.getLinea());
        if (!tabla.declarar(simbolo)) {
            agregarError("Variable '" + nodoVariable.getNombreVariable() + "' ya fue declarada en este ámbito.", nodoVariable);
            return;
        }

        if (nodoVariable.isEsArreglo()) {
            visitarInicializacionArreglo(nodoVariable, simbolo);
            return;
        }

        if (nodoVariable.getNodosHijos().isEmpty()) {
            return;
        }

        NodoAST expresion = nodoVariable.getNodosHijos().get(0);

        if (nodoVariable.getTipoDato() == TipoDato.STRUCTURA) {
            // Requiere que VariablesAST tenga el campo nombreTipoStruct (ver nota adjunta) —
            // sin él no hay forma de saber a qué structura corresponde este símbolo.
            validarInicializacionStruct(nodoVariable.getNombreVariable(), nodoVariable.getNombreTipoStruct(), expresion);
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
        if (valores.isEmpty()) return; // 'series x[5]: numerus;' sin datos, válido

        Integer tamanioDeclarado = nodoArreglo.getSize(); // VariablesAST.size es Integer (puede ser null)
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
                // Requiere el campo nombreTipoStruct en VariablesAST (ver nota adjunta).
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

    // CONFIRMAR: cómo identifica tu AST un literal numérico negativo.
    // Si tu gramática NO tiene un token de "menos unario pegado al literal" (usa RESTA + literal
    // como OPERACION_UNARIA), esto se resuelve revisando ese nodo en vez de ENTERO/DECIMAL directo.
    private boolean esNumeroLiteralNegativo(NodoAST nodo) {
        if (nodo.getTipo() == TipoNodo.OPERACION_UNARIA && "-".equals(nodo.getValor())) {
            NodoAST operando = nodo.getNodosHijos().get(0);
            return operando.getTipo() == TipoNodo.ENTERO || operando.getTipo() == TipoNodo.DECIMAL;
        }
        return false;
    }

    // ================== STRUCTS ==================

    private void registrarStruct(EstructurasAST nodo) {
        DefinicionStruct def = new DefinicionStruct(nodo.getNombre());
        for (NodoAST campo : nodo.getNodosHijos()) {
            ParametrosAST campoAST = (ParametrosAST) campo;
            def.agregarCampo(campoAST.getNombre(), campoAST.getTipoDato());
        }
        if (structs.containsKey(def.getNombre())) {
            agregarError("La estructura '" + def.getNombre() + "' ya fue declarada", nodo);
            return;
        }
        structs.put(def.getNombre(), def);
    }

    private void validarInicializacionStruct(String nombreVariable, String nombreStruct, NodoAST literal) {
        DefinicionStruct def = structs.get(nombreStruct);
        if (def == null) {
            agregarError("Tipo de estructura '" + nombreStruct + "' no existe (usado en '" + nombreVariable + "')", literal);
            return;
        }
        // CONFIRMAR: TipoNodo del literal de struct (asumo INICIALIZACION_STRUCT) y que cada hijo
        // es un nodo "campo: valor" con getNombre()/getValorCampo() o similar. Ajusta según tu AST real.
        if (literal.getTipo() != TipoNodo.INICIALIZACION_STRUCT) {
            agregarError("Se esperaba un literal de '" + nombreStruct + "' para inicializar '" + nombreVariable, literal);
            return;
        }
        for (NodoAST asignacionCampo : literal.getNodosHijos()) {
            String nombreCampo = asignacionCampo.getValor(); // CONFIRMAR: dónde vive el nombre del campo
            TipoDato tipoDeclaradoCampo = def.getTipoCampo(nombreCampo);
            if (tipoDeclaradoCampo == null) {
                agregarError("La estructura '" + nombreStruct + "' no tiene el campo '" + nombreCampo, literal);
                continue;
            }
            NodoAST valorCampo = asignacionCampo.getNodosHijos().get(0);
            TipoDato tipoValor = tipoDeclaradoCampo == TipoDato.STRUCTURA
                    ? TipoDato.STRUCTURA // validación anidada recursiva pendiente de la misma forma
                    : inferirTipo(valorCampo);
            if (tipoDeclaradoCampo != TipoDato.STRUCTURA && !tiposCompatibles(tipoDeclaradoCampo, tipoValor)) {
                agregarError("Campo '" + nombreCampo + "' de '" + nombreStruct + "' espera " +
                        tipoDeclaradoCampo + " pero recibió " + tipoValor, literal);
            }
        }
        for (String campoObligatorio : def.getNombresCampos()) {
            boolean presente = literal.getNodosHijos().stream()
                    .anyMatch(c -> campoObligatorio.equals(c.getValor()));
            if (!presente) {
                agregarError("Falta el campo '" + campoObligatorio + "' al inicializar '" + nombreVariable + "' (" + nombreStruct + ")", literal);
            }
        }
    }

    // ================== ASIGNACION ==================

    private void visitarAsignacion(AsignacionAST nodo) {
        Simbolo simbolo = tabla.buscar(nodo.getNombre());
        if (simbolo == null) {
            agregarError("Variable '" + nodo.getNombre() + "' no ha sido declarada", nodo);
            return;
        }
        NodoAST expr = nodo.getNodosHijos().get(nodo.getNodosHijos().size() - 1);
        TipoDato tipoExpr = inferirTipo(expr);

        // Si hay accesos (.campo / [i]) antes del valor, el tipo contra el que hay que comparar
        // NO es el tipo de la variable base sino el del campo/elemento final resuelto.
        // CONFIRMAR: cómo expone AsignacionAST la cadena de accesos (getAccesos()? nodos hijos previos al valor?).
        if (nodo.getNodosHijos().size() > 1) {
            // hay accesos de por medio -> validación de campo pendiente de la misma info de structs de arriba
            return;
        }

        if (!tiposCompatibles(simbolo.getTipo(), tipoExpr)) {
            agregarError("Tipo incompatible al asignar a '" + nodo.getNombre() + "': se esperaba "
                    + simbolo.getTipo() + " y se obtuvo " + tipoExpr, nodo);
        }
    }

    // ================== IMPRIMIR / LEER ==================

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

    // ================== INCREMENTO / DECREMENTO ==================

    private void visitarIncrementoDecremento(NodoAST nodo) {
        TipoDato tipo = inferirTipo(nodo.getNodosHijos().get(0));
        if (!esNumerico(tipo)) {
            agregarError("'++'/'--' requiere una variable numérica (línea " + nodo.getLinea() + ", se obtuvo " + tipo + ")", nodo);
        }
    }

    // ================== INFERENCIA DE TIPOS ==================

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
                    yield TipoDato.ERROR;
                }
                yield simbolo.getTipo();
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

    // 'non' exige booleano y retorna booleano; '-' exige numérico y conserva el tipo numérico.
    private TipoDato inferirTipoUnaria(NodoAST nodo) {
        String operador = nodo.getValor(); // CONFIRMAR: dónde guarda tu AST el operador unario ('non' vs '-')
        TipoDato tipoOperando = inferirTipo(nodo.getNodosHijos().get(0));

        if ("non".equals(operador)) {
            if (tipoOperando != TipoDato.BOOLEANO) {
                agregarError("'non' requiere un operando booleano (línea " + nodo.getLinea() + ", se obtuvo " + tipoOperando + ")", nodo);
                return TipoDato.ERROR;
            }
            return TipoDato.BOOLEANO;
        }

        // operador '-'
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

    // ================== CONDICIONALES / CICLOS (sin cambios de fondo) ==================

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

    // ================== FUNCIONES ==================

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
            if (!tabla.declarar(new Simbolo(parametro.getNombre(), parametro.getTipoDato(), false, parametro.getLinea()))) {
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
            // CONFIRMAR: aquí aplicaría la misma validarInicializacionStruct si 'expr' es un literal,
            // o comparar contra el struct del símbolo si 'expr' es una variable/llamada.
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

    // ================== CONTROL DE FLUJO / DECLARACIONES FUERA DE LUGAR ==================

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

    // Clase de apoyo para el registro de structs. Puede vivir en su propio archivo (semantico/DefinicionStruct.java).
    private static class DefinicionStruct {
        private final String nombre;
        private String nombreTipoRetorno;
        private final Map<String, TipoDato> campos = new java.util.LinkedHashMap<>();

        DefinicionStruct(String nombre) { this.nombre = nombre; }
        String getNombre() { return nombre; }
        void agregarCampo(String nombreCampo, TipoDato tipo) { campos.put(nombreCampo, tipo); }
        TipoDato getTipoCampo(String nombreCampo) { return campos.get(nombreCampo); }
        String getNombreTipoRetorno() { return nombreTipoRetorno; }
        java.util.Set<String> getNombresCampos() { return campos.keySet(); }
    }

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
}