package ast;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusBaseVisitor;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.List;

public class ArbolAST extends GramaticaCodexLatinusBaseVisitor<NodoAST> {

    @Override
    public NodoAST visitProgram(GramaticaCodexLatinusParser.ProgramContext ctx) {
        NodoAST nodo = new SeccionesAST(SeccionesAST.PROGRAMA);
        if (ctx.seccionVariables() != null) nodo.agregarNodoHijo(visit(ctx.seccionVariables()));
        if (ctx.seccionFunciones() != null) nodo.agregarNodoHijo(visit(ctx.seccionFunciones()));
        nodo.agregarNodoHijo(visit(ctx.seccionMain()));
        return nodo;
    }

    @Override
    public NodoAST visitSeccionVariables(GramaticaCodexLatinusParser.SeccionVariablesContext ctx) {
        NodoAST nodo = new SeccionesAST(SeccionesAST.SECCION_VARIABLES);
        for (var d : ctx.declaracion()) nodo.agregarNodoHijo(visit(d));
        return nodo;
    }

    @Override
    public NodoAST visitDeclaracion(GramaticaCodexLatinusParser.DeclaracionContext ctx) {
        if (ctx.declaracionVariable() != null) return visit(ctx.declaracionVariable());
        if (ctx.declaracionArreglo() != null) return visit(ctx.declaracionArreglo());
        return visit(ctx.declaracionStruct());
    }

    @Override
    public NodoAST visitSeccionFunciones(GramaticaCodexLatinusParser.SeccionFuncionesContext ctx) {
        NodoAST nodo = new SeccionesAST(SeccionesAST.SECCION_FUNCIONES);
        for (var f : ctx.funcion()) nodo.agregarNodoHijo(visit(f));
        return nodo;
    }

    @Override
    public NodoAST visitSeccionMain(GramaticaCodexLatinusParser.SeccionMainContext ctx) {
        NodoAST nodo = new SeccionesAST(SeccionesAST.SECCION_MAIN);
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }



    @Override
    public NodoAST visitDeclaracionVariable(GramaticaCodexLatinusParser.DeclaracionVariableContext ctx) {
        VariablesAST nodo = new VariablesAST(
                VariablesAST.DECLARACION_VARIABLE, ctx.ID().getText(), ctx.tipoDato().getText());
        if (ctx.expresion() != null) nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitDeclaracionArreglo(GramaticaCodexLatinusParser.DeclaracionArregloContext ctx) {
        int tamanio = Integer.parseInt(ctx.ENTERO().getText());
        VariablesAST nodo = new VariablesAST(
                VariablesAST.DECLARACION_ARREGLO, ctx.ID().getText(), ctx.tipo().getText(), true, tamanio);
        if (ctx.listaArgumentos() != null) {
            for (var arg : ctx.listaArgumentos().expresion()) nodo.agregarNodoHijo(visit(arg));
        }
        return nodo;
    }

    @Override
    public NodoAST visitDeclaracionStruct(GramaticaCodexLatinusParser.DeclaracionStructContext ctx) {
        EstructurasAST nodo = new EstructurasAST(EstructurasAST.DECLARACION_STRUCT, ctx.ID().getText());
        for (var contenido : ctx.contenidoStruct()) nodo.agregarNodoHijo(visit(contenido));
        return nodo;
    }

    @Override
    public NodoAST visitContenidoStruct(GramaticaCodexLatinusParser.ContenidoStructContext ctx) {
        EstructurasAST nodo = new EstructurasAST(EstructurasAST.CONTENIDO_STRUCT, ctx.ID().getText());
        nodo.agregarNodoHijo(new TiposDatosAST(TiposDatosAST.TIPO_DATO, ctx.tipo().getText()));
        return nodo;
    }

    @Override
    public NodoAST visitInicializacionStruct(GramaticaCodexLatinusParser.InicializacionStructContext ctx) {
        EstructurasAST nodo = new EstructurasAST(EstructurasAST.INICIALIZACION_STRUCT, null);
        for (var campo : ctx.asignacionCampo()) nodo.agregarNodoHijo(visit(campo));
        return nodo;
    }

    @Override
    public NodoAST visitAsignacionCampo(GramaticaCodexLatinusParser.AsignacionCampoContext ctx) {
        EstructurasAST nodo = new EstructurasAST(EstructurasAST.ASIGNACION_CAMPO, ctx.ID().getText());
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitFuncion(GramaticaCodexLatinusParser.FuncionContext ctx) {
        if (ctx.funcionSinRetorno() != null) return visit(ctx.funcionSinRetorno());
        return visit(ctx.funcionRetorno());
    }

    @Override
    public NodoAST visitFuncionSinRetorno(GramaticaCodexLatinusParser.FuncionSinRetornoContext ctx) {
        FuncionesAST nodo = new FuncionesAST(FuncionesAST.FUNCION, ctx.ID().getText(), null);
        if (ctx.parametros() != null) {
            for (var p : ctx.parametros().parametro()) nodo.agregarNodoHijo(visit(p));
        }
        nodo.agregarNodoHijo(visit(ctx.bloqueFuncion()));
        return nodo;
    }

    @Override
    public NodoAST visitFuncionRetorno(GramaticaCodexLatinusParser.FuncionRetornoContext ctx) {
        FuncionesAST nodo = new FuncionesAST(FuncionesAST.FUNCION, ctx.ID().getText(), ctx.tipoDato().getText());
        if (ctx.parametros() != null) {
            for (var p : ctx.parametros().parametro()) nodo.agregarNodoHijo(visit(p));
        }
        nodo.agregarNodoHijo(visit(ctx.bloqueFuncion()));
        return nodo;
    }

    @Override
    public NodoAST visitParametro(GramaticaCodexLatinusParser.ParametroContext ctx) {
        return new FuncionesAST(FuncionesAST.PARAMETRO, ctx.ID().getText(), ctx.tipo().getText());
    }

    @Override
    public NodoAST visitBloqueFuncion(GramaticaCodexLatinusParser.BloqueFuncionContext ctx) {
        NodoAST nodo = new NodoAST("BLOQUE");
        if (ctx.variablesFuncion() != null) nodo.agregarNodoHijo(visit(ctx.variablesFuncion()));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }

    @Override
    public NodoAST visitVariablesFuncion(GramaticaCodexLatinusParser.VariablesFuncionContext ctx) {

        NodoAST nodo = new SeccionesAST(SeccionesAST.SECCION_VARIABLES);
        for (ParseTree hijo : ctx.children) {
            if (hijo instanceof GramaticaCodexLatinusParser.DeclaracionVariableContext
                    || hijo instanceof GramaticaCodexLatinusParser.DeclaracionArregloContext) {
                nodo.agregarNodoHijo(visit(hijo));
            }
        }
        return nodo;
    }

    @Override
    public NodoAST visitLlamadaFuncion(GramaticaCodexLatinusParser.LlamadaFuncionContext ctx) {
        NodoAST nodo = new FuncionesAST(FuncionesAST.LLAMADA_FUNCION, ctx.ID().getText(), null);
        if (ctx.listaArgumentos() != null) {
            for (var arg : ctx.listaArgumentos().expresion()) nodo.agregarNodoHijo(visit(arg));
        }
        return nodo;
    }

    @Override
    public NodoAST visitLlamadaFuncionSentencia(GramaticaCodexLatinusParser.LlamadaFuncionSentenciaContext ctx) {
        return visit(ctx.llamadaFuncion());
    }


    @Override
    public NodoAST visitReturn(GramaticaCodexLatinusParser.ReturnContext ctx) {
        FuncionesAST nodo = new FuncionesAST(FuncionesAST.RETORNO, null, null);
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }



    @Override
    public NodoAST visitSentencia(GramaticaCodexLatinusParser.SentenciaContext ctx) {
        if (ctx.declaracionVariable() != null) return visit(ctx.declaracionVariable());
        if (ctx.declaracionArreglo() != null) return visit(ctx.declaracionArreglo());
        if (ctx.asignacion() != null) return visit(ctx.asignacion());
        if (ctx.condicional() != null) return visit(ctx.condicional());
        if (ctx.cicloDum() != null) return visit(ctx.cicloDum());
        if (ctx.cicloFacere() != null) return visit(ctx.cicloFacere());
        if (ctx.cicloPer() != null) return visit(ctx.cicloPer());
        if (ctx.imprimir() != null) return visit(ctx.imprimir());
        if (ctx.leer() != null) return visit(ctx.leer());
        if (ctx.return_() != null) return visit(ctx.return_());
        if (ctx.llamadaFuncionSentencia() != null) return visit(ctx.llamadaFuncionSentencia());
        if (ctx.PERGE() != null) return new CiclosAST(CiclosAST.CONTINUAR);
        if (ctx.INTERRUMPE() != null) return new CiclosAST(CiclosAST.INTERRUMPIR);
        return visitChildren(ctx);
    }

    @Override
    public NodoAST visitAsignacion(GramaticaCodexLatinusParser.AsignacionContext ctx) {
        AsignacionAST nodo = new AsignacionAST(AsignacionAST.ASIGNACION, null, ctx.ID().getText());
        for (var acc : ctx.acceso()) nodo.agregarNodoHijo(visit(acc));
        if (ctx.expresion() != null) {
            nodo.agregarNodoHijo(visit(ctx.expresion()));
        } else {
            nodo.agregarNodoHijo(visit(ctx.inicializacionStruct()));
        }
        return nodo;
    }

    @Override
    public NodoAST visitImprimir(GramaticaCodexLatinusParser.ImprimirContext ctx) {
        NodoAST nodo = new NodoAST("IMPRIMIR");
        for (var e : ctx.expresion()) nodo.agregarNodoHijo(visit(e));
        return nodo;
    }

    @Override
    public NodoAST visitLeer(GramaticaCodexLatinusParser.LeerContext ctx) {
        NodoAST nodo = new NodoAST("LEER");
        if (ctx.ID() != null) nodo.setValor(ctx.ID().getText());
        return nodo;
    }

    @Override
    public NodoAST visitCicloDum(GramaticaCodexLatinusParser.CicloDumContext ctx) {
        CiclosAST nodo = new CiclosAST(CiclosAST.CICLO_DUM);
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        nodo.agregarNodoHijo(visit(ctx.sentencia()));
        return nodo;
    }

    @Override
    public NodoAST visitCicloFacere(GramaticaCodexLatinusParser.CicloFacereContext ctx) {
        CiclosAST nodo = new CiclosAST(CiclosAST.CICLO_FACERE);
        nodo.agregarNodoHijo(visit(ctx.sentencia()));
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitCicloPer(GramaticaCodexLatinusParser.CicloPerContext ctx) {
        CiclosAST nodo = new CiclosAST(CiclosAST.CICLO_PER);
        nodo.agregarNodoHijo(visit(ctx.declaracionVariable()));
        nodo.agregarNodoHijo(visit(ctx.expresion(0)));
        nodo.agregarNodoHijo(visit(ctx.expresion(1)));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }


    @Override
    public NodoAST visitCondicional(GramaticaCodexLatinusParser.CondicionalContext ctx) {
        CondicionalAST nodo = new CondicionalAST(CondicionalAST.CONDICIONAL);
        List<ParseTree> hijos = ctx.children;
        int i = 0;
        while (i < hijos.size()) {
            String texto = hijos.get(i).getText();
            if (texto.equals("si") || texto.equals("aliter")) {
                boolean esAliter = texto.equals("aliter");
                i++; // saltar la palabra clave

                NodoAST condicionExpr = null;
                if (i < hijos.size() && hijos.get(i) instanceof GramaticaCodexLatinusParser.ExpresionContext) {
                    condicionExpr = visit(hijos.get(i));
                    i++;
                }

                while (i < hijos.size() && !hijos.get(i).getText().equals("{")) i++;
                i++;

                String tipoRama = condicionExpr != null
                        ? (esAliter ? "RAMA_ALITER_SI" : "RAMA_SI")
                        : "RAMA_ALITER";
                NodoAST rama = new NodoAST(tipoRama);
                if (condicionExpr != null) rama.agregarNodoHijo(condicionExpr);

                while (i < hijos.size() && hijos.get(i) instanceof GramaticaCodexLatinusParser.SentenciaContext) {
                    rama.agregarNodoHijo(visit(hijos.get(i)));
                    i++;
                }
                if (i < hijos.size() && hijos.get(i).getText().equals("}")) i++;

                nodo.agregarNodoHijo(rama);
            } else {
                i++;
            }
        }
        return nodo;
    }


    @Override
    public NodoAST visitExpresion(GramaticaCodexLatinusParser.ExpresionContext ctx) {
        return visit(ctx.expresionOr());
    }

    @Override
    public NodoAST visitExpresionOr(GramaticaCodexLatinusParser.ExpresionOrContext ctx) {
        return construirBinario(ctx.expresionAnd(), ctx.children, "||");
    }

    @Override
    public NodoAST visitExpresionAnd(GramaticaCodexLatinusParser.ExpresionAndContext ctx) {
        return construirBinario(ctx.expresionIgualdad(), ctx.children, "&&");
    }

    @Override
    public NodoAST visitExpresionIgualdad(GramaticaCodexLatinusParser.ExpresionIgualdadContext ctx) {
        return construirBinario(ctx.expresionRelacional(), ctx.children, "==", "!=");
    }

    @Override
    public NodoAST visitExpresionRelacional(GramaticaCodexLatinusParser.ExpresionRelacionalContext ctx) {
        return construirBinario(ctx.expresionAditiva(), ctx.children, "<", ">", ">=", "<=");
    }

    @Override
    public NodoAST visitExpresionAditiva(GramaticaCodexLatinusParser.ExpresionAditivaContext ctx) {
        return construirBinario(ctx.expresionMultiplicativa(), ctx.children, "+", "-");
    }

    @Override
    public NodoAST visitExpresionMultiplicativa(GramaticaCodexLatinusParser.ExpresionMultiplicativaContext ctx) {
        return construirBinario(ctx.expresionUnaria(), ctx.children, "*", "/");
    }

    @Override
    public NodoAST visitExpresionUnaria(GramaticaCodexLatinusParser.ExpresionUnariaContext ctx) {
        if (ctx.expresionUnaria() != null) {
            String operador = ctx.getChild(0).getText(); // "non" o "-"
            AsignacionAST nodo = new AsignacionAST(AsignacionAST.OPERACION_UNARIA, operador, null);
            nodo.agregarNodoHijo(visit(ctx.expresionUnaria()));
            return nodo;
        }
        return visit(ctx.expresionPrimaria());
    }

    @Override
    public NodoAST visitExpresionPrimaria(GramaticaCodexLatinusParser.ExpresionPrimariaContext ctx) {
        if (ctx.literal() != null) return visit(ctx.literal());
        if (ctx.llamadaFuncion() != null) return visit(ctx.llamadaFuncion());
        if (ctx.expresion() != null) return visit(ctx.expresion());

        AsignacionAST id = new AsignacionAST(AsignacionAST.IDENTIFICADOR, null, ctx.ID().getText());
        for (var acc : ctx.acceso()) id.agregarNodoHijo(visit(acc));

        if (ctx.INCREMENTO() != null) {
            AsignacionAST inc = new AsignacionAST(AsignacionAST.INCREMENTO, "++", ctx.ID().getText());
            inc.agregarNodoHijo(id);
            return inc;
        }
        if (ctx.DECREMENTO() != null) {
            AsignacionAST dec = new AsignacionAST(AsignacionAST.DECREMENTO, "--", ctx.ID().getText());
            dec.agregarNodoHijo(id);
            return dec;
        }
        return id;
    }

    @Override
    public NodoAST visitAcceso(GramaticaCodexLatinusParser.AccesoContext ctx) {
        if (ctx.expresion() != null) {
            AsignacionAST nodo = new AsignacionAST(AsignacionAST.ACCESO_ARREGLO, null, null);
            nodo.agregarNodoHijo(visit(ctx.expresion()));
            return nodo;
        }
        return new AsignacionAST(AsignacionAST.ACCESO_CAMPO, null, ctx.ID().getText());
    }

    @Override
    public NodoAST visitLiteral(GramaticaCodexLatinusParser.LiteralContext ctx) {
        if (ctx.ENTERO() != null) return new TiposDatosAST(TiposDatosAST.ENTERO, ctx.ENTERO().getText());
        if (ctx.DECIMAL() != null) return new TiposDatosAST(TiposDatosAST.DECIMAL, ctx.DECIMAL().getText());
        if (ctx.COMILLAS() != null) return new TiposDatosAST(TiposDatosAST.CADENA, ctx.COMILLAS().getText());
        if (ctx.COMILLASSIMPLES() != null)
            return new TiposDatosAST(TiposDatosAST.CARACTER, ctx.COMILLASSIMPLES().getText());
        return new TiposDatosAST(TiposDatosAST.BOOLEANO, ctx.getText()); // verum / falsus
    }


    private NodoAST construirBinario(List<? extends ParserRuleContext> operandos,
                                     List<ParseTree> hijos,
                                     String... operadoresValidos) {
        List<String> validos = List.of(operadoresValidos);
        NodoAST izquierdo = visit(operandos.get(0));
        int siguienteOperando = 1;
        for (ParseTree hijo : hijos) {
            String texto = hijo.getText();
            if (validos.contains(texto)) {
                AsignacionAST nodo = new AsignacionAST(AsignacionAST.OPERACION_BINARIA, texto, null);
                nodo.agregarNodoHijo(izquierdo);
                nodo.agregarNodoHijo(visit(operandos.get(siguienteOperando)));
                izquierdo = nodo;
                siguienteOperando++;
            }
        }
        return izquierdo;
    }
}
