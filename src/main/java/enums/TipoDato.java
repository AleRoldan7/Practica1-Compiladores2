package enums;

public enum TipoDato {

    TEXTUM(5),
    DECIMALIS(4),
    NUMERUS(3),
    LITTERA(2),
    BOOLEANO(1),

    STRUCTURA(0),
    ARREGLO(0),

    VOID(0),
    ERROR(-1);


    private int prioridad;

    TipoDato(int prioridad) {
        this.prioridad = prioridad;
    }

    public int getPrioridad() {
        return prioridad;
    }

}
