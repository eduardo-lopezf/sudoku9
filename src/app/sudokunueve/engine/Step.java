package app.sudokunueve.engine;

/** Un paso lógico explicado: coloca un dígito o elimina candidatos. */
public final class Step {
    public final String name;
    public final int level;
    /** Celdas donde ocurre el patrón. */
    public int[] cells = {};
    /** Celdas de contexto (la unidad o las que justifican). */
    public int[] context = {};
    /** Celdas que tiene que ver a la vez cada descarte, si la técnica lo pide. */
    public int[] ends = {};
    /** Dígitos protagonistas del patrón (máscara). */
    public int digits;
    public int placeCell = -1, placeDigit;
    /** Candidatos eliminados, máscara por celda. Null si el paso coloca. */
    public int[] elim;
    /** Recorrido de los pasos extremos: celdas, o celda * 10 + dígito si {@code trial}. */
    public int[] chain = {};
    /** La cadena es una suposición que se muestra sobre el tablero. */
    public boolean trial;
    /** Señalar las celdas ya daría la respuesta: conviene esperar a la explicación. */
    public boolean revealing;
    public String where = "", why = "";

    Step(String name, int level) {
        this.name = name;
        this.level = level;
    }

    public boolean places() { return placeCell >= 0; }

    public void apply(int[] val, int[] cand) {
        if (places()) {
            val[placeCell] = placeDigit;
            cand[placeCell] = 0;
            for (int p : Grid.PEERS[placeCell]) cand[p] &= ~Grid.bit(placeDigit);
        } else {
            for (int i = 0; i < 81; i++) cand[i] &= ~elim[i];
        }
    }
}
