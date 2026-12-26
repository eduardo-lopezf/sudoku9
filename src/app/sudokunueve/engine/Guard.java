package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** La guardia, examen final de shodan: escribir sin errores las notas de una fila, columna o bloque. */
public final class Guard {
    public static final int LEVEL = Grade.SHODAN;
    /** Celdas vacías de cada zona, y fallos que se perdonan. */
    public static final int[] EMPTY = {3, 4, 5, 6, 7};
    public static final int SPARE = 1;

    private Guard() { }

    /** Una fila, columna o bloque cualquiera con esas celdas vacías, o -1 si no hay ninguna. */
    public static int unit(int[] val, int empty, Random r) {
        List<Integer> l = new ArrayList<>();
        for (int u = 0; u < 27; u++) {
            int n = 0;
            for (int c : Grid.UNITS[u]) if (val[c] == 0) n++;
            if (n == empty) l.add(u);
        }
        return l.isEmpty() ? -1 : l.get(r.nextInt(l.size()));
    }

    /** Celdas de la zona donde falta o sobra alguna nota. */
    public static List<Integer> wrong(int[] val, int[] notes, int unit) {
        int[] cand = Grid.candidates(val);
        List<Integer> l = new ArrayList<>();
        for (int c : Grid.UNITS[unit]) if (val[c] == 0 && notes[c] != cand[c]) l.add(c);
        return l;
    }
}
