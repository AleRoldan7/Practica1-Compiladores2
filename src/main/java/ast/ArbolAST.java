package ast;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusBaseVisitor;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import enums.TipoDato;
import enums.TipoNodo;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class ArbolAST extends GramaticaCodexLatinusBaseVisitor<NodoAST> {

    private final Set<String> estructurasDeclaradas = new HashSet<>();

    @Override
    public NodoAST visitProgram(GramaticaCodexLatinusParser.ProgramContext ctx) {
        NodoAST nodo = new SeccionesAST(TipoNodo.PROGRAMA);
        establecerPosicion(nodo, ctx);
        if (ctx.seccionVariables() != null) nodo.agregarNodoHijo(visit(ctx.seccionVariables()));
        if (ctx.seccionFunciones() != null) nodo.agregarNodoHijo(visit(ctx.seccionFunciones()));
        if (ctx.seccionMain() != null) nodo.agregarNodoHijo(visit(ctx.seccionMain()));

        return nodo;
    }

    @Override
    public NodoAST visitSeccionVariables(GramaticaCodexLatinusParser.SeccionVariablesContext ctx) {
        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_VARIABLES);
        establecerPosicion(nodo, ctx);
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
        establecerPosicion(nodo, ctx);
        for (var f : ctx.funcion()) nodo.agregarNodoHijo(visit(f));
        return nodo;
    }

    @Override
    public NodoAST visitSeccionMain(GramaticaCodexLatinusParser.SeccionMainContext ctx) {
        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_MAIN);
        establecerPosicion(nodo, ctx);
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }


    @Override
    public NodoAST visitDeclaracionVariable(GramaticaCodexLatinusParser.DeclaracionVariableContext ctx) {
        String textoTipo = ctx.tipo().getText();
        TipoDato tipoDato = resolverTipoBase(textoTipo);
        VariablesAST nodo = new VariablesAST(TipoNodo.DECLARACION_VARIABLE, ctx.ID().getText(), tipoDato,
                false, null, resolverNombreStruct(textoTipo));
        establecerPosicion(nodo, ctx);
        if (ctx.expresion() != null) nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }


    @Override
    public NodoAST visitDeclaracionArreglo(GramaticaCodexLatinusParser.DeclaracionArregloContext ctx) {
        int tamanio = Integer.parseInt(ctx.ENTERO().getText());
        String textoTipo = ctx.tipo().getText();
        TipoDato tipoDato = resolverTipoBase(textoTipo);
        VariablesAST nodo = new VariablesAST(TipoNodo.DECLARACION_ARREGLO, ctx.ID().getText(), tipoDato,
                true, tamanio, resolverNombreStruct(textoTipo));
        establecerPosicion(nodo, ctx);
        if (ctx.listaValoresArreglo() != null) {
            for (var arg : ctx.listaValoresArreglo().valorArreglo()) nodo.agregarNodoHijo(visit(arg));
        }
        return nodo;
    }

    @Override
    public NodoAST visitDeclaracionStruct(GramaticaCodexLatinusParser.DeclaracionStructContext ctx) {

        String nombreStruct = ctx.ID().getText();
        estructurasDeclaradas.add(nombreStruct);
        EstructurasAST nodo = new EstructurasAST(TipoNodo.DECLARACION_STRUCT, nombreStruct);
        establecerPosicion(nodo, ctx);
        for (var contenido : ctx.contenidoStruct()) {
            nodo.agregarNodoHijo(visit(contenido));
        }

        return nodo;
    }

    @Override
    public NodoAST visitContenidoStruct(GramaticaCodexLatinusParser.ContenidoStructContext ctx) {
        String textoTipo = ctx.tipo().getText();
        TipoDato tipoCampo = resolverTipoBase(textoTipo);
        ParametrosAST nodo = new ParametrosAST(TipoNodo.PARAMETRO, ctx.ID().getText(), tipoCampo, resolverNombreStruct(textoTipo));
        establecerPosicion(nodo, ctx);
        return nodo;
    }

    @Override
    public NodoAST visitInicializacionStruct(GramaticaCodexLatinusParser.InicializacionStructContext ctx) {
        EstructurasAST nodo = new EstructurasAST(TipoNodo.INICIALIZACION_STRUCT, null);
        establecerPosicion(nodo, ctx);
        establecerPosicion(nodo, ctx);
        for (var campo : ctx.asignacionCampo()) nodo.agregarNodoHijo(visit(campo));
        return nodo;
    }


    @Override
    public NodoAST visitAsignacionCampo(GramaticaCodexLatinusParser.AsignacionCampoContext ctx) {
        EstructurasAST nodo = new EstructurasAST(TipoNodo.ASIGNACION_STRUCT, ctx.ID().getText());
        establecerPosicion(nodo, ctx);
        if (ctx.expresion() != null) {
            nodo.agregarNodoHijo(visit(ctx.expresion()));
        } else {
            nodo.agregarNodoHijo(visit(ctx.inicializacionStruct()));
        }
        return nodo;
    }

    @Override
    public NodoAST visitFuncion(GramaticaCodexLatinusParser.FuncionContext ctx) {
        if (ctx.funcionSinRetorno() != null) return visit(ctx.funcionSinRetorno());
        return visit(ctx.funcionRetorno());
    }

    @Override
    public NodoAST visitFuncionSinRetorno(GramaticaCodexLatinusParser.FuncionSinRetornoContext ctx) {

        List<TipoDato> parametros = new ArrayList<>();

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                parametros.add(convertirTipoDato(p.tipo().getText()));
            }
        }

        FuncionesAST nodo = new FuncionesAST(TipoNodo.FUNCION, ctx.ID().getText(), TipoDato.VOID, parametros, null);
        establecerPosicion(nodo, ctx);

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                nodo.agregarNodoHijo(visit(p));
            }
        }

        nodo.agregarNodoHijo(visit(ctx.bloqueFuncion()));

        return nodo;
    }

    @Override
    public NodoAST visitFuncionRetorno(GramaticaCodexLatinusParser.FuncionRetornoContext ctx) {

        List<TipoDato> parametros = new ArrayList<>();

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                parametros.add(convertirTipoDato(p.tipo().getText()));
            }
        }

        String textoTipoRetorno = ctx.tipo().getText();

        TipoDato tipoRetorno = convertirTipoDato(textoTipoRetorno);

        String nombreTipoRetorno = null;

        if (estructurasDeclaradas.contains(textoTipoRetorno)) {
            tipoRetorno = TipoDato.STRUCTURA;
            nombreTipoRetorno = textoTipoRetorno;
        }

        FuncionesAST nodo = new FuncionesAST(TipoNodo.FUNCION, ctx.ID().getText(), tipoRetorno, parametros, nombreTipoRetorno);
        establecerPosicion(nodo, ctx);

        if (ctx.parametros() != null) {

            for (var p : ctx.parametros().parametro()) {

                nodo.agregarNodoHijo(visit(p));
            }
        }

        nodo.agregarNodoHijo(visit(ctx.bloqueFuncion()));

        return nodo;
    }

    @Override
    public NodoAST visitParametro(GramaticaCodexLatinusParser.ParametroContext ctx) {
        String textoTipo = ctx.tipo().getText();
        TipoDato tipoDato = resolverTipoBase(textoTipo);
        ParametrosAST nodo = new ParametrosAST(TipoNodo.PARAMETRO, ctx.ID().getText(), tipoDato, resolverNombreStruct(textoTipo));
        establecerPosicion(nodo, ctx);
        return nodo;
    }

    @Override
    public NodoAST visitBloqueFuncion(GramaticaCodexLatinusParser.BloqueFuncionContext ctx) {
        NodoAST nodo = new NodoAST(TipoNodo.FUNCION);
        establecerPosicion(nodo, ctx);
        if (ctx.variablesFuncion() != null) nodo.agregarNodoHijo(visit(ctx.variablesFuncion()));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }

    @Override
    public NodoAST visitVariablesFuncion(GramaticaCodexLatinusParser.VariablesFuncionContext ctx) {

        NodoAST nodo = new SeccionesAST(TipoNodo.SECCION_VARIABLES);
        establecerPosicion(nodo, ctx);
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

        FuncionesAST nodo = new FuncionesAST(TipoNodo.LLAMADA_FUNCION, ctx.ID().getText(), null, new ArrayList<>(), null);
        establecerPosicion(nodo, ctx);

        if (ctx.listaArgumentos() != null) {

            for (var arg : ctx.listaArgumentos().expresion()) {
                nodo.agregarNodoHijo(visit(arg));
            }
        }

        return nodo;
    }

    @Override
    public NodoAST visitLlamadaFuncionSentencia(GramaticaCodexLatinusParser.LlamadaFuncionSentenciaContext ctx) {
        return visit(ctx.llamadaFuncion());
    }


    @Override
    public NodoAST visitReturn(GramaticaCodexLatinusParser.ReturnContext ctx) {

        FuncionesAST nodo = new FuncionesAST(TipoNodo.RETORNO, null, null, new ArrayList<>(), null);
        establecerPosicion(nodo, ctx);

        if (ctx.expresion() != null) {
            nodo.agregarNodoHijo(visit(ctx.expresion()));
        } else if (ctx.inicializacionStruct() != null) {
            nodo.agregarNodoHijo(visit(ctx.inicializacionStruct()));
        }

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
        establecerPosicion(nodo, ctx);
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
        establecerPosicion(nodo, ctx);
        for (var e : ctx.expresion()) nodo.agregarNodoHijo(visit(e));
        return nodo;
    }

    @Override
    public NodoAST visitLeer(GramaticaCodexLatinusParser.LeerContext ctx) {
        NodoAST nodo = new NodoAST(TipoNodo.LEER);
        establecerPosicion(nodo, ctx);
        if (ctx.ID() != null) nodo.setValor(ctx.ID().getText());
        return nodo;
    }

    @Override
    public NodoAST visitCicloDum(GramaticaCodexLatinusParser.CicloDumContext ctx) {
        CiclosAST nodo = new CiclosAST(TipoNodo.CICLO_DUM);
        establecerPosicion(nodo, ctx);
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }

    @Override
    public NodoAST visitCicloFacere(GramaticaCodexLatinusParser.CicloFacereContext ctx) {
        CiclosAST nodo = new CiclosAST(TipoNodo.CICLO_FACERE);
        establecerPosicion(nodo, ctx);
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        return nodo;
    }

    @Override
    public NodoAST visitCicloPer(GramaticaCodexLatinusParser.CicloPerContext ctx) {
        CiclosAST nodo = new CiclosAST(TipoNodo.CICLO_PER);
        establecerPosicion(nodo, ctx);
        nodo.agregarNodoHijo(visit(ctx.inicializacionPer()));
        nodo.agregarNodoHijo(visit(ctx.expresion()));
        nodo.agregarNodoHijo(visit(ctx.actualizacionPer()));
        for (var s : ctx.sentencia()) nodo.agregarNodoHijo(visit(s));
        return nodo;
    }


    @Override
    public NodoAST visitCondicional(GramaticaCodexLatinusParser.CondicionalContext ctx) {
        CondicionalAST nodo = new CondicionalAST(TipoNodo.CONDICIONAL);
        establecerPosicion(nodo, ctx);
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
            String operador = ctx.getChild(0).getText();
            AsignacionAST nodo = new AsignacionAST(TipoNodo.OPERACION_UNARIA, operador, null);
            establecerPosicion(nodo, ctx);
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
        establecerPosicion(id, ctx);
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
            establecerPosicion(nodo, ctx);
            nodo.agregarNodoHijo(visit(ctx.expresion()));
            return nodo;
        }
        return new AsignacionAST(TipoNodo.ACCESO_CAMPO, null, ctx.ID().getText());
    }

    @Override
    public NodoAST visitLiteral(GramaticaCodexLatinusParser.LiteralContext ctx) {

        if (ctx.ENTERO() != null) {
            TiposDatosAST tiposDatosAST = new TiposDatosAST(TipoNodo.ENTERO, ctx.ENTERO().getText(), TipoDato.NUMERUS);
            establecerPosicion(tiposDatosAST, ctx);
            return tiposDatosAST;
        }

        if (ctx.DECIMAL() != null) {

            TiposDatosAST tiposDatosAST = new TiposDatosAST(TipoNodo.DECIMAL, ctx.DECIMAL().getText(), TipoDato.DECIMALIS);
            establecerPosicion(tiposDatosAST, ctx);
            return tiposDatosAST;
        }

        if (ctx.COMILLAS() != null) {

            TiposDatosAST tiposDatosAST = new TiposDatosAST(TipoNodo.CADENA, ctx.COMILLAS().getText(), TipoDato.TEXTUM);
            establecerPosicion(tiposDatosAST, ctx);
            return tiposDatosAST;
        }

        if (ctx.COMILLASSIMPLES() != null) {

            TiposDatosAST tiposDatosAST = new TiposDatosAST(TipoNodo.CARACTER, ctx.COMILLASSIMPLES().getText(), TipoDato.LITTERA);
            establecerPosicion(tiposDatosAST, ctx);
            return tiposDatosAST;
        }

        TiposDatosAST tiposDatosAST = new TiposDatosAST(TipoNodo.BOOLEANO, ctx.getText(), TipoDato.BOOLEANO);
        establecerPosicion(tiposDatosAST, ctx);
        return tiposDatosAST;
    }

    private NodoAST construirBinario(List<? extends ParserRuleContext> operandos, List<ParseTree> hijos, String... operadoresValidos) {
        List<String> validos = List.of(operadoresValidos);
        NodoAST izquierdo = visit(operandos.get(0));
        int siguienteOperando = 1;
        for (ParseTree hijo : hijos) {
            String texto = hijo.getText();
            if (validos.contains(texto)) {
                AsignacionAST nodo = new AsignacionAST(TipoNodo.OPERACION_BINARIA, texto, null);
                if (operandos.get(0) != null) {
                    establecerPosicion(nodo, operandos.get(0));
                }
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

    private <T extends NodoAST> T establecerPosicion(
            T nodo,
            ParserRuleContext ctx) {

        if (ctx != null && ctx.getStart() != null) {
            nodo.setLinea(ctx.getStart().getLine());
            nodo.setColumna(ctx.getStart().getCharPositionInLine() + 1);
        }

        return nodo;
    }

    private TipoDato resolverTipoBase(String textoTipo) {
        return estructurasDeclaradas.contains(textoTipo) ? TipoDato.STRUCTURA : convertirTipoDato(textoTipo);
    }

    private String resolverNombreStruct(String textoTipo) {
        return estructurasDeclaradas.contains(textoTipo) ? textoTipo : null;
    }

}
