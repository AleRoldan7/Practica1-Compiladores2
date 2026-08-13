package pila;

import enums.TipoOperacionPila;
import estructuras.Pila;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public class RegistroPila implements ParseTreeListener {

    private Parser parser;
    private Pila pila = new Pila();
    private List<EstadoPila> estadosPila = new ArrayList<>();

    public RegistroPila(Parser parser) {
        this.parser = parser;
    }

    @Override
    public void enterEveryRule(ParserRuleContext ctx) {
        String nombreRegla = parser.getRuleNames()[ctx.getRuleIndex()];
        pila.push(nombreRegla);

        Token tokenInicio = ctx.getStart();
        registarEstado(TipoOperacionPila.SHIFT, nombreRegla, "Entro a la regla " + nombreRegla + " shift regla",
                tokenInicio.getLine(), tokenInicio.getCharPositionInLine());

    }

    @Override
    public void exitEveryRule(ParserRuleContext ctx) {
        String nombreRegla = parser.getRuleNames()[ctx.getRuleIndex()];
        Token tokenFin = ctx.getStop() != null ? ctx.getStop() : ctx.getStart();

        registarEstado(TipoOperacionPila.REDUCE, nombreRegla, "Se completo la regla " + nombreRegla + " reduce",
                tokenFin.getLine(), tokenFin.getCharPositionInLine());

        pila.pop();
    }

    @Override
    public void visitTerminal(TerminalNode node) {
        Token token = node.getSymbol();

        registarEstado(TipoOperacionPila.SHIFT_REDUCE, token.getText(), "Se consumen el token " + token.getText(), token.getLine(),
                token.getCharPositionInLine());
    }

    @Override
    public void visitErrorNode(ErrorNode node) {
        Token token = node.getSymbol();

        registarEstado(TipoOperacionPila.ERROR, node.getText(), "Error sintáctico en '" + node.getText() + "'",
                token.getLine(), token.getCharPositionInLine());
    }

    public void registrarAccept() {
        registarEstado(TipoOperacionPila.ACCEPT, "ACCEPT", "Parseo completado exitosamente (accept)", -1, -1);
    }

    private void registarEstado(TipoOperacionPila tipo, String elemento, String descripcion, int linea, int columna) {
        List<String> snapshot = pila.llenaLista();
        estadosPila.add(new EstadoPila(snapshot, tipo, elemento, descripcion, linea, columna));
    }

    public List<EstadoPila> getEstadosPila() {
        return estadosPila;
    }

}