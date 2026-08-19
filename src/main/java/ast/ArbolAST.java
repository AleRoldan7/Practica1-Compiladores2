package ast;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusBaseVisitor;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import enums.TipoDato;
import enums.TipoNodo;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.ArrayList;
import java.util.List;

import static enums.TipoNodo.PROGRAMA;

public class ArbolAST extends GramaticaCodexLatinusBaseVisitor<NodoAST> {

    @Override
    public NodoAST visitProgram(GramaticaCodexLatinusParser.ProgramContext ctx) {
        NodoAST nodo = new SeccionesAST(PROGRAMA);
        if (ctx.seccionVariables() != null) nodo.agregarNodoHijo(visit(ctx.seccionVariables()));
        if (ctx.seccionFunciones() != null) nodo.agregarNodoHijo(visit(ctx.seccionFunciones()));
        nodo.agregarNodoHijo(visit(ctx.seccionMain()));
        return nodo;
    }

    @Override
    public NodoAST visitSeccionVariables(GramaticaCodexLatinusParser.SeccionVariablesContext ctx) {
        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_VARIABLES);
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
        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_FUNCIONES);
        for (var f : ctx.funcion()) nodo.agregarNodoHijo(visit(f));
        return nodo;
    }

    @Override
    public NodoAST visitSeccionMain(GramaticaCodexLatinusParser.SeccionMainContext ctx) {
        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_MAIN);
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }


    @Override
    public NodoAST visitDeclaracionVariable(GramaticaCodexLatinusParser.DeclaracionVariableContext ctx) {
        TipoDato tipoDato = convertirTipoDato(ctx.tipoDato().getText());
        VariablesAST nodo = new VariablesAST(TipoNodo.DECLARACION_VARIABLE, ctx.ID().getText(), tipoDato);
        if (ctx.expresion() != null) nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitDeclaracionArreglo(GramaticaCodexLatinusParser.DeclaracionArregloContext ctx) {
        int tamanio = Integer.parseInt(ctx.ENTERO().getText());
        TipoDato tipoDato = convertirTipoDato(ctx.tipo().getText());
        VariablesAST nodo = new VariablesAST(TipoNodo.DECLARACION_ARREGLO, ctx.ID().getText(), tipoDato, true, tamanio);
        if (ctx.listaArgumentos() != null) {
            for (var arg : ctx.listaArgumentos().expresion()) nodo.agregarNodoHijo(visit(arg));
        }
        return nodo;
    }

    @Override
    public NodoAST visitDeclaracionStruct(GramaticaCodexLatinusParser.DeclaracionStructContext ctx) {
        EstructurasAST nodo = new EstructurasAST(TipoNodo.DECLARACION_STRUCT, ctx.ID().getText());
        for (var contenido : ctx.contenidoStruct()) nodo.agregarNodoHijo(visit(contenido));
        return nodo;
    }

    @Override
    public NodoAST visitContenidoStruct(
            GramaticaCodexLatinusParser.ContenidoStructContext ctx) {

        EstructurasAST nodo = new EstructurasAST(
                TipoNodo.CUERPO_STRUCT,
                ctx.ID().getText()
        );

        TipoDato tipoCampo = convertirTipoDato(
                ctx.tipo().getText()
        );

        nodo.agregarNodoHijo(
                new TiposDatosAST(
                        TipoNodo.TIPO_DATO,
                        ctx.tipo().getText(),
                        tipoCampo
                )
        );

        return nodo;
    }

    @Override
    public NodoAST visitInicializacionStruct(GramaticaCodexLatinusParser.InicializacionStructContext ctx) {
        EstructurasAST nodo = new EstructurasAST(TipoNodo.INICIALIZACION_STRUCT, null);
        for (var campo : ctx.asignacionCampo()) nodo.agregarNodoHijo(visit(campo));
        return nodo;
    }

    @Override
    public NodoAST visitAsignacionCampo(GramaticaCodexLatinusParser.AsignacionCampoContext ctx) {
        EstructurasAST nodo = new EstructurasAST(TipoNodo.ASIGNACION_STRUCT, ctx.ID().getText());
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitFuncion(GramaticaCodexLatinusParser.FuncionContext ctx) {
        if (ctx.funcionSinRetorno() != null) return visit(ctx.funcionSinRetorno());
        return visit(ctx.funcionRetorno());
    }

    @Override
    public NodoAST visitFuncionSinRetorno(
            GramaticaCodexLatinusParser.FuncionSinRetornoContext ctx) {

        List<TipoDato> parametros = new ArrayList<>();

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                parametros.add(
                        convertirTipoDato(
                                p.tipo().getText()
                        )
                );
            }
        }

        FuncionesAST nodo = new FuncionesAST(
                TipoNodo.FUNCION,
                ctx.ID().getText(),
                TipoDato.VOID,
                parametros
        );

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                nodo.agregarNodoHijo(visit(p));
            }
        }

        nodo.agregarNodoHijo(
                visit(ctx.bloqueFuncion())
        );

        return nodo;
    }

    @Override
    public NodoAST visitFuncionRetorno(
            GramaticaCodexLatinusParser.FuncionRetornoContext ctx) {

        List<TipoDato> parametros = new ArrayList<>();

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                parametros.add(
                        convertirTipoDato(
                                p.tipo().getText()
                        )
                );
            }
        }

        TipoDato tipoRetorno =
                convertirTipoDato(
                        ctx.tipoDato().getText()
                );

        FuncionesAST nodo = new FuncionesAST(
                TipoNodo.FUNCION,
                ctx.ID().getText(),
                tipoRetorno,
                parametros
        );

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                nodo.agregarNodoHijo(visit(p));
            }
        }

        nodo.agregarNodoHijo(
                visit(ctx.bloqueFuncion())
        );

        return nodo;
    }

    @Override
    public NodoAST visitParametro(GramaticaCodexLatinusParser.ParametroContext ctx) {
        TipoDato tipoDato = convertirTipoDato(ctx.tipo().getText());
        return new ParametrosAST(ctx.ID().getText(), tipoDato);
    }

    @Override
    public NodoAST visitBloqueFuncion(GramaticaCodexLatinusParser.BloqueFuncionContext ctx) {
        NodoAST nodo = new NodoAST(TipoNodo.FUNCION);
        if (ctx.variablesFuncion() != null) nodo.agregarNodoHijo(visit(ctx.variablesFuncion()));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }

    @Override
    public NodoAST visitVariablesFuncion(GramaticaCodexLatinusParser.VariablesFuncionContext ctx) {

        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_VARIABLES);
        for (ParseTree hijo : ctx.children) {
            if (hijo instanceof GramaticaCodexLatinusParser.DeclaracionVariableContext
                    || hijo instanceof GramaticaCodexLatinusParser.DeclaracionArregloContext) {
                nodo.agregarNodoHijo(visit(hijo));
            }
        }
        return nodo;
    }

    @Override
    public NodoAST visitLlamadaFuncion(
            GramaticaCodexLatinusParser.LlamadaFuncionContext ctx) {

        FuncionesAST nodo = new FuncionesAST(
                TipoNodo.LLAMADA_FUNCION,
                ctx.ID().getText(),
                null,
                new ArrayList<>()
        );

        if (ctx.listaArgumentos() != null) {

            for (var arg :
                    ctx.listaArgumentos().expresion()) {

                nodo.agregarNodoHijo(
                        visit(arg)
                );
            }
        }

        return nodo;
    }

    @Override
    public NodoAST visitLlamadaFuncionSentencia(GramaticaCodexLatinusParser.LlamadaFuncionSentenciaContext ctx) {
        return visit(ctx.llamadaFuncion());
    }


    @Override
    public NodoAST visitReturn(
            GramaticaCodexLatinusParser.ReturnContext ctx) {

        FuncionesAST nodo = new FuncionesAST(
                TipoNodo.RETORNO,
                null,
                null,
                new ArrayList<>()
        );

        nodo.agregarNodoHijo(
                visit(ctx.expresion())
        );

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
        if (ctx.PERGE() != null) return new CiclosAST(TipoNodo.CONTINUAR);
        if (ctx.INTERRUMPE() != null) return new CiclosAST(TipoNodo.INTERRUMPIR);
        return visitChildren(ctx);
    }

    @Override
    public NodoAST visitAsignacion(GramaticaCodexLatinusParser.AsignacionContext ctx) {
        AsignacionAST nodo = new AsignacionAST(TipoNodo.ASIGNACION, null, ctx.ID().getText());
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
        NodoAST nodo = new NodoAST(TipoNodo.IMPRIMIR);
        for (var e : ctx.expresion()) nodo.agregarNodoHijo(visit(e));
        return nodo;
    }

    @Override
    public NodoAST visitLeer(GramaticaCodexLatinusParser.LeerContext ctx) {
        NodoAST nodo = new NodoAST(TipoNodo.LEER);
        if (ctx.ID() != null) nodo.setValor(ctx.ID().getText());
        return nodo;
    }

    @Override
    public NodoAST visitCicloDum(GramaticaCodexLatinusParser.CicloDumContext ctx) {
        CiclosAST nodo = new CiclosAST(TipoNodo.CICLO_DUM);
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }

    @Override
    public NodoAST visitCicloFacere(GramaticaCodexLatinusParser.CicloFacereContext ctx) {
        CiclosAST nodo = new CiclosAST(TipoNodo.CICLO_FACERE);
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitCicloPer(GramaticaCodexLatinusParser.CicloPerContext ctx) {
        CiclosAST nodo = new CiclosAST(TipoNodo.CICLO_PER);
        nodo.agregarNodoHijo(visit(ctx.declaracionVariable()));
        nodo.agregarNodoHijo(visit(ctx.expresion(0)));
        nodo.agregarNodoHijo(visit(ctx.expresion(1)));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }


    @Override
    public NodoAST visitCondicional(GramaticaCodexLatinusParser.CondicionalContext ctx) {
        CondicionalAST nodo = new CondicionalAST(TipoNodo.CONDICIONAL);
        List<ParseTree> hijos = ctx.children;
        int i = 0;
        while (i < hijos.size()) {
            String texto = hijos.get(i).getText();
            if (texto.equals("si") || texto.equals("aliter")) {
                boolean esAliter = texto.equals("aliter");
                i++;

                NodoAST condicionExpr = null;
                if (i < hijos.size() && hijos.get(i) instanceof GramaticaCodexLatinusParser.ExpresionContext) {
                    condicionExpr = visit(hijos.get(i));
                    i++;
                }

                while (i < hijos.size() && !hijos.get(i).getText().equals("{")) i++;
                i++;

                TipoNodo tipoRama = condicionExpr != null ? (esAliter ? TipoNodo.RAMA_ALITER_SI : TipoNodo.RAMA_SI) : TipoNodo.RAMA_ALITER;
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
            AsignacionAST nodo = new AsignacionAST(TipoNodo.OPERACION_UNARIA, operador, null);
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

        AsignacionAST id = new AsignacionAST(TipoNodo.IDENTIFICADOR, null, ctx.ID().getText());
        for (var acc : ctx.acceso()) id.agregarNodoHijo(visit(acc));

        if (ctx.INCREMENTO() != null) {
            AsignacionAST inc = new AsignacionAST(TipoNodo.INCREMENTO, "++", ctx.ID().getText());
            inc.agregarNodoHijo(id);
            return inc;
        }
        if (ctx.DECREMENTO() != null) {
            AsignacionAST dec = new AsignacionAST(TipoNodo.DECREMENTO, "--", ctx.ID().getText());
            dec.agregarNodoHijo(id);
            return dec;
        }
        return id;
    }

    @Override
    public NodoAST visitAcceso(GramaticaCodexLatinusParser.AccesoContext ctx) {
        if (ctx.expresion() != null) {
            AsignacionAST nodo = new AsignacionAST(TipoNodo.ACCESO_ARREGLO, null, null);
            nodo.agregarNodoHijo(visit(ctx.expresion()));
            return nodo;
        }
        return new AsignacionAST(TipoNodo.ACCESO_CAMPO, null, ctx.ID().getText());
    }

    @Override
    public NodoAST visitLiteral(
            GramaticaCodexLatinusParser.LiteralContext ctx) {

        if (ctx.ENTERO() != null) {

            return new TiposDatosAST(
                    TipoNodo.ENTERO,
                    ctx.ENTERO().getText(),
                    TipoDato.NUMERUS
            );
        }

        if (ctx.DECIMAL() != null) {

            return new TiposDatosAST(
                    TipoNodo.DECIMAL,
                    ctx.DECIMAL().getText(),
                    TipoDato.DECIMALIS
            );
        }

        if (ctx.COMILLAS() != null) {

            return new TiposDatosAST(
                    TipoNodo.CADENA,
                    ctx.COMILLAS().getText(),
                    TipoDato.TEXTUM
            );
        }

        if (ctx.COMILLASSIMPLES() != null) {

            return new TiposDatosAST(
                    TipoNodo.CARACTER,
                    ctx.COMILLASSIMPLES().getText(),
                    TipoDato.LITTERA
            );
        }

        return new TiposDatosAST(
                TipoNodo.BOOLEANO,
                ctx.getText(),
                TipoDato.BOOLEANO
        );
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
                AsignacionAST nodo = new AsignacionAST(TipoNodo.OPERACION_BINARIA, texto, null);
                nodo.agregarNodoHijo(izquierdo);
                nodo.agregarNodoHijo(visit(operandos.get(siguienteOperando)));
                izquierdo = nodo;
                siguienteOperando++;
            }
        }
        return izquierdo;
    }

    private TipoDato convertirTipoDato(String tipo) {
        return switch (tipo) {
            case "numerus" -> TipoDato.NUMERUS;
            case "decimalis" -> TipoDato.DECIMALIS;
            case "textum" -> TipoDato.TEXTUM;
            case "littera" -> TipoDato.LITTERA;
            case "bool" -> TipoDato.BOOLEANO;
            default -> TipoDato.ERROR;
        };
    }
}
