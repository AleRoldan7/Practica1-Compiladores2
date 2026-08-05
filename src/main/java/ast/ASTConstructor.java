package ast;

import com.compi2.practica1compiladores2.GramaticaCodexLatinusBaseVisitor;
import com.compi2.practica1compiladores2.GramaticaCodexLatinusParser;
import org.antlr.v4.runtime.tree.ParseTree;

public class ASTConstructor extends GramaticaCodexLatinusBaseVisitor<Nodo> {

    /*
    @Override
    public Nodo visitProgram(GramaticaCodexLatinusParser.ProgramContext ctx) {

        Nodo raiz = new Nodo(TipoNodo.PROGRAMA, "Programa", ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine());
        raiz.agregarHijo(visit(ctx.seccionVariables()));

        return raiz;
    }

    @Override
    public Nodo visitSeccionVariables(GramaticaCodexLatinusParser.SeccionVariablesContext ctx) {

        Nodo seccion = new Nodo(TipoNodo.SECCION_VARIABLES,  "Seccion", ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine());
        seccion.agregarHijo(visit((ParseTree) ctx.declaracion()));

        return seccion;
    }

     @Override
    public Nodo visitDeclaracion(GramaticaCodexLatinusParser.DeclaracionContext ctx) {

        String nombreVariable = ctx.ID().getText();
        String tipoVariable = ctx.NUMEROS().getText();

        Nodo declaracion = new Nodo(TipoNodo.DECLARACION_VARIABLE, nombreVariable, ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine());

        declaracion.setTipoDato(tipoVariable);
        return declaracion;
     }

     */
}
