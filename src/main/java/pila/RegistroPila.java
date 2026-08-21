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

    /*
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
     */

    private final Parser parser;

    private final Pila pila = new Pila();

    private final List<EstadoPila> estadosPila = new ArrayList<>();

    public RegistroPila(Parser parser) {
        this.parser = parser;
    }

    @Override
    public void enterEveryRule(ParserRuleContext ctx) {

        String nombreRegla =
                parser.getRuleNames()[ctx.getRuleIndex()];

        pila.push(nombreRegla);

        Token token = ctx.getStart();

        registrarEstado(
                TipoOperacionPila.SHIFT,
                nombreRegla,
                token,
                "SHIFT → entra a la regla '" + nombreRegla + "'"
        );
    }

    @Override
    public void exitEveryRule(ParserRuleContext ctx) {

        String nombreRegla =
                parser.getRuleNames()[ctx.getRuleIndex()];

        Token token = ctx.getStop() != null
                ? ctx.getStop()
                : ctx.getStart();

        /*
         * Primero hacemos pop porque queremos que el snapshot
         * represente el estado DESPUÉS del REDUCE.
         */
        pila.pop();

        registrarEstado(
                TipoOperacionPila.REDUCE,
                nombreRegla,
                token,
                "REDUCE → se completa la regla '" + nombreRegla + "'"
        );
    }

    @Override
    public void visitTerminal(TerminalNode node) {

        Token token = node.getSymbol();

        registrarEstado(
                TipoOperacionPila.SHIFT_REDUCE,
                token.getText(),
                token,
                "CONSUME → se reconoce el token '" +
                        token.getText() + "'"
        );
    }

    @Override
    public void visitErrorNode(ErrorNode node) {

        Token token = node.getSymbol();

        registrarEstado(
                TipoOperacionPila.ERROR,
                node.getText(),
                token,
                "ERROR → token inesperado '" +
                        node.getText() + "'"
        );
    }

    public void registrarAccept() {

        Token token = parser.getCurrentToken();

        registrarEstado(
                TipoOperacionPila.ACCEPT,
                "EOF",
                token,
                "ACCEPT → análisis sintáctico completado correctamente"
        );
    }

    private void registrarEstado(
            TipoOperacionPila tipo,
            String elemento,
            Token token,
            String descripcion) {

        List<String> snapshot =
                new ArrayList<>(pila.llenaLista());

        String textoToken = token != null
                ? token.getText()
                : "";

        String tipoToken = token != null
                ? parser.getVocabulary().getSymbolicName(token.getType())
                : "";

        if (tipoToken == null && token != null) {
            tipoToken = parser.getVocabulary().getDisplayName(token.getType());
        }

        int indiceToken = token != null
                ? token.getTokenIndex()
                : -1;

        int estadoParser = parser.getState();

        int linea = token != null
                ? token.getLine()
                : -1;

        int columna = token != null
                ? token.getCharPositionInLine() + 1
                : -1;

        estadosPila.add(
                new EstadoPila(
                        snapshot,
                        tipo,
                        elemento,
                        textoToken,
                        tipoToken,
                        indiceToken,
                        estadoParser,
                        descripcion,
                        linea,
                        columna
                )
        );
    }

    public List<EstadoPila> getEstadosPila() {
        return estadosPila;
    }

}