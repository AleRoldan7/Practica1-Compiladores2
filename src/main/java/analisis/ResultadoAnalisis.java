package analisis;

import java.util.ArrayList;
import java.util.List;

public class ResultadoAnalisis {

    private boolean correcto = true;
    private final List<String> tokensReconocidos = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();

    public boolean isCorrecto() {
        return correcto;
    }

    public void marcarComoIncorrecto() {
        this.correcto = false;
    }

    public List<String> getTokensReconocidos() {
        return tokensReconocidos;
    }

    public List<String> getErrores() {
        return errores;
    }

    public void agregarToken(String descripcionToken) {
        tokensReconocidos.add(descripcionToken);
    }

    public void agregarError(String mensaje) {
        errores.add(mensaje);
        marcarComoIncorrecto();
    }
}
