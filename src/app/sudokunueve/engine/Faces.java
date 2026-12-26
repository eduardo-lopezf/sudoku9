package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Las dos caras, examen final de nidan: señalar un grupo de celdas y decir si es desnudo u oculto. */
public final class Faces {
    /** Tableros como mucho, aciertos que hacen falta y fallos que se perdonan. */
    public static final int BOARDS = 8, GOAL = 7, SPARE = BOARDS - GOAL;
    /** Pareja desnuda, pareja oculta, trío desnudo y trío oculto. */
    static final int FIRST = 5, END = 9;

    private Faces() { }

    /** Técnica de cada tablero: las cuatro el mismo número de veces, mezcladas. */
    public static int[] plan(Random r) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < BOARDS; i++) l.add(FIRST + i % (END - FIRST));
        Collections.shuffle(l, r);
        int[] a = new int[BOARDS];
        for (int i = 0; i < BOARDS; i++) a[i] = l.get(i);
        return a;
    }

    /** Fila, columna o bloque del paso. */
    public static int unit(Step s) {
        for (int u = 0; u < 27; u++) if (Grid.UNITS[u] == s.context) return u;
        throw new IllegalArgumentException(s.name);
    }

    /** En un grupo oculto se descarta dentro de sus celdas; en uno desnudo, fuera. */
    public static boolean hidden(Step s) {
        for (int c : s.cells) if (s.elim[c] != 0) return true;
        return false;
    }
}
